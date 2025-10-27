# Generic Repository Pattern for Rule Data Access

## Overview
Replaced type-specific repository interfaces (GLRuleRepository) with a single **generic repository interface** that can handle any rule type (DATE, BOOLEAN, GL_LOOKUP, etc.).

## New Architecture

```
┌─────────────────────────────────────────────────────────┐
│ quarkus-rule-engine                                      │
│                                                          │
│ RuleDataRepository (GENERIC INTERFACE)                  │
│   - findAllByType(String ruleType, Class<T> dataClass) │
│   - reload(String ruleType)                             │
│   - supports(String ruleType)                           │
│                                                          │
│ GlRuleResolver, DateRuleResolver, etc.                  │
│   └─> Inject RuleDataRepository                        │
│   └─> Call findAllByType("GL_LOOKUP", GlRule.class)    │
└─────────────────────────────────────────────────────────┘
                        ▲
                        │ CDI injection
                        │
┌─────────────────────────────────────────────────────────┐
│ quarkus-transaction (implements interface)               │
│                                                          │
│ GLRuleRepositoryImpl implements RuleDataRepository     │
│   - supports("GL_LOOKUP") → true                       │
│   - supports("DATE") → false                            │
│   - findAllByType("GL_LOOKUP", ...) → loads data       │
└─────────────────────────────────────────────────────────┘
                        ▲
                        │
┌─────────────────────────────────────────────────────────┐
│ quarkus-account (implements interface)                   │
│                                                          │
│ DateRuleRepositoryImpl implements RuleDataRepository   │
│   - supports("DATE") → true                             │
│   - supports("GL_LOOKUP") → false                       │
│   - findAllByType("DATE", ...) → loads data            │
└─────────────────────────────────────────────────────────┘
```

## Benefits

### ✅ **Single Generic Interface**
- No need for `GLRuleRepository`, `DateRuleRepository`, `BooleanRuleRepository`
- One interface to rule them all! 🎯

### ✅ **Type-Safe Generics**
```java
// Rule-engine can fetch any type of data
List<GlRule> glRules = repository.findAllByType("GL_LOOKUP", GlRule.class);
List<DateRule> dateRules = repository.findAllByType("DATE", DateRule.class);
```

### ✅ **Multi-App Support**
- Transaction app implements for GL_LOOKUP
- Account app implements for DATE/BOOLEAN
- Each app declares what it supports via `supports()` method

### ✅ **Dynamic Discovery**
```java
// Rule-engine can check if a repository supports a rule type
if (repository.supports("GL_LOOKUP")) {
    List<GlRule> rules = repository.findAllByType("GL_LOOKUP", GlRule.class);
}
```

## Interface Definition

### RuleDataRepository
```java
public interface RuleDataRepository {
    /**
     * Get all rule data for a specific type
     */
    <T> List<T> findAllByType(String ruleType, Class<T> dataClass);
    
    /**
     * Reload rules for a specific type
     */
    void reload(String ruleType);
    
    /**
     * Check if this repository supports a rule type
     */
    boolean supports(String ruleType);
}
```

## Implementation Example (Transaction App)

```java
@ApplicationScoped
public class GLRuleRepositoryImpl implements RuleDataRepository {
    
    @Override
    public <T> List<T> findAllByType(String ruleType, Class<T> dataClass) {
        // Only handle GL_LOOKUP
        if (!RuleType.GL_LOOKUP.name().equals(ruleType)) {
            return Collections.emptyList();
        }
        
        // Load from database
        List<GlRule> jpaEntities = GlRule.listAll();
        
        // Convert to POJOs
        List<com.example.rules.entity.GlRule> pojos = jpaEntities.stream()
            .map(this::convertToPojo)
            .collect(Collectors.toList());
        
        return (List<T>) pojos;
    }
    
    @Override
    public boolean supports(String ruleType) {
        return RuleType.GL_LOOKUP.name().equals(ruleType);
    }
    
    @Override
    public void reload(String ruleType) {
        // Trigger reload logic
    }
}
```

## Resolver Usage (Rule-Engine)

### Before (Specific Interface):
```java
@ApplicationScoped
public class GlRuleResolver {
    @Inject
    GLRuleRepository repository;  // ❌ Type-specific
    
    public void loadRules() {
        List<GlRule> rules = repository.findAll();
    }
}
```

### After (Generic Interface):
```java
@ApplicationScoped
public class GlRuleResolver {
    @Inject
    RuleDataRepository repository;  // ✅ Generic
    
    public void loadRules() {
        List<GlRule> rules = repository.findAllByType(
            RuleType.GL_LOOKUP.name(), 
            GlRule.class
        );
    }
}
```

## Future Extensions

### Adding New Rule Types
When adding a new rule type (e.g., STRING, NUMBER):

**1. Rule-Engine** (evaluation logic):
```java
public class StringRuleResolver {
    @Inject
    RuleDataRepository repository;
    
    public void loadRules() {
        List<StringRule> rules = repository.findAllByType(
            RuleType.STRING.name(), 
            StringRule.class
        );
    }
}
```

**2. App Implementation** (data access):
```java
@ApplicationScoped
public class MyRuleRepositoryImpl implements RuleDataRepository {
    
    @Override
    public <T> List<T> findAllByType(String ruleType, Class<T> dataClass) {
        return switch (ruleType) {
            case "GL_LOOKUP" -> loadGlRules();
            case "DATE" -> loadDateRules();
            case "STRING" -> loadStringRules();  // NEW
            default -> Collections.emptyList();
        };
    }
    
    @Override
    public boolean supports(String ruleType) {
        return Set.of("GL_LOOKUP", "DATE", "STRING").contains(ruleType);
    }
}
```

## Key Advantages

| Aspect | Old (Specific Interfaces) | New (Generic Interface) |
|--------|-------------------------|------------------------|
| Interfaces | GLRuleRepository, DateRuleRepository, ... | **One** RuleDataRepository |
| Type Safety | ✅ Strong typing | ✅ Strong typing (generics) |
| Extensibility | Need new interface per type | ✅ Same interface for all |
| Discovery | N/A | ✅ supports() method |
| Maintainability | Multiple interfaces | ✅ Single contract |

## Migration Notes

### Changed Files:

**Rule-Engine**:
- ✅ Created `RuleDataRepository` (generic interface)
- ✅ Updated `GlRuleResolver` to use `RuleDataRepository`
- ❌ Removed `GLRuleRepository` (old specific interface)

**Transaction App**:
- ✅ Updated `GLRuleRepositoryImpl` to implement `RuleDataRepository`
- ✅ Added `supports()` method
- ✅ Changed `findAll()` → `findAllByType()`

### No Changes Needed:
- ✅ GL resolution logic (tree algorithm)
- ✅ Transaction posting workflow
- ✅ Rule evaluation API
- ✅ Test cases

## Testing

All previous functionality works:
```bash
# GL resolution still works
POST /transactions
{
  "financialOperationType": "TRANSFER",
  "productType": "SAVINGS",
  ...
}

# Rule-engine dynamically loads GL data
repository.findAllByType("GL_LOOKUP", GlRule.class)
```

---

**Refactored**: October 15, 2025  
**Pattern**: Generic Repository Interface  
**Benefits**: Single interface for all rule types, type-safe, extensible
