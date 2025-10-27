# Complete Rule Engine Framework

## Executive Summary

The Complete Rule Engine Framework is a comprehensive, enterprise-grade business rule evaluation system built on Quarkus. It provides four distinct rule evaluation paradigms - **Simple Rules**, **RuleSets**, **Nested RuleSets**, and **Decision Trees** - enabling organizations to model complex business logic ranging from simple validations to sophisticated hierarchical decision-making with multiple strategies and fallback mechanisms.

---

## Table of Contents

### Part I: Theoretical Foundation
1. [What is a Rule Engine?](#what-is-a-rule-engine)
2. [Rule Engine Components Overview](#rule-engine-components-overview)
3. [Rule Types and When to Use Them](#rule-types-and-when-to-use-them)
4. [Theoretical Concepts](#theoretical-concepts)

### Part II: Component Deep Dive
5. [Simple Rules](#simple-rules)
6. [RuleSets](#rulesets)
7. [Nested RuleSets](#nested-rulesets)
8. [Decision Trees](#decision-trees)

### Part III: Technical Implementation
9. [System Architecture](#system-architecture)
10. [Technical Design Patterns](#technical-design-patterns)
11. [Implementation Examples](#implementation-examples)
12. [API Reference](#api-reference)
13. [Performance & Scalability](#performance--scalability)
14. [Best Practices](#best-practices)

---

# Part I: Theoretical Foundation

## What is a Rule Engine?

A **Rule Engine** is a software component that executes business rules separately from application code. It acts as a configurable decision-making system that evaluates conditions and produces outcomes based on predefined logic.

### Core Principles

1. **Separation of Concerns**: Business logic lives independently from application code
2. **Declarative Programming**: Define "what" should happen, not "how" it should happen
3. **Dynamic Behavior**: Rules can be modified without recompiling or redeploying code
4. **Centralized Logic**: All business rules maintained in a single, auditable location
5. **Reusability**: Same rules can be applied across multiple systems and contexts

### Why Use a Rule Engine?

#### Problem Without Rule Engine:
```java
// Scattered business logic across codebase
public class OrderProcessor {
    public double calculateDiscount(Order order) {
        if (order.getCustomer().isGold() && order.getAmount() > 1000) {
            return order.getAmount() * 0.15;
        } else if (order.getCustomer().isSilver() && order.getAmount() > 500) {
            return order.getAmount() * 0.10;
        } else if (order.isFirstOrder()) {
            return order.getAmount() * 0.05;
        }
        // ... 50+ more conditions
    }
}

public class PricingService {
    public double calculateShipping(Order order) {
        if (order.getCustomer().isGold() && order.getAmount() > 1000) {
            return 0.0; // Free shipping
        }
        // ... duplicate logic
    }
}
```

**Issues:**
- ❌ Logic duplicated in multiple places
- ❌ Hard to maintain (change requires code updates)
- ❌ No audit trail for business decisions
- ❌ Difficult to test business rules independently
- ❌ Business users can't modify rules

#### Solution With Rule Engine:
```java
// Rules stored externally (database/config)
Rule goldCustomerDiscount = new Rule()
    .when("customer.tier == 'GOLD' AND order.amount > 1000")
    .then("discount = 0.15");

Rule silverCustomerDiscount = new Rule()
    .when("customer.tier == 'SILVER' AND order.amount > 500")
    .then("discount = 0.10");

// Application code is simple
RuleContext context = new RuleContext();
context.set("customer", order.getCustomer());
context.set("order", order);

RuleResult result = ruleEngine.evaluate("DISCOUNT_RULES", context);
double discount = result.get("discount");
```

**Benefits:**
- ✅ Centralized rule storage
- ✅ Rules can be updated without deployment
- ✅ Complete audit trail
- ✅ Testable in isolation
- ✅ Business users can manage rules

---

## Rule Engine Components Overview

Our rule engine supports **four fundamental rule types**, each designed for specific use cases:

```
┌─────────────────────────────────────────────────────────────────┐
│                      RULE ENGINE FRAMEWORK                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐  │
│  │  Simple Rules  │  │   Rule Sets    │  │ Nested RuleSets│  │
│  │                │  │                │  │                │  │
│  │ • Single       │  │ • Multiple     │  │ • Hierarchical │  │
│  │   condition    │  │   rules        │  │   grouping     │  │
│  │ • Binary       │  │ • Sequential   │  │ • Conditional  │  │
│  │   outcome      │  │   execution    │  │   evaluation   │  │
│  │ • Fast         │  │ • Aggregation  │  │ • Complex      │  │
│  │                │  │ • Priority     │  │   logic        │  │
│  └────────────────┘  └────────────────┘  └────────────────┘  │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │              Decision Trees                              │  │
│  │                                                          │  │
│  │ • Hierarchical path-based decisions                     │  │
│  │ • Multi-level criteria matching                         │  │
│  │ • EXACT_MATCH and BEST_MATCH strategies                │  │
│  │ • Optimized for complex multi-dimensional lookups      │  │
│  └─────────────────────────────────────────────────────────┘  │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### 1. Simple Rules

**Definition**: A single condition-action pair that evaluates to true or false.

**Characteristics:**
- One condition (or set of AND/OR conditions)
- Binary outcome (pass/fail, true/false)
- Stateless evaluation
- Fast execution

**Example Use Cases:**
- Input validation (age >= 18)
- Eligibility checks (account.balance > minBalance)
- Feature flags (region == 'US' AND experiment.enabled == true)
- Business constraints (quantity <= maxQuantity)

**Visual Model:**
```
┌─────────────┐
│   Context   │ ──► ┌──────────────────┐
│  (Inputs)   │     │  IF condition?   │
└─────────────┘     └────────┬─────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
                  TRUE              FALSE
                    │                 │
                    ▼                 ▼
              ┌─────────┐       ┌─────────┐
              │  PASS   │       │  FAIL   │
              └─────────┘       └─────────┘
```

### 2. RuleSets

**Definition**: A collection of simple rules executed sequentially or in priority order.

**Characteristics:**
- Multiple independent rules
- Each rule can pass/fail independently
- Aggregated results (all pass, any pass, count, etc.)
- Execution strategies (fail-fast, continue-on-error)

**Example Use Cases:**
- Credit scoring (multiple criteria → final score)
- Compliance checks (all regulations must pass)
- Pricing calculations (apply multiple adjustments)
- Risk assessment (multiple risk factors)

**Visual Model:**
```
┌─────────────┐
│   Context   │
└──────┬──────┘
       │
       ▼
┌──────────────────────────────────┐
│         RuleSet Engine           │
├──────────────────────────────────┤
│  Rule 1: Age >= 18      ──► PASS │
│  Rule 2: Credit > 650   ──► PASS │
│  Rule 3: Income > 30K   ──► FAIL │
│  Rule 4: Debt < 40%     ──► PASS │
└──────────────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│    Aggregation Strategy          │
│  • ALL_MUST_PASS: FAIL          │
│  • ANY_CAN_PASS: PASS           │
│  • SCORE: 3/4 = 75%             │
└──────────────────────────────────┘
```

### 3. Nested RuleSets

**Definition**: Hierarchical rule structures where rulesets can contain other rulesets, creating complex conditional logic trees.

**Characteristics:**
- Parent-child ruleset relationships
- Conditional execution (if parent passes, evaluate children)
- Logical operators (AND, OR, AT_LEAST_N)
- Complex business scenarios

**Example Use Cases:**
- Insurance underwriting (multiple tiers of criteria)
- Loan approval (primary checks → detailed checks → special conditions)
- Fraud detection (progressive screening levels)
- Product recommendations (category → subcategory → specific criteria)

**Visual Model:**
```
┌─────────────────────────────────────────────────────────────┐
│                    ROOT RULESET (AND)                       │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────┐              │
│  │   BASIC ELIGIBILITY (ALL_MUST_PASS)     │              │
│  │   • Age >= 18                           │ ──► PASS     │
│  │   • Valid ID                            │              │
│  └─────────────────────────────────────────┘              │
│                   │                                         │
│                   ▼ (IF PASS)                              │
│  ┌─────────────────────────────────────────┐              │
│  │   FINANCIAL CHECKS (OR)                 │              │
│  │   ├─ High Income (>100K)                │              │
│  │   │  • Income > 100K                    │ ──► FAIL     │
│  │   │  • Stable employment > 2 years      │              │
│  │   │                                     │              │
│  │   └─ Alternative Path                   │              │
│  │      • Good credit score (>700)         │ ──► PASS     │
│  │      • Low debt ratio (<30%)            │              │
│  └─────────────────────────────────────────┘              │
│                   │                                         │
│                   ▼ (IF PASS)                              │
│  ┌─────────────────────────────────────────┐              │
│  │   RISK ASSESSMENT (AT_LEAST_2)          │              │
│  │   • No bankruptcy in 5 years            │ ──► PASS     │
│  │   • No delinquencies                    │ ──► PASS     │
│  │   • Positive payment history            │ ──► PASS     │
│  └─────────────────────────────────────────┘              │
│                                                             │
│  FINAL RESULT: APPROVED                                    │
└─────────────────────────────────────────────────────────────┘
```

### 4. Decision Trees

**Definition**: Path-based rule structures where each level represents a decision criterion, forming a hierarchical navigation tree to reach a specific outcome.

**Characteristics:**
- Multi-level hierarchical structure
- Each level is a decision point
- Leaf nodes contain results/values
- Two matching strategies (EXACT, BEST_MATCH)
- Optimized for lookups and mappings

**Example Use Cases:**
- GL account code mapping (product → operation → currency → balance type → GL code)
- Tax bracket calculation (income → filing status → deductions → rate)
- Shipping rate determination (country → region → weight → speed → cost)
- Product categorization (department → category → subcategory → SKU)

**Visual Model:**
```
                        ROOT
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
     PRODUCT_A        PRODUCT_B         PRODUCT_C
        │                 │                 │
   ┌────┴────┐       ┌────┴────┐      ┌────┴────┐
   │         │       │         │      │         │
 TYPE_1   TYPE_2   TYPE_1   TYPE_2  TYPE_1   TYPE_2
   │         │       │         │      │         │
  ┌┴┐       ┌┴┐     ┌┴┐       ┌┴┐    ┌┴┐       ┌┴┐
 USD EUR   USD EUR USD EUR   USD EUR USD EUR   USD EUR
  │   │     │   │   │   │     │   │   │   │     │   │
 [A] [B]   [C] [D] [E] [F]   [G] [H] [I] [J]   [K] [L]

Path Example: PRODUCT_A → TYPE_1 → USD → Result: [A] = "GL_12345"
```

---

## Rule Types and When to Use Them

### Decision Matrix

| Scenario | Simple Rule | RuleSet | Nested RuleSet | Decision Tree |
|----------|-------------|---------|----------------|---------------|
| **Single yes/no decision** | ✅ Best | ❌ | ❌ | ❌ |
| **Multiple independent checks** | ❌ | ✅ Best | ⚠️ Overkill | ❌ |
| **Hierarchical conditions** | ❌ | ❌ | ✅ Best | ⚠️ If path-based |
| **Multi-dimensional lookup** | ❌ | ❌ | ❌ | ✅ Best |
| **Need aggregation/scoring** | ❌ | ✅ Best | ✅ Good | ❌ |
| **Complex AND/OR logic** | ⚠️ Limited | ⚠️ Limited | ✅ Best | ❌ |
| **Fallback/default values** | ❌ | ❌ | ⚠️ Manual | ✅ Best |
| **Frequent rule changes** | ✅ | ✅ | ✅ | ✅ |
| **Performance critical** | ✅ Fastest | ✅ Fast | ⚠️ Medium | ✅ Fast |

### Use Case Examples

#### Use Simple Rules When:
```
✓ "Is the user eligible to vote?" (age >= 18)
✓ "Can the transaction proceed?" (balance >= amount)
✓ "Is the discount applicable?" (isFirstPurchase == true)
✓ "Should we show this feature?" (experiment.enabled && region == 'US')
```

#### Use RuleSets When:
```
✓ Credit card approval (check multiple criteria, calculate score)
✓ Product quality control (multiple inspection points)
✓ Compliance validation (must satisfy all regulations)
✓ Pricing calculation (apply multiple discounts/fees)
```

#### Use Nested RuleSets When:
```
✓ Insurance underwriting (tiered evaluation with conditional paths)
✓ Fraud detection (progressive screening with severity levels)
✓ Loan origination (basic → detailed → special condition checks)
✓ Medical diagnosis (symptoms → category → specific tests)
```

#### Use Decision Trees When:
```
✓ GL account code mapping (5+ dimensional lookup)
✓ Tax calculation (income × status × location → rate)
✓ Shipping cost (country × weight × speed → cost)
✓ Handler routing (product × type × subtype → implementation)
```

---

## Theoretical Concepts

### 1. Rule Evaluation Context

Every rule evaluation requires a **context** - a container holding the input data.

```
┌─────────────────────────────────────┐
│         Evaluation Context          │
├─────────────────────────────────────┤
│  Key-Value Pairs:                   │
│  • customer: CustomerObject         │
│  • order: OrderObject               │
│  • account: AccountObject           │
│  • transaction: TransactionObject   │
│                                     │
│  Metadata:                          │
│  • timestamp: 2025-10-27 10:30:00  │
│  • userId: USR12345                │
│  • sessionId: SES67890             │
└─────────────────────────────────────┘
```

### 2. Rule Execution Lifecycle

```
1. PREPARATION
   ├─ Load rules from storage (DB/cache)
   ├─ Parse rule definitions
   └─ Build evaluation structure

2. EVALUATION
   ├─ Inject context into evaluator
   ├─ Execute rule logic
   ├─ Collect intermediate results
   └─ Apply aggregation/strategy

3. POST-PROCESSING
   ├─ Format results
   ├─ Log audit trail
   └─ Return outcome
```

### 3. Rule Composition Patterns

#### Pattern 1: Sequential Execution
```
Rule 1 → Rule 2 → Rule 3 → Rule 4
         (Each executes independently)
```

#### Pattern 2: Conditional Execution
```
Rule 1 (PASS)
   └─► Rule 2 (PASS)
          └─► Rule 3 (FAIL)
                 └─► STOP

(Fail-fast: stop on first failure)
```

#### Pattern 3: Hierarchical Execution
```
Parent Rule (PASS)
   ├─► Child Rule A (PASS)
   │      ├─► Grandchild A1 (PASS)
   │      └─► Grandchild A2 (FAIL)
   └─► Child Rule B (FAIL)
          └─► Grandchild B1 (NOT EVALUATED)
```

#### Pattern 4: Tree Navigation
```
Level 1: Choose branch A, B, or C
   └─► Level 2: Choose sub-branch
          └─► Level 3: Reach leaf → Result
```

### 4. Evaluation Strategies

#### All-Must-Pass (AND Logic)
```
Rules: [R1: PASS, R2: PASS, R3: FAIL, R4: PASS]
Result: FAIL (because R3 failed)
Use: Compliance checks, mandatory requirements
```

#### Any-Can-Pass (OR Logic)
```
Rules: [R1: FAIL, R2: FAIL, R3: PASS, R4: FAIL]
Result: PASS (because R3 passed)
Use: Alternative criteria, multiple paths to success
```

#### Scoring/Weighted
```
Rules: [R1: PASS (weight=0.3), R2: FAIL (weight=0.2), 
        R3: PASS (weight=0.3), R4: PASS (weight=0.2)]
Score: (0.3 + 0.3 + 0.2) / 1.0 = 0.8 = 80%
Use: Credit scoring, risk assessment
```

#### At-Least-N
```
Rules: [R1: PASS, R2: FAIL, R3: PASS, R4: PASS]
Threshold: 3
Result: PASS (3 out of 4 passed)
Use: Minimum criteria, quorum-based decisions
```

#### First-Match (Priority Order)
```
Rules evaluated in order:
  R1 (priority=1): FAIL → try next
  R2 (priority=2): FAIL → try next
  R3 (priority=3): PASS → STOP, use R3 result
  R4 (priority=4): NOT EVALUATED

Use: Discount tiers, progressive screening
```

### 5. Rule Metadata and Versioning

Rules are not just logic - they carry metadata:

```json
{
  "ruleId": "RULE_12345",
  "ruleName": "Gold Customer Discount",
  "version": "2.1.0",
  "effectiveDate": "2025-01-01",
  "expirationDate": "2025-12-31",
  "owner": "Finance Team",
  "description": "15% discount for gold tier customers",
  "tags": ["discount", "customer-tier", "promotion"],
  "condition": "customer.tier == 'GOLD' AND order.amount > 1000",
  "action": "discount = order.amount * 0.15",
  "priority": 10,
  "enabled": true,
  "createdBy": "john.doe@company.com",
  "createdAt": "2024-11-15T10:00:00Z",
  "lastModifiedBy": "jane.smith@company.com",
  "lastModifiedAt": "2025-10-01T14:30:00Z"
}
```

---

# Part II: Component Deep Dive

## Simple Rules

### Concept

A simple rule is the atomic unit of business logic - a single condition that evaluates to true or false.

**Formula**: `IF (condition) THEN (action/result)`

### Theoretical Model

```
┌───────────────────────────────────────────────────────┐
│                    Simple Rule                        │
├───────────────────────────────────────────────────────┤
│                                                       │
│  CONDITION:                                          │
│    Expression that evaluates to boolean             │
│    Examples:                                         │
│    • age >= 18                                       │
│    • balance > minimumBalance AND status == 'ACTIVE' │
│    • (income > 50000) OR (creditScore > 700)        │
│                                                       │
│  EVALUATION:                                         │
│    ┌──────────┐                                      │
│    │ Context  │                                      │
│    │ Values   │ ──► Evaluate ──► TRUE / FALSE       │
│    └──────────┘      Condition                       │
│                                                       │
│  RESULT:                                             │
│    • Binary outcome (pass/fail)                      │
│    • Optional: Return value/message                  │
│    • Optional: Set context variables                 │
│                                                       │
└───────────────────────────────────────────────────────┘
```

### Characteristics

✅ **Stateless**: No dependency on other rules  
✅ **Atomic**: Cannot be decomposed further  
✅ **Fast**: Minimal overhead, direct evaluation  
✅ **Testable**: Easy to unit test  
✅ **Reusable**: Can be used in multiple rulesets  

### When to Use

- **Single validation**: "Is user adult?"
- **Binary decisions**: "Approve or reject?"
- **Feature flags**: "Is feature enabled for this user?"
- **Threshold checks**: "Is amount within limits?"

### Limitations

❌ Cannot express complex multi-step logic  
❌ No aggregation or scoring  
❌ No conditional branching  
❌ Limited to boolean outcomes  

---

## RuleSets

### Concept

A RuleSet is a collection of simple rules executed together with an aggregation strategy.

**Formula**: `RuleSet = {Rule1, Rule2, ..., RuleN} + AggregationStrategy`

### Theoretical Model

```
┌─────────────────────────────────────────────────────────────┐
│                        RuleSet                               │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  RULES COLLECTION:                                         │
│    ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│    │   Rule 1     │  │   Rule 2     │  │   Rule N     │  │
│    │ Condition A  │  │ Condition B  │  │ Condition Z  │  │
│    │ ──► Result   │  │ ──► Result   │  │ ──► Result   │  │
│    └──────────────┘  └──────────────┘  └──────────────┘  │
│                                                             │
│  EXECUTION STRATEGY:                                        │
│    • Sequential: Execute all rules in order               │
│    • Fail-Fast: Stop on first failure                     │
│    • Continue-On-Error: Execute all regardless            │
│    • Priority-Based: Execute by priority order            │
│                                                             │
│  AGGREGATION:                                              │
│    ┌────────────────────────────────────────────┐         │
│    │  • ALL_MUST_PASS: result = AND(r1,r2...rN)│         │
│    │  • ANY_CAN_PASS: result = OR(r1,r2...rN) │         │
│    │  • COUNT: result = sum(passed rules)       │         │
│    │  • SCORE: result = Σ(weight × result)     │         │
│    │  • PERCENTAGE: result = passed/total      │         │
│    └────────────────────────────────────────────┘         │
│                                                             │
│  OUTPUT:                                                    │
│    • Aggregated result (pass/fail/score)                  │
│    • Individual rule results                              │
│    • Metadata (execution time, rules evaluated)           │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Aggregation Strategies Explained

#### 1. ALL_MUST_PASS (AND Logic)
```
Rules: [Credit Score > 650: PASS,
        Debt Ratio < 40%: PASS,
        Income > 30K: FAIL,
        Employment > 1yr: PASS]

Logic: PASS AND PASS AND FAIL AND PASS = FAIL
Result: REJECTED (because income check failed)
```

#### 2. ANY_CAN_PASS (OR Logic)
```
Rules: [Has Valid Passport: FAIL,
        Has Valid License: PASS,
        Has Valid ID Card: FAIL]

Logic: FAIL OR PASS OR FAIL = PASS
Result: APPROVED (because license is valid)
```

#### 3. SCORING
```
Rules: [Age 25-35 (weight=0.2): PASS → 0.2,
        High Income (weight=0.3): PASS → 0.3,
        Good Credit (weight=0.4): FAIL → 0.0,
        Long Tenure (weight=0.1): PASS → 0.1]

Score: 0.2 + 0.3 + 0.0 + 0.1 = 0.6 = 60%
Decision: if score >= 0.7 → APPROVE else → REVIEW
Result: REVIEW (60% < 70%)
```

#### 4. AT_LEAST_N
```
Rules: [No bankruptcy: PASS,
        No delinquency: PASS,
        Positive history: FAIL,
        Stable address: PASS]

Threshold: 3 out of 4
Result: PASS (3 passed, meeting threshold)
```

### When to Use

- **Multi-criteria validation**: Loan approval with multiple checks
- **Scoring systems**: Credit scoring, risk assessment
- **Compliance**: Multiple regulatory requirements
- **Quality control**: Multi-point inspection

---

## Nested RuleSets

### Concept

Nested RuleSets allow hierarchical rule structures where rulesets contain other rulesets, enabling complex conditional logic and decision trees.

**Formula**: `NestedRuleSet = ParentRuleSet{ChildRuleSet1, ChildRuleSet2, ..., Logic}`

### Theoretical Model

```
┌─────────────────────────────────────────────────────────────────┐
│                      Nested RuleSet                             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  HIERARCHY STRUCTURE:                                          │
│                                                                 │
│       ┌─────────────────────────────────┐                      │
│       │    PARENT RULESET (Level 1)     │                      │
│       │    Logic: AND                    │                      │
│       └──────────────┬──────────────────┘                      │
│                      │                                          │
│         ┌────────────┼────────────┐                           │
│         │            │            │                           │
│    ┌────▼───┐  ┌────▼───┐  ┌────▼───┐                       │
│    │ Child  │  │ Child  │  │ Child  │                       │
│    │ RuleSet│  │ RuleSet│  │ RuleSet│                       │
│    │   A    │  │   B    │  │   C    │                       │
│    │ (OR)   │  │ (AND)  │  │(AT_N)  │                       │
│    └────┬───┘  └────┬───┘  └────┬───┘                       │
│         │           │           │                            │
│    ┌────┴───┐      │      ┌────┴─────┐                      │
│    │        │      │      │          │                      │
│  ┌─▼─┐   ┌─▼─┐  ┌─▼─┐  ┌─▼─┐     ┌──▼──┐                  │
│  │R1 │   │R2 │  │R3 │  │R4 │     │Grand │                  │
│  │   │   │   │  │   │  │   │     │Child │                  │
│  └───┘   └───┘  └───┘  └───┘     │RuleSet│                  │
│                                   └──┬───┘                  │
│                                      │                       │
│                                   ┌──▼──┐                    │
│                                   │ R5  │                    │
│                                   └─────┘                    │
│                                                                 │
│  EXECUTION FLOW:                                               │
│    1. Evaluate Parent RuleSet                                 │
│    2. If Parent passes/meets criteria:                        │
│       └─► Evaluate each Child RuleSet                         │
│    3. For each Child RuleSet:                                 │
│       └─► Recursively evaluate nested children                │
│    4. Aggregate results bottom-up                             │
│                                                                 │
│  LOGICAL OPERATORS:                                            │
│    • AND: All children must pass                              │
│    • OR: At least one child must pass                         │
│    • AT_LEAST_N: N children must pass                         │
│    • PRIORITY: First passing child wins                       │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Real-World Example: Insurance Underwriting

```
┌───────────────────────────────────────────────────────────────┐
│          INSURANCE APPLICATION EVALUATION                      │
├───────────────────────────────────────────────────────────────┤
│                                                               │
│  LEVEL 1: BASIC ELIGIBILITY (ALL_MUST_PASS)                  │
│    ├─ Age between 18-65: PASS                                │
│    ├─ Valid ID verification: PASS                            │
│    └─ No active fraud flags: PASS                            │
│         │                                                     │
│         ▼ (All passed, proceed to next level)                │
│                                                               │
│  LEVEL 2: RISK ASSESSMENT (OR - Need one path to pass)       │
│    │                                                          │
│    ├─ PATH A: LOW RISK (AND)                                 │
│    │   ├─ No pre-existing conditions: FAIL                   │
│    │   ├─ Non-smoker: PASS                                   │
│    │   ├─ BMI in normal range: PASS                          │
│    │   └─ Result: FAIL (all must pass)                       │
│    │                                                          │
│    ├─ PATH B: MODERATE RISK (AND)                            │
│    │   ├─ Medical exam completed: PASS                       │
│    │   ├─ Controlled conditions only: PASS                   │
│    │   ├─ Willing to pay higher premium: PASS                │
│    │   └─ Result: PASS ✓ (all passed)                        │
│    │                                                          │
│    └─ PATH C: HIGH RISK (requires special approval)          │
│        └─ Result: NOT EVALUATED (Path B passed)              │
│         │                                                     │
│         ▼ (Path B succeeded, proceed)                        │
│                                                               │
│  LEVEL 3: COVERAGE DETERMINATION (AT_LEAST_2 of 3)           │
│    ├─ Stable employment history (>2 years): PASS             │
│    ├─ Good payment history: PASS                             │
│    ├─ Adequate savings: FAIL                                 │
│    └─ Result: PASS (2 out of 3 threshold met)                │
│         │                                                     │
│         ▼                                                     │
│                                                               │
│  FINAL DECISION: APPROVED - MODERATE RISK CATEGORY            │
│  PREMIUM: Standard + 25% risk adjustment                      │
│                                                               │
└───────────────────────────────────────────────────────────────┘
```

### Execution Semantics

#### 1. Top-Down Evaluation
```
Step 1: Evaluate root ruleset
  └─► IF PASS → Evaluate children
  └─► IF FAIL → Stop (short-circuit)

Step 2: For each child ruleset
  └─► Evaluate child's rules
  └─► Apply child's logic (AND/OR/AT_N)
  └─► If child has children → Recurse

Step 3: Aggregate results
  └─► Combine child results using parent logic
  └─► Return final outcome
```

#### 2. Short-Circuit Optimization
```
Parent: AND logic
  Child 1: PASS  ✓
  Child 2: FAIL  ✗ → STOP (no need to evaluate remaining)
  Child 3: (not evaluated)
  Result: FAIL
```

#### 3. Lazy Evaluation
```
Parent: OR logic
  Child 1: FAIL  ✗
  Child 2: PASS  ✓ → STOP (success achieved)
  Child 3: (not evaluated)
  Result: PASS
```

### When to Use

- **Complex eligibility**: Multi-tier qualification with fallback options
- **Progressive screening**: Basic → Detailed → Special cases
- **Hierarchical decisions**: Category → Subcategory → Specific rules
- **Conditional workflows**: If X passes, then evaluate Y

### Limitations

⚠️ Can become complex to maintain if too deeply nested  
⚠️ Performance degrades with many levels (prefer max 4-5 levels)  
⚠️ Debugging can be challenging without good logging  

---

## Decision Trees

### Concept

A Decision Tree is a hierarchical path-based structure where each level represents a decision criterion, and navigation through levels leads to a specific outcome.

**Formula**: `Path = Level1_Value → Level2_Value → ... → LevelN_Value → Result`

### Theoretical Model

```
┌───────────────────────────────────────────────────────────────┐
│                      Decision Tree                            │
├───────────────────────────────────────────────────────────────┤
│                                                               │
│  STRUCTURE:                                                   │
│                                                               │
│                          ROOT                                 │
│                            │                                  │
│              ┌─────────────┼─────────────┐                   │
│              │             │             │                   │
│         LEVEL 1        LEVEL 1       LEVEL 1                 │
│         Value A        Value B       Value C                 │
│              │             │             │                   │
│         ┌────┼────┐   ┌────┼────┐   ┌────┼────┐            │
│         │    │    │   │    │    │   │    │    │            │
│      L2_A1 L2_A2  │  L2_B1  │   │  L2_C1  │   │            │
│         │    │    │   │     │   │   │     │   │            │
│        [R1] [R2]  │  [R3]   │   │  [R4]   │   │            │
│                L2_A3      L2_B2 │       L2_C2 │            │
│                   │         │   │         │   │            │
│                  [R5]      [R6] │        [R7] │            │
│                              L2_B3          L2_C3          │
│                                │              │            │
│                               [R8]           [R9]          │
│                                                               │
│  MATCHING STRATEGIES:                                         │
│                                                               │
│  1. EXACT_MATCH:                                             │
│     • All levels must have matching values                   │
│     • No NULL inputs allowed                                 │
│     • Path must exist completely                             │
│     • Use: Strict lookups, GL code mapping                   │
│                                                               │
│  2. BEST_MATCH:                                              │
│     • Finds deepest matching path                            │
│     • NULL inputs supported (uses NULL nodes or skips)       │
│     • Partial paths allowed with fallback                    │
│     • Use: Handler resolution, flexible mapping              │
│                                                               │
│  LEAF NODES:                                                  │
│     • Terminal nodes containing results                      │
│     • Can be at any depth (not just bottom)                  │
│     • Store final values (GL codes, handler names, etc.)     │
│                                                               │
│  NULL HANDLING:                                               │
│     • NULL in tree = wildcard/default for that level         │
│     • NULL in input = use NULL node or skip level            │
│     • Enables fallback mechanisms                            │
│                                                               │
└───────────────────────────────────────────────────────────────┘
```

### EXACT_MATCH Strategy

**Definition**: All levels must have exact value matches. No NULL inputs allowed. Path must exist completely.

**Use Cases:**
- GL account code mapping (strict business rules)
- Tax bracket lookups (exact income ranges)
- Product categorization (complete classification required)

**Example:**
```
Tree Structure:
  CASA → INTEREST_CREDIT → USD → BOOK → [GL_12345]
  CASA → INTEREST_CREDIT → EUR → BOOK → [GL_12346]
  TD   → INTEREST_CREDIT → USD → BOOK → [GL_12347]

Input: {product: "CASA", operation: "INTEREST_CREDIT", 
        currency: "USD", balanceType: "BOOK"}

Match Process:
  Level 1: CASA ✓ (exact match)
  Level 2: INTEREST_CREDIT ✓ (exact match)
  Level 3: USD ✓ (exact match)
  Level 4: BOOK ✓ (exact match)
  
Result: GL_12345 ✓

Input: {product: "CASA", operation: "INTEREST_CREDIT", 
        currency: null, balanceType: "BOOK"}

Result: NO MATCH (NULL not allowed in EXACT_MATCH)
```

### BEST_MATCH Strategy

**Definition**: Finds the deepest matching path. Supports NULL inputs and partial paths. Uses depth-first search with backtracking.

**Use Cases:**
- Handler resolution (with default handlers)
- Discount calculation (with fallback tiers)
- Configuration lookup (with default values)

**Matching Rules:**
1. **NULL Input Priority**: If input is NULL, try NULL node first (exact match for wildcard)
2. **Exact Value Match**: If input has value, try exact value node
3. **Fallback Exploration**: If no match, explore other branches (mark level as skipped)
4. **Depth Comparison**: Track matched depth, prefer deeper matches
5. **Leaf Selection**: Return value from deepest leaf reached

**Example:**
```
Tree Structure:
  NULL → NULL → NULL → NULL → [AlertHandlerIMPL] (default)
  Checking → Alert → NULL → NULL → [CASAAlertHandlerImpl]
  Checking → Alert → AccountOpen → OU001 → [CASAAccountOpenAlertHandler]
  TermDeposit → Alert → NULL → NULL → [TDAlertHandlerImpl]
  TermDeposit → Alert → AccountOpen → OU001 → [TDAccountOpenAlertHandler]

Test 1: {productType: null, type: null, subtype: null, ou: null}
  L1: null → NULL node ✓
  L2: null → NULL node ✓
  L3: null → NULL node ✓
  L4: null → NULL node ✓
  Result: AlertHandlerIMPL (depth=4, all exact NULL matches)

Test 2: {productType: "TermDeposit", type: null, subtype: null, ou: null}
  L1: "TermDeposit" → TermDeposit node ✓
  L2: null → NULL node ✓ (under TermDeposit)
  L3: null → NULL node ✓
  L4: null → NULL node ✓
  Result: [TDAlertHandlerImpl] (depth=4, but L2 path was Alert→NULL)
  
  Correct evaluation:
  L1: "TermDeposit" → TermDeposit node ✓
  L2: null → Check for NULL child → NOT FOUND
         → Explore "Alert" child (mark L2 as skipped)
  L3: null → NULL node ✓
  L4: null → NULL node ✓
  Result: TDAlertHandlerImpl (depth=4, matchType=BEST, skipped=[2])

Test 3: {productType: "Checking", type: "Alert", subtype: null, ou: null}
  L1: "Checking" → Checking node ✓
  L2: "Alert" → Alert node ✓ (exact match)
  L3: null → NULL node ✓
  L4: null → NULL node ✓
  Result: CASAAlertHandlerImpl (depth=4, matchType=BEST)

Test 4: {productType: "TermDeposit", type: "Alert", 
         subtype: "AccountOpen", ou: "OU001"}
  L1: "TermDeposit" → TermDeposit node ✓
  L2: "Alert" → Alert node ✓
  L3: "AccountOpen" → AccountOpen node ✓
  L4: "OU001" → OU001 node ✓
  Result: TDAccountOpenAlertHandler (depth=4, matchType=BEST)
```

### Decision Tree vs. Nested RuleSet

| Aspect | Decision Tree | Nested RuleSet |
|--------|---------------|----------------|
| **Structure** | Path-based hierarchy | Logic-based hierarchy |
| **Primary Use** | Lookups/mappings | Conditional evaluation |
| **Levels** | Fixed levels (dimensions) | Variable depth |
| **Navigation** | Follow path by values | Evaluate conditions |
| **Result** | Single value at leaf | Aggregated from children |
| **NULL Handling** | Built-in (wildcard) | Manual logic |
| **Performance** | O(depth) - very fast | O(rules × conditions) |
| **Best For** | Multi-dimensional data | Complex business logic |

**Example:**
```
Same Problem: Route transaction to handler

Decision Tree Approach:
  Input: {product: "TermDeposit", type: "Alert"}
  Path: TermDeposit → Alert → [TDAlertHandlerImpl]
  Performance: 2 lookups (very fast)

Nested RuleSet Approach:
  RuleSet: Product Type Check (OR)
    ├─ If product == "TermDeposit"
    │  └─ RuleSet: Alert Type (OR)
    │     ├─ If type == "Alert" → TDAlertHandlerImpl
    │     └─ If type == "Notification" → TDNotificationHandlerImpl
    └─ If product == "Checking"
       └─ RuleSet: Alert Type (OR)
          ├─ If type == "Alert" → CASAAlertHandlerImpl
          └─ If type == "Notification" → CASANotificationHandlerImpl
  Performance: Multiple condition evaluations (slower)
```

**When to use Decision Tree over Nested RuleSet:**
✅ Mapping problem (input → output)  
✅ Fixed number of dimensions  
✅ Large number of combinations  
✅ Performance critical  
✅ Frequent lookups  

**When to use Nested RuleSet over Decision Tree:**
✅ Complex conditional logic (not just equality)  
✅ Aggregation/scoring needed  
✅ Variable evaluation paths  
✅ Need to return multiple values  

---

# Part III: Technical Implementation

## System Architecture

### High-Level Overview

```
┌───────────────────────────────────────────────────────────────────┐
│                    APPLICATION LAYER                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │   REST API  │  │  Services   │  │   Batch     │             │
│  │  Endpoints  │  │  (Business) │  │  Processes  │             │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘             │
│         │                │                │                      │
└─────────┼────────────────┼────────────────┼──────────────────────┘
          │                │                │
┌─────────┼────────────────┼────────────────┼──────────────────────┐
│         ▼                ▼                ▼                      │
│  ┌──────────────────────────────────────────────────────┐       │
│  │           RULE ENGINE FACADE                         │       │
│  │  (Unified interface for all rule types)             │       │
│  └──────────────────────────────────────────────────────┘       │
│         │                                                         │
│         ├──► ┌────────────────────────────────────┐             │
│         │    │  Simple Rule Evaluator             │             │
│         │    │  • Boolean condition evaluation     │             │
│         │    │  • Expression parser                │             │
│         │    └────────────────────────────────────┘             │
│         │                                                         │
│         ├──► ┌────────────────────────────────────┐             │
│         │    │  RuleSet Evaluator                 │             │
│         │    │  • Multi-rule execution             │             │
│         │    │  • Aggregation strategies           │             │
│         │    └────────────────────────────────────┘             │
│         │                                                         │
│         ├──► ┌────────────────────────────────────┐             │
│         │    │  Nested RuleSet Evaluator          │             │
│         │    │  • Recursive evaluation             │             │
│         │    │  • Hierarchy traversal              │             │
│         │    └────────────────────────────────────┘             │
│         │                                                         │
│         └──► ┌────────────────────────────────────┐             │
│              │  Decision Tree Evaluator           │             │
│              │  • Path-based matching              │             │
│              │  • EXACT & BEST strategies          │             │
│              └────────────────────────────────────┘             │
│                                                                   │
│  RULE ENGINE CORE LAYER                                          │
└───────────────────────────────┬───────────────────────────────────┘
                                │
┌───────────────────────────────┼───────────────────────────────────┐
│                               ▼                                   │
│  ┌────────────────────────────────────────────────────────┐      │
│  │         RULE REPOSITORY ABSTRACTION                    │      │
│  │  (Strategy pattern for different rule sources)         │      │
│  └────────────────────────────────────────────────────────┘      │
│         │                │                 │                      │
│         ├─► Database     ├─► File System   ├─► External API      │
│         │   Repository   │   Repository    │   Repository        │
│         │                │                 │                      │
│  DATA LAYER                                                       │
└───────────────────────────────┬───────────────────────────────────┘
                                │
                                ▼
                    ┌────────────────────────┐
                    │   STORAGE BACKENDS     │
                    │  • PostgreSQL          │
                    │  • JSON Files          │
                    │  • REST APIs           │
                    └────────────────────────┘
```

### Component Responsibilities

#### 1. Rule Engine Facade
- Provides unified API for all rule types
- Routes requests to appropriate evaluators
- Handles caching and performance optimization
- Manages audit logging and metrics

#### 2. Evaluator Components
- **Simple Rule Evaluator**: Expression parsing and boolean evaluation
- **RuleSet Evaluator**: Multi-rule execution and aggregation
- **Nested RuleSet Evaluator**: Recursive hierarchy navigation
- **Decision Tree Evaluator**: Path-based matching with strategies

#### 3. Repository Layer
- Abstract interface for rule data access
- Multiple implementations (DB, file, API)
- Caching strategies
- Version management

#### 4. Storage Backends
- Persistent storage (PostgreSQL, MongoDB, etc.)
- File-based (JSON, XML, YAML)
- External systems (REST APIs, microservices)

---

## Technical Design Patterns

### 1. Strategy Pattern (Matching Strategies)

```java
public interface MatchingStrategy {
    DecisionTreeResult match(DecisionTreeNode root, 
                             Map<String, Object> inputValues,
                             List<String> levels);
}

public class ExactMatchStrategy implements MatchingStrategy {
    @Override
    public DecisionTreeResult match(DecisionTreeNode root, 
                                    Map<String, Object> inputValues,
                                    List<String> levels) {
        // Implementation: All levels must match exactly
        // No NULL inputs allowed
        // Return result only if complete path exists
    }
}

public class BestMatchStrategy implements MatchingStrategy {
    @Override
    public DecisionTreeResult match(DecisionTreeNode root, 
                                    Map<String, Object> inputValues,
                                    List<String> levels) {
        // Implementation: DFS with backtracking
        // NULL inputs supported
        // Returns deepest matching path
    }
}

// Usage
MatchingStrategy strategy;
if (strategyType.equals("EXACT_MATCH")) {
    strategy = new ExactMatchStrategy();
} else {
    strategy = new BestMatchStrategy();
}
DecisionTreeResult result = strategy.match(root, inputs, levels);
```

### 2. Composite Pattern (Nested RuleSets)

```java
public interface RuleComponent {
    RuleResult evaluate(RuleContext context);
}

public class SimpleRule implements RuleComponent {
    private String condition;
    
    @Override
    public RuleResult evaluate(RuleContext context) {
        boolean passed = expressionEvaluator.evaluate(condition, context);
        return new RuleResult(passed);
    }
}

public class RuleSet implements RuleComponent {
    private List<RuleComponent> children = new ArrayList<>();
    private AggregationStrategy aggregation;
    
    public void addRule(RuleComponent rule) {
        children.add(rule);
    }
    
    @Override
    public RuleResult evaluate(RuleContext context) {
        List<RuleResult> childResults = new ArrayList<>();
        for (RuleComponent child : children) {
            childResults.add(child.evaluate(context));
        }
        return aggregation.aggregate(childResults);
    }
}

// Usage: Build nested structure
RuleSet root = new RuleSet(AggregationStrategy.AND);
RuleSet childA = new RuleSet(AggregationStrategy.OR);
childA.addRule(new SimpleRule("age >= 18"));
childA.addRule(new SimpleRule("hasGuardianConsent == true"));

root.addRule(childA);
root.addRule(new SimpleRule("validID == true"));

RuleResult result = root.evaluate(context);
```

### 3. Repository Pattern (Data Access)

```java
public interface DecisionTreeDataRepository {
    boolean supports(String treeName);
    List<RuleConfig> loadRules(String treeName);
}

@ApplicationScoped
public class GLDecisionTreeRepository implements DecisionTreeDataRepository {
    @Inject
    EntityManager em;
    
    @Override
    public boolean supports(String treeName) {
        return "GL_MAPPING".equals(treeName);
    }
    
    @Override
    public List<RuleConfig> loadRules(String treeName) {
        return em.createQuery(
            "SELECT r FROM GLRuleConfig r", GLRuleConfig.class)
            .getResultList();
    }
}

@ApplicationScoped
public class HandlerDecisionTreeRepository implements DecisionTreeDataRepository {
    @Inject
    EntityManager em;
    
    @Override
    public boolean supports(String treeName) {
        return "HANDLER_MATCHING".equals(treeName);
    }
    
    @Override
    public List<RuleConfig> loadRules(String treeName) {
        return em.createQuery(
            "SELECT r FROM HandlerRuleConfig r", HandlerRuleConfig.class)
            .getResultList();
    }
}

// Automatic selection via CDI
@ApplicationScoped
public class DecisionTreeService {
    @Inject
    Instance<DecisionTreeDataRepository> repositories;
    
    private DecisionTreeDataRepository getRepository(String treeName) {
        for (DecisionTreeDataRepository repo : repositories) {
            if (repo.supports(treeName)) {
                return repo;
            }
        }
        throw new IllegalArgumentException("No repository for: " + treeName);
    }
}
```

### 4. Builder Pattern (Tree Construction)

```java
public class DecisionTreeBuilder {
    private DecisionTreeNode root;
    private List<String> levels;
    private String globalDefault;
    
    public DecisionTreeBuilder withLevels(List<String> levels) {
        this.levels = levels;
        return this;
    }
    
    public DecisionTreeBuilder withGlobalDefault(String defaultValue) {
        this.globalDefault = defaultValue;
        return this;
    }
    
    public DecisionTreeBuilder addPath(Map<String, String> pathValues, 
                                       String result) {
        // Navigate to appropriate position and create nodes
        DecisionTreeNode current = root;
        for (int i = 0; i < levels.size(); i++) {
            String level = levels.get(i);
            String value = pathValues.get(level);
            
            DecisionTreeNode child = current.findChild(value);
            if (child == null) {
                child = new DecisionTreeNode(value);
                current.addChild(child);
            }
            current = child;
        }
        current.setLeafValue(result);
        current.setLeaf(true);
        return this;
    }
    
    public DecisionTree build() {
        return new DecisionTree(root, levels, globalDefault);
    }
}

// Usage
DecisionTree tree = new DecisionTreeBuilder()
    .withLevels(Arrays.asList("product", "type", "subtype", "ou"))
    .withGlobalDefault("DefaultHandler")
    .addPath(Map.of("product", "Checking", "type", "Alert", 
                    "subtype", "NULL", "ou", "NULL"), 
             "CASAAlertHandlerImpl")
    .addPath(Map.of("product", "TermDeposit", "type", "Alert", 
                    "subtype", "NULL", "ou", "NULL"), 
             "TDAlertHandlerImpl")
    .build();
```

### 5. Chain of Responsibility (Rule Execution)

```java
public abstract class RuleHandler {
    protected RuleHandler next;
    
    public void setNext(RuleHandler next) {
        this.next = next;
    }
    
    public abstract RuleResult handle(RuleRequest request);
}

public class ValidationHandler extends RuleHandler {
    @Override
    public RuleResult handle(RuleRequest request) {
        // Validate inputs
        if (!request.isValid()) {
            return RuleResult.error("Invalid inputs");
        }
        // Pass to next handler
        return next != null ? next.handle(request) : RuleResult.ok();
    }
}

public class CacheHandler extends RuleHandler {
    private Cache<String, RuleResult> cache;
    
    @Override
    public RuleResult handle(RuleRequest request) {
        String cacheKey = request.getCacheKey();
        RuleResult cached = cache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        RuleResult result = next != null ? next.handle(request) : null;
        if (result != null) {
            cache.put(cacheKey, result);
        }
        return result;
    }
}

public class EvaluationHandler extends RuleHandler {
    @Override
    public RuleResult handle(RuleRequest request) {
        // Actual rule evaluation
        return ruleEngine.evaluate(request);
    }
}

// Chain setup
RuleHandler chain = new ValidationHandler();
chain.setNext(new CacheHandler());
chain.setNext(new EvaluationHandler());

RuleResult result = chain.handle(request);
```

---

## Data Models

### Simple Rule Entity

```java
@Entity
@Table(name = "simple_rules")
public class SimpleRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String ruleName;
    private String ruleCode;
    private String condition;      // Expression: "age >= 18 AND status == 'ACTIVE'"
    private String resultValue;    // Result if condition is true
    private String description;
    private Integer priority;
    private Boolean enabled;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date effectiveDate;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date expirationDate;
    
    // Getters/Setters
}
```

### RuleSet Entity

```java
@Entity
@Table(name = "rule_sets")
public class RuleSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String ruleSetName;
    private String ruleSetCode;
    
    @Enumerated(EnumType.STRING)
    private AggregationType aggregation; // ALL_MUST_PASS, ANY_CAN_PASS, SCORE, etc.
    
    @OneToMany(mappedBy = "ruleSet", cascade = CascadeType.ALL)
    @OrderBy("priority ASC")
    private List<RuleSetMember> members;
    
    private Boolean enabled;
    
    // Getters/Setters
}

@Entity
@Table(name = "rule_set_members")
public class RuleSetMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "rule_set_id")
    private RuleSet ruleSet;
    
    @ManyToOne
    @JoinColumn(name = "simple_rule_id")
    private SimpleRule rule;
    
    private Integer priority;
    private Double weight;  // For scoring aggregation
    
    // Getters/Setters
}
```

### Nested RuleSet Entity

```java
@Entity
@Table(name = "nested_rule_sets")
public class NestedRuleSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String ruleSetName;
    
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private NestedRuleSet parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<NestedRuleSet> children;
    
    @Enumerated(EnumType.STRING)
    private LogicOperator logic; // AND, OR, AT_LEAST_N
    
    private Integer thresholdN;  // For AT_LEAST_N logic
    
    @ManyToOne
    @JoinColumn(name = "rule_set_id")
    private RuleSet ruleSet;  // Leaf ruleset containing actual rules
    
    // Getters/Setters
}
```

### Decision Tree Entity (GL Example)

```java
@Entity
@Table(name = "gl_rule_config")
public class GLRuleConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_type")
    private String productType;
    
    @Column(name = "operation_code")
    private String operationCode;
    
    @Column(name = "currency_code")
    private String currencyCode;
    
    @Column(name = "balance_type")
    private String balanceType;
    
    @Column(name = "gl_code")
    private String glCode;  // Leaf value (result)
    
    private Integer priority;
    private Boolean enabled;
    
    // Getters/Setters
}
```

### Decision Tree Entity (Handler Example)

```java
@Entity
@Table(name = "handler_rule_config")
public class HandlerRuleConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_type")
    private String productType;
    
    @Column(name = "type")
    private String type;
    
    @Column(name = "subtype")
    private String subtype;
    
    @Column(name = "accountorgunit")
    private String accountorgunit;
    
    @Column(name = "impl_name")
    private String implName;  // Leaf value (result)
    
    private Integer priority;
    private Boolean enabled;
    
    // Getters/Setters
}
```

---

## REST API Design

### Simple Rule Evaluation

```http
POST /api/rules/simple/evaluate
Content-Type: application/json

{
  "ruleCode": "AGE_VALIDATION",
  "context": {
    "age": 25,
    "status": "ACTIVE"
  }
}

Response:
{
  "result": true,
  "ruleName": "Age Validation Rule",
  "message": "User meets age requirement",
  "executionTimeMs": 5
}
```

### RuleSet Evaluation

```http
POST /api/rules/ruleset/evaluate
Content-Type: application/json

{
  "ruleSetCode": "LOAN_APPROVAL",
  "context": {
    "age": 30,
    "income": 75000,
    "creditScore": 680,
    "debtRatio": 0.35
  }
}

Response:
{
  "result": "PASS",
  "aggregationType": "ALL_MUST_PASS",
  "score": 0.75,
  "ruleResults": [
    {"ruleName": "Age Check", "passed": true},
    {"ruleName": "Income Check", "passed": true},
    {"ruleName": "Credit Check", "passed": true},
    {"ruleName": "Debt Ratio Check", "passed": false}
  ],
  "passedCount": 3,
  "failedCount": 1,
  "totalRules": 4,
  "executionTimeMs": 12
}
```

### Nested RuleSet Evaluation

```http
POST /api/rules/nested/evaluate
Content-Type: application/json

{
  "nestedRuleSetCode": "INSURANCE_UNDERWRITING",
  "context": {
    "age": 35,
    "hasValidID": true,
    "noFraudFlags": true,
    "preExistingConditions": true,
    "smoker": false,
    "bmi": 24,
    "medicalExamCompleted": true,
    "willingHigherPremium": true
  }
}

Response:
{
  "result": "APPROVED",
  "category": "MODERATE_RISK",
  "hierarchyResults": [
    {
      "level": 1,
      "ruleSetName": "Basic Eligibility",
      "logic": "ALL_MUST_PASS",
      "result": "PASS",
      "children": []
    },
    {
      "level": 2,
      "ruleSetName": "Risk Assessment",
      "logic": "OR",
      "result": "PASS",
      "children": [
        {
          "ruleSetName": "Low Risk Path",
          "result": "FAIL"
        },
        {
          "ruleSetName": "Moderate Risk Path",
          "result": "PASS"
        }
      ]
    }
  ],
  "executionTimeMs": 25
}
```

### Decision Tree Evaluation (EXACT_MATCH)

```http
POST /api/rules/decisiontree/evaluate
Content-Type: application/json

{
  "type": "decisionTree",
  "treeName": "GL_MAPPING",
  "matchingStrategy": "EXACT_MATCH",
  "inputValues": {
    "productType": "CASA",
    "operationCode": "INTEREST_CREDIT",
    "currencyCode": "USD",
    "balanceType": "BOOK"
  }
}

Response:
{
  "matchType": "EXACT",
  "leafValue": "CD001",
  "matchedDepth": 4,
  "skippedLevels": [],
  "executionTimeMs": 3
}
```

### Decision Tree Evaluation (BEST_MATCH)

```http
POST /api/rules/decisiontree/evaluate
Content-Type: application/json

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

Response:
{
  "matchType": "BEST",
  "leafValue": "TDAlertHandlerImpl",
  "matchedDepth": 4,
  "skippedLevels": [2, 3],
  "path": ["TermDeposit", "Alert", "NULL", "NULL"],
  "executionTimeMs": 4
}
```

---

## Implementation Guide

### Step 1: Database Setup

```sql
-- Simple Rules
CREATE TABLE simple_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(255) NOT NULL,
    rule_code VARCHAR(100) UNIQUE NOT NULL,
    condition TEXT NOT NULL,
    result_value VARCHAR(255),
    description TEXT,
    priority INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    effective_date TIMESTAMP,
    expiration_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- RuleSets
CREATE TABLE rule_sets (
    id BIGSERIAL PRIMARY KEY,
    rule_set_name VARCHAR(255) NOT NULL,
    rule_set_code VARCHAR(100) UNIQUE NOT NULL,
    aggregation VARCHAR(50) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rule_set_members (
    id BIGSERIAL PRIMARY KEY,
    rule_set_id BIGINT REFERENCES rule_sets(id),
    simple_rule_id BIGINT REFERENCES simple_rules(id),
    priority INTEGER DEFAULT 0,
    weight DECIMAL(5,2) DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Nested RuleSets
CREATE TABLE nested_rule_sets (
    id BIGSERIAL PRIMARY KEY,
    rule_set_name VARCHAR(255) NOT NULL,
    parent_id BIGINT REFERENCES nested_rule_sets(id),
    logic_operator VARCHAR(20) NOT NULL,
    threshold_n INTEGER,
    rule_set_id BIGINT REFERENCES rule_sets(id),
    priority INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Decision Tree (GL Example)
CREATE TABLE gl_rule_config (
    id BIGSERIAL PRIMARY KEY,
    product_type VARCHAR(50) NOT NULL,
    operation_code VARCHAR(50) NOT NULL,
    currency_code VARCHAR(10) NOT NULL,
    balance_type VARCHAR(50) NOT NULL,
    gl_code VARCHAR(50) NOT NULL,
    priority INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_gl_lookup ON gl_rule_config(
    product_type, operation_code, currency_code, balance_type
);
```

### Step 2: Core Engine Implementation

```java
@ApplicationScoped
public class DecisionTreeImpl {
    private static final Logger LOGGER = Logger.getLogger(DecisionTreeImpl.class.getName());
    
    private final Map<String, DecisionTreeNode> treeCache = new ConcurrentHashMap<>();
    
    @Inject
    Instance<DecisionTreeDataRepository> repositories;
    
    public DecisionTreeResult evaluate(String treeName,
                                       MatchingStrategy strategy,
                                       Map<String, Object> inputValues) {
        // Load tree (from cache or DB)
        DecisionTreeNode root = loadTree(treeName);
        
        // Execute matching strategy
        return strategy.match(root, inputValues, getLevels(treeName));
    }
    
    private DecisionTreeNode loadTree(String treeName) {
        return treeCache.computeIfAbsent(treeName, this::buildTree);
    }
    
    private DecisionTreeNode buildTree(String treeName) {
        // Find appropriate repository
        DecisionTreeDataRepository repo = getRepository(treeName);
        
        // Load rules
        List<RuleConfig> rules = repo.loadRules(treeName);
        
        // Build tree structure
        DecisionTreeNode root = new DecisionTreeNode("ROOT");
        for (RuleConfig rule : rules) {
            addRuleToTree(root, rule);
        }
        
        return root;
    }
    
    private DecisionTreeDataRepository getRepository(String treeName) {
        for (DecisionTreeDataRepository repo : repositories) {
            if (repo.supports(treeName)) {
                return repo;
            }
        }
        throw new IllegalArgumentException("No repository for: " + treeName);
    }
}
```

### Step 3: REST API Layer

```java
@Path("/api/rules")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RuleEngineResource {
    
    @Inject
    DecisionTreeImpl decisionTreeEngine;
    
    @POST
    @Path("/decisiontree/evaluate")
    public Response evaluateDecisionTree(Map<String, Object> request) {
        String treeName = (String) request.get("treeName");
        String strategyType = (String) request.get("matchingStrategy");
        Map<String, Object> inputValues = (Map<String, Object>) request.get("inputValues");
        
        MatchingStrategy strategy = getStrategy(strategyType);
        DecisionTreeResult result = decisionTreeEngine.evaluate(
            treeName, strategy, inputValues
        );
        
        return Response.ok(result).build();
    }
    
    private MatchingStrategy getStrategy(String type) {
        return "EXACT_MATCH".equals(type) 
            ? new ExactMatchStrategy() 
            : new BestMatchStrategy();
    }
}
```

---

## Performance Optimization

### 1. Caching Strategy

```java
@ApplicationScoped
public class RuleCacheManager {
    private final Cache<String, DecisionTreeNode> treeCache;
    private final Cache<String, RuleSet> ruleSetCache;
    
    public RuleCacheManager() {
        this.treeCache = Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .recordStats()
            .build();
            
        this.ruleSetCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .recordStats()
            .build();
    }
    
    public DecisionTreeNode getTree(String treeName, 
                                     Supplier<DecisionTreeNode> loader) {
        return treeCache.get(treeName, k -> loader.get());
    }
    
    public void invalidate(String treeName) {
        treeCache.invalidate(treeName);
    }
    
    public CacheStats getStats() {
        return treeCache.stats();
    }
}
```

### 2. Database Indexing

```sql
-- Decision Tree lookups
CREATE INDEX idx_gl_composite ON gl_rule_config(
    product_type, operation_code, currency_code, balance_type
) WHERE enabled = TRUE;

-- RuleSet queries
CREATE INDEX idx_ruleset_code ON rule_sets(rule_set_code) WHERE enabled = TRUE;
CREATE INDEX idx_ruleset_members ON rule_set_members(rule_set_id, priority);

-- Nested RuleSet hierarchy
CREATE INDEX idx_nested_parent ON nested_rule_sets(parent_id);
CREATE INDEX idx_nested_priority ON nested_rule_sets(parent_id, priority);
```

### 3. Lazy Loading

```java
@Entity
public class NestedRuleSet {
    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    private List<NestedRuleSet> children;
    
    // Load children only when needed
    public List<NestedRuleSet> getChildren() {
        if (children == null) {
            children = loadChildren();
        }
        return children;
    }
}
```

### 4. Parallel Evaluation (for independent rules)

```java
public RuleSetResult evaluateParallel(RuleSet ruleSet, RuleContext context) {
    List<SimpleRule> rules = ruleSet.getRules();
    
    List<CompletableFuture<RuleResult>> futures = rules.stream()
        .map(rule -> CompletableFuture.supplyAsync(() -> 
            rule.evaluate(context), executorService))
        .collect(Collectors.toList());
    
    List<RuleResult> results = futures.stream()
        .map(CompletableFuture::join)
        .collect(Collectors.toList());
    
    return aggregateResults(results, ruleSet.getAggregation());
}
```

---

## Testing Strategies

### 1. Unit Testing Simple Rules

```java
@QuarkusTest
public class SimpleRuleTest {
    @Inject
    SimpleRuleEvaluator evaluator;
    
    @Test
    public void testAgeValidationRule() {
        SimpleRule rule = new SimpleRule();
        rule.setCondition("age >= 18");
        
        RuleContext context = new RuleContext();
        context.set("age", 25);
        
        RuleResult result = evaluator.evaluate(rule, context);
        assertTrue(result.isPassed());
    }
    
    @Test
    public void testComplexCondition() {
        SimpleRule rule = new SimpleRule();
        rule.setCondition("(income > 50000 AND creditScore > 650) OR hasCollateral == true");
        
        RuleContext context = new RuleContext();
        context.set("income", 60000);
        context.set("creditScore", 700);
        context.set("hasCollateral", false);
        
        RuleResult result = evaluator.evaluate(rule, context);
        assertTrue(result.isPassed());
    }
}
```

### 2. Integration Testing Decision Trees

```java
@QuarkusTest
@TestTransaction
public class DecisionTreeIntegrationTest {
    @Inject
    DecisionTreeImpl engine;
    
    @Inject
    EntityManager em;
    
    @BeforeEach
    public void setup() {
        // Insert test data
        GLRuleConfig rule1 = new GLRuleConfig();
        rule1.setProductType("CASA");
        rule1.setOperationCode("INTEREST_CREDIT");
        rule1.setCurrencyCode("USD");
        rule1.setBalanceType("BOOK");
        rule1.setGlCode("CD001");
        em.persist(rule1);
        
        // ... more test data
    }
    
    @Test
    public void testExactMatch() {
        Map<String, Object> inputs = Map.of(
            "productType", "CASA",
            "operationCode", "INTEREST_CREDIT",
            "currencyCode", "USD",
            "balanceType", "BOOK"
        );
        
        DecisionTreeResult result = engine.evaluate(
            "GL_MAPPING", 
            new ExactMatchStrategy(), 
            inputs
        );
        
        assertEquals("CD001", result.getLeafValue());
        assertEquals(MatchType.EXACT, result.getMatchType());
    }
}
```

### 3. Performance Testing

```java
@QuarkusTest
public class PerformanceTest {
    @Inject
    DecisionTreeImpl engine;
    
    @Test
    public void testTreeEvaluationPerformance() {
        Map<String, Object> inputs = Map.of(
            "productType", "CASA",
            "operationCode", "INTEREST_CREDIT",
            "currencyCode", "USD",
            "balanceType", "BOOK"
        );
        
        // Warm-up
        for (int i = 0; i < 100; i++) {
            engine.evaluate("GL_MAPPING", new ExactMatchStrategy(), inputs);
        }
        
        // Measure
        long start = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            engine.evaluate("GL_MAPPING", new ExactMatchStrategy(), inputs);
        }
        long end = System.nanoTime();
        
        long avgNanos = (end - start) / 10000;
        System.out.println("Average evaluation time: " + avgNanos + " ns");
        
        // Assert performance SLA (e.g., < 1ms per evaluation)
        assertTrue(avgNanos < 1_000_000, "Evaluation should be under 1ms");
    }
}
```

---

## Best Practices

### 1. Rule Design Principles

✅ **Keep rules simple and focused**
```java
// GOOD: Single responsibility
Rule ageCheck = "age >= 18";
Rule incomeCheck = "income > 30000";

// BAD: Too many concerns in one rule
Rule complexCheck = "age >= 18 AND income > 30000 AND creditScore > 650 AND ...";
```

✅ **Use meaningful names**
```java
// GOOD
Rule goldCustomerEligibility = ...;
Rule seasonalDiscountApplicable = ...;

// BAD
Rule rule1 = ...;
Rule temp = ...;
```

✅ **Version your rules**
```java
SimpleRule rule = new SimpleRule();
rule.setRuleName("Gold Customer Discount");
rule.setVersion("2.0");
rule.setEffectiveDate(LocalDate.of(2025, 1, 1));
rule.setExpirationDate(LocalDate.of(2025, 12, 31));
```

### 2. Performance Guidelines

✅ **Cache aggressively**
- Cache decision trees after loading
- Cache compiled rule expressions
- Use appropriate TTL based on change frequency

✅ **Index database tables**
- Create composite indexes on decision tree columns
- Index foreign keys in ruleset relationships
- Partial indexes for enabled rules only

✅ **Limit nesting depth**
- Keep nested rulesets to max 4-5 levels
- Flatten where possible
- Use decision trees for deep hierarchies

### 3. Maintainability

✅ **Document business logic**
```java
@Entity
public class SimpleRule {
    private String ruleName;
    private String description;  // Clear business explanation
    private String owner;         // Team responsible
    private List<String> tags;    // For categorization
}
```

✅ **Audit trail**
```java
public class RuleExecutionLog {
    private String ruleId;
    private Timestamp executedAt;
    private String executedBy;
    private Map<String, Object> inputContext;
    private RuleResult result;
    private Long executionTimeMs;
}
```

✅ **Version control**
- Store rule definitions in Git
- Track changes with meaningful commit messages
- Use feature flags for gradual rollout

### 4. Error Handling

✅ **Graceful degradation**
```java
public DecisionTreeResult evaluate(String treeName, Map<String, Object> inputs) {
    try {
        return engine.evaluate(treeName, strategy, inputs);
    } catch (RuleNotFoundException e) {
        LOGGER.warning("Tree not found: " + treeName + ", using default");
        return DecisionTreeResult.defaultValue();
    } catch (Exception e) {
        LOGGER.severe("Evaluation failed: " + e.getMessage());
        return DecisionTreeResult.error(e.getMessage());
    }
}
```

✅ **Validation**
```java
public void validate(Map<String, Object> inputs, List<String> requiredFields) {
    for (String field : requiredFields) {
        if (!inputs.containsKey(field) || inputs.get(field) == null) {
            throw new ValidationException("Missing required field: " + field);
        }
    }
}
```

---

## Troubleshooting Guide

### Common Issues

#### 1. Decision Tree Returns DEFAULT Instead of Match

**Symptoms:**
- `matchType: DEFAULT`
- `matchedDepth: 0`
- Expected exact match not found

**Diagnosis:**
```java
// Enable debug logging
LOGGER.fine("Evaluating path: " + currentPath);
LOGGER.fine("Available children: " + node.getChildren());
```

**Common Causes:**
1. Leaf nodes not marked: `node.setLeaf(true)` missing
2. NULL values stored as empty strings in DB
3. Case sensitivity mismatch
4. Whitespace in values

**Fix:**
```java
// Ensure leaf marking
if (isLastLevel) {
    node.setLeafValue(result);
    node.setLeaf(true);  // CRITICAL
}

// Normalize values
String value = dbValue == null ? "NULL" : dbValue.trim().toUpperCase();
```

#### 2. BEST_MATCH Returns Wrong Handler

**Symptoms:**
- Returns handler for different product type
- `skippedLevels` array is empty when it shouldn't be

**Diagnosis:**
```java
// Add detailed path logging
LOGGER.fine("Level " + level + ": input=" + inputValue + 
            ", exploring children=" + node.getChildren().size());
```

**Common Causes:**
1. NULL input handling logic incorrect
2. Node references shared across different branches
3. Depth comparison using wrong metric

**Fix:**
```java
// Prioritize NULL node for null inputs
if (inputValue == null) {
    // Try NULL node first (exact match for wildcard)
    DecisionTreeNode nullChild = findExactMatchForBestMatch(node, null);
    if (nullChild != null) {
        dfsSearch(nullChild, currentLevel + 1, ..., skippedLevels);  // Don't mark skipped
    }
    // Then try other nodes as fallback
    for (DecisionTreeNode child : node.getChildren()) {
        if (!child.getMatchValues().contains("NULL")) {
            Set<Integer> newSkipped = new HashSet<>(skippedLevels);
            newSkipped.add(currentLevel);  // Mark as skipped
            dfsSearch(child, currentLevel + 1, ..., newSkipped);
        }
    }
}
```

#### 3. RuleSet Evaluation Slow

**Symptoms:**
- `executionTimeMs > 100ms` for simple rulesets
- Database query timeouts

**Diagnosis:**
```sql
-- Check query performance
EXPLAIN ANALYZE 
SELECT * FROM rule_set_members 
WHERE rule_set_id = 123 
ORDER BY priority;
```

**Fix:**
```sql
-- Add missing indexes
CREATE INDEX idx_ruleset_members_lookup 
ON rule_set_members(rule_set_id, priority);

-- Cache ruleset in memory
@Cacheable(cacheNames = "rulesets", key = "#ruleSetCode")
public RuleSet loadRuleSet(String ruleSetCode) { ... }
```

---

## Migration from Hard-Coded Logic

### Step 1: Identify Hard-Coded Rules

```java
// BEFORE: Hard-coded in application
public class DiscountCalculator {
    public double getDiscount(Customer customer, Order order) {
        if (customer.getTier().equals("GOLD") && order.getAmount() > 1000) {
            return 0.15;
        } else if (customer.getTier().equals("SILVER") && order.getAmount() > 500) {
            return 0.10;
        } else if (order.isFirstOrder()) {
            return 0.05;
        }
        return 0.0;
    }
}
```

### Step 2: Extract to Rules

```sql
-- Create rules in database
INSERT INTO simple_rules (rule_name, rule_code, condition, result_value) VALUES
('Gold Customer Discount', 'GOLD_DISCOUNT', 
 'customer.tier == "GOLD" AND order.amount > 1000', '0.15'),
 
('Silver Customer Discount', 'SILVER_DISCOUNT',
 'customer.tier == "SILVER" AND order.amount > 500', '0.10'),
 
('First Order Discount', 'FIRST_ORDER_DISCOUNT',
 'order.isFirstOrder == true', '0.05');
```

### Step 3: Use Rule Engine

```java
// AFTER: Rule-driven
@ApplicationScoped
public class DiscountCalculator {
    @Inject
    RuleEngine ruleEngine;
    
    public double getDiscount(Customer customer, Order order) {
        RuleContext context = new RuleContext();
        context.set("customer", customer);
        context.set("order", order);
        
        RuleSetResult result = ruleEngine.evaluateRuleSet("DISCOUNT_RULES", context);
        
        // Find highest applicable discount
        return result.getRuleResults().stream()
            .filter(RuleResult::isPassed)
            .map(r -> Double.parseDouble(r.getResultValue()))
            .max(Double::compare)
            .orElse(0.0);
    }
}
```

### Step 4: Gradual Migration

```java
// Use feature flag for gradual rollout
@ApplicationScoped
public class DiscountCalculator {
    @Inject
    @ConfigProperty(name = "discount.use-rule-engine", defaultValue = "false")
    boolean useRuleEngine;
    
    public double getDiscount(Customer customer, Order order) {
        if (useRuleEngine) {
            return getDiscountFromRules(customer, order);
        } else {
            return getDiscountHardCoded(customer, order);
        }
    }
}
```

---

## Conclusion

This rule engine framework provides four powerful paradigms for externalizing business logic:

1. **Simple Rules**: Fast, atomic boolean decisions
2. **RuleSets**: Multi-criteria evaluation with aggregation
3. **Nested RuleSets**: Complex hierarchical conditional logic
4. **Decision Trees**: Efficient multi-dimensional lookups

### When to Use Each

| Your Need | Use This |
|-----------|----------|
| Single yes/no validation | Simple Rule |
| Multi-criteria scoring | RuleSet |
| Complex conditional workflows | Nested RuleSet |
| Multi-dimensional mappings | Decision Tree |

### Key Benefits

✅ **Flexibility**: Change rules without code deployment  
✅ **Maintainability**: Centralized, versioned business logic  
✅ **Performance**: Optimized evaluation with caching  
✅ **Auditability**: Complete execution trail  
✅ **Testability**: Rules tested independently  

### Getting Started

1. **Assess your use case**: Which rule type fits best?
2. **Design your data model**: Create appropriate tables
3. **Implement evaluator**: Start with one rule type
4. **Migrate incrementally**: Use feature flags
5. **Monitor and optimize**: Track performance metrics

For implementation examples, see:
- GL Mapping: `quarkus-rule-engine-core/DecisionTreeImpl.java`
- Handler Matching: `quarkus-transaction/HandlerDecisionTreeRepository.java`
- REST API: `quarkus-transaction/TransactionResource.java`

---

**Document Version**: 2.0  
**Last Updated**: 2025-10-27  
**Author**: Rule Engine Team  
**Status**: Complete Framework Documentation

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Application Layer                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Transaction  │  │   GL Code    │  │   Handler    │      │
│  │  Processing  │  │   Resolution │  │   Routing    │      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
│         │                  │                  │              │
└─────────┼──────────────────┼──────────────────┼──────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────┐
│                  Rule Engine Core (CDI)                      │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           DecisionTreeImpl (Evaluation Engine)        │   │
│  │  • EXACT_MATCH Strategy                              │   │
│  │  • BEST_MATCH Strategy                               │   │
│  │  • Tree Traversal Algorithm                          │   │
│  │  • Caching Layer                                     │   │
│  └──────────────────┬───────────────────────────────────┘   │
│                     │                                        │
│                     ▼                                        │
│  ┌──────────────────────────────────────────────────────┐   │
│  │      DecisionTreeDataRepository Interface             │   │
│  │  (Multiple implementations via CDI Instance<T>)       │   │
│  └──────────────────┬───────────────────────────────────┘   │
└───────────────────────────────────────────────────────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────┐
│                    Data Layer (Repositories)                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │      GL      │  │   Handler    │  │   Custom     │      │
│  │  Repository  │  │  Repository  │  │  Repository  │      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
│         │                  │                  │              │
└─────────┼──────────────────┼──────────────────┼──────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────┐
│                    PostgreSQL Database                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ gl_rule_     │  │ handler_rule │  │   Custom     │      │
│  │   config     │  │   _config    │  │   Tables     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

### Component Breakdown

#### 1. **DecisionTreeImpl** (Core Engine)
- **Location**: `quarkus-rule-engine-core` module
- **Responsibility**: Tree traversal, matching logic, caching
- **Scope**: `@ApplicationScoped` (singleton)
- **Key Methods**:
  - `evaluate(DecisionTreeContext)`: Main entry point
  - `evaluateExactMatch()`: Strict matching
  - `evaluateBestMatch()`: Fuzzy matching with fallback

#### 2. **DecisionTreeDataRepository** (Data Abstraction)
- **Pattern**: Strategy Pattern via CDI
- **Implementations**:
  - `GLDecisionTreeRepository`: GL code mapping rules
  - `HandlerDecisionTreeRepository`: Handler routing rules
  - Extensible for custom use cases
- **Routing**: Dynamic selection via `supports(treeName)` method

#### 3. **Repository Layer**
- **Technology**: Hibernate ORM Panache
- **Features**:
  - JPA entity mapping
  - Dynamic query building
  - Transaction management

---

## Core Features

### 1. Multi-Level Hierarchical Decision Making

Rules are organized in a tree structure with multiple levels:

```
Root
 ├─ Level 1: Product Type (CASA, Term Deposit, Savings)
 │   ├─ Level 2: Operation Type (Interest, Fees, Charges)
 │   │   ├─ Level 3: Currency (USD, EUR, INR)
 │   │   │   ├─ Level 4: Balance Type (Book, Available)
 │   │   │   │   └─ Result: GL Code (e.g., "GL12345")
```

**Example**: GL Code Resolution
- Input: `{productType: "CASA", operation: "INTEREST_CREDIT", currency: "USD", balanceType: "BOOK"}`
- Tree Navigation: CASA → INTEREST_CREDIT → USD → BOOK
- Output: `"CD001"` (GL Code)

### 2. Two Matching Strategies

#### **EXACT_MATCH Strategy**
- **Use Case**: Strict validation, regulatory compliance
- **Behavior**: All levels must match exactly
- **Failure Handling**: Returns error if any level doesn't match
- **Example**: GL code mapping (all criteria required)

#### **BEST_MATCH Strategy**
- **Use Case**: Flexible routing, fallback scenarios
- **Behavior**: Finds the most specific matching rule
- **Priority System**:
  1. Exact matches (all criteria specified)
  2. Partial matches (some NULL values)
  3. Default rules (all NULL values)
- **Example**: Handler resolution (supports NULL qualifiers)

### 3. NULL Value Support

The engine supports NULL as a valid qualifier for fallback/default behavior:

```
Database Rule:
┌─────────────┬──────────┬─────────┬──────────┬─────────────────┐
│ ProductType │   Type   │ Subtype │ OrgUnit  │  HandlerImpl    │
├─────────────┼──────────┼─────────┼──────────┼─────────────────┤
│ TermDeposit │  Alert   │  NULL   │   NULL   │ TDAlertHandler  │
│ TermDeposit │  Alert   │ AccOpen │  OU001   │ TDAccOpenHdlr   │
└─────────────┴──────────┴─────────┴──────────┴─────────────────┘

Matching Behavior:
• Input: {TermDeposit, Alert, NULL, NULL} → TDAlertHandler (exact match)
• Input: {TermDeposit, Alert, AccOpen, OU001} → TDAccOpenHdlr (exact match)
• Input: {TermDeposit, Alert, NewType, OU001} → TDAlertHandler (fallback)
```

### 4. Dynamic Tree Loading

Trees are loaded from database at startup and cached:

```java
@PostConstruct
public void init() {
    // Preload trees for fast runtime evaluation
    loadTree("GL_ACCOUNT_MAPPING");
    loadTree("HANDLER_MATCHING");
}
```

### 5. Repository Routing via CDI

Multiple repositories coexist, selected dynamically:

```java
// Engine iterates through all repositories
for (DecisionTreeDataRepository repo : treeDataRepository) {
    if (repo.supports(treeName)) {
        return repo.loadTreeDefinition(treeName);
    }
}
```

### 6. Extensibility

Add new rule types without modifying core engine:

1. Create entity class
2. Implement `DecisionTreeDataRepository`
3. Annotate with `@ApplicationScoped`
4. Engine automatically discovers it via CDI

---

## Matching Strategies

### EXACT_MATCH Strategy

**Algorithm:**
```
1. Start at root node
2. For each level in tree:
   a. Get input value for current level
   b. Find child node with exact matching value
   c. If not found → FAIL (return error)
   d. If found → move to child node
3. If reached leaf node → SUCCESS (return leaf value)
4. If reached end without leaf → return default value or FAIL
```

**Visual Example:**

```
Input: {productType: "CASA", operation: "INTEREST_CREDIT", currency: "USD", balanceType: "BOOK"}

Tree Traversal:
Root
 └─ CASA ✓ (exact match)
     └─ INTEREST_CREDIT ✓ (exact match)
         └─ USD ✓ (exact match)
             └─ BOOK ✓ (exact match)
                 └─ Leaf: "CD001" ✓

Result: SUCCESS, value="CD001", matchType=EXACT, depth=4
```

**Failure Example:**

```
Input: {productType: "CASA", operation: "UNKNOWN_OP", currency: "USD", balanceType: "BOOK"}

Tree Traversal:
Root
 └─ CASA ✓ (exact match)
     └─ UNKNOWN_OP ✗ (no child found)
         
Result: FAILURE, error="No exact match found at level: FinancialOperationType for value: UNKNOWN_OP"
```

### BEST_MATCH Strategy

**Algorithm:**
```
1. Perform Depth-First Search (DFS) through entire tree
2. For each level:
   a. If input is NULL:
      - Try NULL node first (exact match for NULL)
      - Then explore all other children (fallback)
   b. If input has value:
      - Try exact match first
      - Try wildcard if available
      - Explore sibling branches as fallback
3. Track all paths that reach leaf nodes
4. Select best match based on priority:
   a. Fewest skipped levels (more specific)
   b. Greatest depth (more criteria matched)
5. Return best match found or global default
```

**Scoring System:**

| Match Type | Skipped Levels | Depth | Priority |
|------------|----------------|-------|----------|
| Perfect    | 0              | 4     | Highest  |
| Partial    | 1              | 3     | High     |
| Partial    | 2              | 2     | Medium   |
| Default    | 4              | 0     | Lowest   |

**Visual Example:**

```
Input: {productType: "TermDeposit", type: NULL, subtype: NULL, orgUnit: NULL}

Available Paths:
1. TermDeposit → Alert → NULL → NULL (depth=3, skipped=1)
2. TermDeposit → Alert → AccOpen → OU001 (depth=3, skipped=1)
3. NULL → NULL → NULL → NULL (depth=3, skipped=3)

DFS Exploration:
Root
 ├─ TermDeposit (exact match, skipped=0)
 │   ├─ Alert (fallback, skipped=1) ← Input is NULL
 │   │   ├─ NULL → NULL → Leaf: "TDAlertHandler" ★ BEST MATCH
 │   │   └─ AccOpen → OU001 → Leaf: "TDAccOpenHandler"
 │   └─ [no other type children]
 ├─ Checking (fallback, skipped=1)
 │   └─ Alert → NULL → NULL → Leaf: "CASAAlertHandler"
 └─ NULL (fallback, skipped=1)
     └─ NULL → NULL → NULL → Leaf: "AlertHandlerIMPL"

Selection:
• "TDAlertHandler": skipped=1, depth=3
• "CASAAlertHandler": skipped=1, depth=3
• "AlertHandlerIMPL": skipped=3, depth=3

Winner: "TDAlertHandler" (first match with skipped=1)
```

---

## Implementation Examples

### Example 1: GL Code Mapping

**Business Requirement:**
Map transaction attributes to General Ledger account codes for financial posting.

**Rule Structure:**
```sql
CREATE TABLE gl_rule_config (
    id SERIAL PRIMARY KEY,
    product_type VARCHAR(100),      -- Level 1
    product_code VARCHAR(100),      -- Level 2
    financial_operation_type VARCHAR(100),  -- Level 3
    currency VARCHAR(10),           -- Level 4
    balance_type VARCHAR(50),       -- Level 5
    gl_code VARCHAR(50) NOT NULL    -- Result (Leaf Value)
);
```

**Sample Rules:**
```sql
INSERT INTO gl_rule_config VALUES
    (1, 'CASA', 'C001', 'INTEREST_CREDIT', 'USD', 'BOOK', 'CD001'),
    (2, 'CASA', 'C001', 'INTEREST_CREDIT', 'EUR', 'BOOK', 'CD002'),
    (3, 'TermDeposit', 'TD001', 'INTEREST_CREDIT', 'USD', 'BOOK', 'TD001'),
    (4, 'TermDeposit', 'TD001', 'MATURITY', 'USD', 'BOOK', 'TD100');
```

**API Usage:**
```java
// REST Endpoint
@POST
@Path("/validate-gl-mapping")
public Response validateGLMapping(Map<String, Object> request) {
    Map<String, Object> inputValues = (Map<String, Object>) request.get("inputValues");
    
    DecisionTreeResult result = glDecisionTreeService.resolveGLCode(
        (String) inputValues.get("financialOperationType"),
        (String) inputValues.get("productType"),
        (String) inputValues.get("productCode"),
        (String) inputValues.get("currency"),
        (String) inputValues.get("balanceType")
    );
    
    return Response.ok(Map.of(
        "glCode", result.getValue(),
        "matchType", result.getMatchType()
    )).build();
}
```

**Sample Request/Response:**
```json
// Request
POST /transactions/validate-gl-mapping
{
  "type": "decisionTree",
  "treeName": "GL_ACCOUNT_MAPPING",
  "matchingStrategy": "EXACT_MATCH",
  "inputValues": {
    "financialOperationType": "INTEREST_CREDIT",
    "productType": "CASA",
    "productCode": "C001",
    "currency": "USD",
    "balanceType": "BOOK"
  }
}

// Response
{
  "success": true,
  "glCode": "CD001",
  "matchType": "EXACT",
  "matchedDepth": 5,
  "matchedPath": ["INTEREST_CREDIT", "CASA", "C001", "USD", "BOOK"]
}
```

### Example 2: Handler Resolution

**Business Requirement:**
Route alerts to appropriate handler implementations based on product context.

**Rule Structure:**
```sql
CREATE TABLE handler_rule_config (
    id SERIAL PRIMARY KEY,
    interface_name VARCHAR(255),    -- Handler interface
    product_type VARCHAR(100),      -- Level 1
    type VARCHAR(100),              -- Level 2
    subtype VARCHAR(100),           -- Level 3
    accountorgunit VARCHAR(50),     -- Level 4
    impl_name VARCHAR(255) NOT NULL -- Result (Handler class)
);
```

**Sample Rules:**
```sql
INSERT INTO handler_rule_config VALUES
    (1, 'AlertHandler.java', NULL, NULL, NULL, NULL, 'AlertHandlerIMPL'),
    (2, 'AlertHandler.java', 'Checking', 'Alert', NULL, NULL, 'CASAAlertHandlerImpl'),
    (3, 'AlertHandler.java', 'Checking', 'Alert', 'AccountOpen', 'OU001', 'CASAAccOpenHandler'),
    (4, 'AlertHandler.java', 'TermDeposit', 'Alert', NULL, NULL, 'TDAlertHandlerImpl'),
    (5, 'AlertHandler.java', 'TermDeposit', 'Alert', 'AccountOpen', 'OU001', 'TDAccOpenHandler');
```

**Matching Scenarios:**

| Input | Matched Rule | Handler | Explanation |
|-------|--------------|---------|-------------|
| {NULL, NULL, NULL, NULL} | Rule 1 | AlertHandlerIMPL | All NULL → global default |
| {Checking, Alert, NULL, NULL} | Rule 2 | CASAAlertHandlerImpl | Product-level handler |
| {Checking, Alert, AccountOpen, OU001} | Rule 3 | CASAAccOpenHandler | Most specific |
| {TermDeposit, Alert, NULL, NULL} | Rule 4 | TDAlertHandlerImpl | Product-level handler |
| {TermDeposit, NULL, NULL, NULL} | Rule 4 | TDAlertHandlerImpl | Fallback to Alert type |
| {Savings, Alert, NULL, NULL} | Rule 1 | AlertHandlerIMPL | Unknown product → global default |

**API Usage:**
```java
@POST
@Path("/handler-resolve")
public Response resolveHandler(Map<String, Object> request) {
    Map<String, Object> inputValues = (Map<String, Object>) request.get("inputValues");
    
    DecisionTreeResult result = handlerService.resolveHandlerDetailed(
        (String) inputValues.get("productType"),
        (String) inputValues.get("type"),
        (String) inputValues.get("subtype"),
        (String) inputValues.get("accountorgunit")
    );
    
    return Response.ok(Map.of(
        "handlerImpl", result.getValue(),
        "matchType", result.getMatchType(),
        "matchedDepth", result.getMatchedDepth()
    )).build();
}
```

---

## Use Cases

### 1. Financial Services

#### GL Account Mapping
- **Challenge**: Map thousands of transaction types to correct GL accounts
- **Solution**: 5-level decision tree with EXACT_MATCH
- **Benefits**: 
  - Centralized mapping rules
  - Audit trail for regulatory compliance
  - Easy updates without code deployment

#### Interest Rate Calculation
- **Challenge**: Different rates based on product, tenure, amount, customer segment
- **Solution**: Multi-level tree with BEST_MATCH for tiered rates
- **Benefits**:
  - Supports promotional rates with fallback to standard
  - Historical rate tracking via database

### 2. Insurance

#### Premium Calculation
- **Levels**: PolicyType → Coverage → RiskCategory → Age Group → Region
- **Strategy**: BEST_MATCH with NULL support for default premiums

#### Claims Processing
- **Levels**: ClaimType → PolicyStatus → AmountRange → ApprovalLevel
- **Strategy**: EXACT_MATCH for strict compliance

### 3. E-Commerce

#### Shipping Cost Calculation
- **Levels**: Country → State → City → Weight Range → Delivery Speed
- **Strategy**: BEST_MATCH with regional defaults

#### Discount Application
- **Levels**: CustomerTier → ProductCategory → SeasonalPromo → OrderValue
- **Strategy**: BEST_MATCH to stack multiple discounts

### 4. Telecommunications

#### Call Routing
- **Levels**: ServiceType → CustomerSegment → TimeOfDay → AgentSkill
- **Strategy**: BEST_MATCH with overflow handling

#### Pricing Plans
- **Levels**: Region → DataUsage → CallMinutes → SMSCount → ContractType
- **Strategy**: EXACT_MATCH for plan determination

---

## API Reference

### REST Endpoints

#### 1. GL Code Validation
```
PUT /transactions/validate-gl-mapping
```

**Request:**
```json
{
  "type": "decisionTree",
  "treeName": "GL_ACCOUNT_MAPPING",
  "matchingStrategy": "EXACT_MATCH",
  "inputValues": {
    "financialOperationType": "INTEREST_CREDIT",
    "productType": "CASA",
    "productCode": "C001",
    "currency": "USD",
    "balanceType": "BOOK"
  }
}
```

**Response:**
```json
{
  "success": true,
  "glCode": "CD001",
  "matchType": "EXACT",
  "matchedDepth": 5,
  "matchedPath": ["INTEREST_CREDIT", "CASA", "C001", "USD", "BOOK"],
  "message": "GL code resolved successfully"
}
```

#### 2. Handler Resolution
```
POST /transactions/handler-resolve
```

**Request:**
```json
{
  "type": "decisionTree",
  "treeName": "HANDLER_MATCHING",
  "matchingStrategy": "BEST_MATCH",
  "inputValues": {
    "productType": "TermDeposit",
    "type": "Alert",
    "subtype": "AccountOpen",
    "accountorgunit": "OU001"
  }
}
```

**Response:**
```json
{
  "success": true,
  "handlerImpl": "TDAccountOpenAlertHandler.impl",
  "matchType": "BEST",
  "matchedDepth": 3,
  "matchedPath": ["TermDeposit", "Alert", "AccountOpen"],
  "message": "Handler resolved successfully",
  "inputValues": {
    "productType": "TermDeposit",
    "type": "Alert",
    "subtype": "AccountOpen",
    "accountorgunit": "OU001"
  }
}
```

### Programmatic API

#### Java API Usage

```java
@Inject
DecisionTreeImpl decisionTreeEngine;

// Create context
DecisionTreeContext context = new DecisionTreeContext();
context.setTreeName("GL_ACCOUNT_MAPPING");
context.setMatchingStrategy(MatchingStrategy.EXACT_MATCH);

Map<String, Object> inputValues = new HashMap<>();
inputValues.put("productType", "CASA");
inputValues.put("financialOperationType", "INTEREST_CREDIT");
inputValues.put("currency", "USD");
context.setInputValues(inputValues);

// Evaluate
DecisionTreeResult result = decisionTreeEngine.evaluate(context);

if (result.isSuccess()) {
    String glCode = result.getValue().toString();
    MatchType matchType = result.getMatchType();
    int depth = result.getMatchedDepth();
}
```

### Response Schema

```typescript
interface DecisionTreeResult {
  success: boolean;           // True if match found
  value: string;              // Result value (GL code, handler name, etc.)
  matchType: MatchType;       // EXACT, BEST, or DEFAULT
  matchedDepth: number;       // Number of levels matched
  matchedPath: string[];      // Path taken through tree
  errorMessage?: string;      // Error details if success=false
}

enum MatchType {
  EXACT,    // All criteria matched exactly
  BEST,     // Best available match with fallback
  DEFAULT,  // No match found, using global default
  NO_MATCH  // No match and no default available
}
```

---

## Performance & Scalability

### Caching Strategy

**Tree Caching:**
```java
// Trees loaded once at startup
@PostConstruct
public void init() {
    loadTree("GL_ACCOUNT_MAPPING");  // ~1-2 seconds
    loadTree("HANDLER_MATCHING");    // ~0.5 seconds
}

// Cached in memory for fast evaluation
private final Map<String, DecisionTreeDefinition> treeCache = new ConcurrentHashMap<>();
```

**Performance Metrics:**
- **Tree Loading**: 1-2 seconds for 1000+ rules
- **Evaluation Time**: 
  - EXACT_MATCH: 0.1-0.5 ms
  - BEST_MATCH: 0.5-2 ms (depends on tree depth)
- **Memory Usage**: ~2-5 MB per tree (1000 rules)

### Scalability Considerations

**Horizontal Scaling:**
- ✅ Stateless design (each instance has own cache)
- ✅ No shared state between requests
- ✅ Load balancer friendly

**Vertical Scaling:**
- ✅ Efficient memory usage (tree structure)
- ✅ O(depth) time complexity for EXACT_MATCH
- ✅ O(nodes) time complexity for BEST_MATCH

**Database Optimization:**
- Indexed columns for rule lookups
- Ordered queries to optimize tree building
- Connection pooling (Quarkus defaults)

### Capacity Planning

| Tree Size | Rules | Memory | Load Time | Evaluation Time |
|-----------|-------|--------|-----------|-----------------|
| Small     | <100  | <1 MB  | <0.5s     | <0.3 ms         |
| Medium    | 100-1K| 2-5 MB | 1-2s      | 0.5-1 ms        |
| Large     | 1K-10K| 10-50 MB| 5-10s    | 1-3 ms          |
| Very Large| >10K  | >50 MB | >10s      | 3-10 ms         |

---

## Advanced Features

### 1. Tree Reload Without Downtime

```java
@GET
@Path("/admin/reload-tree/{treeName}")
public Response reloadTree(@PathParam("treeName") String treeName) {
    DecisionTreeDefinition newTree = repository.reloadTree(treeName);
    // Old tree still serves requests during reload
    // Atomic cache update when new tree ready
    return Response.ok("Tree reloaded successfully").build();
}
```

### 2. Wildcard Support

Trees can include wildcard nodes (`*`) to match any value:

```
Root
 └─ CASA
     └─ * (wildcard - matches any operation type)
         └─ USD
             └─ BOOK → "CD_WILDCARD_001"
```

### 3. Multiple Repository Pattern

```java
// Automatic discovery via CDI
@ApplicationScoped
public class CustomRepository implements DecisionTreeDataRepository {
    
    @Override
    public boolean supports(String treeName) {
        return "CUSTOM_TREE".equals(treeName);
    }
    
    @Override
    public DecisionTreeDefinition loadTreeDefinition(String treeName) {
        // Custom logic to load tree
    }
}
```

### 4. Audit Logging

```java
// Built-in logging for all evaluations
LOGGER.info("Evaluating tree: " + treeName);
LOGGER.info("Input values: " + inputValues);
LOGGER.info("Result: " + result.getValue() + ", MatchType: " + result.getMatchType());
```

---

## Technical Stack

### Core Technologies

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Quarkus | 3.26.4 |
| Language | Java | 21 |
| DI Container | CDI (Jakarta EE) | 4.0+ |
| ORM | Hibernate Panache | Latest |
| Database | PostgreSQL | 14+ |
| Serialization | Jackson | Latest |
| Logging | JUL (java.util.logging) | Built-in |

### Module Structure

```
quarkus-transaction/           # Application module
├── src/main/java/
│   ├── com/icabo/
│   │   ├── entity/            # JPA entities
│   │   ├── repository/        # Repository implementations
│   │   │   ├── GLDecisionTreeRepository.java
│   │   │   ├── HandlerDecisionTreeRepository.java
│   │   │   └── HandlerRuleEntity.java
│   │   ├── service/           # Business services
│   │   │   ├── GLDecisionTreeService.java
│   │   │   └── HandlerDecisionTreeService.java
│   │   └── TransactionResource.java  # REST API
│   └── resources/
│       └── application.properties

quarkus-rule-engine-core/      # Reusable rule engine
├── src/main/java/
│   ├── com/icabo/rules/
│   │   ├── entity/            # Core data structures
│   │   │   ├── DecisionTreeContext.java
│   │   │   ├── DecisionTreeDefinition.java
│   │   │   ├── DecisionTreeNode.java
│   │   │   └── DecisionTreeResult.java
│   │   ├── Impl/              # Engine implementation
│   │   │   └── DecisionTreeImpl.java
│   │   ├── repository/        # Repository interface
│   │   │   └── DecisionTreeDataRepository.java
│   │   └── Rule.java          # Base interface
```

---

## Configuration

### Application Properties

```properties
# Database Configuration
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=admin
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/mytrndb

# Hibernate Configuration
quarkus.hibernate-orm.database.generation=update
quarkus.hibernate-orm.log.sql=false

# Decision Tree Configuration
decisiontree.cache.enabled=true
decisiontree.preload.trees=GL_ACCOUNT_MAPPING,HANDLER_MATCHING

# Logging Configuration
quarkus.log.level=INFO
quarkus.log.category."com.icabo.rules".level=DEBUG
```

---

## Best Practices

### 1. Rule Design

✅ **DO:**
- Keep tree depth reasonable (4-6 levels max)
- Use meaningful level names
- Order levels by cardinality (low → high)
- Provide global defaults for BEST_MATCH
- Document business rules in database comments

❌ **DON'T:**
- Create overly deep trees (>8 levels)
- Mix unrelated criteria in same tree
- Forget NULL handling for optional criteria
- Skip validation of input values

### 2. Performance Optimization

✅ **DO:**
- Enable caching for production
- Index database columns used in queries
- Preload trees at startup
- Use EXACT_MATCH when possible (faster)

❌ **DON'T:**
- Reload trees on every request
- Store large objects in leaf values
- Create trees with thousands of nodes without testing

### 3. Testing Strategy

```java
@Test
public void testGLCodeMapping_ExactMatch() {
    // Arrange
    DecisionTreeContext context = new DecisionTreeContext();
    context.setTreeName("GL_ACCOUNT_MAPPING");
    context.setMatchingStrategy(MatchingStrategy.EXACT_MATCH);
    context.setInputValues(Map.of(
        "productType", "CASA",
        "financialOperationType", "INTEREST_CREDIT",
        "currency", "USD",
        "balanceType", "BOOK"
    ));
    
    // Act
    DecisionTreeResult result = engine.evaluate(context);
    
    // Assert
    assertTrue(result.isSuccess());
    assertEquals("CD001", result.getValue());
    assertEquals(MatchType.EXACT, result.getMatchType());
}
```

---

## Troubleshooting Guide

### Common Issues

#### Issue 1: "No repository found that supports tree"
**Cause**: Tree name mismatch or repository not registered
**Solution**:
```java
// Verify repository supports() method
@Override
public boolean supports(String treeName) {
    return "EXACT_TREE_NAME".equalsIgnoreCase(treeName);
}
```

#### Issue 2: "No exact match found at level X"
**Cause**: Missing rule or incorrect input value
**Solution**:
1. Check database for rule existence
2. Verify input value case/spelling
3. Add debug logging to see traversal path

#### Issue 3: BEST_MATCH returns wrong handler
**Cause**: Multiple matches with same priority
**Solution**:
1. Review skipped levels logic
2. Add more specific rules
3. Check leaf node marking (setLeaf(true))

#### Issue 4: AmbiguousResolutionException
**Cause**: Multiple repositories support same tree
**Solution**:
```java
// Ensure unique tree names per repository
public boolean supports(String treeName) {
    return UNIQUE_TREE_NAME.equalsIgnoreCase(treeName);
}
```

---

## Future Enhancements

### Planned Features

1. **Rule Versioning**
   - Track rule changes over time
   - A/B testing support
   - Rollback capability

2. **GraphQL API**
   - Schema-first rule querying
   - Subscription for rule changes

3. **Admin UI**
   - Visual tree builder
   - Rule validation
   - Performance metrics dashboard

4. **Machine Learning Integration**
   - Learn optimal rules from data
   - Anomaly detection
   - Recommendation engine

5. **Multi-Tenancy**
   - Isolated rule sets per tenant
   - Tenant-specific defaults

---

## Conclusion

The Decision Tree Rule Engine provides a robust, scalable foundation for business rule management. Its flexible architecture supports both strict validation (EXACT_MATCH) and intelligent fallback (BEST_MATCH) strategies, making it suitable for a wide range of enterprise applications.

### Key Takeaways

✅ **Separation of Concerns**: Business logic in database, not code  
✅ **Flexibility**: Two matching strategies for different use cases  
✅ **Performance**: In-memory caching for sub-millisecond evaluation  
✅ **Extensibility**: Easy to add new rule types via CDI  
✅ **Maintainability**: Centralized rules, version controlled  

### Getting Started

1. Define your decision criteria (levels)
2. Create database table with rule structure
3. Implement `DecisionTreeDataRepository`
4. Load and test with sample data
5. Integrate with REST API or Java services

---

## Contact & Support

- **Documentation**: This file + inline Javadocs
- **Source Code**: `quarkus-rule-engine-core` and `quarkus-transaction` modules
- **Database Scripts**: `gl_rule_table_setup.sql`, `handler_rule_table_setup.sql`
- **Test Scripts**: `test-gl-decisiontree-api.ps1`, `test-handler-api.ps1`

---

*Document Version: 1.0*  
*Last Updated: October 27, 2025*  
*Rule Engine Version: 1.0.0 (Quarkus 3.26.4)*
