# Rule Engine JSON Format Guide

## Overview

This guide documents the unified JSON format for all rule types in the rule engine. The format uses a hierarchical structure to clearly separate execution patterns from evaluation logic.

## Format Structure

All rules follow this top-level structure:

```json
{
  "type": "rule | ruleSet | decisionTree",
  "ruleType": "BOOLEAN | DATE_PERIOD | GL_LOOKUP",
  "name": "ruleName",
  "returnType": "boolean | date | string | number",
  "definition": {
    // Type-specific content
  }
}
```

### Top-Level Fields

| Field | Required | Description | Values |
|-------|----------|-------------|---------|
| `type` | Yes | Execution pattern | `"rule"`, `"ruleSet"`, `"decisionTree"` |
| `ruleType` | Yes | Evaluation logic type | `"BOOLEAN"`, `"DATE_PERIOD"`, `"GL_LOOKUP"` |
| `name` | No | Rule identifier | Any string |
| `returnType` | Yes | Expected return type | `"boolean"`, `"date"`, `"string"`, `"number"` |
| `definition` | Yes | Type-specific configuration | Object (varies by ruleType) |

---

## 1. BOOLEAN Rules

Evaluates field-based conditions with logical operators.

### JSON Format

```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "name": "age_verification_rule",
  "returnType": "boolean",
  "definition": {
    "logic": "AND",
    "conditions": [
      {
        "field": "age",
        "operator": ">=",
        "value": 18,
        "valueType": "number"
      },
      {
        "field": "country",
        "operator": "==",
        "value": "USA",
        "valueType": "string"
      }
    ]
  }
}
```

### Definition Fields

| Field | Type | Description |
|-------|------|-------------|
| `logic` | String | Logical operator: `"AND"` or `"OR"` |
| `conditions` | Array | List of condition objects |

### Condition Object

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `field` | String | Field name to evaluate | `"age"`, `"balance"` |
| `operator` | String | Comparison operator | `">"`, `"<"`, `">="`, `"<="`, `"=="`, `"!="` |
| `value` | Any | Value to compare against | `18`, `"USA"`, `true` |
| `valueType` | String | Type of value | `"number"`, `"string"`, `"boolean"` |

### Supported Operators

- **Numeric**: `>`, `<`, `>=`, `<=`, `==`, `!=`
- **String**: `==`, `!=`
- **Boolean**: `==`, `!=`

### Examples

#### Single Condition
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "returnType": "boolean",
  "definition": {
    "logic": "AND",
    "conditions": [
      {
        "field": "balance",
        "operator": ">",
        "value": 1000,
        "valueType": "number"
      }
    ]
  }
}
```

#### Multiple Conditions with OR
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "returnType": "boolean",
  "definition": {
    "logic": "OR",
    "conditions": [
      {
        "field": "status",
        "operator": "==",
        "value": "ACTIVE",
        "valueType": "string"
      },
      {
        "field": "status",
        "operator": "==",
        "value": "PENDING",
        "valueType": "string"
      }
    ]
  }
}
```

---

## 2. DATE_PERIOD Rules

Calculates dates by applying period operations to a base date.

### JSON Format

```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "name": "maturity_date_calculation",
  "returnType": "date",
  "definition": {
    "baseDate": "accountOpeningDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "YEARS",
        "durationValue": 2
      },
      {
        "operation": "SUBTRACT",
        "durationType": "DAYS",
        "durationValue": 1
      }
    ]
  }
}
```

### Definition Fields

| Field | Type | Description |
|-------|------|-------------|
| `baseDate` | String | Field name containing the base date |
| `operations` | Array | List of date operations to apply |

### Operation Object

| Field | Type | Description | Values |
|-------|------|-------------|--------|
| `operation` | String | Operation type | `"ADD"`, `"SUBTRACT"` |
| `durationType` | String | Time unit | `"YEARS"`, `"MONTHS"`, `"WEEKS"`, `"DAYS"` |
| `durationValue` | Number | Duration amount | Positive integer |

### Examples

#### Term Deposit Maturity (2 years from opening)
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "returnType": "date",
  "definition": {
    "baseDate": "accountOpeningDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "YEARS",
        "durationValue": 2
      }
    ]
  }
}
```

#### Contract End Date (1 year minus 1 day)
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "returnType": "date",
  "definition": {
    "baseDate": "startDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "YEARS",
        "durationValue": 1
      },
      {
        "operation": "SUBTRACT",
        "durationType": "DAYS",
        "durationValue": 1
      }
    ]
  }
}
```

#### Grace Period (30 days from due date)
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "returnType": "date",
  "definition": {
    "baseDate": "dueDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "DAYS",
        "durationValue": 30
      }
    ]
  }
}
```

---

## 3. GL_LOOKUP Rules

Resolves GL codes based on transaction attributes.

### JSON Format

```json
{
  "type": "rule",
  "ruleType": "GL_LOOKUP",
  "name": "interest_gl_code_rule",
  "returnType": "string",
  "definition": {
    "financialOperationType": "INTEREST_CREDIT",
    "productType": "TERM_DEPOSIT",
    "productCode": "TD001",
    "paymentType": "CASH",
    "currency": "USD",
    "balanceType": "PRINCIPAL"
  }
}
```

### Definition Fields

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `financialOperationType` | String | Type of financial operation | `"INTEREST_CREDIT"`, `"FEE_DEBIT"` |
| `productType` | String | Product category | `"TERM_DEPOSIT"`, `"SAVINGS"` |
| `productCode` | String | Specific product code | `"TD001"`, `"SAV-BASIC"` |
| `paymentType` | String | Payment method | `"CASH"`, `"TRANSFER"` |
| `currency` | String | Currency code | `"USD"`, `"EUR"` |
| `balanceType` | String | Balance category | `"PRINCIPAL"`, `"INTEREST"` |

### Examples

#### Interest Credit GL Code
```json
{
  "type": "rule",
  "ruleType": "GL_LOOKUP",
  "returnType": "string",
  "definition": {
    "financialOperationType": "INTEREST_CREDIT",
    "productType": "TERM_DEPOSIT",
    "productCode": "TD001",
    "paymentType": null,
    "currency": "USD",
    "balanceType": "INTEREST"
  }
}
```

#### Fee Debit GL Code
```json
{
  "type": "rule",
  "ruleType": "GL_LOOKUP",
  "returnType": "string",
  "definition": {
    "financialOperationType": "FEE_DEBIT",
    "productType": "SAVINGS",
    "productCode": "SAV-BASIC",
    "paymentType": "CASH",
    "currency": "USD",
    "balanceType": null
  }
}
```

---

## Runtime Evaluation

### Context with Field Values

When evaluating rules, provide field values through the context:

#### BOOLEAN Rule Evaluation
```java
BooleanRuleContext context = new BooleanRuleContext();
context.setFieldValues(Map.of(
    "age", 25,
    "country", "USA"
));

Boolean result = booleanRule.evaluateByName("age_verification_rule", context);
```

#### DATE_PERIOD Rule Evaluation
```java
DatePeriodContext context = new DatePeriodContext();
context.setFieldValues(Map.of(
    "accountOpeningDate", LocalDate.of(2024, 1, 1)
));

// Optional: Override operations at runtime
context.setOperations(List.of(
    new DateOperation("ADD", "YEARS", 3)  // Customer override: 3 years instead of 2
));

LocalDate maturityDate = datePeriodRule.evaluateByName("maturity_date_calculation", context);
```

#### GL_LOOKUP Rule Evaluation
```java
GLRuleContext context = new GLRuleContext();
context.setFinancialOperationType("INTEREST_CREDIT");
context.setProductType("TERM_DEPOSIT");
context.setCurrency("USD");

String glCode = glRule.evaluateByName("interest_gl_code_rule", context);
```

---

## Migration from Old Format

### Old BOOLEAN Format
```json
{
  "type": "BOOLEAN",
  "logicalOperator": "OR",
  "rules": [
    {
      "operator": ">",
      "left": "10",
      "right": "5"
    }
  ]
}
```

### New BOOLEAN Format
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "returnType": "boolean",
  "definition": {
    "logic": "OR",
    "conditions": [
      {
        "field": "amount",
        "operator": ">",
        "value": 5,
        "valueType": "number"
      }
    ]
  }
}
```

### Key Changes
1. Added `"type": "rule"` for execution pattern
2. Renamed `"type"` → `"ruleType"` for evaluation logic
3. Added explicit `"returnType"`
4. Wrapped content in `"definition"` object
5. Changed `"logicalOperator"` → `"logic"`
6. Changed `"rules"` → `"conditions"`
7. Replaced `"left"`/`"right"` with field-based `"field"`/`"value"`

---

## 4. RuleSet - Multiple Related Rules

RuleSets allow you to evaluate multiple rules and aggregate their results. They support both homogeneous (same return type) and heterogeneous (mixed return types) scenarios.

### 4.1 Homogeneous RuleSet (Boolean)

Evaluates multiple boolean rules and aggregates results with AND/OR logic.

#### JSON Format

```json
{
  "type": "ruleSet",
  "name": "LoanEligibility",
  "returnType": "boolean",
  "logic": "AND",
  "rules": [
    { "ref": "CheckAge" },
    { "ref": "CheckCreditScore" },
    { "ref": "CheckEmploymentStatus" }
  ]
}
```

#### Fields

| Field | Type | Required | Description | Values |
|-------|------|----------|-------------|--------|
| `type` | String | Yes | Execution type | `"ruleSet"` |
| `name` | String | Yes | RuleSet identifier | Any string |
| `returnType` | String | Yes | Expected return type | `"boolean"`, `"string"`, `"date"`, `"context"` |
| `logic` | String | Yes* | Aggregation logic | `"AND"`, `"OR"`, `"none"` |
| `rules` | Array | Yes | Rule references | Array of RuleReference objects |

*Required for homogeneous ruleSets, use `"none"` for heterogeneous

#### Rule Reference Object

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `ref` | String | Yes | Name of the rule to evaluate |
| `params` | Object | No | Optional parameters to override rule behavior |

#### Examples

**Loan Eligibility (AND Logic)**
```json
{
  "type": "ruleSet",
  "name": "LoanEligibility",
  "returnType": "boolean",
  "logic": "AND",
  "rules": [
    { "ref": "CheckAge" },
    { "ref": "CheckCreditScore" },
    { "ref": "CheckIncome" }
  ]
}
```

**Premium Customer Check (OR Logic)**
```json
{
  "type": "ruleSet",
  "name": "PremiumCustomerCheck",
  "returnType": "boolean",
  "logic": "OR",
  "rules": [
    { "ref": "HighBalanceCustomer" },
    { "ref": "LongTermCustomer" },
    { "ref": "GoldCardHolder" }
  ]
}
```

**Rules with Parameters**
```json
{
  "type": "ruleSet",
  "name": "AccountValidation",
  "returnType": "boolean",
  "logic": "AND",
  "rules": [
    { 
      "ref": "MinimumBalance",
      "params": {
        "threshold": 1000
      }
    },
    { 
      "ref": "AccountAge",
      "params": {
        "minimumMonths": 6
      }
    }
  ]
}
```

### 4.2 Heterogeneous RuleSet (Context)

Evaluates multiple rules with different return types and returns all results in a `RuleSetResult` object. Each rule's result is stored in the `results` map with the rule name as the key.

#### JSON Format

```json
{
  "type": "ruleSet",
  "name": "CustomerProfile",
  "returnType": "context",
  "logic": "none",
  "rules": [
    { "ref": "IsCustomerActive" },
    { "ref": "GetLastTransactionDate" },
    { "ref": "GetAccountBalance" },
    { "ref": "GetPreferredGLCode" }
  ]
}
```

#### Return Value

For heterogeneous ruleSets, the evaluation returns a `RuleSetResult` object containing:
- **`results` Map**: Rule name → result mapping for all evaluated rules
- **`returnType`**: Set to `"context"`
- **`ruleSetName`**: Name of the ruleSet

**No aggregated result** - individual results are accessed from the `results` map.

#### Example Result Access

```java
RuleSetResult result = ruleSetImpl.evaluateByName("CustomerProfile", context);

// Access individual results from the results map
Boolean isActive = (Boolean) result.getResult("IsCustomerActive");
LocalDate lastTxnDate = (LocalDate) result.getResult("GetLastTransactionDate");
Double balance = (Double) result.getResult("GetAccountBalance");
String glCode = (String) result.getResult("GetPreferredGLCode");

// Or access all results at once
Map<String, Object> allResults = result.getResults();
// allResults contains:
// {
//   "IsCustomerActive": true,
//   "GetLastTransactionDate": LocalDate.of(2024, 10, 15),
//   "GetAccountBalance": 15000.0,
//   "GetPreferredGLCode": "GL-INT-001"
// }
```

#### Mixed Business Logic Example

```json
{
  "type": "ruleSet",
  "name": "TransactionProcessing",
  "returnType": "context",
  "logic": "none",
  "rules": [
    { "ref": "CalculateMaturityDate" },
    { "ref": "DetermineInterestGLCode" },
    { "ref": "CheckOverdraftEligibility" },
    { "ref": "CalculatePenaltyAmount" }
  ]
}
```

### 4.3 Runtime Evaluation

#### Homogeneous RuleSet (Boolean)

```java
// Create context
RuleSetContext context = new RuleSetContext();
context.setName("LoanEligibility");

// Add shared field values (available to all rules)
context.addSharedFieldValue("age", 30);
context.addSharedFieldValue("creditScore", 720);
context.addSharedFieldValue("income", 80000);

// Evaluate
RuleSetResult result = ruleSetImpl.evaluateByName("LoanEligibility", context);

// Get aggregated result (AND/OR logic applied)
Boolean isEligible = (Boolean) result.getAggregatedResult();

// Get individual rule results (also stored in results map)
Boolean ageCheck = (Boolean) result.getResult("CheckAge");
Boolean creditCheck = (Boolean) result.getResult("CheckCreditScore");
Boolean incomeCheck = (Boolean) result.getResult("CheckIncome");

// Or get all results
Map<String, Object> allResults = result.getResults();
// allResults = {
//   "CheckAge": true,
//   "CheckCreditScore": true,
//   "CheckIncome": true
// }
```

**Key Point**: For homogeneous ruleSets, you get BOTH:
- `aggregatedResult` - The final AND/OR result
- `results` map - Individual results for each rule

#### Heterogeneous RuleSet (Context)

```java
// Create context
RuleSetContext context = new RuleSetContext();
context.setName("CustomerProfile");

// Add shared field values
context.addSharedFieldValue("customerId", "C12345");
context.addSharedFieldValue("accountOpeningDate", LocalDate.of(2022, 1, 15));

// Add rule-specific values (only for specific rules)
context.addRuleSpecificValue("GetAccountBalance", "accountType", "SAVINGS");
context.addRuleSpecificValue("GetPreferredGLCode", "productType", "TERM_DEPOSIT");

// Evaluate
RuleSetResult result = ruleSetImpl.evaluateByName("CustomerProfile", context);

// NO aggregatedResult for heterogeneous - only individual results
// Access results by rule name
Boolean isActive = (Boolean) result.getResult("IsCustomerActive");
LocalDate lastTxn = (LocalDate) result.getResult("GetLastTransactionDate");
Double balance = (Double) result.getResult("GetAccountBalance");
String glCode = (String) result.getResult("GetPreferredGLCode");

// Or get all results at once
Map<String, Object> allResults = result.getResults();
// allResults = {
//   "IsCustomerActive": true,
//   "GetLastTransactionDate": LocalDate.of(2024, 10, 15),
//   "GetAccountBalance": 15000.0,
//   "GetPreferredGLCode": "GL-INT-TD-USD"
// }
```

**Key Point**: For heterogeneous ruleSets, you ONLY get:
- `results` map - Individual results for each rule (different types)
- NO `aggregatedResult` (since types are mixed)

#### Comparison: Homogeneous vs Heterogeneous

| Feature | Homogeneous | Heterogeneous |
|---------|-------------|---------------|
| **Return Types** | All rules return same type | Rules return different types |
| **Logic** | `"AND"` or `"OR"` | `"none"` |
| **returnType** | `"boolean"`, `"string"`, `"date"`, `"number"` | `"context"` |
| **Aggregated Result** | ✅ Available via `getAggregatedResult()` | ❌ Not available |
| **Individual Results** | ✅ Available via `getResults()` map | ✅ Available via `getResults()` map |
| **Short-circuit** | ✅ Yes (AND/OR optimization) | ❌ No (all rules evaluated) |
| **Use Case** | Multi-criteria validation | Data collection |

**Example Output:**

```java
// Homogeneous result
RuleSetResult homogeneous = ...;
homogeneous.getAggregatedResult();  // true (all passed)
homogeneous.getResults();           // {"Rule1": true, "Rule2": true, "Rule3": true}

// Heterogeneous result
RuleSetResult heterogeneous = ...;
heterogeneous.getAggregatedResult();  // null (not applicable)
heterogeneous.getResults();           // {"Rule1": true, "Rule2": LocalDate, "Rule3": "GL-001"}
```

#### Override Rules at Runtime

```java
// Create context and override rules
RuleSetContext context = new RuleSetContext();
context.setName("LoanEligibility");

// Override: Use different rules than defined in repository
context.addRule("CustomAgeCheck");
context.addRule("AlternativeCreditCheck");

// Add field values
context.addSharedFieldValue("age", 25);

// Evaluate with overridden rules
RuleSetResult result = ruleSetImpl.evaluateByName("LoanEligibility", context);
```

### 4.4 Short-Circuit Evaluation

For boolean ruleSets with AND/OR logic, evaluation short-circuits:

**AND Logic**: Stops at first `false` result
```json
{
  "type": "ruleSet",
  "logic": "AND",
  "rules": [
    { "ref": "Rule1" },  // Returns true
    { "ref": "Rule2" },  // Returns false → STOP
    { "ref": "Rule3" }   // Not evaluated
  ]
}
```

**OR Logic**: Stops at first `true` result
```json
{
  "type": "ruleSet",
  "logic": "OR",
  "rules": [
    { "ref": "Rule1" },  // Returns false
    { "ref": "Rule2" },  // Returns true → STOP
    { "ref": "Rule3" }   // Not evaluated
  ]
}
```

### 4.5 Nested RuleSets

RuleSets can reference other ruleSets (future enhancement):

```json
{
  "type": "ruleSet",
  "name": "CompleteCustomerValidation",
  "returnType": "boolean",
  "logic": "AND",
  "rules": [
    { "ref": "BasicEligibilityRuleSet" },
    { "ref": "AdvancedRiskRuleSet" },
    { "ref": "ComplianceCheckRuleSet" }
  ]
}
```

---

## Best Practices

### 1. Field Naming
- Use camelCase for field names: `accountOpeningDate`, `balance`
- Be consistent across rules
- Document available fields for each rule type

### 2. Value Types
- Always specify `valueType` in BOOLEAN conditions
- Use correct types: `"number"`, `"string"`, `"boolean"`
- Ensure values match their declared types

### 3. Date Operations
- Use explicit `"ADD"` and `"SUBTRACT"` operations
- Always use positive `durationValue`
- Chain operations for complex calculations

### 4. GL Lookup
- Use `null` for optional fields not needed for resolution
- Ensure field values match GL mapping table structure
- Document GL code hierarchy and specificity rules

### 5. Runtime Override
- Provide only changed values in runtime context
- Product defaults will be merged with runtime values
- For DATE_PERIOD, custom operations fully replace product operations

### 6. RuleSet Design
- **Homogeneous RuleSets**: Use when all rules return same type and need aggregation
- **Heterogeneous RuleSets**: Use when collecting multiple different values
- **Shared Field Values**: Put common data in `sharedFieldValues`
- **Rule-Specific Values**: Use `ruleSpecificValues` for data needed by only one rule
- **Short-Circuit Optimization**: Order rules in AND/OR sets for early exit
  - AND: Put most likely to fail rules first
  - OR: Put most likely to succeed rules first
- **Rule Naming**: Use descriptive names that indicate rule purpose
- **Parameters**: Use `params` in rule references for configurable thresholds

---

## Return Types

| Return Type | Java Type | Description |
|-------------|-----------|-------------|
| `boolean` | `Boolean` | True/false value |
| `date` | `LocalDate` | Date without time |
| `string` | `String` | Text value |
| `number` | `Number` | Numeric value (Integer, Long, Double, etc.) |

---

## Error Handling

### Common Errors

1. **Missing Field**: Field referenced in condition but not provided in context
   - Error: `IllegalArgumentException: Field not found: fieldName`

2. **Type Mismatch**: Value type doesn't match declared valueType
   - Error: `ClassCastException` or comparison failure

3. **Invalid Operator**: Unsupported operator for value type
   - Error: `IllegalArgumentException: Unsupported operator`

4. **Missing Definition**: Rule JSON doesn't contain definition object
   - Error: `IllegalArgumentException: Rule definition not found`

---

## Version History

- **v2.0** (Current): Unified JSON format with hierarchical structure
- **v1.0** (Deprecated): Legacy format with type-specific structures

