package com.icabo.transaction.repository;

import com.icabo.rules.entity.DecisionTreeDefinition;
import com.icabo.rules.entity.DecisionTreeNode;
import com.icabo.rules.repository.DecisionTreeDataRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

import java.util.*;
import java.util.logging.Logger;

/**
 * Repository for loading handler rules from database and building decision tree.
 * Supports NULL qualifiers for wildcard/fallback matching.
 */
@ApplicationScoped
@Named("handlerDecisionTreeRepository")
public class HandlerDecisionTreeRepository implements DecisionTreeDataRepository, PanacheRepository<HandlerRuleEntity> {
    
    private static final Logger LOGGER = Logger.getLogger(HandlerDecisionTreeRepository.class.getName());
    
    private static final String TREE_NAME = "HANDLER_MATCHING";
    
    // Tree structure levels (in hierarchical order)
    private static final List<String> LEVELS = Arrays.asList(
        "productType",      // Level 1
        "type",             // Level 2
        "subtype",          // Level 3
        "accountorgunit"    // Level 4
    );
    
    private DecisionTreeDefinition cachedTree = null;
    
    @Override
    public boolean supports(String treeName) {
        return TREE_NAME.equalsIgnoreCase(treeName);
    }
    
    @Override
    @Transactional
    public DecisionTreeDefinition loadTreeDefinition(String treeName) {
        if (!supports(treeName)) {
            throw new IllegalArgumentException("Unsupported tree: " + treeName);
        }
        
        if (cachedTree != null) {
            LOGGER.info("Returning cached handler tree");
            return cachedTree;
        }
        
        LOGGER.info("Loading handler rules from database...");
        cachedTree = buildHandlerTreeFromDatabase(treeName);
        LOGGER.info("Handler tree loaded successfully with " + countNodes(cachedTree.getRoot()) + " nodes");
        
        return cachedTree;
    }
    
    @Override
    @Transactional
    public DecisionTreeDefinition reloadTree(String treeName) {
        LOGGER.info("Reloading handler tree from database...");
        cachedTree = null;
        return loadTreeDefinition(treeName);
    }
    
    /**
     * Build decision tree from database handler rules.
     * Supports NULL values as valid qualifiers for fallback matching.
     */
    private DecisionTreeDefinition buildHandlerTreeFromDatabase(String treeName) {
        // Query all handler rules ordered by specificity (NULL last)
        List<HandlerRuleEntity> rules = find(
            "ORDER BY " +
            "productType NULLS LAST, " +
            "type NULLS LAST, " +
            "subtype NULLS LAST, " +
            "accountorgunit NULLS LAST"
        ).list();
        
        if (rules.isEmpty()) {
            throw new IllegalStateException("No handler rules found in database");
        }
        
        LOGGER.info("Found " + rules.size() + " handler rules");
        
        // Log each rule for debugging
        for (HandlerRuleEntity rule : rules) {
            LOGGER.info(String.format("Rule: %s | PT=%s, Type=%s, ST=%s, OU=%s -> %s",
                rule.id, rule.productType, rule.type, rule.subtype, rule.accountorgunit, rule.implName));
        }
        
        // Create tree definition
        DecisionTreeDefinition tree = new DecisionTreeDefinition();
        tree.setTreeName(treeName);
        tree.setTreeType("HANDLER_MATCHING");
        tree.setMatchingLevels(LEVELS);
        tree.setGlobalDefault("AlertHandlerIMPL"); // Default fallback
        
        // Create root node
        DecisionTreeNode root = new DecisionTreeNode();
        root.setNodeId("root");
        root.setLevel("root");
        
        // Build tree by processing each rule
        int ruleCount = 0;
        for (HandlerRuleEntity rule : rules) {
            addRuleToTree(root, rule);
            ruleCount++;
            LOGGER.info("Added rule " + ruleCount + "/" + rules.size() + " to tree");
        }
        
        tree.setRoot(root);
        LOGGER.info("Tree root has " + (root.getChildren() != null ? root.getChildren().size() : 0) + " children");
        return tree;
    }
    
    /**
     * Recursively add rule to tree.
     * Creates nodes for each level and supports NULL as a valid value.
     */
    private void addRuleToTree(DecisionTreeNode parent, HandlerRuleEntity rule) {
        // Level 1: ProductType
        DecisionTreeNode productTypeNode = findOrCreateChild(
            parent, 
            "productType", 
            rule.productType != null ? rule.productType : "NULL",
            "pt-" + (rule.productType != null ? rule.productType : "NULL")
        );
        
        // Level 2: Type
        DecisionTreeNode typeNode = findOrCreateChild(
            productTypeNode,
            "type",
            rule.type != null ? rule.type : "NULL",
            "type-" + (rule.type != null ? rule.type : "NULL")
        );
        
        // Level 3: Subtype
        DecisionTreeNode subtypeNode = findOrCreateChild(
            typeNode,
            "subtype",
            rule.subtype != null ? rule.subtype : "NULL",
            "subtype-" + (rule.subtype != null ? rule.subtype : "NULL")
        );
        
        // Level 4 (Leaf): AccountOrgUnit → Handler Implementation
        DecisionTreeNode leafNode = findOrCreateChild(
            subtypeNode,
            "accountorgunit",
            rule.accountorgunit != null ? rule.accountorgunit : "NULL",
            "accorgunit-" + (rule.accountorgunit != null ? rule.accountorgunit : "NULL")
        );
        
        // Set the handler implementation as the leaf value and mark as leaf
        leafNode.setLeafValue(rule.implName);
        leafNode.setLeaf(true); // CRITICAL: Mark this node as a leaf!
    }
    
    /**
     * Find existing child node or create new one.
     * Supports NULL as a valid match value for fallback handlers.
     */
    private DecisionTreeNode findOrCreateChild(DecisionTreeNode parent, String levelName, String value, String nodeId) {
        // Look for existing child with this value (including NULL)
        if (parent.getChildren() != null) {
            for (DecisionTreeNode child : parent.getChildren()) {
                if (child.getMatchValues() != null && !child.getMatchValues().isEmpty()) {
                    Object childValue = child.getMatchValues().get(0);
                    if (value.equals(String.valueOf(childValue))) {
                        return child;
                    }
                }
            }
        }
        
        // Create new child node
        DecisionTreeNode newChild = new DecisionTreeNode();
        newChild.setNodeId(nodeId);
        newChild.setLevel(levelName);
        newChild.addMatchValue(value); // Can be "NULL"
        
        parent.addChild(newChild);
        
        return newChild;
    }
    
    /**
     * Count total nodes in tree (for logging).
     */
    private int countNodes(DecisionTreeNode node) {
        if (node == null) return 0;
        
        int count = 1;
        if (node.getChildren() != null) {
            for (DecisionTreeNode child : node.getChildren()) {
                count += countNodes(child);
            }
        }
        return count;
    }
}
