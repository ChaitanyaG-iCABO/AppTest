# Handler Matching Using DecisionTree BEST_MATCH

## Use Case: Dynamic Handler Resolution

Match handler implementations based on qualifiers (product_type, type, subtype, accountorgunit).

## Handler Rules (from your table):

| Interface | Implementation | ProductType | Type | Subtype | AccountOrgUnit |
|-----------|---------------|-------------|------|---------|----------------|
| AlertHandler.java | CASAAccountOpenAlertHandler.impl | Checking | Alert | AccountOpenAlert | OU001 |
| AlertHandler.java | CASAAccountTerminationAlertHandler.impl | Checking | Alert | AccountTerminationAlert | OU001 |
| AlertHandler.java | TDAccountOpenAlertHandler.impl | TermDeposit | Alert | AccountOpenAlert | OU001 |
| AlertHandler.java | TDAccountTerminationAlertHandler.impl | TermDeposit | Alert | AccountTerminationAlert | OU001 |
| AlertHandler.java | CASAAlertHandlerImpl | Checking | Alert | **NULL** | **NULL** |
| AlertHandler.java | TDAlertHandlerImpl | TermDeposit | Alert | **NULL** | **NULL** |
| AlertHandler.java | AlertHandlerIMPL | **NULL** | **NULL** | **NULL** | **NULL** |

## Tree Structure:

```
ROOT (AlertHandler.java)
├── ProductType: Checking
│   ├── Type: Alert
│   │   ├── Subtype: AccountOpenAlert
│   │   │   └── AccountOrgUnit: OU001 → CASAAccountOpenAlertHandler.impl
│   │   ├── Subtype: AccountTerminationAlert
│   │   │   └── AccountOrgUnit: OU001 → CASAAccountTerminationAlertHandler.impl
│   │   └── Subtype: NULL → CASAAlertHandlerImpl (default for Checking+Alert)
│   └── Type: NULL
│       └── Subtype: NULL
│           └── AccountOrgUnit: NULL (if needed)
├── ProductType: TermDeposit
│   ├── Type: Alert
│   │   ├── Subtype: AccountOpenAlert
│   │   │   └── AccountOrgUnit: OU001 → TDAccountOpenAlertHandler.impl
│   │   ├── Subtype: AccountTerminationAlert
│   │   │   └── AccountOrgUnit: OU001 → TDAccountTerminationAlertHandler.impl
│   │   └── Subtype: NULL → TDAlertHandlerImpl (default for TermDeposit+Alert)
│   └── Type: NULL
│       └── Subtype: NULL
│           └── AccountOrgUnit: NULL (if needed)
└── ProductType: NULL
    └── Type: NULL
        └── Subtype: NULL
            └── AccountOrgUnit: NULL → AlertHandlerIMPL (global default)
```

## Test Cases:

### Test 1: All NULL (Most Generic)
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": null,
    "type": null,
    "subtype": null,
    "accountorgunit": null
  }
}
```
**Expected**: `AlertHandlerIMPL` (global default, 0 levels matched)

### Test 2: ProductType=TermDeposit, others NULL
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": "TermDeposit",
    "type": null,
    "subtype": null,
    "accountorgunit": null
  }
}
```
**Expected**: `TDAlertHandlerImpl` (1 level matched: ProductType)

### Test 3: ProductType=TermDeposit, Type=Alert, others NULL
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": "TermDeposit",
    "type": "Alert",
    "subtype": null,
    "accountorgunit": null
  }
}
```
**Expected**: `TDAlertHandlerImpl` (2 levels matched: ProductType + Type, NULL subtype is explicit)

### Test 4: Full Match
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": "TermDeposit",
    "type": "Alert",
    "subtype": "AccountOpenAlert",
    "accountorgunit": "OU001"
  }
}
```
**Expected**: `TDAccountOpenAlertHandler.impl` (4 levels matched, perfect match)

### Test 5: Partial Match (Subtype doesn't exist)
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": "TermDeposit",
    "type": "Alert",
    "subtype": "SomeNewSubtype",
    "accountorgunit": "OU001"
  }
}
```
**Expected**: `TDAlertHandlerImpl` (falls back to NULL subtype branch)

## Key Difference from GL Matching:

In GL matching, we had:
- **ProductCode → ProductType → FinancialOp → Currency → BalanceType → GLCode**
- All levels must have values (required fields)
- NULL is treated as "no match"

In Handler matching, you have:
- **ProductType → Type → Subtype → AccountOrgUnit → HandlerImpl**
- NULL is a **valid value** meaning "default/fallback"
- NULL in the tree = wildcard/catch-all rule

## Required Changes:

The current BEST_MATCH implementation treats NULL as "no value provided". For handler matching, you need:

1. **NULL handling**: NULL should match NULL nodes in the tree
2. **Remove 50% threshold**: Even 0 matches should work (return global default)
3. **Priority**: Exact match > NULL match > Sibling exploration

## Solution Options:

### Option 1: Use NULL as wildcard in tree data
Store NULL explicitly in the database as a string "NULL" or "*", then update the tree to treat it as a wildcard.

### Option 2: Modify BEST_MATCH to handle NULL inputs
Update `findExactMatch()` to check if input is NULL and look for NULL nodes.

### Option 3: Create separate HANDLER_MATCH strategy
Implement a specialized matching strategy for handler resolution.

---

## Recommended Approach:

**Use NULL nodes in the tree** and modify BEST_MATCH to match NULL inputs against NULL nodes.

Would you like me to:
1. Update the DecisionTree to support NULL matching?
2. Create a new table for handler rules and load them into DecisionTree?
3. Add a REST API endpoint for handler resolution?
