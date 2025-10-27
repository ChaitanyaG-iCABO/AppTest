# Rule Engine Architecture

## Overview

The Rule Engine is a **pure evaluation engine** that does not store rules in its own database. Each functional area/application is responsible for storing rules in their own database in JSON format.

## Two Evaluation Modes

### 1. **Evaluate with Rule JSON** (Direct Evaluation)
Applications pass the complete rule JSON to the rule engine for evaluation.

**Example:**
```java
// Build context
GLRuleContext context = new GLRuleContext();
context.setFinancialOperationType("DEPOSIT");
context.setProductType("SAVINGS");
// ... set other attributes

// Get rule instance
Rule<GLRuleContext, String> rule = ruleInstances.select(
    new RuleTypeQualifierLiteral(RuleType.GL_LOOKUP)
).get();

// Execute rule
String glCode = ruleEngine.executeRule(rule, context);
```

### 2. **Evaluate by Rule Name** (Fetch from App Database)
Applications store rules in their database and pass only the rule name. The rule engine fetches the rule JSON via the `RuleDataRepository` interface.

**Example:**
```java
// Get rule instance
Rule<GLRuleContext, String> rule = ruleInstances.select(
    new RuleTypeQualifierLiteral(RuleType.GL_LOOKUP)
).get();

// Execute rule by name
Map<String, Object> runtimeParams = Map.of("effectiveDate", "2025-01-01");
String glCode = ruleEngine.executeRuleByName(rule, "GL_DEPOSIT_SAVINGS", runtimeParams);
```

## Components

### 1. **Rule Interface**
```java
public interface Rule<C extends RuleContext, T> {
    // Method 1: Evaluate with pre-built context
    T evaluate(C context);
    
    // Method 2: Evaluate by fetching rule JSON by name
    T evaluateByName(String ruleName, Map<String, Object> runtimeParams);
    
    // Get rule type
    RuleType getRuleType();
}
```

### 2. **RuleEngine Class**
```java
@ApplicationScoped
public class RuleEngine {
    // Execute with context
    public <C extends RuleContext,T> T executeRule(Rule<C, T> rule, C context);
    
    // Execute by rule name
    public <C extends RuleContext,T> T executeRuleByName(
        Rule<C, T> rule, String ruleName, Map<String, Object> runtimeParams
    );
    
    // Build canonical rule JSON for storage
    public <C extends RuleContext> JsonNode buildRuleDefinitionJson(RuleType type, C context);
    
    // Build response JSON
    public <C extends RuleContext, T> JsonNode buildResponse(Object value);
}
```

### 3. **RuleDataRepository Interface** (Must be implemented by each app)
```java
public interface RuleDataRepository {
    // Fetch rule data for loading into resolver (e.g., GL rules tree)
    <T> List<T> findAllByType(String ruleType, Class<T> dataClass);
    
    // Fetch rule JSON by name for evaluation
    Map<String, Object> getRuleJsonByName(String ruleName);
    
    // Reload rules
    void reload(String ruleType);
    
    // Check if repository supports a rule type
    boolean supports(String ruleType);
}
```

## Application Responsibilities

### Each functional area application must:

1. **Store Rules in Their Database**
   - Store rules as JSON in their database
   - Use consistent JSON format provided by `buildRuleDefinitionJson()`

2. **Implement RuleDataRepository Interface**
   ```java
   @ApplicationScoped
   public class MyAppRuleRepository implements RuleDataRepository {
       
       @Override
       public Map<String, Object> getRuleJsonByName(String ruleName) {
           // Fetch from your database
           RuleEntity entity = repository.findByName(ruleName);
           return mapper.convertValue(entity.getRuleJson(), Map.class);
       }
       
       @Override
       public <T> List<T> findAllByType(String ruleType, Class<T> dataClass) {
           // Fetch all rules of a type (for GL tree building, etc.)
       }
       
       @Override
       public void reload(String ruleType) {
           // Reload logic
       }
       
       @Override
       public boolean supports(String ruleType) {
           return "GL_LOOKUP".equals(ruleType); // or other supported types
       }
   }
   ```

3. **Use Canonical JSON Format**
   ```java
   // Build consistent rule JSON for storage
   GLRuleContext context = buildContext();
   JsonNode ruleJson = ruleEngine.buildRuleDefinitionJson(RuleType.GL_LOOKUP, context);
   
   // Store in database
   saveRuleToDatabase(ruleName, ruleJson);
   ```

## Example: GL Rule Storage

### Database Table (in functional app)
```sql
CREATE TABLE gl_rules (
    rule_name VARCHAR(255) PRIMARY KEY,
    rule_type VARCHAR(50) NOT NULL,
    rule_json JSONB NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### Canonical GL Rule JSON Format
```json
{
  "type": "GL_LOOKUP",
  "financialOperationType": "DEPOSIT",
  "productType": "SAVINGS",
  "productCode": "SAV001",
  "paymentType": "ONLINE",
  "currency": "USD",
  "balanceType": "AVAILABLE"
}
```

### Storing a Rule
```java
// Build context
GLRuleContext context = new GLRuleContext();
context.setFinancialOperationType("DEPOSIT");
context.setProductType("SAVINGS");
context.setProductCode("SAV001");
// ... set other attributes

// Build canonical JSON
JsonNode ruleJson = ruleEngine.buildRuleDefinitionJson(RuleType.GL_LOOKUP, context);

// Save to database
glRuleRepository.save(new GlRuleEntity("GL_DEPOSIT_SAVINGS", "GL_LOOKUP", ruleJson));
```

### Evaluating a Stored Rule
```java
// Fetch and evaluate
Rule<GLRuleContext, String> rule = ruleInstances.select(
    new RuleTypeQualifierLiteral(RuleType.GL_LOOKUP)
).get();

String glCode = ruleEngine.executeRuleByName(rule, "GL_DEPOSIT_SAVINGS", null);
```

## Benefits

1. **Separation of Concerns**
   - Rule engine: Pure evaluation logic
   - Applications: Rule storage and retrieval

2. **Consistency**
   - `buildRuleDefinitionJson()` ensures consistent JSON format across all apps

3. **Flexibility**
   - Apps can store rules in any database
   - Apps control rule lifecycle (CRUD operations)

4. **Reusability**
   - Rule engine is stateless and reusable across applications
   - No database dependencies in core engine

5. **Two Modes of Operation**
   - Direct evaluation with JSON (for ad-hoc rules)
   - Evaluation by name (for stored rules)

## Module Structure

### quarkus-rule-engine-core
- Pure business logic (no database, no REST)
- Rule interface and implementations
- RuleEngine
- RuleDataRepository interface
- Context classes
- Resolvers

### quarkus-rule-engine-api
- REST endpoints
- Exposes rule evaluation via HTTP
- Depends on core module
- Optional module (apps can use core directly)

### Functional Apps (quarkus-transaction, quarkus-account, etc.)
- Implement RuleDataRepository
- Store rules in their own database
- Call rule engine for evaluation
