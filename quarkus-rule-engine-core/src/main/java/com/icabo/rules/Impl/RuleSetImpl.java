package com.icabo.rules.Impl;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.*;
import com.icabo.rules.entity.RuleReference;
import com.icabo.rules.entity.RuleSetResult;
import com.icabo.rules.repository.RuleDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RuleSet Implementation.
 * Evaluates multiple rules and aggregates results based on logic operator.
 * 
 * Supports:
 * - Homogeneous ruleSets: All rules return same type, aggregated with AND/OR logic
 * - Heterogeneous ruleSets: Rules return different types, returns context with all results
 */
@ApplicationScoped
public class RuleSetImpl implements Rule<RuleSetContext, RuleSetResult> {

    @Inject
    Instance<Rule<?, ?>> allRules;

    @Inject
    ObjectMapper mapper;

    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;

    @Override
    public RuleSetResult evaluate(RuleSetContext context) {
        if (context == null) {
            throw new IllegalArgumentException("RuleSetContext cannot be null");
        }

        if (context.getRules() == null || context.getRules().isEmpty()) {
            throw new IllegalArgumentException("RuleSet must contain at least one rule");
        }

        RuleSetResult result = new RuleSetResult(context.getName());
        result.setReturnType(context.getReturnType());

        // Evaluate based on return type
        if ("context".equalsIgnoreCase(context.getReturnType())) {
            // Heterogeneous: Evaluate all rules and return all results
            evaluateHeterogeneous(context, result);
        } else if ("boolean".equalsIgnoreCase(context.getReturnType())) {
            // Boolean: Evaluate with AND/OR logic
            evaluateHomogeneous(context, result);
        } else {
            // Decision-based: String, Number, Date, Enum with evaluation strategy
            evaluateDecisionBased(context, result);
        }

        return result;
    }

    /**
     * Evaluate decision-based ruleSet.
     * Uses evaluation strategies: PRIORITY, ALL-MATCH, MAX, MIN, AT-LEAST-ONE, AT-LEAST-N, ALL, MAJORITY
     */
    private void evaluateDecisionBased(RuleSetContext context, RuleSetResult result) {
        String strategy = context.getEvaluationStrategy();
        
        if (strategy == null || strategy.trim().isEmpty()) {
            strategy = "priority";  // Default strategy
        }
        
        result.setEvaluationStrategy(strategy);
        
        switch (strategy.toLowerCase()) {
            case "priority":
                evaluateWithPriority(context, result);
                break;
            case "all-match":
            case "all_match":
                evaluateWithAllMatch(context, result);
                break;
            case "max":
                evaluateWithMax(context, result);
                break;
            case "min":
                evaluateWithMin(context, result);
                break;
            case "at-least-one":
            case "at_least_one":
                evaluateWithAtLeastOne(context, result);
                break;
            case "at-least-n":
            case "at_least_n":
                evaluateWithAtLeastN(context, result);
                break;
            case "all":
                evaluateWithAll(context, result);
                break;
            case "majority":
                evaluateWithMajority(context, result);
                break;
            default:
                throw new IllegalArgumentException("Unsupported evaluation strategy: " + strategy);
        }
    }

    /**
     * PRIORITY Strategy: First matching rule wins.
     * Evaluate rules in priority order (1 = highest), stop at first match.
     */
    private void evaluateWithPriority(RuleSetContext context, RuleSetResult result) {
        // Sort rules by priority (1 = highest, nulls last)
        List<RuleReference> sortedRules = context.getRules().stream()
            .sorted(Comparator.comparing(RuleReference::getPriority, 
                    Comparator.nullsLast(Comparator.naturalOrder())))
            .collect(Collectors.toList());
        
        // Evaluate in priority order, stop at first match
        for (RuleReference ruleRef : sortedRules) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                // Check if rule matched
                if (isRuleMatched(ruleResult)) {
                    result.setDecision(ruleRef.getDecision());
                    result.setMatchedRule(ruleName);
                    result.setMatchedPriority(ruleRef.getPriority());
                    break;  // Short-circuit: stop at first match
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
    }

    /**
     * ALL-MATCH Strategy: Evaluate all rules, pick highest priority among matches.
     */
    private void evaluateWithAllMatch(RuleSetContext context, RuleSetResult result) {
        List<RuleReference> matchingRules = new ArrayList<>();
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    matchingRules.add(ruleRef);
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        // Select highest priority among matches
        if (!matchingRules.isEmpty()) {
            RuleReference bestMatch = matchingRules.stream()
                .min(Comparator.comparing(RuleReference::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
            
            result.setDecision(bestMatch.getDecision());
            result.setMatchedRule(bestMatch.getRef());
            result.setMatchedPriority(bestMatch.getPriority());
            result.setAllMatchingRules(matchingRules.stream()
                    .map(RuleReference::getRef)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * MAX Strategy: Evaluate all rules, return maximum decision value.
     */
    private void evaluateWithMax(RuleSetContext context, RuleSetResult result) {
        List<Object> matchingDecisions = new ArrayList<>();
        String matchedRule = null;
        Object maxDecision = null;
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    Object decision = ruleRef.getDecision();
                    matchingDecisions.add(decision);
                    
                    if (maxDecision == null || compareValues(decision, maxDecision) > 0) {
                        maxDecision = decision;
                        matchedRule = ruleName;
                    }
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        result.setDecision(maxDecision);
        result.setMatchedRule(matchedRule);
        result.setAllMatchingDecisions(matchingDecisions);
    }

    /**
     * MIN Strategy: Evaluate all rules, return minimum decision value.
     */
    private void evaluateWithMin(RuleSetContext context, RuleSetResult result) {
        List<Object> matchingDecisions = new ArrayList<>();
        String matchedRule = null;
        Object minDecision = null;
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    Object decision = ruleRef.getDecision();
                    matchingDecisions.add(decision);
                    
                    if (minDecision == null || compareValues(decision, minDecision) < 0) {
                        minDecision = decision;
                        matchedRule = ruleName;
                    }
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        result.setDecision(minDecision);
        result.setMatchedRule(matchedRule);
        result.setAllMatchingDecisions(matchingDecisions);
    }

    /**
     * AT-LEAST-ONE Strategy: At least one condition must match.
     * Returns decision if any rule matches, null otherwise.
     */
    private void evaluateWithAtLeastOne(RuleSetContext context, RuleSetResult result) {
        List<RuleReference> matchingRules = new ArrayList<>();
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    matchingRules.add(ruleRef);
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        // Check threshold: at least 1 match
        if (matchingRules.size() >= 1) {
            // Use highest priority match
            RuleReference bestMatch = matchingRules.stream()
                .min(Comparator.comparing(RuleReference::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
            
            result.setDecision(bestMatch.getDecision());
            result.setMatchedRule(bestMatch.getRef());
            result.setMatchedPriority(bestMatch.getPriority());
            result.setAllMatchingRules(matchingRules.stream()
                    .map(RuleReference::getRef)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * AT-LEAST-N Strategy: At least N conditions must match.
     * Returns decision if N or more rules match, null otherwise.
     */
    private void evaluateWithAtLeastN(RuleSetContext context, RuleSetResult result) {
        Integer minimumRequired = context.getMinimumMatches();
        if (minimumRequired == null || minimumRequired < 1) {
            throw new IllegalArgumentException("minimumMatches must be specified for AT-LEAST-N strategy");
        }
        
        List<RuleReference> matchingRules = new ArrayList<>();
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    matchingRules.add(ruleRef);
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        // Check threshold: at least N matches
        if (matchingRules.size() >= minimumRequired) {
            // Use highest priority match
            RuleReference bestMatch = matchingRules.stream()
                .min(Comparator.comparing(RuleReference::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
            
            result.setDecision(bestMatch.getDecision());
            result.setMatchedRule(bestMatch.getRef());
            result.setMatchedPriority(bestMatch.getPriority());
            result.setAllMatchingRules(matchingRules.stream()
                    .map(RuleReference::getRef)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * ALL Strategy: All conditions must match.
     * Returns decision if all rules match, null otherwise.
     */
    private void evaluateWithAll(RuleSetContext context, RuleSetResult result) {
        List<RuleReference> matchingRules = new ArrayList<>();
        int totalRules = context.getRules().size();
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    matchingRules.add(ruleRef);
                } else {
                    // Short-circuit: if any rule fails, no need to continue
                    return;
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        // Check threshold: all must match
        if (matchingRules.size() == totalRules) {
            // Use highest priority match
            RuleReference bestMatch = matchingRules.stream()
                .min(Comparator.comparing(RuleReference::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
            
            result.setDecision(bestMatch.getDecision());
            result.setMatchedRule(bestMatch.getRef());
            result.setMatchedPriority(bestMatch.getPriority());
            result.setAllMatchingRules(matchingRules.stream()
                    .map(RuleReference::getRef)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * MAJORITY Strategy: More than 50% of conditions must match.
     * Returns decision if majority of rules match, null otherwise.
     */
    private void evaluateWithMajority(RuleSetContext context, RuleSetResult result) {
        List<RuleReference> matchingRules = new ArrayList<>();
        int totalRules = context.getRules().size();
        int majorityThreshold = (totalRules / 2) + 1;  // More than 50%
        
        // Evaluate ALL rules
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
                if (isRuleMatched(ruleResult)) {
                    matchingRules.add(ruleRef);
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
        
        // Check threshold: majority (> 50%)
        if (matchingRules.size() >= majorityThreshold) {
            // Use highest priority match
            RuleReference bestMatch = matchingRules.stream()
                .min(Comparator.comparing(RuleReference::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
            
            result.setDecision(bestMatch.getDecision());
            result.setMatchedRule(bestMatch.getRef());
            result.setMatchedPriority(bestMatch.getPriority());
            result.setAllMatchingRules(matchingRules.stream()
                    .map(RuleReference::getRef)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * Check if a rule result represents a match.
     * For boolean rules: true means matched
     * For other types: non-null means matched
     */
    private boolean isRuleMatched(Object ruleResult) {
        if (ruleResult instanceof Boolean) {
            return (Boolean) ruleResult;
        }
        return ruleResult != null;
    }

    /**
     * Compare two values for MAX/MIN operations.
     * Supports: Number, LocalDate, Comparable
     */
    @SuppressWarnings("unchecked")
    private int compareValues(Object val1, Object val2) {
        if (val1 instanceof Number && val2 instanceof Number) {
            return Double.compare(((Number) val1).doubleValue(), 
                                 ((Number) val2).doubleValue());
        }
        if (val1 instanceof LocalDate && val2 instanceof LocalDate) {
            return ((LocalDate) val1).compareTo((LocalDate) val2);
        }
        if (val1 instanceof String && val2 instanceof String) {
            // Try to parse as dates first
            try {
                LocalDate date1 = LocalDate.parse((String) val1);
                LocalDate date2 = LocalDate.parse((String) val2);
                return date1.compareTo(date2);
            } catch (Exception e) {
                // Not dates, compare as strings
                return ((String) val1).compareTo((String) val2);
            }
        }
        if (val1 instanceof Comparable && val2 instanceof Comparable) {
            return ((Comparable<Object>) val1).compareTo(val2);
        }
        throw new IllegalArgumentException("Cannot compare values: " + val1 + " and " + val2);
    }

    /**
     * Evaluate heterogeneous ruleSet (returnType: "context").
     * Execute all rules and collect results in context.
     */
    private void evaluateHeterogeneous(RuleSetContext context, RuleSetResult result) {
        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                // Load rule definition to determine its type
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                // Evaluate based on rule type
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                result.addResult(ruleName, ruleResult);
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }
    }

    /**
     * Evaluate homogeneous ruleSet (returnType: boolean, string, date, number).
     * Apply AND/OR logic to aggregate results.
     */
    private void evaluateHomogeneous(RuleSetContext context, RuleSetResult result) {
        String logic = context.getLogic();
        String returnType = context.getReturnType();

        if ("boolean".equalsIgnoreCase(returnType)) {
            evaluateBooleanRuleSet(context, result, logic);
        } else {
            // For non-boolean types, evaluate all and store results
            // Logic doesn't apply, but we still evaluate all rules
            for (RuleReference ruleRef : context.getRules()) {
                String ruleName = ruleRef.getRef();
                
                try {
                    Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                    String ruleType = (String) ruleJson.get("ruleType");
                    Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                    result.addResult(ruleName, ruleResult);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
                }
            }
        }
    }

    /**
     * Evaluate boolean ruleSet with AND/OR logic.
     */
    private void evaluateBooleanRuleSet(RuleSetContext context, RuleSetResult result, String logic) {
        boolean aggregated = "AND".equalsIgnoreCase(logic);

        for (RuleReference ruleRef : context.getRules()) {
            String ruleName = ruleRef.getRef();
            
            try {
                Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
                String ruleType = (String) ruleJson.get("ruleType");
                
                Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
                
                // Store individual result
                result.addResult(ruleName, ruleResult);
                
                // Apply logic
                if (ruleResult instanceof Boolean) {
                    boolean boolResult = (Boolean) ruleResult;
                    
                    if ("AND".equalsIgnoreCase(logic)) {
                        aggregated = aggregated && boolResult;
                        // Short-circuit: If any rule is false in AND, stop
                        if (!aggregated) {
                            break;
                        }
                    } else if ("OR".equalsIgnoreCase(logic)) {
                        aggregated = aggregated || boolResult;
                        // Short-circuit: If any rule is true in OR, stop
                        if (aggregated) {
                            break;
                        }
                    }
                } else {
                    throw new IllegalStateException("Rule " + ruleName + " did not return boolean");
                }
                
            } catch (Exception e) {
                throw new RuntimeException("Failed to evaluate rule: " + ruleName, e);
            }
        }

        result.setAggregatedResult(aggregated);
    }

    /**
     * Evaluate a single rule by its type.
     */
    @SuppressWarnings("unchecked")
    private Object evaluateRuleByType(String ruleName, String ruleType, RuleSetContext context, RuleReference ruleRef) {
        RuleType type = RuleType.valueOf(ruleType);
        
        switch (type) {
            case BOOLEAN:
                Rule<BooleanRuleContext, Boolean> booleanRule = (Rule<BooleanRuleContext, Boolean>) 
                    findRuleByType(RuleType.BOOLEAN);
                BooleanRuleContext booleanContext = createBooleanContext(context, ruleRef);
                return booleanRule.evaluateByName(ruleName, booleanContext);
                
            case DATE_PERIOD:
                Rule<DatePeriodContext, LocalDate> dateRule = (Rule<DatePeriodContext, LocalDate>) 
                    findRuleByType(RuleType.DATE_PERIOD);
                DatePeriodContext dateContext = createDatePeriodContext(context, ruleRef);
                return dateRule.evaluateByName(ruleName, dateContext);
                
            case GL_LOOKUP:
                Rule<GLRuleContext, String> glRule = (Rule<GLRuleContext, String>) 
                    findRuleByType(RuleType.GL_LOOKUP);
                GLRuleContext glContext = createGLContext(context, ruleRef);
                return glRule.evaluateByName(ruleName, glContext);
                
            default:
                throw new IllegalArgumentException("Unsupported rule type: " + ruleType);
        }
    }

    /**
     * Create BooleanRuleContext from RuleSetContext.
     */
    private BooleanRuleContext createBooleanContext(RuleSetContext context, RuleReference ruleRef) {
        BooleanRuleContext booleanContext = new BooleanRuleContext();
        
        // Merge shared and rule-specific values
        Map<String, Object> fieldValues = context.getFieldValuesForRule(ruleRef.getRef());
        
        // Add params from rule reference
        if (ruleRef.getParams() != null && !ruleRef.getParams().isEmpty()) {
            fieldValues.putAll(ruleRef.getParams());
        }
        
        booleanContext.setFieldValues(fieldValues);
        return booleanContext;
    }

    /**
     * Create DatePeriodContext from RuleSetContext.
     */
    private DatePeriodContext createDatePeriodContext(RuleSetContext context, RuleReference ruleRef) {
        DatePeriodContext dateContext = new DatePeriodContext();
        
        // Merge shared and rule-specific values
        Map<String, Object> fieldValues = context.getFieldValuesForRule(ruleRef.getRef());
        
        // Add params from rule reference
        if (ruleRef.getParams() != null && !ruleRef.getParams().isEmpty()) {
            fieldValues.putAll(ruleRef.getParams());
        }
        
        dateContext.setFieldValues(fieldValues);
        return dateContext;
    }

    /**
     * Create GLRuleContext from RuleSetContext.
     */
    private GLRuleContext createGLContext(RuleSetContext context, RuleReference ruleRef) {
        GLRuleContext glContext = new GLRuleContext();
        
        Map<String, Object> fieldValues = context.getFieldValuesForRule(ruleRef.getRef());
        
        // Add params from rule reference
        if (ruleRef.getParams() != null && !ruleRef.getParams().isEmpty()) {
            fieldValues.putAll(ruleRef.getParams());
        }
        
        // Map fields to GL context properties
        if (fieldValues.containsKey("financialOperationType")) {
            glContext.setFinancialOperationType((String) fieldValues.get("financialOperationType"));
        }
        if (fieldValues.containsKey("productType")) {
            glContext.setProductType((String) fieldValues.get("productType"));
        }
        if (fieldValues.containsKey("productCode")) {
            glContext.setProductCode((String) fieldValues.get("productCode"));
        }
        if (fieldValues.containsKey("paymentType")) {
            glContext.setPaymentType((String) fieldValues.get("paymentType"));
        }
        if (fieldValues.containsKey("currency")) {
            glContext.setCurrency((String) fieldValues.get("currency"));
        }
        if (fieldValues.containsKey("balanceType")) {
            glContext.setBalanceType((String) fieldValues.get("balanceType"));
        }
        
        return glContext;
    }

    /**
     * Find rule implementation by type.
     */
    private Rule<?, ?> findRuleByType(RuleType ruleType) {
        return allRules.stream()
            .filter(rule -> rule.getRuleType() == ruleType)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No rule implementation found for type: " + ruleType));
    }

    /**
     * Load rule definition from repository.
     */
    private Map<String, Object> loadRuleDefinition(String ruleName) {
        // Try each repository until we find the rule
        for (RuleDataRepository repo : ruleDataRepositories) {
            try {
                Map<String, Object> ruleJson = repo.getRuleJsonByName(ruleName);
                if (ruleJson != null) {
                    return ruleJson;
                }
            } catch (Exception e) {
                // Try next repository
            }
        }
        throw new IllegalArgumentException("Rule not found: " + ruleName);
    }

    @Override
    public RuleSetResult evaluateByName(String ruleSetName, RuleSetContext runtimeContext) {
        // Find repository that supports RuleSets
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports("RULESET"))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports RULESET"
            ));

        // Fetch ruleSet JSON from repository
        Map<String, Object> ruleSetJson = repository.getRuleJsonByName(ruleSetName);
        if (ruleSetJson == null) {
            throw new IllegalArgumentException("RuleSet not found: " + ruleSetName);
        }

        // Build context from JSON
        RuleSetContext context = new RuleSetContext();
        context.setName(ruleSetName);
        
        if (ruleSetJson.containsKey("returnType")) {
            context.setReturnType(ruleSetJson.get("returnType").toString());
        }
        
        if (ruleSetJson.containsKey("logic")) {
            context.setLogic(ruleSetJson.get("logic").toString());
        }
        
        if (ruleSetJson.containsKey("evaluationStrategy")) {
            context.setEvaluationStrategy(ruleSetJson.get("evaluationStrategy").toString());
        }
        
        if (ruleSetJson.containsKey("minimumMatches")) {
            Object minMatches = ruleSetJson.get("minimumMatches");
            if (minMatches instanceof Number) {
                context.setMinimumMatches(((Number) minMatches).intValue());
            }
        }

        // Parse rules array
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rulesJson = (List<Map<String, Object>>) ruleSetJson.get("rules");
        if (rulesJson != null) {
            for (Map<String, Object> ruleJson : rulesJson) {
                String ref = (String) ruleJson.get("ref");
                @SuppressWarnings("unchecked")
                Map<String, Object> params = (Map<String, Object>) ruleJson.get("params");
                
                RuleReference ruleRef = new RuleReference(ref, params);
                
                // Parse decision field
                if (ruleJson.containsKey("decision")) {
                    ruleRef.setDecision(ruleJson.get("decision"));
                }
                
                // Parse priority field
                if (ruleJson.containsKey("priority")) {
                    Object priority = ruleJson.get("priority");
                    if (priority instanceof Number) {
                        ruleRef.setPriority(((Number) priority).intValue());
                    }
                }
                
                context.addRule(ruleRef);
            }
        }

        // Merge runtime context if provided
        if (runtimeContext != null) {
            if (runtimeContext.getLogic() != null) {
                context.setLogic(runtimeContext.getLogic());
            }
            if (runtimeContext.getReturnType() != null) {
                context.setReturnType(runtimeContext.getReturnType());
            }
            if (runtimeContext.getEvaluationStrategy() != null) {
                context.setEvaluationStrategy(runtimeContext.getEvaluationStrategy());
            }
            if (runtimeContext.getRules() != null && !runtimeContext.getRules().isEmpty()) {
                context.setRules(runtimeContext.getRules());
            }
            if (runtimeContext.getSharedFieldValues() != null && !runtimeContext.getSharedFieldValues().isEmpty()) {
                context.getSharedFieldValues().putAll(runtimeContext.getSharedFieldValues());
            }
            if (runtimeContext.getRuleSpecificValues() != null && !runtimeContext.getRuleSpecificValues().isEmpty()) {
                context.getRuleSpecificValues().putAll(runtimeContext.getRuleSpecificValues());
            }
        }

        return evaluate(context);
    }

    @Override
    public RuleType getRuleType() {
        return null;  // RuleSet doesn't have a specific RuleType
    }

    @Override
    public String prepareRuleJson(RuleSetContext context) {
        try {
            ObjectNode json = mapper.createObjectNode();
            json.put("type", "ruleSet");
            json.put("name", context.getName());
            json.put("returnType", context.getReturnType());
            
            if (context.getLogic() != null) {
                json.put("logic", context.getLogic());
            }
            
            if (context.getEvaluationStrategy() != null) {
                json.put("evaluationStrategy", context.getEvaluationStrategy());
            }
            
            if (context.getMinimumMatches() != null) {
                json.put("minimumMatches", context.getMinimumMatches());
            }

            // Add rules array
            ArrayNode rulesArray = mapper.createArrayNode();
            for (RuleReference ruleRef : context.getRules()) {
                ObjectNode ruleNode = mapper.createObjectNode();
                ruleNode.put("ref", ruleRef.getRef());
                
                if (ruleRef.getParams() != null && !ruleRef.getParams().isEmpty()) {
                    ruleNode.set("params", mapper.valueToTree(ruleRef.getParams()));
                }
                
                if (ruleRef.getDecision() != null) {
                    ruleNode.set("decision", mapper.valueToTree(ruleRef.getDecision()));
                }
                
                if (ruleRef.getPriority() != null) {
                    ruleNode.put("priority", ruleRef.getPriority());
                }
                
                rulesArray.add(ruleNode);
            }
            json.set("rules", rulesArray);

            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare ruleSet JSON", e);
        }
    }
}
