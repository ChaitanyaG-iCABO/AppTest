# RuleSet Decision-Based Evaluation - Design Specification

## Overview
Extend RuleSet to support decision-based evaluation strategies for all return types, making it a comprehensive framework for business rule decision-making.

## Architecture

### Current Implementation ✅
```java
if ("context".equalsIgnoreCase(returnType)) {
    evaluateHeterogeneous();  // Returns all individual results
} else if ("boolean".equalsIgnoreCase(returnType)) {
    evaluateBooleanRuleSet(); // AND/OR aggregation
} else {
    // Currently just collects results, no decision logic
}
```

### New Implementation 🆕
```java
if ("context".equalsIgnoreCase(returnType)) {
    evaluateHeterogeneous();     // Returns all individual results
} else if ("boolean".equalsIgnoreCase(returnType)) {
    evaluateBooleanRuleSet();    // AND/OR aggregation (existing)
} else {
    evaluateDecisionBased();     // PRIORITY, ALL-MATCH, MAX, MIN strategies
}
```

## Supported Strategies

| Strategy | Return Types | Description | Use Case |
|----------|--------------|-------------|----------|
| **AND** | boolean | All rules must be true | Loan eligibility |
| **OR** | boolean | At least one rule true | Waiver eligibility |
| **PRIORITY** | string, number, date, enum | First matching rule wins | Membership tier benefits |
| **ALL-MATCH** | string, number, date, enum | Evaluate all, pick highest priority | Best discount selection |
| **MAX** | number, date | Maximum value wins | Best interest rate |
| **MIN** | number, date | Minimum value wins | Lowest processing fee |

## JSON Structure

### 1. Boolean with AND/OR (Existing - No Changes)
```json
{
  "type": "ruleSet",
  "name": "LoanEligibility",
  "returnType": "boolean",
  "logic": "AND",
  "rules": [
    { "ref": "AgeAbove21Rule" },
    { "ref": "MinimumIncomeRule" }
  ],
  "sharedFieldValues": {
    "age": 25,
    "income": 45000
  }
}
```

**Response:**
```json
{
  "ruleSetName": "LoanEligibility",
  "returnType": "boolean",
  "aggregatedResult": true,
  "results": {
    "AgeAbove21Rule": true,
    "MinimumIncomeRule": true
  }
}
```

### 2. String Decision with PRIORITY
```json
{
  "type": "ruleSet",
  "name": "WaiverDecision",
  "returnType": "string",
  "evaluationStrategy": "priority",
  "rules": [
    { 
      "ref": "PlatinumCustomerRule",
      "decision": "FULL_WAIVER",
      "priority": 1
    },
    { 
      "ref": "GoldCustomerRule",
      "decision": "PARTIAL_WAIVER_50",
      "priority": 2
    },
    { 
      "ref": "SilverCustomerRule",
      "decision": "PARTIAL_WAIVER_25",
      "priority": 3
    },
    {
      "ref": "DefaultRule",
      "decision": "NO_WAIVER",
      "priority": 4
    }
  ],
  "sharedFieldValues": {
    "customerTier": "Gold",
    "accountBalance": 50000
  }
}
```

**Response:**
```json
{
  "ruleSetName": "WaiverDecision",
  "returnType": "string",
  "evaluationStrategy": "priority",
  "decision": "PARTIAL_WAIVER_50",
  "matchedRule": "GoldCustomerRule",
  "matchedPriority": 2,
  "results": {
    "PlatinumCustomerRule": false,
    "GoldCustomerRule": true
  }
}
```

### 3. Number Decision with MAX
```json
{
  "type": "ruleSet",
  "name": "BestInterestRate",
  "returnType": "number",
  "evaluationStrategy": "max",
  "rules": [
    { 
      "ref": "SeniorCitizenRateRule",
      "decision": 6.5
    },
    { 
      "ref": "LoyalCustomerRateRule",
      "decision": 5.8
    },
    { 
      "ref": "HighBalanceRateRule",
      "decision": 5.5
    },
    {
      "ref": "StandardRateRule",
      "decision": 4.0
    }
  ],
  "sharedFieldValues": {
    "isSenior": false,
    "isLoyal": true,
    "balance": 75000
  }
}
```

**Response:**
```json
{
  "ruleSetName": "BestInterestRate",
  "returnType": "number",
  "evaluationStrategy": "max",
  "decision": 5.8,
  "matchedRule": "LoyalCustomerRateRule",
  "allMatchingDecisions": [5.8, 5.5, 4.0],
  "results": {
    "SeniorCitizenRateRule": false,
    "LoyalCustomerRateRule": true,
    "HighBalanceRateRule": true,
    "StandardRateRule": true
  }
}
```

### 4. Number Decision with ALL-MATCH
```json
{
  "type": "ruleSet",
  "name": "BestDiscountDecision",
  "returnType": "number",
  "evaluationStrategy": "all-match",
  "rules": [
    { 
      "ref": "VIPCustomerDiscount",
      "decision": 50,
      "priority": 1
    },
    { 
      "ref": "SeasonalDiscount",
      "decision": 30,
      "priority": 2
    },
    { 
      "ref": "FirstPurchaseDiscount",
      "decision": 20,
      "priority": 3
    }
  ],
  "sharedFieldValues": {
    "isVIP": false,
    "isSeason": true,
    "isFirstPurchase": true
  }
}
```

**Response:**
```json
{
  "ruleSetName": "BestDiscountDecision",
  "returnType": "number",
  "evaluationStrategy": "all-match",
  "decision": 30,
  "matchedRule": "SeasonalDiscount",
  "matchedPriority": 2,
  "allMatchingRules": ["SeasonalDiscount", "FirstPurchaseDiscount"],
  "results": {
    "VIPCustomerDiscount": false,
    "SeasonalDiscount": true,
    "FirstPurchaseDiscount": true
  }
}
```

### 5. Date Decision with MIN
```json
{
  "type": "ruleSet",
  "name": "EarliestMaturityDate",
  "returnType": "date",
  "evaluationStrategy": "min",
  "rules": [
    { 
      "ref": "ShortTermDepositRule",
      "decision": "2025-12-31"
    },
    { 
      "ref": "MediumTermDepositRule",
      "decision": "2026-06-30"
    },
    { 
      "ref": "LongTermDepositRule",
      "decision": "2027-12-31"
    }
  ],
  "sharedFieldValues": {
    "depositAmount": 100000,
    "preferredTerm": "flexible"
  }
}
```

## Implementation Components

### 1. Update RuleReference Entity
Add fields to support decision mapping:

```java
public class RuleReference {
    private String ref;                    // Rule name (existing)
    private Map<String, Object> params;    // Parameters (existing)
    
    // NEW FIELDS
    private Object decision;               // Decision value when rule is true
    private Integer priority;              // Priority for ordering (1 = highest)
}
```

### 2. Update RuleSetContext
Add evaluation strategy field:

```java
public class RuleSetContext {
    private String name;
    private String returnType;
    private String logic;                  // For AND/OR (existing)
    
    // NEW FIELD
    private String evaluationStrategy;     // PRIORITY, ALL-MATCH, MAX, MIN
    
    private List<RuleReference> rules;
    private Map<String, Object> sharedFieldValues;
    private Map<String, Map<String, Object>> ruleSpecificValues;
}
```

### 3. Update RuleSetResult
Add decision-related fields:

```java
public class RuleSetResult {
    private String ruleSetName;
    private String returnType;
    private Map<String, Object> results;   // Individual results (existing)
    private Object aggregatedResult;       // For boolean AND/OR (existing)
    
    // NEW FIELDS
    private String evaluationStrategy;     // Strategy used
    private Object decision;               // Final decision value
    private String matchedRule;            // Rule that provided the decision
    private Integer matchedPriority;       // Priority of matched rule
    private List<Object> allMatchingDecisions;  // For MAX/MIN debugging
    private List<String> allMatchingRules;      // For ALL-MATCH debugging
}
```

### 4. New Method: evaluateDecisionBased()

```java
private void evaluateDecisionBased(RuleSetContext context, RuleSetResult result) {
    String strategy = context.getEvaluationStrategy();
    String returnType = context.getReturnType();
    
    if (strategy == null) {
        strategy = "priority";  // Default strategy
    }
    
    switch (strategy.toLowerCase()) {
        case "priority":
            evaluateWithPriority(context, result);
            break;
        case "all-match":
            evaluateWithAllMatch(context, result);
            break;
        case "max":
            evaluateWithMax(context, result);
            break;
        case "min":
            evaluateWithMin(context, result);
            break;
        default:
            throw new IllegalArgumentException("Unsupported evaluation strategy: " + strategy);
    }
}
```

### 5. Strategy Implementation Methods

#### PRIORITY Strategy
```java
private void evaluateWithPriority(RuleSetContext context, RuleSetResult result) {
    // Sort rules by priority (1 = highest)
    List<RuleReference> sortedRules = context.getRules().stream()
        .sorted(Comparator.comparing(RuleReference::getPriority, 
                Comparator.nullsLast(Comparator.naturalOrder())))
        .collect(Collectors.toList());
    
    // Evaluate in priority order, stop at first match
    for (RuleReference ruleRef : sortedRules) {
        String ruleName = ruleRef.getRef();
        Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
        String ruleType = (String) ruleJson.get("ruleType");
        
        Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
        result.addResult(ruleName, ruleResult);
        
        // Check if rule matched (returned true for boolean rules)
        if (isRuleMatched(ruleResult)) {
            result.setDecision(ruleRef.getDecision());
            result.setMatchedRule(ruleName);
            result.setMatchedPriority(ruleRef.getPriority());
            break;  // Short-circuit: stop at first match
        }
    }
}
```

#### ALL-MATCH Strategy
```java
private void evaluateWithAllMatch(RuleSetContext context, RuleSetResult result) {
    List<RuleReference> matchingRules = new ArrayList<>();
    
    // Evaluate ALL rules
    for (RuleReference ruleRef : context.getRules()) {
        String ruleName = ruleRef.getRef();
        Map<String, Object> ruleJson = loadRuleDefinition(ruleName);
        String ruleType = (String) ruleJson.get("ruleType");
        
        Object ruleResult = evaluateRuleByType(ruleName, ruleType, context, ruleRef);
        result.addResult(ruleName, ruleResult);
        
        if (isRuleMatched(ruleResult)) {
            matchingRules.add(ruleRef);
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
```

#### MAX Strategy
```java
private void evaluateWithMax(RuleSetContext context, RuleSetResult result) {
    List<Object> matchingDecisions = new ArrayList<>();
    String matchedRule = null;
    Object maxDecision = null;
    
    // Evaluate ALL rules
    for (RuleReference ruleRef : context.getRules()) {
        String ruleName = ruleRef.getRef();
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
    }
    
    result.setDecision(maxDecision);
    result.setMatchedRule(matchedRule);
    result.setAllMatchingDecisions(matchingDecisions);
}
```

#### MIN Strategy
```java
private void evaluateWithMin(RuleSetContext context, RuleSetResult result) {
    // Similar to MAX, but use min comparison
    List<Object> matchingDecisions = new ArrayList<>();
    String matchedRule = null;
    Object minDecision = null;
    
    for (RuleReference ruleRef : context.getRules()) {
        String ruleName = ruleRef.getRef();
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
    }
    
    result.setDecision(minDecision);
    result.setMatchedRule(matchedRule);
    result.setAllMatchingDecisions(matchingDecisions);
}
```

### 6. Helper Methods

```java
/**
 * Check if a rule result represents a match (true for boolean, non-null for others)
 */
private boolean isRuleMatched(Object ruleResult) {
    if (ruleResult instanceof Boolean) {
        return (Boolean) ruleResult;
    }
    return ruleResult != null;  // For other types, non-null means matched
}

/**
 * Compare two values for MAX/MIN operations
 */
private int compareValues(Object val1, Object val2) {
    if (val1 instanceof Number && val2 instanceof Number) {
        return Double.compare(((Number) val1).doubleValue(), 
                             ((Number) val2).doubleValue());
    }
    if (val1 instanceof LocalDate && val2 instanceof LocalDate) {
        return ((LocalDate) val1).compareTo((LocalDate) val2);
    }
    if (val1 instanceof Comparable && val2 instanceof Comparable) {
        return ((Comparable) val1).compareTo(val2);
    }
    throw new IllegalArgumentException("Cannot compare values: " + val1 + " and " + val2);
}
```

## Backward Compatibility

✅ **No Breaking Changes**:
- Existing boolean ruleSets with AND/OR continue to work unchanged
- Existing context ruleSets continue to work unchanged
- New fields are optional with sensible defaults

## Testing Strategy

### Test Cases:
1. **Boolean AND** - All rules must pass
2. **Boolean OR** - At least one rule must pass
3. **String PRIORITY** - First matching rule wins
4. **String ALL-MATCH** - Best match among all
5. **Number MAX** - Highest value wins
6. **Number MIN** - Lowest value wins
7. **Number PRIORITY** - First matching number
8. **Date MAX** - Latest date
9. **Date MIN** - Earliest date
10. **Mixed scenarios** - Different rule types in same ruleSet

## Next Steps

1. ✅ Design approval
2. 🔄 Update entity classes (RuleReference, RuleSetContext, RuleSetResult)
3. 🔄 Implement evaluateDecisionBased() method
4. 🔄 Implement strategy-specific methods
5. 🔄 Update REST API to support new fields
6. 🔄 Create comprehensive test examples
7. 🔄 Update documentation

---

**Ready to proceed with implementation?** All strategies will be supported to make this a comprehensive business rule framework!
