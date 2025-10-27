package com.icabo.rules.entity;

import com.icabo.rules.context.RuleContext;
import java.util.HashMap;
import java.util.Map;

/**
 * Context for decision tree evaluation.
 * 
 * Contains the tree name to evaluate and input values for matching.
 * 
 * Example context for GL mapping:
 * - treeName: "GL_ACCOUNT_MAPPING"
 * - matchingStrategy: BEST_MATCH
 * - inputValues: {
 *     "financialOperationType": "DEPOSIT",
 *     "currency": "USD",
 *     "accountType": "SAVINGS"
 *   }
 */
public class DecisionTreeContext extends RuleContext {
    
    /**
     * Matching strategies for tree traversal.
     */
    public enum MatchingStrategy {
        /**
         * EXACT_MATCH: All levels must match exactly.
         * Fails immediately if any level doesn't have a matching node.
         * No wildcard support.
         */
        EXACT_MATCH,
        
        /**
         * BEST_MATCH: Traverse as deep as possible.
         * Supports wildcard "*" for flexible matching.
         * Returns the deepest matched value or default.
         */
        BEST_MATCH
    }
    
    private String treeName;                        // Name of tree to evaluate
    private MatchingStrategy matchingStrategy;      // EXACT_MATCH or BEST_MATCH
    private Map<String, Object> inputValues;        // Input values keyed by level name
    
    public DecisionTreeContext() {
        this.inputValues = new HashMap<>();
        this.matchingStrategy = MatchingStrategy.BEST_MATCH; // Default strategy
    }
    
    public DecisionTreeContext(String treeName, MatchingStrategy matchingStrategy) {
        this.treeName = treeName;
        this.matchingStrategy = matchingStrategy;
        this.inputValues = new HashMap<>();
    }
    
    public String getTreeName() {
        return treeName;
    }
    
    public void setTreeName(String treeName) {
        this.treeName = treeName;
    }
    
    public MatchingStrategy getMatchingStrategy() {
        return matchingStrategy;
    }
    
    public void setMatchingStrategy(MatchingStrategy matchingStrategy) {
        this.matchingStrategy = matchingStrategy;
    }
    
    public Map<String, Object> getInputValues() {
        return inputValues;
    }
    
    public void setInputValues(Map<String, Object> inputValues) {
        this.inputValues = inputValues;
    }
    
    /**
     * Add an input value for a specific level.
     */
    public void addInputValue(String level, Object value) {
        this.inputValues.put(level, value);
    }
    
    /**
     * Get input value for a specific level.
     */
    public Object getInputValue(String level) {
        return inputValues.get(level);
    }
    
    /**
     * Check if input value exists for a level.
     */
    public boolean hasInputValue(String level) {
        return inputValues.containsKey(level);
    }
    
    @Override
    public String toString() {
        return "DecisionTreeContext{" +
                "treeName='" + treeName + '\'' +
                ", matchingStrategy=" + matchingStrategy +
                ", inputValues=" + inputValues +
                '}';
    }
}
