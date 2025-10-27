package com.icabo.rules.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a node in a decision tree.
 * 
 * Each node can:
 * - Match against one or more values (including wildcard "*")
 * - Have a default value if children don't match
 * - Have child nodes for deeper traversal
 * - Be a leaf node with a final value
 * 
 * Examples:
 * - Root node: No matchValues, only children
 * - Intermediate node: matchValues = ["DEPOSIT", "WITHDRAWAL"], children = [...]
 * - Wildcard node: matchValues = ["*"], children = [...]
 * - Leaf node: matchValues = ["USD"], leafValue = "101001", isLeaf = true
 */
public class DecisionTreeNode {
    
    private String nodeId;                    // Unique identifier for debugging
    private String level;                     // Level name (e.g., "financialOperationType", "currency")
    private List<Object> matchValues;         // Values to match at this level: ["USD", "EUR"] or ["*"]
    private Object defaultValue;              // Value to return if no child matches
    private List<DecisionTreeNode> children;  // Child nodes for next level
    private Object leafValue;                 // Final value (only set if isLeaf = true)
    private boolean isLeaf;                   // True if this is a terminal node
    
    public DecisionTreeNode() {
        this.matchValues = new ArrayList<>();
        this.children = new ArrayList<>();
        this.isLeaf = false;
    }
    
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getLevel() {
        return level;
    }
    
    public void setLevel(String level) {
        this.level = level;
    }
    
    public List<Object> getMatchValues() {
        return matchValues;
    }
    
    public void setMatchValues(List<Object> matchValues) {
        this.matchValues = matchValues;
    }
    
    public void addMatchValue(Object value) {
        this.matchValues.add(value);
    }
    
    public Object getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public List<DecisionTreeNode> getChildren() {
        return children;
    }
    
    public void setChildren(List<DecisionTreeNode> children) {
        this.children = children;
    }
    
    public void addChild(DecisionTreeNode child) {
        this.children.add(child);
    }
    
    public Object getLeafValue() {
        return leafValue;
    }
    
    public void setLeafValue(Object leafValue) {
        this.leafValue = leafValue;
    }
    
    public boolean isLeaf() {
        return isLeaf;
    }
    
    public void setLeaf(boolean leaf) {
        isLeaf = leaf;
    }
    
    /**
     * Check if this node matches the given input value.
     * Supports:
     * - Exact match: matchValues contains inputValue
     * - Wildcard match: matchValues contains "*"
     */
    public boolean matches(Object inputValue) {
        if (matchValues == null || matchValues.isEmpty()) {
            return false;
        }
        
        // Check for wildcard
        if (matchValues.contains("*")) {
            return true;
        }
        
        // Check for exact match
        return matchValues.contains(inputValue);
    }
    
    /**
     * Check if this is a wildcard node.
     */
    public boolean isWildcard() {
        return matchValues != null && matchValues.contains("*");
    }
    
    @Override
    public String toString() {
        return "DecisionTreeNode{" +
                "nodeId='" + nodeId + '\'' +
                ", level='" + level + '\'' +
                ", matchValues=" + matchValues +
                ", hasDefault=" + (defaultValue != null) +
                ", childrenCount=" + (children != null ? children.size() : 0) +
                ", isLeaf=" + isLeaf +
                ", leafValue=" + leafValue +
                '}';
    }
}
