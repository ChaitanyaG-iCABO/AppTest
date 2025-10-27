package com.icabo.rules.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of evaluating a NestedRuleSet.
 * Contains the aggregated result from evaluating child RuleSets.
 */
public class NestedRuleSetResult {
    
    private String name;  // Name of the nested ruleset
    private boolean result;  // Overall boolean result
    private String logic;  // Logic used: "AND" or "OR"
    private Map<String, Boolean> childResults;  // Results from each child RuleSet
    
    // Decision-based fields
    private String evaluationStrategy;  // Strategy used for evaluation
    private Object decision;  // Final decision value (for decision-based strategies)
    private String matchedRuleSet;  // RuleSet that provided the decision
    private Integer matchedPriority;  // Priority of the matched RuleSet
    private List<Object> allMatchingDecisions;  // All decisions from matching RuleSets (for debugging)
    private List<String> allMatchingRuleSets;  // All RuleSets that matched (for debugging)
    
    public NestedRuleSetResult() {
        this.childResults = new HashMap<>();
        this.allMatchingDecisions = new ArrayList<>();
        this.allMatchingRuleSets = new ArrayList<>();
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public boolean isResult() {
        return result;
    }
    
    public void setResult(boolean result) {
        this.result = result;
    }
    
    public String getLogic() {
        return logic;
    }
    
    public void setLogic(String logic) {
        this.logic = logic;
    }
    
    public Map<String, Boolean> getChildResults() {
        return childResults;
    }
    
    public void setChildResults(Map<String, Boolean> childResults) {
        this.childResults = childResults;
    }
    
    public void addChildResult(String ruleSetName, boolean result) {
        this.childResults.put(ruleSetName, result);
    }
    
    public String getEvaluationStrategy() {
        return evaluationStrategy;
    }
    
    public void setEvaluationStrategy(String evaluationStrategy) {
        this.evaluationStrategy = evaluationStrategy;
    }
    
    public Object getDecision() {
        return decision;
    }
    
    public void setDecision(Object decision) {
        this.decision = decision;
    }
    
    public String getMatchedRuleSet() {
        return matchedRuleSet;
    }
    
    public void setMatchedRuleSet(String matchedRuleSet) {
        this.matchedRuleSet = matchedRuleSet;
    }
    
    public Integer getMatchedPriority() {
        return matchedPriority;
    }
    
    public void setMatchedPriority(Integer matchedPriority) {
        this.matchedPriority = matchedPriority;
    }
    
    public List<Object> getAllMatchingDecisions() {
        return allMatchingDecisions;
    }
    
    public void setAllMatchingDecisions(List<Object> allMatchingDecisions) {
        this.allMatchingDecisions = allMatchingDecisions;
    }
    
    public List<String> getAllMatchingRuleSets() {
        return allMatchingRuleSets;
    }
    
    public void setAllMatchingRuleSets(List<String> allMatchingRuleSets) {
        this.allMatchingRuleSets = allMatchingRuleSets;
    }
    
    @Override
    public String toString() {
        return "NestedRuleSetResult{" +
                "name='" + name + '\'' +
                ", result=" + result +
                ", logic='" + logic + '\'' +
                ", childResults=" + childResults +
                ", evaluationStrategy='" + evaluationStrategy + '\'' +
                ", decision=" + decision +
                ", matchedRuleSet='" + matchedRuleSet + '\'' +
                ", matchedPriority=" + matchedPriority +
                ", allMatchingDecisions=" + allMatchingDecisions +
                ", allMatchingRuleSets=" + allMatchingRuleSets +
                '}';
    }
}
