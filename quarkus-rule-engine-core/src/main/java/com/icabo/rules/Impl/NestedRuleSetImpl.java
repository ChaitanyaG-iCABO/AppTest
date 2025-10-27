package com.icabo.rules.Impl;

import com.icabo.rules.context.NestedRuleSetContext;
import com.icabo.rules.context.RuleSetContext;
import com.icabo.rules.entity.NestedRuleSetResult;
import com.icabo.rules.entity.RuleReference;
import com.icabo.rules.entity.RuleSetReference;
import com.icabo.rules.entity.RuleSetResult;
import com.icabo.rules.repository.RuleDataRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation for evaluating NestedRuleSets.
 * REUSES RuleSetImpl for all evaluation logic - no code duplication.
 */
@ApplicationScoped
public class NestedRuleSetImpl {
    
    @Inject
    RuleSetImpl ruleSetImpl;  // Reuse existing RuleSet evaluation logic
    
    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;
    
    /**
     * Evaluate a NestedRuleSet by name.
     * Loads the nestedRuleSet definition from repository and evaluates it.
     */
    public NestedRuleSetResult evaluateByName(String nestedRuleSetName, Map<String, Object> inputData) {
        // Find repository that supports NESTED_RULESET
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports("NESTED_RULESET"))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports NESTED_RULESET"
            ));

        // Fetch nestedRuleSet JSON from repository
        Map<String, Object> nestedRuleSetJson = repository.getRuleJsonByName(nestedRuleSetName);
        if (nestedRuleSetJson == null) {
            throw new IllegalArgumentException("NestedRuleSet not found: " + nestedRuleSetName);
        }

        // Build context from JSON
        NestedRuleSetContext context = buildContextFromJson(nestedRuleSetJson);
        
        // Evaluate
        return evaluate(context, inputData);
    }
    
    /**
     * Build NestedRuleSetContext from JSON map.
     */
    @SuppressWarnings("unchecked")
    private NestedRuleSetContext buildContextFromJson(Map<String, Object> json) {
        NestedRuleSetContext context = new NestedRuleSetContext();
        
        if (json.containsKey("name")) {
            context.setName(json.get("name").toString());
        }
        
        if (json.containsKey("returnType")) {
            context.setReturnType(json.get("returnType").toString());
        }
        
        if (json.containsKey("logic")) {
            context.setLogic(json.get("logic").toString());
        }
        
        if (json.containsKey("evaluationStrategy")) {
            context.setEvaluationStrategy(json.get("evaluationStrategy").toString());
        }
        
        if (json.containsKey("minimumMatches")) {
            Object minMatches = json.get("minimumMatches");
            if (minMatches instanceof Number) {
                context.setMinimumMatches(((Number) minMatches).intValue());
            }
        }
        
        if (json.containsKey("sharedFieldValues")) {
            Map<String, Object> shared = (Map<String, Object>) json.get("sharedFieldValues");
            context.setSharedFieldValues(shared);
        }
        
        // Parse ruleSets array
        if (json.containsKey("ruleSets")) {
            List<Map<String, Object>> ruleSetsJson = (List<Map<String, Object>>) json.get("ruleSets");
            List<RuleSetReference> ruleSetRefs = new ArrayList<>();
            
            for (Map<String, Object> ruleSetJson : ruleSetsJson) {
                RuleSetReference ref = new RuleSetReference();
                
                if (ruleSetJson.containsKey("ref")) {
                    ref.setRef(ruleSetJson.get("ref").toString());
                }
                
                if (ruleSetJson.containsKey("params")) {
                    Map<String, Object> params = (Map<String, Object>) ruleSetJson.get("params");
                    ref.setParams(params);
                }
                
                if (ruleSetJson.containsKey("decision")) {
                    ref.setDecision(ruleSetJson.get("decision"));
                }
                
                if (ruleSetJson.containsKey("priority")) {
                    Object priority = ruleSetJson.get("priority");
                    if (priority instanceof Number) {
                        ref.setPriority(((Number) priority).intValue());
                    }
                }
                
                ruleSetRefs.add(ref);
            }
            
            context.setRuleSets(ruleSetRefs);
        }
        
        return context;
    }
    
    /**
     * Evaluate a NestedRuleSet by delegating to RuleSetImpl.
     * This approach eliminates code duplication - all 10 evaluation strategies
     * are handled by the existing RuleSetImpl code.
     */
    public NestedRuleSetResult evaluate(NestedRuleSetContext context, Map<String, Object> inputData) {
        NestedRuleSetResult result = new NestedRuleSetResult();
        result.setName(context.getName());
        result.setLogic(context.getLogic());
        
        // Check if this is decision-based evaluation
        boolean isDecisionBased = context.getEvaluationStrategy() != null && 
                                  !context.getEvaluationStrategy().isEmpty();
        
        if (isDecisionBased) {
            return evaluateDecisionBased(context, inputData);
        }
        
        // Boolean evaluation (AND/OR logic)
        return evaluateBoolean(context, inputData, result);
    }
    
    /**
     * Boolean evaluation: Evaluate child RuleSets with AND/OR logic.
     * REUSES RuleSetImpl.evaluateByName() for each child RuleSet.
     */
    private NestedRuleSetResult evaluateBoolean(NestedRuleSetContext context, 
                                                  Map<String, Object> inputData,
                                                  NestedRuleSetResult result) {
        boolean isAndLogic = "AND".equalsIgnoreCase(context.getLogic());
        boolean aggregateResult = isAndLogic; // Start with true for AND, false for OR
        
        for (RuleSetReference ruleSetRef : context.getRuleSets()) {
            // Get merged field values for this child RuleSet
            Map<String, Object> mergedValues = context.getFieldValuesForRuleSet(ruleSetRef);
            
            // Create runtime context for child RuleSet
            RuleSetContext runtimeContext = new RuleSetContext();
            runtimeContext.setSharedFieldValues(mergedValues);
            
            // Delegate to RuleSetImpl.evaluateByName - REUSING existing code
            RuleSetResult childResult = ruleSetImpl.evaluateByName(
                ruleSetRef.getRef(), 
                runtimeContext
            );
            
            // Extract boolean result from aggregatedResult
            boolean childBooleanResult = false;
            if (childResult.getAggregatedResult() instanceof Boolean) {
                childBooleanResult = (Boolean) childResult.getAggregatedResult();
            }
            
            result.addChildResult(ruleSetRef.getRef(), childBooleanResult);
            
            // Apply AND/OR logic
            if (isAndLogic) {
                aggregateResult = aggregateResult && childBooleanResult;
                // Short-circuit for AND: stop if any child fails
                if (!aggregateResult) {
                    break;
                }
            } else {
                aggregateResult = aggregateResult || childBooleanResult;
                // Short-circuit for OR: stop if any child succeeds
                if (aggregateResult) {
                    break;
                }
            }
        }
        
        result.setResult(aggregateResult);
        return result;
    }
    
    /**
     * Decision-based evaluation: Apply PRIORITY, MAX, MIN, ALL-MATCH, etc.
     * REUSES RuleSetImpl's decision-based logic by converting RuleSetReferences
     * to RuleReferences and delegating to RuleSetImpl.evaluate().
     */
    private NestedRuleSetResult evaluateDecisionBased(NestedRuleSetContext context, 
                                                       Map<String, Object> inputData) {
        // Create a temporary RuleSetContext to delegate to RuleSetImpl
        RuleSetContext tempContext = new RuleSetContext();
        tempContext.setName(context.getName());
        tempContext.setReturnType(context.getReturnType());
        tempContext.setEvaluationStrategy(context.getEvaluationStrategy());
        tempContext.setMinimumMatches(context.getMinimumMatches());
        tempContext.setSharedFieldValues(context.getSharedFieldValues());
        
        // Convert RuleSetReferences to RuleReferences
        // Note: We don't need to mark as "ruleSet" type - RuleSetImpl will handle it
        List<RuleReference> ruleReferences = new ArrayList<>();
        for (RuleSetReference ruleSetRef : context.getRuleSets()) {
            RuleReference ruleRef = new RuleReference();
            ruleRef.setRef(ruleSetRef.getRef());
            ruleRef.setParams(ruleSetRef.getParams());
            ruleRef.setDecision(ruleSetRef.getDecision());
            ruleRef.setPriority(ruleSetRef.getPriority());
            ruleReferences.add(ruleRef);
        }
        tempContext.setRules(ruleReferences);
        
        // Delegate to RuleSetImpl.evaluate() - REUSING all decision-based strategy code
        RuleSetResult tempResult = ruleSetImpl.evaluate(tempContext);
        
        // Convert RuleSetResult to NestedRuleSetResult
        NestedRuleSetResult result = new NestedRuleSetResult();
        result.setName(context.getName());
        
        // Extract boolean result from aggregatedResult
        boolean boolResult = false;
        if (tempResult.getAggregatedResult() instanceof Boolean) {
            boolResult = (Boolean) tempResult.getAggregatedResult();
        }
        result.setResult(boolResult);
        
        result.setLogic(context.getLogic());
        result.setEvaluationStrategy(tempResult.getEvaluationStrategy());
        result.setDecision(tempResult.getDecision());
        result.setMatchedRuleSet(tempResult.getMatchedRule());
        result.setMatchedPriority(tempResult.getMatchedPriority());
        result.setAllMatchingDecisions(tempResult.getAllMatchingDecisions());
        result.setAllMatchingRuleSets(tempResult.getAllMatchingRules());
        
        return result;
    }
}
