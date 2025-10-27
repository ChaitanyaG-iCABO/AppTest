# Rule-Based Design - Field Condition Model

## Overview

The rule engine has been redesigned to support **field-based conditions** instead of the previous left/right value model. This new design is more flexible, intuitive, and aligns with industry-standard rule engine patterns.

---

## Design Comparison

### ❌ Old Design (Limited)

```json
{
  "type": "BOOLEAN",
  "logicalOperator": "OR",
  "rules": [
    { "operator": ">", "left": "10", "right": "5" },
    { "operator": "<", "left": "10", "right": "5" }
  ]
}
```

**Problems:**
- ❌ Uses literal `left` and `right` values only
- ❌ Cannot reference fields from runtime context
- ❌ Hard to express real-world business rules
- ❌ No type safety for different value types
- ❌ Not business-friendly or readable

### ✅ New Design (Flexible & Powerful)

```json
{
  "type": "rule",
  "name": "CheckCustomerEligibility",
  "returnType": "boolean",
  "logic": "AND",
  "conditions": [
    {
      "field": "age",
      "operator": ">=",
      "value": 18,
      "valueType": "number"
    },
    {
      "field": "creditScore",
      "operator": ">=",
      "value": 700,
      "valueType": "number"
    },
    {
      "field": "isActive",
      "operator": "==",
      "value": true,
      "valueType": "boolean"
    }
  ]
}
```

**Benefits:**
- ✅ Field-based: References actual properties from context
- ✅ Type-safe: Supports `number`, `string`, `boolean` types
- ✅ Readable: Business users can understand the rules
- ✅ Flexible: Easy to add/remove/modify conditions
- ✅ Expressive: Can model complex business logic

---

## Core Components

### 1. **Condition Class**

Represents a single condition in a rule.

```java
public class Condition {
    public String field;        // Field name from context (e.g., "age")
    public String operator;     // Comparison operator (e.g., ">=")
    public Object value;        // Expected value (e.g., 18)
    public String valueType;    // Type: "number", "string", "boolean"
}
```

**Example:**
```java
Condition condition = new Condition();
condition.setField("age");
condition.setOperator(">=");
condition.setValue(18);
condition.setValueType("number");
```

### 2. **BooleanRuleContext** (Updated)

Contains conditions and runtime field values.

```java
public class BooleanRuleContext extends RuleContext {
    private List<Condition> conditions;           // List of conditions to evaluate
    private String logic;                         // "AND" or "OR"
    private Map<String, Object> fieldValues;      // Runtime field values
}
```

**Key Methods:**
- `setConditions(List<Condition>)` - Set the conditions to evaluate
- `setLogic(String)` - Set "AND" or "OR" logic
- `setFieldValue(String, Object)` - Set a runtime field value
- `getFieldValue(String)` - Get a field value

### 3. **BooleanRuleImpl** (Updated)

Evaluates rules using the new condition-based model.

**Key Features:**
- ✅ Extracts field values from context
- ✅ Compares against condition values
- ✅ Supports multiple value types
- ✅ Handles AND/OR logic operators
- ✅ Type-safe comparisons

---

## Supported Value Types

### 1. **Number (number)**

Supports all numeric types: `int`, `long`, `double`, `float`

**Supported Operators:**
- `>` - Greater than
- `<` - Less than
- `>=` - Greater than or equal
- `<=` - Less than or equal
- `==` - Equal
- `!=` - Not equal

**Example:**
```json
{
  "field": "age",
  "operator": ">=",
  "value": 18,
  "valueType": "number"
}
```

### 2. **String (string)**

Supports text/string comparisons

**Supported Operators:**
- `==` - Equal (case-sensitive)
- `!=` - Not equal

**Example:**
```json
{
  "field": "country",
  "operator": "==",
  "value": "USA",
  "valueType": "string"
}
```

### 3. **Boolean (boolean)**

Supports true/false comparisons

**Supported Operators:**
- `==` - Equal
- `!=` - Not equal

**Example:**
```json
{
  "field": "isActive",
  "operator": "==",
  "value": true,
  "valueType": "boolean"
}
```

---

## Logic Operators

### AND Logic

**All** conditions must be true for the rule to pass.

```json
{
  "logic": "AND",
  "conditions": [
    {"field": "age", "operator": ">=", "value": 18, "valueType": "number"},
    {"field": "creditScore", "operator": ">=", "value": 700, "valueType": "number"}
  ]
}
```

**Result:** Returns `true` only if BOTH age >= 18 AND creditScore >= 700

### OR Logic

**Any** condition must be true for the rule to pass.

```json
{
  "logic": "OR",
  "conditions": [
    {"field": "isPremium", "operator": "==", "value": true, "valueType": "boolean"},
    {"field": "loyaltyPoints", "operator": ">=", "value": 1000, "valueType": "number"}
  ]
}
```

**Result:** Returns `true` if EITHER isPremium is true OR loyaltyPoints >= 1000

---

## Usage Examples

### Example 1: Simple Age Check

**Rule JSON:**
```json
{
  "type": "rule",
  "name": "CheckAge",
  "returnType": "boolean",
  "logic": "AND",
  "conditions": [
    {
      "field": "age",
      "operator": ">=",
      "value": 18,
      "valueType": "number"
    }
  ]
}
```

**Java Code:**
```java
// Create context
BooleanRuleContext context = new BooleanRuleContext();

// Set conditions
Condition ageCondition = new Condition("age", ">=", 18, "number");
context.setConditions(Arrays.asList(ageCondition));
context.setLogic("AND");

// Set runtime field value
context.setFieldValue("age", 25);

// Evaluate
Boolean result = booleanRule.evaluate(context);
// result = true (because 25 >= 18)
```

### Example 2: Customer Eligibility (Multiple Conditions)

**Rule JSON:**
```json
{
  "type": "rule",
  "name": "CheckCustomerEligibility",
  "returnType": "boolean",
  "logic": "AND",
  "conditions": [
    {
      "field": "age",
      "operator": ">=",
      "value": 18,
      "valueType": "number"
    },
    {
      "field": "creditScore",
      "operator": ">=",
      "value": 700,
      "valueType": "number"
    },
    {
      "field": "isActive",
      "operator": "==",
      "value": true,
      "valueType": "boolean"
    }
  ]
}
```

**Java Code:**
```java
// Create context
BooleanRuleContext context = new BooleanRuleContext();

// Set conditions
List<Condition> conditions = Arrays.asList(
    new Condition("age", ">=", 18, "number"),
    new Condition("creditScore", ">=", 700, "number"),
    new Condition("isActive", "==", true, "boolean")
);
context.setConditions(conditions);
context.setLogic("AND");

// Set runtime field values
context.setFieldValue("age", 25);
context.setFieldValue("creditScore", 750);
context.setFieldValue("isActive", true);

// Evaluate
Boolean result = booleanRule.evaluate(context);
// result = true (all conditions pass)
```

### Example 3: Premium Member Check (OR Logic)

**Rule JSON:**
```json
{
  "type": "rule",
  "name": "IsPremiumMember",
  "returnType": "boolean",
  "logic": "OR",
  "conditions": [
    {
      "field": "isPremium",
      "operator": "==",
      "value": true,
      "valueType": "boolean"
    },
    {
      "field": "loyaltyPoints",
      "operator": ">=",
      "value": 1000,
      "valueType": "number"
    }
  ]
}
```

**Java Code:**
```java
// Create context
BooleanRuleContext context = new BooleanRuleContext();

// Set conditions
List<Condition> conditions = Arrays.asList(
    new Condition("isPremium", "==", true, "boolean"),
    new Condition("loyaltyPoints", ">=", 1000, "number")
);
context.setConditions(conditions);
context.setLogic("OR");

// Set runtime field values
context.setFieldValue("isPremium", false);
context.setFieldValue("loyaltyPoints", 1500);

// Evaluate
Boolean result = booleanRule.evaluate(context);
// result = true (because loyaltyPoints >= 1000, even though isPremium is false)
```

---

## API Methods

### BooleanRuleImpl

#### 1. `evaluate(BooleanRuleContext context)`

Evaluates the rule with provided context and field values.

**Parameters:**
- `context` - Contains conditions and field values

**Returns:**
- `Boolean` - Result of the evaluation

**Example:**
```java
Boolean result = rule.evaluate(context);
```

#### 2. `evaluateByName(String ruleName, BooleanRuleContext runtimeContext)`

Fetches a rule from the repository and evaluates it.

**Parameters:**
- `ruleName` - Name/ID of the rule to fetch
- `runtimeContext` - Optional runtime context with field values

**Returns:**
- `Boolean` - Result of the evaluation

**Example:**
```java
BooleanRuleContext runtimeContext = new BooleanRuleContext();
runtimeContext.setFieldValue("age", 25);
runtimeContext.setFieldValue("creditScore", 750);

Boolean result = rule.evaluateByName("CheckEligibility", runtimeContext);
```

#### 3. `prepareRuleJson(BooleanRuleContext context)`

Converts a context to JSON format for storage.

**Parameters:**
- `context` - Context with conditions

**Returns:**
- `String` - JSON representation

**Example:**
```java
String ruleJson = rule.prepareRuleJson(context);
```

---

## Migration Guide

### Old Code (Before)

```java
BooleanRuleContext context = new BooleanRuleContext();
context.setOperators(Arrays.asList(">", "=="));
context.setLeftValues(Arrays.asList(10, 20));
context.setRightValues(Arrays.asList(5, 20));
context.setLogicalOperator("AND");
```

### New Code (After)

```java
BooleanRuleContext context = new BooleanRuleContext();

// Define conditions
List<Condition> conditions = Arrays.asList(
    new Condition("value1", ">", 5, "number"),
    new Condition("value2", "==", 20, "number")
);
context.setConditions(conditions);
context.setLogic("AND");

// Set runtime field values
context.setFieldValue("value1", 10);
context.setFieldValue("value2", 20);
```

---

## Best Practices

1. **Always specify valueType** - This ensures proper type conversion and comparison
2. **Use meaningful field names** - Makes rules self-documenting
3. **Default to AND logic** - More restrictive and safer for business rules
4. **Validate field values** - Ensure all required fields are present before evaluation
5. **Use descriptive rule names** - E.g., "CheckCustomerEligibility" instead of "Rule1"

---

## Future Enhancements

### Phase 2: Rule Sets (Coming Soon)

Support for multiple related rules:

```json
{
  "type": "ruleSet",
  "name": "LoanApprovalRules",
  "rules": [
    {"name": "CheckAge", "...": "..."},
    {"name": "CheckCreditScore", "...": "..."},
    {"name": "CheckIncome", "...": "..."}
  ]
}
```

### Phase 3: Decision Trees (Coming Soon)

Support for hierarchical decision-making:

```json
{
  "type": "decisionTree",
  "name": "LoanAmountDecision",
  "nodes": [
    {
      "condition": {"field": "creditScore", "operator": ">=", "value": 750},
      "trueNode": "HighAmount",
      "falseNode": "CheckIncome"
    }
  ]
}
```

---

## Summary

The new **field-based condition model** provides:

✅ **Flexibility** - Reference any field from runtime context  
✅ **Type Safety** - Support for number, string, boolean types  
✅ **Readability** - Business-friendly rule definitions  
✅ **Expressiveness** - Model complex business logic easily  
✅ **Scalability** - Foundation for rule sets and decision trees  

This design aligns with industry standards and provides a solid foundation for building sophisticated business rule engines.
