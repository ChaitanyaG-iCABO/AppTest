# GL Integration - Refactored Architecture

## Overview
Refactored GL code resolution to follow clean separation of concerns:
- **Rule-engine**: Contains ALL evaluation logic (tree algorithm)
- **Transaction app**: Provides data access only (repository pattern)

## New Architecture

```
┌─────────────────────────────────────────────────────────┐
│ quarkus-rule-engine (Evaluation Logic)                  │
│                                                          │
│ GLRuleImpl                                              │
│   └─> GlRuleResolver (TREE ALGORITHM)                  │
│       └─> GLRuleRepository (interface)                  │
│           - findAll() : List<GlRule>                    │
│           - reload()                                     │
│                                                          │
│ GlRule (POJO)                                           │
│ GlRuleRequest (DTO)                                     │
└─────────────────────────────────────────────────────────┘
                        ▲
                        │ CDI injection
                        │
┌─────────────────────────────────────────────────────────┐
│ quarkus-transaction (Data Access)                       │
│                                                          │
│ GLRuleRepositoryImpl (implements interface)             │
│   └─> Loads from GL_RULE table                         │
│   └─> Converts JPA entities to POJOs                   │
│                                                          │
│ GlRule (JPA Entity extends PanacheEntity)               │
│ GL_RULE table (PostgreSQL)                              │
└─────────────────────────────────────────────────────────┘
```

## Components

### Rule Engine (quarkus-rule-engine)

#### New Files:
- **`GlRuleResolver`** (resolver package)
  - Tree-based algorithm with DFS traversal
  - Specificity matching logic
  - Injected with `GLRuleRepository` for data access
  
- **`GLRuleRepository`** (repository package) - **Interface**
  - `List<GlRule> findAll()` - Get all rules
  - `void reload()` - Refresh rules
  
- **`GlRule`** (entity package) - **POJO**
  - No JPA annotations
  - `getSpecificity()` method
  - Used by resolver for evaluation
  
- **`GlRuleRequest`** (entity package) - **DTO**
  - 6 transaction attributes
  - Used internally by resolver

#### Updated Files:
- **`GLRuleImpl`**
  - Now injects `GlRuleResolver` directly
  - Converts `GLRuleContext` → `GlRuleRequest`
  - Calls `resolver.resolve()`

### Transaction App (quarkus-transaction)

#### New Files:
- **`GLRuleRepositoryImpl`** (repository package)
  - Implements `GLRuleRepository` interface
  - Loads JPA entities via `GlRule.listAll()`
  - Converts JPA entities → POJOs for rule-engine
  - Returns `List<com.example.rules.entity.GlRule>`

#### Existing Files (unchanged):
- **`GlRule`** (entity package) - JPA Entity
  - Extends `PanacheEntity`
  - Maps to `gl_rule_config` table
  - Has `matches()` method (still used)
  
- **`GLRuleService`** (service package)
  - Still uses `RuleEngine` to evaluate
  - Comment updated to reflect new architecture
  
- **`TransactionResource`**
  - No changes needed
  - Still calls `glRuleService.resolveGLCode()`

#### Removed Files:
- ❌ `GlRuleResolver` (was in transaction app)
- ❌ `GLResolverServiceImpl`
- ❌ `GLResolverService` interface
- ❌ `GlRuleRequest` (now in rule-engine)

## Benefits of Refactored Design

### ✅ Better Separation of Concerns
| Responsibility | Owner |
|---------------|-------|
| Evaluation Logic | Rule-engine |
| Data Access | Transaction app |
| Tree Algorithm | Rule-engine |
| Database | Transaction app |

### ✅ Cleaner Dependencies
- Rule-engine doesn't know about transaction database
- Transaction app only provides data, not logic
- Interface-based contract (`GLRuleRepository`)

### ✅ Reusability
- Other apps can use same resolver by implementing `GLRuleRepository`
- Algorithm centralized in rule-engine
- Consistent evaluation across all consumers

### ✅ Testability
- Resolver can be tested with mock repository
- Algorithm independent of data source
- Easy to swap data providers

## Data Flow

```
POST /transactions
  ├─> GLRuleService.resolveGLCode()
  │   ├─> RuleEngine.executeRule(GL_LOOKUP)
  │   │   └─> GLRuleImpl.evaluate()
  │   │       └─> GlRuleResolver.resolve()
  │   │           └─> GLRuleRepository.findAll() (CDI injection)
  │   │               └─> GLRuleRepositoryImpl (transaction app)
  │   │                   └─> GlRule.listAll() (JPA)
  │   │                       └─> PostgreSQL GL_RULE table
  │   └─> Returns GL code
  └─> Store transaction with GL code
```

## Key Differences from Previous Design

### Before (Service Interface Pattern):
```
Rule-Engine:
  - GLRuleImpl → GLResolverService (interface)
  
Transaction App:
  - GLResolverServiceImpl (implements interface)
  - GlRuleResolver (tree algorithm HERE)
  - GL_RULE table
```

### After (Repository Pattern):
```
Rule-Engine:
  - GLRuleImpl → GlRuleResolver (tree algorithm HERE)
  - GLRuleRepository (interface)
  
Transaction App:
  - GLRuleRepositoryImpl (implements interface)
  - GL_RULE table
```

**The algorithm moved UP to rule-engine!** 🎯

## Migration Notes

### No Changes Needed:
- ✅ Transaction posting still works the same
- ✅ `GLRuleService` API unchanged
- ✅ GL_RULE table structure unchanged
- ✅ Test cases remain valid

### Under the Hood:
- 🔄 Resolver now in rule-engine (was in transaction app)
- 🔄 Data access via repository pattern (was via service pattern)
- 🔄 POJO conversion layer added (JPA entity → POJO)

## Testing

All previous test cases work unchanged:
- productCode=4000 → GL001 ✅
- productCode=4200 → GL003 ✅
- productCode=null → GL002 ✅
- Suspense fallback ✅

No API changes required!

---

**Refactored**: October 15, 2025  
**Architecture**: Repository Pattern + Evaluation in Rule-Engine
