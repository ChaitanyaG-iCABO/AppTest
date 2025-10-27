package com.icabo.rules.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Result container for RuleSet evaluation.
 * 
 * Supports three modes:
 * 1. Heterogeneous (returnType: "context"): All individual rule results
 * 2. Boolean aggregation (returnType: "boolean", logic: AND/OR): Boolean result
 * 3. Decision-based (returnType: string/number/date/enum, evaluationStrategy): Decision value
 */
public class RuleSetResult {
    private String ruleSetName;
    private Map<String, Object> results;  // Rule name -> result mapping
    private Object aggregatedResult;  // For boolean AND/OR logic
    private String returnType;
    
    // Decision-based evaluation fields
    private String evaluationStrategy;  // PRIORITY, ALL-MATCH, MAX, MIN
    private Object decision;  // Final decision value (String, Number, Date, etc.)
    private String matchedRule;  // Rule that provided the decision
    private Integer matchedPriority;  // Priority of the matched rule
    private List<Object> allMatchingDecisions;  // For MAX/MIN strategies (debugging)
    private List<String> allMatchingRules;  // For ALL-MATCH strategy (debugging)

    public RuleSetResult() {
        this.results = new HashMap<>();
    }

    public RuleSetResult(String ruleSetName) {
        this.ruleSetName = ruleSetName;
        this.results = new HashMap<>();
    }

    public String getRuleSetName() {
        return ruleSetName;
    }

    public void setRuleSetName(String ruleSetName) {
        this.ruleSetName = ruleSetName;
    }

    public Map<String, Object> getResults() {
        return results;
    }

    public void setResults(Map<String, Object> results) {
        this.results = results;
    }

    public void addResult(String ruleName, Object result) {
        this.results.put(ruleName, result);
    }

    public Object getResult(String ruleName) {
        return results.get(ruleName);
    }

    public Object getAggregatedResult() {
        return aggregatedResult;
    }

    public void setAggregatedResult(Object aggregatedResult) {
        this.aggregatedResult = aggregatedResult;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setReturnType(String returnType) {
        this.returnType = returnType;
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

    public String getMatchedRule() {
        return matchedRule;
    }

    public void setMatchedRule(String matchedRule) {
        this.matchedRule = matchedRule;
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

    public List<String> getAllMatchingRules() {
        return allMatchingRules;
    }

    public void setAllMatchingRules(List<String> allMatchingRules) {
        this.allMatchingRules = allMatchingRules;
    }

    @Override
    public String toString() {
        return "RuleSetResult{" +
                "ruleSetName='" + ruleSetName + '\'' +
                ", results=" + results +
                ", aggregatedResult=" + aggregatedResult +
                ", returnType='" + returnType + '\'' +
                ", evaluationStrategy='" + evaluationStrategy + '\'' +
                ", decision=" + decision +
                ", matchedRule='" + matchedRule + '\'' +
                ", matchedPriority=" + matchedPriority +
                ", allMatchingDecisions=" + allMatchingDecisions +
                ", allMatchingRules=" + allMatchingRules +
                '}';
    }
}
