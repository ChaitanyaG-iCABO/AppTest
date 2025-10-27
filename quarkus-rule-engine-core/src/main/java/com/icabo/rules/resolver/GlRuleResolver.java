package com.icabo.rules.resolver;

import com.icabo.rules.entity.GlRule;
import com.icabo.rules.entity.GlRuleRequest;
import com.icabo.rules.repository.RuleDataRepository;
import com.icabo.rules.RuleType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import io.quarkus.runtime.StartupEvent;
import org.jboss.logging.Logger;

import java.util.*;

/**
 * Tree-based GL Rule Resolver using specificity matching.
 * 
 * @deprecated Use DecisionTree with EXACT_MATCH strategy instead.
 *             This resolver is kept for backward compatibility only.
 *             Will be removed in a future release.
 * 
 * Algorithm:
 * 1. Build a 6-level tree (one level per attribute in fixed order).
 * 2. Each node can have concrete value children OR wildcard "*" child.
 * 3. On lookup, traverse both exact-match and wildcard paths (DFS).
 * 4. Return rule with highest specificity (most non-null columns).
 * 5. Tie-break by rule.id ASC (lower ID wins).
 * 
 * Attribute order: financialOperationType → productType → productCode → paymentType → currency → balanceType
 * 
 * This resolver contains the evaluation logic. It gets rule data via RuleDataRepository interface.
 */
@Deprecated
@ApplicationScoped
public class GlRuleResolver {

    private static final Logger LOG = Logger.getLogger(GlRuleResolver.class);
    private static final String WILDCARD = "*";
    private static final String SUSPENSE_GL = "SUSPENCE";

    // Define attribute extraction order dynamically
    private static final List<AttributeExtractor> ATTRIBUTE_ORDER = List.of(
        new AttributeExtractor("financialOperationType", 
            rule -> rule.financialOperationType, 
            req -> req.financialOperationType),
        new AttributeExtractor("productType", 
            rule -> rule.productType, 
            req -> req.productType),
        new AttributeExtractor("productCode", 
            rule -> rule.productCode, 
            req -> req.productCode),
        new AttributeExtractor("paymentType", 
            rule -> rule.paymentType, 
            req -> req.paymentType),
        new AttributeExtractor("currency", 
            rule -> rule.currency, 
            req -> req.currency),
        new AttributeExtractor("balanceType", 
            rule -> rule.balanceType, 
            req -> req.balanceType)
    );

    /**
     * Attribute extractor for dynamic attribute access
     */
    private static class AttributeExtractor {
        final String name;
        final java.util.function.Function<GlRule, String> ruleGetter;
        final java.util.function.Function<GlRuleRequest, String> requestGetter;

        AttributeExtractor(String name, 
                          java.util.function.Function<GlRule, String> ruleGetter,
                          java.util.function.Function<GlRuleRequest, String> requestGetter) {
            this.name = name;
            this.ruleGetter = ruleGetter;
            this.requestGetter = requestGetter;
        }

        String getFromRule(GlRule rule) {
            return ruleGetter.apply(rule);
        }

        String getFromRequest(GlRuleRequest request) {
            return requestGetter.apply(request);
        }
    }

    @Inject
    Instance<RuleDataRepository> repositoryInstance;

    private final GLRuleNode root = new GLRuleNode();
    private GlRule suspenseRule;
    private int ruleCount = 0;

    /**
     * Internal tree node structure.
     */
    private static class GLRuleNode {
        Map<String, GLRuleNode> children = new HashMap<>();
        List<GlRule> rulesHere = new ArrayList<>();
    }

    /**
     * Load all GL rules into the tree on startup.
     */
    void onStart(@Observes StartupEvent ev) {
        loadRules();
    }

    /**
     * Load rules from repository and build tree.
     */
    public void loadRules() {
        LOG.info("Loading GL rules into tree...");
        
        // Check if repository implementation is available
        if (repositoryInstance.isUnsatisfied()) {
            LOG.warn("No RuleDataRepository implementation found. GL rules will not be loaded.");
            return;
        }
        
        // Find the repository that supports GL_LOOKUP
        RuleDataRepository repository = null;
        for (RuleDataRepository repo : repositoryInstance) {
            if (repo.supports(RuleType.GL_LOOKUP.name())) {
                repository = repo;
                LOG.infof("Found GL_LOOKUP repository: %s", repo.getClass().getSimpleName());
                break;
            }
        }
        
        if (repository == null) {
            LOG.warn("No RuleDataRepository found that supports GL_LOOKUP");
            return;
        }
        
        List<GlRule> rules = repository.findAllByType(RuleType.GL_LOOKUP.name(), GlRule.class);
        LOG.infof("Retrieved %d rules from repository", rules.size());
        
        root.children.clear();
        root.rulesHere.clear();
        ruleCount = 0;

        for (GlRule rule : rules) {
            LOG.infof("Inserting rule into tree: %s", rule);
            insertRule(rule);
            ruleCount++;

            // Track suspense rule (lowest specificity or explicitly marked)
            if ("SUSPENCE".equals(rule.glCode) || rule.getSpecificity() == 0) {
                if (suspenseRule == null || rule.getSpecificity() < suspenseRule.getSpecificity()) {
                    suspenseRule = rule;
                }
            }
        }

        LOG.infof("Loaded %d GL rules into tree. Suspense rule: %s", ruleCount, suspenseRule);
        
        // Print tree structure for debugging
        LOG.infof("Root node has %d children", root.children.size());
        String treeStructure = buildTreeVisualization();
        LOG.info("=== GL Rule Tree Structure ===\n" + treeStructure);
    }

    /**
     * Insert a single rule into the tree.
     */
    private void insertRule(GlRule rule) {
        GLRuleNode node = root;

        // Navigate down through all attribute levels dynamically
        for (AttributeExtractor extractor : ATTRIBUTE_ORDER) {
            String value = extractor.getFromRule(rule);
            node = navigateOrCreate(node, value);
        }

        // Store rule at leaf
        node.rulesHere.add(rule);
    }

    /**
     * Navigate to child node (create if missing). Use "*" for null/empty values.
     * Case-insensitive: converts all values to uppercase for consistent matching.
     */
    private GLRuleNode navigateOrCreate(GLRuleNode parent, String value) {
        String key;
        if (value == null || value.isEmpty()) {
            key = WILDCARD;
        } else {
            key = value.toUpperCase(); // Convert to uppercase for case-insensitive matching
        }
        return parent.children.computeIfAbsent(key, k -> new GLRuleNode());
    }

    /**
     * Resolve GL code for the given request using DFS tree traversal.
     * Returns the rule with highest specificity that matches all request attributes.
     */
    public String resolve(GlRuleRequest request) {
        if (request == null) {
            LOG.warn("Null request, returning suspense GL");
            return SUSPENSE_GL;
        }

        LOG.infof("Resolving GL for: %s", request);

        // DFS state
        BestMatch best = new BestMatch();
        dfs(root, 0, request, best);

        if (best.rule != null) {
            LOG.infof("Matched GL::: %s (specificity=%d, rule=%s)", 
                best.rule.glCode, best.rule.getSpecificity(), best.rule);
            return best.rule.glCode;
        }

        // Fallback to suspense
        if (suspenseRule != null) {
            LOG.infof("No match found, returning suspense GL: %s", suspenseRule.glCode);
            return suspenseRule.glCode;
        }

        LOG.warn("No match and no suspense rule configured, returning default SUSPENCE");
        return SUSPENSE_GL;
    }

    /**
     * Depth-first search through the tree.
     * At each level, explore both exact-match and wildcard branches.
     */
    private void    dfs(GLRuleNode node, int level, GlRuleRequest request, BestMatch best) {
        // Base case: reached leaf level (beyond all attributes)
        if (level >= ATTRIBUTE_ORDER.size()) {
            LOG.infof("Reached leaf level, found %d rules at this node", node.rulesHere.size());
            for (GlRule rule : node.rulesHere) {
                LOG.infof("Evaluating rule: %s", rule);
                if (isBetter(rule, best.rule)) {
                    LOG.infof("Rule is better than current best, updating");
                    best.rule = rule;
                }
            }
            return;
        }

        AttributeExtractor extractor = ATTRIBUTE_ORDER.get(level);
        String value = extractor.getFromRequest(request);
        String levelName = extractor.name;
        LOG.infof("DFS Level %d (%s): value='%s', node has %d children", 
            level, levelName, value, node.children.size());

        // Try exact match first (higher priority in DFS order)
        // Convert to uppercase for case-insensitive matching
        if (value != null && !value.isEmpty()) {
            String searchKey = value.toUpperCase(); // Case-insensitive search
            GLRuleNode exactChild = node.children.get(searchKey);
            if (exactChild != null) {
                LOG.infof("Found exact match for '%s' (searched as '%s'), traversing...", value, searchKey);
                dfs(exactChild, level + 1, request, best);
                
                // Early exit if we found max specificity rule (all attributes matched)
                if (best.rule != null && best.rule.getSpecificity() == ATTRIBUTE_ORDER.size()) {
                    LOG.infof("Found max specificity rule, early exit");
                    return;
                }
            } else {
                LOG.infof("No exact match child for '%s' (searched as '%s')", value, searchKey);
            }
        }

        // Try wildcard match
        GLRuleNode wildcardChild = node.children.get(WILDCARD);
        if (wildcardChild != null) {
            LOG.infof("Found wildcard child, traversing...");
            dfs(wildcardChild, level + 1, request, best);
        } else {
            LOG.infof("No wildcard child at this level");
        }
    }

    /**
     * Check if candidate rule is better than current best.
     * Better = higher specificity, tie-break by lower ID.
     */
    private boolean isBetter(GlRule candidate, GlRule current) {
        if (current == null) return true;
        
        int candidateSpec = candidate.getSpecificity();
        int currentSpec = current.getSpecificity();
        
        if (candidateSpec > currentSpec) return true;
        if (candidateSpec < currentSpec) return false;
        
        // Tie-break: lower ID wins (earlier inserted)
        return candidate.id < current.id;
    }

    /**
     * Holder for best matching rule during DFS.
     */
    private static class BestMatch {
        GlRule rule = null;
    }

    /**
     * Build a visual representation of the tree structure.
     */
    private String buildTreeVisualization() {
        StringBuilder sb = new StringBuilder();
        sb.append("ROOT\n");
        visualizeNode(root, 0, "", sb);
        return sb.toString();
    }

    /**
     * Recursively visualize tree nodes.
     */
    private void visualizeNode(GLRuleNode node, int level, String prefix, StringBuilder sb) {
        // Check if node has no children
        if (node.children.isEmpty() && node.rulesHere.isEmpty()) {
            sb.append(prefix).append("    (empty node)\n");
            return;
        }
        
        // If at leaf level (beyond all attributes), show rules
        if (level >= ATTRIBUTE_ORDER.size()) {
            if (!node.rulesHere.isEmpty()) {
                for (GlRule rule : node.rulesHere) {
                    sb.append(prefix).append("    └─── 🎯 [Rule #").append(rule.id)
                      .append(": ").append(rule.glCode)
                      .append(", specificity=").append(rule.getSpecificity())
                      .append("]\n");
                }
            }
            return;
        }

        // Get level name
        String levelName = ATTRIBUTE_ORDER.get(level).name;
        
        // Sort children: wildcards first, then alphabetically
        List<Map.Entry<String, GLRuleNode>> sortedChildren = new ArrayList<>(node.children.entrySet());
        sortedChildren.sort((a, b) -> {
            if (a.getKey().equals(WILDCARD)) return -1;
            if (b.getKey().equals(WILDCARD)) return 1;
            return a.getKey().compareTo(b.getKey());
        });

        // Visualize each child
        for (int i = 0; i < sortedChildren.size(); i++) {
            Map.Entry<String, GLRuleNode> entry = sortedChildren.get(i);
            String key = entry.getKey();
            GLRuleNode child = entry.getValue();
            boolean isLast = (i == sortedChildren.size() - 1);
            
            // Print node
            String branch = isLast ? "└───" : "├───";
            String displayKey = key.equals(WILDCARD) ? "* (wildcard)" : key;
            sb.append(prefix).append(branch).append(" ").append(displayKey)
              .append(" (Level ").append(level).append(": ").append(levelName).append(")\n");
            
            // Recurse with updated prefix
            String childPrefix = prefix + (isLast ? "    " : "│   ");
            visualizeNode(child, level + 1, childPrefix, sb);
        }
    }

    /**
     * Get statistics (for debugging/monitoring).
     */
    public Map<String, Object> getStats() {
        return Map.of(
            "ruleCount", ruleCount,
            "suspenseGl", suspenseRule != null ? suspenseRule.glCode : "none",
            "treeDepth", ATTRIBUTE_ORDER.size()
        );
    }

    /**
     * Get tree structure as a string (for REST endpoint or debugging).
     */
    public String getTreeStructure() {
        return buildTreeVisualization();
    }
}
