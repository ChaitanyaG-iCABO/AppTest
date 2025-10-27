package com.icabo.rules.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a complete decision tree definition.
 * 
 * Contains metadata and the root node of the tree structure.
 * Trees are loaded from database at startup and cached in memory.
 * 
 * Example tree structure:
 * - treeName: "GL_ACCOUNT_MAPPING"
 * - treeType: "GENERAL_LEDGER"
 * - matchingLevels: ["financialOperationType", "currency", "accountType"]
 * - root: DecisionTreeNode with children representing level 1
 * - globalDefault: "999999" (fallback if no match found)
 */
public class DecisionTreeDefinition {
    
    private String treeName;              // Unique tree identifier (e.g., "GL_ACCOUNT_MAPPING")
    private String treeType;              // Type classification (e.g., "GENERAL_LEDGER")
    private List<String> matchingLevels;  // Ordered level names for tree traversal
    private DecisionTreeNode root;        // Root node of the tree
    private Object globalDefault;         // Final fallback value if tree has no match
    
    public DecisionTreeDefinition() {
        this.matchingLevels = new ArrayList<>();
    }
    
    public String getTreeName() {
        return treeName;
    }
    
    public void setTreeName(String treeName) {
        this.treeName = treeName;
    }
    
    public String getTreeType() {
        return treeType;
    }
    
    public void setTreeType(String treeType) {
        this.treeType = treeType;
    }
    
    public List<String> getMatchingLevels() {
        return matchingLevels;
    }
    
    public void setMatchingLevels(List<String> matchingLevels) {
        this.matchingLevels = matchingLevels;
    }
    
    public void addMatchingLevel(String level) {
        this.matchingLevels.add(level);
    }
    
    public DecisionTreeNode getRoot() {
        return root;
    }
    
    public void setRoot(DecisionTreeNode root) {
        this.root = root;
    }
    
    public Object getGlobalDefault() {
        return globalDefault;
    }
    
    public void setGlobalDefault(Object globalDefault) {
        this.globalDefault = globalDefault;
    }
    
    /**
     * Get the depth of the tree (number of matching levels).
     */
    public int getDepth() {
        return matchingLevels != null ? matchingLevels.size() : 0;
    }
    
    /**
     * Get level name by index.
     */
    public String getLevel(int index) {
        if (matchingLevels != null && index >= 0 && index < matchingLevels.size()) {
            return matchingLevels.get(index);
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "DecisionTreeDefinition{" +
                "treeName='" + treeName + '\'' +
                ", treeType='" + treeType + '\'' +
                ", matchingLevels=" + matchingLevels +
                ", depth=" + getDepth() +
                ", hasRoot=" + (root != null) +
                ", globalDefault=" + globalDefault +
                '}';
    }
}
