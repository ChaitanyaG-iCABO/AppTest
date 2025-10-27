# GL Code Integration Summary

## Overview
This document describes the complete integration of GL (General Ledger) code resolution into the rule-engine and transaction posting workflow.

## Architecture

### Design Principles
1. **GL_RULE data stays in quarkus-transaction app** - Domain ownership
2. **Rule-engine provides evaluation abstraction** - Consistent API across rule types
3. **Interface-based delegation** - Clean separation of concerns
4. **Tree-based resolution logic in transaction app** - Data locality

### Component Flow
```
POST /transactions (quarkus-transaction)
  ├─> GLRuleService.resolveGLCode()
  │   ├─> RuleEngine.executeRule(GL_LOOKUP rule)
  │   │   └─> GLRuleImpl.evaluate()
  │   │       └─> GLResolverService.resolveGLCode()
  │   │           └─> GLResolverServiceImpl (transaction app)
  │   │               └─> GlRuleResolver.resolve() (tree-based)
  │   │                   └─> Returns GL code (e.g., "GL002")
  │   └─> Returns GL code
  └─> Store transaction with GL code
```

## Changes Made

### 1. Rule Engine (quarkus-rule-engine)

#### RuleType.java
- Added `GL_LOOKUP` to enum

#### GLRuleContext.java (NEW)
- 6 private fields: financialOperationType, productType, productCode, paymentType, currency, balanceType
- Getters/setters for all fields
- Implements `RuleDefinitionRenderable` for compact JSON output

#### GLRuleImpl.java (NEW)
- Annotated with `@RuleTypeQualifier(RuleType.GL_LOOKUP)`
- Delegates to `GLResolverService.resolveGLCode()` (6 string parameters)
- Returns GL code as String

#### GLResolverService.java (NEW)
- Interface contract: `String resolveGLCode(String financialOp, String prodType, ...)`
- Must be implemented by consuming apps (e.g., quarkus-transaction)

#### RuleResource.java
- Added `GL_LOOKUP` case in `evaluateFromJson()` switch
- Created `buildGLRuleContext()` helper method
- Added `safeGet()` utility for null-safe map extraction

#### RuleEngine.java
- Already supports GL_LOOKUP via `RuleDefinitionRenderable` interface
- `buildRuleDefinitionJson()` delegates to context's `renderDefinition()`

### 2. Transaction App (quarkus-transaction)

#### GLResolverService.java (NEW)
- Copy of interface from rule-engine (same package)
- Required for compilation

#### GLResolverServiceImpl.java (NEW)
- Implements `GLResolverService` interface
- Wraps existing `GlRuleResolver`
- Converts 6 string parameters → `GlRuleRequest` object
- Delegates to tree-based resolver

#### GLRuleService.java (NEW)
- CDI-based service for transaction app to use
- `resolveGLCode()` - Gets GL code via rule engine
- `getGLRuleDefinition()` - Gets compact JSON for storage
- Uses `RuleEngine`, `RuleTypeQualifierLiteral`, and `GLRuleContext`

#### Transaction.java
- Added 6 GL lookup fields:
  - `financialOperationType`
  - `productType`
  - `productCode`
  - `currency`
  - `balanceType`
- Added `glCode` field (stores resolved GL code)
- Added getters/setters for all new fields

#### TransactionResource.java
- Updated `TransactionRequest` inner class with 6 GL attributes
- Injected `GLRuleService`
- Modified `createTransaction()` to:
  1. Call `glRuleService.resolveGLCode()` with 6 attributes
  2. Store GL attributes in transaction entity
  3. Store resolved GL code in `glCode` field

## Usage Example

### Request
```json
POST /transactions
{
  "accountId": 12345,
  "paymentType": "CREDIT",
  "amount": 1000.00,
  "transactionDate": "2025-10-15",
  "financialOperationType": "TRANSFER",
  "productType": "SAVINGS",
  "productCode": "4200",
  "currency": "USD",
  "balanceType": "AVAILABLE"
}
```

### Processing
1. Transaction app extracts 6 GL attributes
2. Calls `GLRuleService.resolveGLCode(...)` 
3. Rule engine selects `GL_LOOKUP` rule via CDI
4. `GLRuleImpl` delegates to `GLResolverService`
5. `GLResolverServiceImpl` converts to `GlRuleRequest`
6. `GlRuleResolver` performs tree-based lookup
7. Returns best-match GL code (e.g., "GL002")
8. Transaction stored with all attributes + resolved GL code

### Response
```json
{
  "transactionId": 1,
  "accountId": 12345,
  "paymentType": "CREDIT",
  "amount": 1000.00,
  "transactionDate": "2025-10-15",
  "financialOperationType": "TRANSFER",
  "productType": "SAVINGS",
  "productCode": "4200",
  "currency": "USD",
  "balanceType": "AVAILABLE",
  "glCode": "GL002"
}
```

## GL Resolution Algorithm

The tree-based resolver in `GlRuleResolver` uses:
- **6-level tree**: financialOperationType → productType → productCode → paymentType → currency → balanceType
- **Specificity matching**: Count of non-null attributes (higher wins)
- **Wildcard support**: NULL columns = match any value
- **DFS traversal**: Explores exact match + wildcard paths
- **Early exit**: Stops at max specificity (6)
- **Tie-break**: Lower rule ID wins

See `GL_RESOLUTION_README.md` for detailed algorithm documentation.

## Testing

### Test Scenarios
1. **Exact match**: All 6 attributes match → Highest specificity rule
2. **Partial match**: Some NULL attributes → Lower specificity rule
3. **Wildcard match**: Rule with NULL columns matches multiple requests
4. **Suspense fallback**: No match found → Returns "SUSPENCE"

### Example Test Cases
- productCode=4000 → GL001
- productCode=4200 → GL002  
- productCode=null → GL002 (wildcard match)
- All NULL → SUSPENCE

## Database Schema

### GL_RULE Table (existing)
```sql
CREATE TABLE gl_rule (
    id BIGSERIAL PRIMARY KEY,
    financial_operation_type VARCHAR(50),
    product_type VARCHAR(50),
    product_code VARCHAR(50),
    payment_type VARCHAR(50),
    currency VARCHAR(10),
    balance_type VARCHAR(50),
    gl_code VARCHAR(20) NOT NULL
);
```

### TRANSACTIONS Table (updated)
```sql
ALTER TABLE transactions ADD COLUMN financial_operation_type VARCHAR(50);
ALTER TABLE transactions ADD COLUMN product_type VARCHAR(50);
ALTER TABLE transactions ADD COLUMN product_code VARCHAR(50);
ALTER TABLE transactions ADD COLUMN currency VARCHAR(10);
ALTER TABLE transactions ADD COLUMN balance_type VARCHAR(50);
ALTER TABLE transactions ADD COLUMN gl_code VARCHAR(20);
```

## Benefits

1. **Consistent API**: GL resolution uses same rule engine pattern as DATE/BOOLEAN rules
2. **Separation of Concerns**: GL data stays in transaction app, rule engine provides abstraction
3. **Reusability**: GLResolverService can be used by other apps
4. **Maintainability**: Single tree resolver implementation
5. **Auditability**: GL attributes + resolved code stored in transaction record
6. **Flexibility**: Easy to add new GL rules via database inserts

## Future Enhancements

1. **Caching**: Add caching layer for frequently accessed GL rules
2. **Rule Definition Storage**: Store GL rule definition JSON in transactions (like AccountRule)
3. **REST API Support**: Enable GL resolution via RuleResource REST endpoint
4. **Validation**: Add validation for GL attribute values
5. **Monitoring**: Track GL resolution performance and suspense rate
6. **Admin UI**: Web interface for managing GL rules

## Related Documentation

- `GL_RESOLUTION_README.md` - Detailed GL resolution algorithm documentation
- `gl_rules_init.sql` - Sample GL rule data
- Rule engine pattern: DATE/BOOLEAN rule implementations

---

**Last Updated**: October 15, 2025
**Integration Status**: ✅ Complete
