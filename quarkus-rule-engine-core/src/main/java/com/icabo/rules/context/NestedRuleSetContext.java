package com.icabo.rules.context;

import com.icabo.rules.entity.RuleSetReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context for evaluating a NestedRuleSet.
 * Contains references to child RuleSets, evaluation logic (AND/OR), and shared field values.
 */
public class NestedRuleSetContext {
    
    private String name;  // Name of the nested ruleset
    private String returnType;  // Return type: "boolean" or decision-based type
    private String logic;  // Combination logic: "AND" or "OR"
    private List<RuleSetReference> ruleSets;  // References to child RuleSets
    private Map<String, Object> sharedFieldValues;  // Shared values for all child RuleSets
    
    // Decision-based evaluation strategy
    private String evaluationStrategy;  // PRIORITY, ALL-MATCH, MAX, MIN, AT-LEAST-ONE, AT-LEAST-N, ALL, MAJORITY
    private Integer minimumMatches;  // For AT-LEAST-N strategy
    
    public NestedRuleSetContext() {
        this.ruleSets = new ArrayList<>();
        this.sharedFieldValues = new HashMap<>();
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getReturnType() {
        return returnType;
    }
    
    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }
    
    public String getLogic() {
        return logic;
    }
    
    public void setLogic(String logic) {
        this.logic = logic;
    }
    
    public List<RuleSetReference> getRuleSets() {
        return ruleSets;
    }
    
    public void setRuleSets(List<RuleSetReference> ruleSets) {
        this.ruleSets = ruleSets;
    }
    
    public Map<String, Object> getSharedFieldValues() {
        return sharedFieldValues;
    }
    
    public void setSharedFieldValues(Map<String, Object> sharedFieldValues) {
        this.sharedFieldValues = sharedFieldValues;
    }
    
    public String getEvaluationStrategy() {
        return evaluationStrategy;
    }
    
    public void setEvaluationStrategy(String evaluationStrategy) {
        this.evaluationStrategy = evaluationStrategy;
    }
    
    public Integer getMinimumMatches() {
        return minimumMatches;
    }
    
    public void setMinimumMatches(Integer minimumMatches) {
        this.minimumMatches = minimumMatches;
    }
    
    /**
     * Get merged field values for a specific RuleSet.
     * Merges shared values with RuleSet-specific params (params override shared).
     */
    public Map<String, Object> getFieldValuesForRuleSet(RuleSetReference ruleSetRef) {
        Map<String, Object> merged = new HashMap<>(sharedFieldValues);
        if (ruleSetRef.getParams() != null) {
            merged.putAll(ruleSetRef.getParams());
        }
        return merged;
    }
    
    @Override
    public String toString() {
        return "NestedRuleSetContext{" +
                "name='" + name + '\'' +
                ", returnType='" + returnType + '\'' +
                ", logic='" + logic + '\'' +
                ", ruleSets=" + ruleSets +
                ", sharedFieldValues=" + sharedFieldValues +
                ", evaluationStrategy='" + evaluationStrategy + '\'' +
                ", minimumMatches=" + minimumMatches +
                '}';
    }
}
