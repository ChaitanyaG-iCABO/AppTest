# Threshold-Based Evaluation Strategies - Implementation Summary

## ✅ NEW STRATEGIES ADDED

Your rule engine now supports **threshold-based evaluation** to check if:
- ✅ **AT-LEAST-ONE**: At least 1 condition is met
- ✅ **AT-LEAST-N**: At least N conditions are met (configurable)
- ✅ **ALL**: All conditions must be met
- ✅ **MAJORITY**: More than 50% of conditions are met

## 📊 Complete Strategy List

| Strategy | Description | Threshold | Use Case |
|----------|-------------|-----------|----------|
| **PRIORITY** | First match wins | First true rule | Waterfall logic |
| **ALL-MATCH** | Best among all matches | All rules evaluated | Best discount |
| **MAX** | Maximum value | All rules evaluated | Highest rate |
| **MIN** | Minimum value | All rules evaluated | Lowest fee |
| **AT-LEAST-ONE** | Any condition | ≥ 1 match | OR with decision |
| **AT-LEAST-N** | Custom threshold | ≥ N matches | Flexible voting |
| **ALL** | Every condition | 100% match | AND with decision |
| **MAJORITY** | Most conditions | > 50% match | Democratic voting |
| **AND** | Boolean all | 100% match | Boolean logic |
| **OR** | Boolean any | ≥ 1 match | Boolean logic |

## 🎯 Your Original Question Answered

**Q: "Can we say at least one condition met, or all met, or few conditions met?"**

**A: YES! All of these are now supported:**

### 1. **At Least ONE Condition Met**
```json
{
  "type": "ruleSet",
  "name": "LoanApprovalAtLeastOne",
  "returnType": "string",
  "evaluationStrategy": "at-least-one",
  "rules": [
    { "ref": "HighIncomeRule", "decision": "APPROVED_HIGH_INCOME", "priority": 1 },
    { "ref": "GoodCreditScoreRule", "decision": "APPROVED_GOOD_CREDIT", "priority": 2 },
    { "ref": "LargeCollateralRule", "decision": "APPROVED_COLLATERAL", "priority": 3 }
  ]
}
```
**Result**: If ANY rule is true → return decision (highest priority match)

### 2. **ALL Conditions Met**
```json
{
  "type": "ruleSet",
  "name": "PremiumAccountAllConditions",
  "returnType": "string",
  "evaluationStrategy": "all",
  "rules": [
    { "ref": "HighBalanceRule", "decision": "PREMIUM_APPROVED", "priority": 1 },
    { "ref": "LoyalCustomerRule", "decision": "PREMIUM_APPROVED", "priority": 2 },
    { "ref": "GoodCreditRule", "decision": "PREMIUM_APPROVED", "priority": 3 }
  ]
}
```
**Result**: If ALL rules are true → return decision, else null

### 3. **FEW Conditions Met (At Least N)**
```json
{
  "type": "ruleSet",
  "name": "LoanApprovalAtLeastThree",
  "returnType": "string",
  "evaluationStrategy": "at-least-n",
  "minimumMatches": 3,
  "rules": [
    { "ref": "AgeAbove21Rule", "decision": "APPROVED", "priority": 1 },
    { "ref": "MinimumIncomeRule", "decision": "APPROVED", "priority": 2 },
    { "ref": "GoodCreditScoreRule", "decision": "APPROVED", "priority": 3 },
    { "ref": "EmploymentStableRule", "decision": "APPROVED", "priority": 4 },
    { "ref": "NoDefaultHistoryRule", "decision": "APPROVED", "priority": 5 }
  ]
}
```
**Result**: If ≥ 3 rules are true → return decision, else null

### 4. **MAJORITY Conditions Met (> 50%)**
```json
{
  "type": "ruleSet",
  "name": "CommitteeMajorityDecision",
  "returnType": "string",
  "evaluationStrategy": "majority",
  "rules": [
    { "ref": "Member1ApprovalRule", "decision": "APPROVED_BY_MAJORITY", "priority": 1 },
    { "ref": "Member2ApprovalRule", "decision": "APPROVED_BY_MAJORITY", "priority": 2 },
    { "ref": "Member3ApprovalRule", "decision": "APPROVED_BY_MAJORITY", "priority": 3 },
    { "ref": "Member4ApprovalRule", "decision": "APPROVED_BY_MAJORITY", "priority": 4 },
    { "ref": "Member5ApprovalRule", "decision": "APPROVED_BY_MAJORITY", "priority": 5 }
  ]
}
```
**Result**: If > 50% of rules are true (3 out of 5) → return decision, else null

## 📝 Key Differences

### AT-LEAST-ONE vs OR (Boolean)
- **OR**: Returns `true` or `false`
- **AT-LEAST-ONE**: Returns **decision value** (String, Number, etc.) if any match

### ALL vs AND (Boolean)
- **AND**: Returns `true` or `false`
- **ALL**: Returns **decision value** if all match

### AT-LEAST-N (Unique!)
- Flexible threshold: You decide how many rules must pass
- Example: "At least 3 out of 5 criteria must be met"

### MAJORITY (Unique!)
- Democratic voting: More than half must pass
- Automatically calculates threshold based on total rules
- Example: 3 out of 5 voters (60% > 50%)

## 🔍 How Threshold Strategies Work

### Common Behavior:
1. **Evaluate ALL rules** (no short-circuit)
2. **Count matches** (rules that return true)
3. **Check threshold**:
   - AT-LEAST-ONE: `matches >= 1`
   - AT-LEAST-N: `matches >= minimumMatches`
   - ALL: `matches == total rules`
   - MAJORITY: `matches > (total rules / 2)`
4. **If threshold met**: Return decision from highest priority match
5. **If threshold NOT met**: Return `null` (no decision)

### Decision Selection:
When threshold is met and multiple rules match, the decision is selected by **highest priority** (lowest priority number).

## 🧪 Test Files Created

1. **test-ruleset-at-least-one.json** - Loan approval with ANY qualifying criterion
2. **test-ruleset-at-least-n.json** - Loan approval requiring 3 out of 5 criteria
3. **test-ruleset-all.json** - Premium account requiring ALL conditions
4. **test-ruleset-majority.json** - Committee decision requiring majority vote

## 📊 Response Format

### Example: AT-LEAST-N with 3 out of 5 matches
```json
{
  "ruleSetName": "LoanApprovalAtLeastThree",
  "returnType": "string",
  "evaluationStrategy": "at-least-n",
  "decision": "APPROVED",
  "matchedRule": "AgeAbove21Rule",
  "matchedPriority": 1,
  "allMatchingRules": ["AgeAbove21Rule", "MinimumIncomeRule", "GoodCreditScoreRule"],
  "results": {
    "AgeAbove21Rule": true,
    "MinimumIncomeRule": true,
    "GoodCreditScoreRule": true,
    "EmploymentStableRule": false,
    "NoDefaultHistoryRule": false
  }
}
```

### Example: MAJORITY with 3 out of 5 votes (Passed)
```json
{
  "ruleSetName": "CommitteeMajorityDecision",
  "returnType": "string",
  "evaluationStrategy": "majority",
  "decision": "APPROVED_BY_MAJORITY",
  "matchedRule": "Member1ApprovalRule",
  "matchedPriority": 1,
  "allMatchingRules": ["Member1ApprovalRule", "Member2ApprovalRule", "Member3ApprovalRule"],
  "results": {
    "Member1ApprovalRule": true,
    "Member2ApprovalRule": true,
    "Member3ApprovalRule": true,
    "Member4ApprovalRule": false,
    "Member5ApprovalRule": false
  }
}
```

### Example: ALL strategy where one rule fails (No decision)
```json
{
  "ruleSetName": "PremiumAccountAllConditions",
  "returnType": "string",
  "evaluationStrategy": "all",
  "decision": null,
  "results": {
    "HighBalanceRule": true,
    "LoyalCustomerRule": true,
    "GoodCreditRule": false
  }
}
```

## 🎯 Business Use Cases

### Use Case 1: Flexible Loan Approval
**Requirement**: Approve loan if customer meets at least 3 out of 5 criteria
```json
{
  "evaluationStrategy": "at-least-n",
  "minimumMatches": 3,
  "rules": ["Age21+", "Income50k+", "CreditScore700+", "Employment3y+", "NoDefaults"]
}
```

### Use Case 2: Committee Voting
**Requirement**: Decision passes if majority of committee members approve
```json
{
  "evaluationStrategy": "majority",
  "rules": ["Member1Vote", "Member2Vote", "Member3Vote", "Member4Vote", "Member5Vote"]
}
```

### Use Case 3: Premium Tier Eligibility
**Requirement**: Customer must meet ALL premium criteria
```json
{
  "evaluationStrategy": "all",
  "rules": ["HighBalance100k", "LoyalCustomer5y", "PlatinumCreditScore"]
}
```

### Use Case 4: Emergency Approval
**Requirement**: Approve if ANY emergency criterion is met
```json
{
  "evaluationStrategy": "at-least-one",
  "rules": ["CEOApproval", "EmergencyOverride", "RegulatoryException"]
}
```

## 🚀 Implementation Status

### Files Modified:
- ✅ `RuleSetContext.java` - Added `minimumMatches` field
- ✅ `RuleSetImpl.java` - Added 4 new strategy methods:
  - `evaluateWithAtLeastOne()`
  - `evaluateWithAtLeastN()`
  - `evaluateWithAll()`
  - `evaluateWithMajority()`
- ✅ `evaluateByName()` - Parse `minimumMatches` from JSON
- ✅ `prepareRuleJson()` - Serialize `minimumMatches` to JSON

### Test Files Created:
- ✅ `test-ruleset-at-least-one.json`
- ✅ `test-ruleset-at-least-n.json`
- ✅ `test-ruleset-all.json`
- ✅ `test-ruleset-majority.json`

## 📋 Testing Commands

```powershell
# Build
cd c:\Users\ChaitanyaKumarGoddu\Documents\AppTest\quarkus-rule-engine-core
mvn clean install -DskipTests

# Start API
cd ..\quarkus-rule-engine-api
mvn quarkus:dev

# Test AT-LEAST-ONE
curl -X POST http://localhost:8080/rules/evaluate/file `
  -H "Content-Type: application/json" `
  -d (Get-Content ..\test-ruleset-at-least-one.json -Raw)

# Test AT-LEAST-N
curl -X POST http://localhost:8080/rules/evaluate/file `
  -H "Content-Type: application/json" `
  -d (Get-Content ..\test-ruleset-at-least-n.json -Raw)

# Test ALL
curl -X POST http://localhost:8080/rules/evaluate/file `
  -H "Content-Type: application/json" `
  -d (Get-Content ..\test-ruleset-all.json -Raw)

# Test MAJORITY
curl -X POST http://localhost:8080/rules/evaluate/file `
  -H "Content-Type: application/json" `
  -d (Get-Content ..\test-ruleset-majority.json -Raw)
```

## ✅ Summary

Your rule engine now supports **EVERY type of threshold-based decision logic**:

✅ **At least ONE** condition met → `evaluationStrategy: "at-least-one"`  
✅ **ALL conditions** met → `evaluationStrategy: "all"`  
✅ **FEW conditions** met (N out of M) → `evaluationStrategy: "at-least-n"` + `minimumMatches: N`  
✅ **MAJORITY** conditions met → `evaluationStrategy: "majority"`

**This makes your framework suitable for ANY business scenario involving multi-condition decision-making!** 🎉
