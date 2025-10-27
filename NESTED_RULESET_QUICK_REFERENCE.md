# NestedRuleSet Quick Reference Guide

## What is NestedRuleSet?
NestedRuleSet allows you to combine multiple RuleSets hierarchically with AND/OR logic or decision-based strategies (PRIORITY, MAX, MIN, etc.). It enables complex multi-level business logic evaluation.

## Key Feature: **100% Code Reuse**
NestedRuleSet delegates ALL evaluation logic to the existing RuleSetImpl - **zero code duplication**!

## JSON Structure

### Minimal Example (AND Logic)
```json
{
  "type": "nestedRuleSet",
  "name": "MyApproval",
  "returnType": "boolean",
  "logic": "AND",
  "ruleSets": [
    { "ref": "RuleSet1" },
    { "ref": "RuleSet2" }
  ]
}
```

### With Shared Values
```json
{
  "type": "nestedRuleSet",
  "name": "MyApproval",
  "returnType": "boolean",
  "logic": "OR",
  "ruleSets": [
    { "ref": "RuleSet1" },
    { "ref": "RuleSet2" }
  ],
  "sharedFieldValues": {
    "customerType": "GOLD",
    "accountAge": 5
  }
}
```

### With Parameter Override
```json
{
  "ruleSets": [
    { 
      "ref": "RuleSet1",
      "params": {
        "minBalance": 10000
      }
    }
  ]
}
```

### Decision-Based (MAX Strategy)
```json
{
  "type": "nestedRuleSet",
  "name": "BestRate",
  "returnType": "number",
  "evaluationStrategy": "MAX",
  "ruleSets": [
    { "ref": "StandardRate", "decision": 5.5 },
    { "ref": "PremiumRate", "decision": 6.2 }
  ]
}
```

### Decision-Based (PRIORITY Strategy)
```json
{
  "type": "nestedRuleSet",
  "name": "DiscountSelection",
  "returnType": "string",
  "evaluationStrategy": "PRIORITY",
  "ruleSets": [
    { "ref": "VIPDiscount", "decision": "WAIVER", "priority": 1 },
    { "ref": "GoldDiscount", "decision": "20_PCT", "priority": 2 },
    { "ref": "StandardDiscount", "decision": "10_PCT", "priority": 3 }
  ]
}
```

### Decision-Based (AT-LEAST-N Strategy)
```json
{
  "type": "nestedRuleSet",
  "name": "ComprehensiveCheck",
  "returnType": "boolean",
  "evaluationStrategy": "AT-LEAST-N",
  "minimumMatches": 2,
  "ruleSets": [
    { "ref": "Check1" },
    { "ref": "Check2" },
    { "ref": "Check3" },
    { "ref": "Check4" }
  ]
}
```

## REST API Call

### Request
```bash
POST http://localhost:8080/rules/evaluate/nested
Content-Type: application/json

{
  "name": "test-nested-and-logic",
  "inputData": {
    "customerAge": 45,
    "accountBalance": 50000
  }
}
```

### Response (Boolean)
```json
{
  "name": "MyApproval",
  "result": true,
  "logic": "AND",
  "childResults": {
    "RuleSet1": true,
    "RuleSet2": true
  }
}
```

### Response (Decision-Based)
```json
{
  "name": "BestRate",
  "result": true,
  "evaluationStrategy": "MAX",
  "decision": 6.2,
  "matchedRuleSet": "PremiumRate",
  "allMatchingDecisions": [5.5, 6.2],
  "allMatchingRuleSets": ["StandardRate", "PremiumRate"]
}
```

## All Supported Strategies

| Strategy | Description | Example Use Case |
|----------|-------------|------------------|
| **AND** | All child RuleSets must pass | Multi-step approval |
| **OR** | At least one must pass | Flexible qualification |
| **PRIORITY** | First match by priority | Tiered discounts |
| **ALL-MATCH** | All match, pick highest priority | Best offer among all matches |
| **MAX** | Maximum decision value | Highest interest rate |
| **MIN** | Minimum decision value | Lowest fee |
| **AT-LEAST-ONE** | At least 1 must match | Any qualification |
| **AT-LEAST-N** | At least N must match | Score N of M checks |
| **ALL** | All must match | Strict approval |
| **MAJORITY** | >50% must match | Majority vote |

## Field Reference

### NestedRuleSet Fields
- `type`: Always `"nestedRuleSet"`
- `name`: Unique identifier
- `returnType`: `"boolean"`, `"string"`, `"number"`, `"date"`
- `logic`: `"AND"` or `"OR"` (for boolean evaluation)
- `evaluationStrategy`: One of 10 strategies (for decision-based)
- `minimumMatches`: Integer (required for AT-LEAST-N)
- `ruleSets`: Array of RuleSet references
- `sharedFieldValues`: Shared data for all child RuleSets

### RuleSet Reference Fields
- `ref`: Name of child RuleSet (required)
- `params`: Override parameters (optional)
- `decision`: Decision value (required for decision-based)
- `priority`: Evaluation priority (optional, 1=highest)

## PowerShell Test
```powershell
# Test via PowerShell
$body = @{
    name = "test-nested-and-logic"
    inputData = @{
        customerAge = 45
        accountBalance = 50000
    }
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/rules/evaluate/nested" `
    -Method Post -Body $body -ContentType "application/json"
```

## File Locations

### Test JSON Files
```
AppTest/
├── test-nested-and-logic.json
├── test-nested-or-logic.json
├── test-nested-max-interest.json
├── test-nested-min-fee.json
├── test-nested-priority-discount.json
└── test-nested-at-least-n.json
```

### Test Script
```
AppTest/test-nested-api.ps1
```

### Source Code
```
quarkus-rule-engine-core/src/main/java/com/icabo/rules/
├── Impl/NestedRuleSetImpl.java
├── entity/NestedRuleSetResult.java
├── entity/RuleSetReference.java
├── context/NestedRuleSetContext.java
└── repository/JsonRuleDataRepository.java
```

## Common Patterns

### 1. Multi-Step Approval (AND)
```json
{
  "logic": "AND",
  "ruleSets": [
    { "ref": "CreditCheck" },
    { "ref": "IncomeVerification" },
    { "ref": "BackgroundCheck" }
  ]
}
```

### 2. Flexible Qualification (OR)
```json
{
  "logic": "OR",
  "ruleSets": [
    { "ref": "HighIncome" },
    { "ref": "ExcellentCredit" },
    { "ref": "LargeAssets" }
  ]
}
```

### 3. Tiered Benefits (PRIORITY)
```json
{
  "evaluationStrategy": "PRIORITY",
  "ruleSets": [
    { "ref": "PlatinumBenefits", "priority": 1, "decision": "PLATINUM" },
    { "ref": "GoldBenefits", "priority": 2, "decision": "GOLD" },
    { "ref": "SilverBenefits", "priority": 3, "decision": "SILVER" }
  ]
}
```

### 4. Best Offer (MAX)
```json
{
  "evaluationStrategy": "MAX",
  "returnType": "number",
  "ruleSets": [
    { "ref": "StandardRate", "decision": 4.5 },
    { "ref": "PromotionalRate", "decision": 5.8 },
    { "ref": "LoyaltyRate", "decision": 6.2 }
  ]
}
```

## Tips

1. **Use sharedFieldValues** for common data across all child RuleSets
2. **Use params** to override specific values per RuleSet
3. **Short-circuit evaluation** happens for AND (stops at first false) and OR (stops at first true)
4. **Priority 1 is highest** - lower numbers = higher priority
5. **Cache warming**: JsonRuleDataRepository caches loaded RuleSets

## Troubleshooting

### RuleSet not found
- Ensure JSON file exists: `c:\Users\ChaitanyaKumarGoddu\Documents\AppTest\{name}.json`
- Check file name matches the `ref` field exactly

### No decision returned
- Verify `decision` field is set on all RuleSet references
- Check that at least one child RuleSet matched

### Wrong strategy applied
- Confirm `evaluationStrategy` field is spelled correctly
- Valid values: PRIORITY, ALL-MATCH, MAX, MIN, AT-LEAST-ONE, AT-LEAST-N, ALL, MAJORITY

## Documentation
- Full implementation: `NESTED_RULESET_IMPLEMENTATION.md`
- RuleSet design: `RULESET_DECISION_DESIGN.md`
- Threshold strategies: `THRESHOLD_STRATEGIES.md`
