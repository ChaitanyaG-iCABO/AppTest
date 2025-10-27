package com.icabo.repository;

import com.icabo.entity.GlRule;
import com.icabo.rules.entity.DecisionTreeDefinition;
import com.icabo.rules.entity.DecisionTreeNode;
import com.icabo.rules.repository.DecisionTreeDataRepository;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GL Decision Tree Repository - loads GL rules from database and builds decision tree.
 * 
 * Tree structure (based on GL_RULE table):
 * Level 0: ProductCode (3000, 3500, 4000)
 * Level 1: ProductType (TermDeposit, Savings)
 * Level 2: FinancialOperationType (Clearing, Transfer, Cash)
 * Level 3: Currency (USD, NZ)
 * Level 4: BalanceType (PrincipalBalance, LedgerBalance) → Leaf: GlCode
 * 
 * Uses EXACT_MATCH strategy - all levels must match exactly.
 */
@ApplicationScoped
public class GLDecisionTreeRepository implements DecisionTreeDataRepository {
    
    private static final Logger LOG = Logger.getLogger(GLDecisionTreeRepository.class);
    
    @Inject
    GLRuleRepository glRuleRepository;
    
    private DecisionTreeDefinition cachedTree;
    
    @PostConstruct
    @Transactional
    public void init() {
        LOG.info("Loading GL decision tree from database at startup...");
        try {
            cachedTree = loadTreeDefinition("GL_ACCOUNT_MAPPING");
            LOG.info("GL decision tree loaded successfully with " + countNodes(cachedTree.getRoot()) + " nodes");
        } catch (Exception e) {
            LOG.error("Failed to load GL decision tree at startup", e);
        }
    }
    
    @Override
    @Transactional
    public DecisionTreeDefinition loadTreeDefinition(String treeName) {
        if ("GL_ACCOUNT_MAPPING".equals(treeName)) {
            return buildGLTreeFromDatabase();
        }
        throw new IllegalArgumentException("Tree not found: " + treeName);
    }
    
    @Override
    @Transactional
    public DecisionTreeDefinition reloadTree(String treeName) {
        LOG.info("Reloading GL decision tree: " + treeName);
        DecisionTreeDefinition tree = loadTreeDefinition(treeName);
        cachedTree = tree;
        return tree;
    }
    
    @Override
    public boolean supports(String treeName) {
        return "GL_ACCOUNT_MAPPING".equals(treeName);
    }
    
    /**
     * Build decision tree from GL_RULE database table.
     * 
     * Hierarchy (from image 2):
     * Root → ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GlCode
     */
    private DecisionTreeDefinition buildGLTreeFromDatabase() {
        // Fetch all GL rules from database
        List<GlRule> allRules = glRuleRepository.listAll();
        
        if (allRules.isEmpty()) {
            LOG.warn("No GL rules found in database");
        }
        
        LOG.info("Building decision tree from " + allRules.size() + " GL rules");
        
        // Create tree definition
        DecisionTreeDefinition tree = new DecisionTreeDefinition();
        tree.setTreeName("GL_ACCOUNT_MAPPING");
        tree.setTreeType("GENERAL_LEDGER");
        tree.setMatchingLevels(Arrays.asList(
            "ProductCode",
            "ProductType", 
            "FinancialOperationType",
            "Currency",
            "BalanceType"
        ));
        tree.setGlobalDefault("SuspenseGL"); // Global default for unmatched rules
        
        // Build tree structure
        DecisionTreeNode root = new DecisionTreeNode();
        root.setNodeId("root");
        root.setLevel("root");
        
        // Group rules by ProductCode (Level 0)
        Map<String, List<GlRule>> byProductCode = allRules.stream()
            .collect(Collectors.groupingBy(
                r -> r.productCode != null ? r.productCode : "NULL",
                LinkedHashMap::new,
                Collectors.toList()
            ));
        
        for (Map.Entry<String, List<GlRule>> entry : byProductCode.entrySet()) {
            String productCode = entry.getKey();
            List<GlRule> rulesForProductCode = entry.getValue();
            
            DecisionTreeNode productCodeNode = new DecisionTreeNode();
            productCodeNode.setNodeId("pc-" + productCode);
            productCodeNode.setLevel("ProductCode");
            productCodeNode.addMatchValue(productCode);
            
            // Group by ProductType (Level 1)
            Map<String, List<GlRule>> byProductType = rulesForProductCode.stream()
                .collect(Collectors.groupingBy(
                    r -> r.productType != null ? r.productType : "NULL",
                    LinkedHashMap::new,
                    Collectors.toList()
                ));
            
            for (Map.Entry<String, List<GlRule>> ptEntry : byProductType.entrySet()) {
                String productType = ptEntry.getKey();
                List<GlRule> rulesForProductType = ptEntry.getValue();
                
                DecisionTreeNode productTypeNode = new DecisionTreeNode();
                productTypeNode.setNodeId("pt-" + productCode + "-" + productType);
                productTypeNode.setLevel("ProductType");
                productTypeNode.addMatchValue(productType);
                
                // Group by FinancialOperationType (Level 2)
                Map<String, List<GlRule>> byFinOp = rulesForProductType.stream()
                    .collect(Collectors.groupingBy(
                        r -> r.financialOperationType != null ? r.financialOperationType : "NULL",
                        LinkedHashMap::new,
                        Collectors.toList()
                    ));
                
                for (Map.Entry<String, List<GlRule>> foEntry : byFinOp.entrySet()) {
                    String finOp = foEntry.getKey();
                    List<GlRule> rulesForFinOp = foEntry.getValue();
                    
                    DecisionTreeNode finOpNode = new DecisionTreeNode();
                    finOpNode.setNodeId("fo-" + productCode + "-" + productType + "-" + finOp);
                    finOpNode.setLevel("FinancialOperationType");
                    finOpNode.addMatchValue(finOp);
                    
                    // Group by Currency (Level 3)
                    Map<String, List<GlRule>> byCurrency = rulesForFinOp.stream()
                        .collect(Collectors.groupingBy(
                            r -> r.currency != null ? r.currency : "NULL",
                            LinkedHashMap::new,
                            Collectors.toList()
                        ));
                    
                    for (Map.Entry<String, List<GlRule>> currEntry : byCurrency.entrySet()) {
                        String currency = currEntry.getKey();
                        List<GlRule> rulesForCurrency = currEntry.getValue();
                        
                        DecisionTreeNode currencyNode = new DecisionTreeNode();
                        currencyNode.setNodeId("curr-" + productCode + "-" + productType + "-" + finOp + "-" + currency);
                        currencyNode.setLevel("Currency");
                        currencyNode.addMatchValue(currency);
                        
                        // Group by BalanceType (Level 4 - leaf level)
                        Map<String, List<GlRule>> byBalanceType = rulesForCurrency.stream()
                            .collect(Collectors.groupingBy(
                                r -> r.balanceType != null ? r.balanceType : "NULL",
                                LinkedHashMap::new,
                                Collectors.toList()
                            ));
                        
                        for (Map.Entry<String, List<GlRule>> btEntry : byBalanceType.entrySet()) {
                            String balanceType = btEntry.getKey();
                            List<GlRule> rulesForBalanceType = btEntry.getValue();
                            
                            // Create leaf node with GL code
                            if (!rulesForBalanceType.isEmpty()) {
                                GlRule rule = rulesForBalanceType.get(0); // Take first if multiple
                                
                                DecisionTreeNode leafNode = new DecisionTreeNode();
                                leafNode.setNodeId("leaf-" + rule.id);
                                leafNode.setLevel("BalanceType");
                                leafNode.addMatchValue(balanceType);
                                leafNode.setLeaf(true);
                                leafNode.setLeafValue(rule.glCode);
                                
                                currencyNode.addChild(leafNode);
                            }
                        }
                        
                        finOpNode.addChild(currencyNode);
                    }
                    
                    productTypeNode.addChild(finOpNode);
                }
                
                productCodeNode.addChild(productTypeNode);
            }
            
            root.addChild(productCodeNode);
        }
        
        tree.setRoot(root);
        return tree;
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
