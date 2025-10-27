package com.icabo.rules.Impl;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.entity.*;
import com.icabo.rules.entity.DecisionTreeContext.MatchingStrategy;
import com.icabo.rules.entity.DecisionTreeResult.MatchType;
import com.icabo.rules.repository.DecisionTreeDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Core implementation of decision tree evaluation.
 * 
 * Supports two matching strategies:
 * 1. EXACT_MATCH: All levels must match exactly, fail immediately on mismatch
 * 2. BEST_MATCH: Traverse as deep as possible, support wildcards, return deepest match
 * 
 * Trees are loaded at startup and cached in memory for performance.
 * Supports wildcard "*" matching and multi-value nodes ["USD", "EUR"].
 */
@ApplicationScoped
public class DecisionTreeImpl implements Rule<DecisionTreeContext, DecisionTreeResult> {
    
    private static final Logger LOGGER = Logger.getLogger(DecisionTreeImpl.class.getName());
    
    // Cache of loaded tree definitions
    private final Map<String, DecisionTreeDefinition> treeCache = new ConcurrentHashMap<>();
    
    @Inject
    Instance<DecisionTreeDataRepository> treeDataRepository;
    
    @Inject
    ObjectMapper objectMapper;
    
    @ConfigProperty(name = "decisiontree.cache.enabled", defaultValue = "true")
    boolean cacheEnabled;
    
    /**
     * Load all trees at startup.
     * This ensures fast evaluation during runtime.
     */
    @PostConstruct
    public void init() {
        LOGGER.info("DecisionTreeImpl initialized, cache enabled: " + cacheEnabled);
        // Note: Trees are loaded lazily on first access
        // To preload specific trees, call loadTree() here
    }
    
    /**
     * Main evaluation method.
     * Delegates to EXACT_MATCH or BEST_MATCH strategy based on context.
     */
    @Override
    public DecisionTreeResult evaluate(DecisionTreeContext context) {
        if (context == null) {
            return DecisionTreeResult.failure("Context cannot be null");
        }
        
        if (context.getTreeName() == null || context.getTreeName().isEmpty()) {
            return DecisionTreeResult.failure("Tree name is required");
        }
        
        try {
            // Load tree definition (from cache or repository)
            DecisionTreeDefinition treeDef = loadTree(context.getTreeName());
            
            // Select strategy
            if (context.getMatchingStrategy() == MatchingStrategy.EXACT_MATCH) {
                return evaluateExactMatch(treeDef, context);
            } else {
                return evaluateBestMatch(treeDef, context);
            }
            
        } catch (Exception e) {
            LOGGER.severe("Error evaluating tree '" + context.getTreeName() + "': " + e.getMessage());
            return DecisionTreeResult.failure("Evaluation error: " + e.getMessage());
        }
    }
    
    /**
     * EXACT_MATCH strategy.
     * All levels must match exactly. No wildcard support.
     * Fails immediately if any level doesn't have a matching node.
     */
    private DecisionTreeResult evaluateExactMatch(DecisionTreeDefinition treeDef, DecisionTreeContext context) {
        List<String> path = new ArrayList<>();
        DecisionTreeNode currentNode = treeDef.getRoot();
        int currentLevel = 0;
        
        LOGGER.info("=== EXACT_MATCH Evaluation Started ===");
        LOGGER.info("Tree: " + treeDef.getTreeName() + ", Depth: " + treeDef.getDepth());
        
        // Traverse tree level by level
        while (currentLevel < treeDef.getDepth()) {
            String levelName = treeDef.getLevel(currentLevel);
            Object inputValue = context.getInputValue(levelName);
            
            LOGGER.info("Level " + currentLevel + " (" + levelName + "): inputValue = '" + inputValue + "'");
            
            if (inputValue == null) {
                LOGGER.warning("FAILED: Missing input value for level: " + levelName);
                return DecisionTreeResult.failure("Missing input value for level: " + levelName);
            }
            
            // Find exact matching child
            DecisionTreeNode matchedChild = findExactMatch(currentNode, inputValue);
            
            if (matchedChild == null) {
                // No exact match found - fail immediately
                LOGGER.warning("FAILED: No exact match found at level: " + levelName + " for value: " + inputValue);
                return DecisionTreeResult.failure("No exact match found at level: " + levelName + 
                                                 " for value: " + inputValue);
            }
            
            LOGGER.info("  ✓ Matched! Moving to next level...");
            
            // Add to path and move to next level
            path.add(inputValue.toString());
            currentNode = matchedChild;
            currentLevel++;
            
            // Check if we reached a leaf node early
            if (currentNode.isLeaf()) {
                LOGGER.info("=== EXACT_MATCH Success (Early Leaf) ===");
                LOGGER.info("Result: " + currentNode.getLeafValue());
                return DecisionTreeResult.success(
                    currentNode.getLeafValue(),
                    MatchType.EXACT,
                    path,
                    currentLevel
                );
            }
        }
        
        // Reached end of tree - return leaf value or default
        if (currentNode.isLeaf()) {
            LOGGER.info("=== EXACT_MATCH Success (End of Tree) ===");
            LOGGER.info("Result: " + currentNode.getLeafValue());
            return DecisionTreeResult.success(
                currentNode.getLeafValue(),
                MatchType.EXACT,
                path,
                currentLevel
            );
        } else if (currentNode.getDefaultValue() != null) {
            LOGGER.info("=== EXACT_MATCH Default Value ===");
            LOGGER.info("Result: " + currentNode.getDefaultValue());
            return DecisionTreeResult.success(
                currentNode.getDefaultValue(),
                MatchType.DEFAULT,
                path,
                currentLevel
            );
        } else {
            return DecisionTreeResult.failure("No value found at end of tree");
        }
    }
    
    /**
     * BEST_MATCH strategy.
     * Uses DFS (Depth-First Search) to find the best matching rule.
     * At each level, tries exact match first (including NULL), then wildcard, then explores alternative branches.
     * Returns rule with deepest match (highest specificity).
     * Supports NULL as a valid value for wildcard/fallback matching.
     */
    private DecisionTreeResult evaluateBestMatch(DecisionTreeDefinition treeDef, DecisionTreeContext context) {
        BestMatchHolder bestMatch = new BestMatchHolder();
        
        // Start DFS from root with empty path and no skipped levels
        dfsSearch(treeDef.getRoot(), 0, treeDef, context, new ArrayList<>(), bestMatch, new ArrayList<>());
        
        // Return best match found (any quality, including 0% for all-NULL case)
        if (bestMatch.value != null) {
            // Build the matched path from input values (show what user provided, not what was matched)
            List<String> inputPath = new ArrayList<>();
            for (int i = 0; i < Math.min(treeDef.getDepth(), bestMatch.depth); i++) {
                String levelName = treeDef.getLevel(i);
                Object inputValue = context.getInputValue(levelName);
                inputPath.add(inputValue != null ? inputValue.toString() : "null");
            }
            
            int totalLevels = treeDef.getDepth();
            int matchedLevels = totalLevels - bestMatch.skippedLevels.size();
            LOGGER.info("BEST_MATCH found: " + matchedLevels + "/" + totalLevels + " levels matched");
            
            return DecisionTreeResult.success(
                bestMatch.value,
                bestMatch.matchType,
                inputPath, // Use input path instead of tree path
                bestMatch.depth
            );
        }
        
        // No match found - use global default
        if (treeDef.getGlobalDefault() != null) {
            return DecisionTreeResult.success(
                treeDef.getGlobalDefault(),
                MatchType.DEFAULT,
                new ArrayList<>(),
                0
            );
        }
        
        // No match and no default
        return DecisionTreeResult.failure("No match found and no default value available");
    }
    
    /**
     * Depth-First Search through decision tree.
     * At each level, explores exact-match first, then wildcard, then ALL siblings.
     * Updates bestMatch with the deepest (most specific) match found.
     * 
     * @param skippedLevels List of level indices where we took alternative branches (not exact match)
     */
    private void dfsSearch(DecisionTreeNode node, int currentLevel, DecisionTreeDefinition treeDef,
                          DecisionTreeContext context, List<String> currentPath, BestMatchHolder bestMatch,
                          List<Integer> skippedLevels) {
        
        // Skip root node
        if ("root".equals(node.getLevel())) {
            if (node.getChildren() != null) {
                for (DecisionTreeNode child : node.getChildren()) {
                    dfsSearch(child, currentLevel, treeDef, context, currentPath, bestMatch, skippedLevels);
                }
            }
            return;
        }
        
        // Base case: reached a leaf node
        if (node.isLeaf()) {
            Object value = node.getLeafValue();
            if (value != null) {
                // Check if this match is better than current best
                // Prefer matches with fewer skipped levels, then deeper matches
                boolean isBetter = false;
                if (bestMatch.value == null) {
                    isBetter = true;
                } else if (skippedLevels.size() < bestMatch.skippedLevels.size()) {
                    // Fewer skipped levels = better match
                    isBetter = true;
                } else if (skippedLevels.size() == bestMatch.skippedLevels.size() && currentLevel > bestMatch.depth) {
                    // Same skipped levels, but deeper = more specific
                    isBetter = true;
                }
                
                if (isBetter) {
                    bestMatch.value = value;
                    bestMatch.matchType = MatchType.BEST;
                    bestMatch.depth = currentLevel;
                    bestMatch.path = new ArrayList<>(currentPath);
                    bestMatch.skippedLevels = new ArrayList<>(skippedLevels);
                    LOGGER.fine("Found better match at depth " + currentLevel + ": " + value + 
                               ", skipped levels: " + skippedLevels);
                }
            }
            return;
        }
        
        // Base case: beyond tree depth
        if (currentLevel >= treeDef.getDepth()) {
            return;
        }
        
        // Get the level name and input value
        String levelName = treeDef.getLevel(currentLevel);
        Object inputValue = context.getInputValue(levelName);
        
        // If input value is null, try to find "NULL" child first (exact match)
        // Then explore other children as fallback (marked as skipped)
        if (inputValue == null) {
            // First, try exact match with "NULL" string node (highest priority for null input)
            DecisionTreeNode nullChild = findExactMatchForBestMatch(node, null);
            if (nullChild != null) {
                List<String> newPath = new ArrayList<>(currentPath);
                newPath.add("null");
                // Don't mark as skipped - this is an exact match for null input!
                dfsSearch(nullChild, currentLevel + 1, treeDef, context, newPath, bestMatch, skippedLevels);
                
                // Early exit if we found perfect match (no skipped levels, max depth)
                if (bestMatch.depth == treeDef.getDepth() && bestMatch.skippedLevels.isEmpty()) {
                    return;
                }
            }
            
            // Then, explore other children as fallback (mark as skipped)
            if (node.getChildren() != null) {
                for (DecisionTreeNode child : node.getChildren()) {
                    // Skip the NULL child we already tried
                    if (child.getMatchValues() != null && child.getMatchValues().contains("NULL")) {
                        continue;
                    }
                    
                    List<String> newPath = new ArrayList<>(currentPath);
                    newPath.add(child.isWildcard() ? "*" : 
                               (child.getMatchValues() != null && !child.getMatchValues().isEmpty() 
                                   ? child.getMatchValues().get(0).toString() 
                                   : "null"));
                    
                    List<Integer> newSkipped = new ArrayList<>(skippedLevels);
                    newSkipped.add(currentLevel); // Mark this level as skipped (fallback)
                    
                    dfsSearch(child, currentLevel + 1, treeDef, context, newPath, bestMatch, newSkipped);
                }
            }
            return;
        }
        
        // Try exact match first (highest priority)
        // For BEST_MATCH, also support matching "NULL" string nodes when input is null
        DecisionTreeNode exactChild = findExactMatchForBestMatch(node, inputValue);
        if (exactChild != null) {
            List<String> newPath = new ArrayList<>(currentPath);
            newPath.add(inputValue.toString());
            dfsSearch(exactChild, currentLevel + 1, treeDef, context, newPath, bestMatch, skippedLevels);
            
            // Early exit if we found perfect match (no skipped levels, max depth)
            if (bestMatch.depth == treeDef.getDepth() && bestMatch.skippedLevels.isEmpty()) {
                return;
            }
        }
        
        // Try wildcard match (medium priority)
        DecisionTreeNode wildcardChild = findWildcardChild(node);
        if (wildcardChild != null) {
            List<String> newPath = new ArrayList<>(currentPath);
            newPath.add("*");
            dfsSearch(wildcardChild, currentLevel + 1, treeDef, context, newPath, bestMatch, skippedLevels);
            
            // Early exit if we found perfect match
            if (bestMatch.depth == treeDef.getDepth() && bestMatch.skippedLevels.isEmpty()) {
                return;
            }
        }
        
        // If no exact match found, try ALL sibling branches (explore other possibilities)
        // This allows BEST_MATCH to find matches even when input doesn't exist in tree
        // Keep exploring until we reach a leaf node, then compare specificity
        if (exactChild == null && node.getChildren() != null) {
            for (DecisionTreeNode child : node.getChildren()) {
                // Skip wildcard child (already tried above)
                if (child.isWildcard()) {
                    continue;
                }
                
                // Try this sibling branch
                List<String> newPath = new ArrayList<>(currentPath);
                List<Object> childValues = child.getMatchValues();
                String childValue = childValues != null && !childValues.isEmpty() 
                    ? childValues.get(0).toString() 
                    : "unknown";
                newPath.add(childValue);
                
                List<Integer> newSkipped = new ArrayList<>(skippedLevels);
                newSkipped.add(currentLevel); // Mark this level as skipped
                
                dfsSearch(child, currentLevel + 1, treeDef, context, newPath, bestMatch, newSkipped);
                
                // Early exit if we found perfect match (no skipped levels)
                if (bestMatch.depth == treeDef.getDepth() && bestMatch.skippedLevels.isEmpty()) {
                    return;
                }
            }
        }
    }
    
    /**
     * Find wildcard child node.
     */
    private DecisionTreeNode findWildcardChild(DecisionTreeNode parent) {
        if (parent.getChildren() == null) {
            return null;
        }
        
        for (DecisionTreeNode child : parent.getChildren()) {
            if (child.isWildcard()) {
                return child;
            }
        }
        
        return null;
    }
    
    /**
     * Holder for best matching result during DFS.
     */
    private static class BestMatchHolder {
        Object value = null;
        MatchType matchType = MatchType.NO_MATCH;
        int depth = 0;
        List<String> path = new ArrayList<>();
        List<Integer> skippedLevels = new ArrayList<>(); // Levels where we took alternative branches
    }
    
    /**
     * Find exact matching child node.
     * Does NOT consider wildcards.
     */
    private DecisionTreeNode findExactMatch(DecisionTreeNode parent, Object inputValue) {
        if (parent.getChildren() == null) {
            LOGGER.fine("findExactMatch: parent has no children");
            return null;
        }
        
        LOGGER.fine("findExactMatch: Looking for '" + inputValue + "' (type: " + 
                   (inputValue != null ? inputValue.getClass().getSimpleName() : "null") + 
                   ") among " + parent.getChildren().size() + " children");
        
        for (DecisionTreeNode child : parent.getChildren()) {
            if (child.isWildcard()) {
                continue; // Skip wildcards for exact match
            }
            
            List<Object> matchValues = child.getMatchValues();
            if (matchValues != null && !matchValues.isEmpty()) {
                for (Object matchValue : matchValues) {
                    LOGGER.fine("  Comparing with matchValue: '" + matchValue + "' (type: " + 
                               (matchValue != null ? matchValue.getClass().getSimpleName() : "null") + ")");
                    
                    // Regular exact match
                    if (matchValue != null && matchValue.equals(inputValue)) {
                        LOGGER.fine("  ✓ MATCH FOUND!");
                        return child;
                    }
                }
            }
        }
        
        LOGGER.warning("findExactMatch: NO MATCH FOUND for '" + inputValue + "'");
        return null;
    }
    
    /**
     * Find exact matching child node for BEST_MATCH strategy.
     * Supports NULL input matching against "NULL" string nodes (for handler fallback matching).
     * Does NOT consider wildcards.
     */
    private DecisionTreeNode findExactMatchForBestMatch(DecisionTreeNode parent, Object inputValue) {
        if (parent.getChildren() == null) {
            return null;
        }
        
        for (DecisionTreeNode child : parent.getChildren()) {
            if (child.isWildcard()) {
                continue; // Skip wildcards for exact match
            }
            
            List<Object> matchValues = child.getMatchValues();
            if (matchValues != null && !matchValues.isEmpty()) {
                for (Object matchValue : matchValues) {
                    // Support NULL input matching "NULL" string node (for handler matching)
                    if (inputValue == null && "NULL".equals(matchValue)) {
                        return child;
                    }
                    // Regular exact match
                    if (matchValue != null && matchValue.equals(inputValue)) {
                        return child;
                    }
                }
            }
        }
        
        return null;
    }
    
    /**
     * Find best matching child node.
     * Prefers exact match, falls back to wildcard.
     */
    private DecisionTreeNode findBestMatch(DecisionTreeNode parent, Object inputValue) {
        if (parent.getChildren() == null) {
            return null;
        }
        
        DecisionTreeNode exactMatch = null;
        DecisionTreeNode wildcardMatch = null;
        
        for (DecisionTreeNode child : parent.getChildren()) {
            if (child.matches(inputValue)) {
                if (child.isWildcard()) {
                    wildcardMatch = child;
                } else {
                    exactMatch = child;
                }
            }
        }
        
        // Prefer exact match over wildcard
        return exactMatch != null ? exactMatch : wildcardMatch;
    }
    
    /**
     * Load tree from cache or repository.
     */
    private DecisionTreeDefinition loadTree(String treeName) {
        if (cacheEnabled && treeCache.containsKey(treeName)) {
            LOGGER.fine("Loading tree '" + treeName + "' from cache");
            return treeCache.get(treeName);
        }
        
        // Check if repository is available
        if (treeDataRepository.isUnsatisfied()) {
            throw new IllegalStateException(
                "No DecisionTreeDataRepository implementation found. " +
                "Please ensure a repository bean is provided in your application module."
            );
        }
        
        // Find the repository that supports this tree name
        DecisionTreeDataRepository repository = null;
        for (DecisionTreeDataRepository repo : treeDataRepository) {
            if (repo.supports(treeName)) {
                repository = repo;
                break;
            }
        }
        
        if (repository == null) {
            throw new IllegalArgumentException(
                "No repository found that supports tree: " + treeName + ". " +
                "Available repositories: " + treeDataRepository.stream()
                    .map(r -> r.getClass().getSimpleName())
                    .toList()
            );
        }
        
        LOGGER.info("Loading tree '" + treeName + "' from repository: " + repository.getClass().getSimpleName());
        DecisionTreeDefinition treeDef = repository.loadTreeDefinition(treeName);
        
        if (cacheEnabled) {
            treeCache.put(treeName, treeDef);
        }
        
        return treeDef;
    }
    
    /**
     * Reload tree from repository and update cache.
     */
    public DecisionTreeDefinition reloadTree(String treeName) {
        // Check if repository is available
        if (treeDataRepository.isUnsatisfied()) {
            throw new IllegalStateException(
                "No DecisionTreeDataRepository implementation found. " +
                "Please ensure a repository bean is provided in your application module."
            );
        }
        
        // Find the repository that supports this tree name
        DecisionTreeDataRepository repository = null;
        for (DecisionTreeDataRepository repo : treeDataRepository) {
            if (repo.supports(treeName)) {
                repository = repo;
                break;
            }
        }
        
        if (repository == null) {
            throw new IllegalArgumentException("No repository found that supports tree: " + treeName);
        }
        
        LOGGER.info("Reloading tree '" + treeName + "' from repository: " + repository.getClass().getSimpleName());
        DecisionTreeDefinition treeDef = repository.reloadTree(treeName);
        
        if (cacheEnabled) {
            treeCache.put(treeName, treeDef);
        }
        
        return treeDef;
    }
    
    /**
     * Get tree definition for debugging/inspection.
     */
    public DecisionTreeDefinition getTreeDefinition(String treeName) {
        return loadTree(treeName);
    }
    
    /**
     * Clear tree cache.
     */
    public void clearCache() {
        LOGGER.info("Clearing tree cache");
        treeCache.clear();
    }
    
    @Override
    public DecisionTreeResult evaluateByName(String ruleName, DecisionTreeContext runtimeContext) {
        // For DecisionTree, ruleName is the treeName
        if (runtimeContext == null) {
            runtimeContext = new DecisionTreeContext();
        }
        runtimeContext.setTreeName(ruleName);
        return evaluate(runtimeContext);
    }
    
    @Override
    public String prepareRuleJson(DecisionTreeContext context) {
        try {
            return objectMapper.writeValueAsString(context);
        } catch (Exception e) {
            LOGGER.severe("Error preparing rule JSON: " + e.getMessage());
            return "{}";
        }
    }
    
    @Override
    public RuleType getRuleType() {
        return null; // DecisionTree is not a RuleType, it's a top-level execution pattern
    }
}
