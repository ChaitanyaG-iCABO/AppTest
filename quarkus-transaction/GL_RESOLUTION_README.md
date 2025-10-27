# GL Code Resolution - Tree-Based Matcher

## Overview

This module resolves General Ledger (GL) codes using a **specificity-based tree algorithm**. It supports wildcard matching where NULL/empty database columns act as "match any value".

## Data Structure: 6-Level Specificity Tree

### Tree Structure

```
Root
 ├─ [Transfer] (financialOperationType)
 │   ├─ [Savings] (productType)
 │   │   ├─ [*] (productCode wildcard)
 │   │   │   ├─ [Credit] (paymentType)
 │   │   │   │   ├─ [USD] (currency)
 │   │   │   │   │   └─ [LedgerBalance] (balanceType) → GL002 (specificity=5)
 │   │   │   └─ [*] (paymentType wildcard)
 │   │   │       ├─ [*] → SUSPENCE (specificity=2)
 │   │   ├─ [4000] (productCode exact)
 │   │       ├─ [Credit]
 │   │       │   └─ [USD]
 │   │       │       └─ [LedgerBalance] → GL001 (specificity=6)
 │   │       └─ [*] (paymentType wildcard)
 │   │           └─ [USD]
 │   │               └─ [LedgerBalance] → GL003 (specificity=5)
 │   └─ [*] (productType wildcard) → SUSPENCE (specificity=1)
 └─ [*] (all wildcards) → SUSPENCE (specificity=0)
```

### Level Order (Fixed Traversal)
1. **financialOperationType**
2. **productType**
3. **productCode**
4. **paymentType**
5. **currency**
6. **balanceType**

## Algorithm

### Insertion (on startup)
1. Load all `gl_rule` rows from database
2. For each rule:
   - Navigate down 6 levels
   - Use literal value OR `"*"` (for NULL/empty columns)
   - Store rule at leaf node with precomputed specificity

### Resolution (on each request)
1. **DFS Traversal**: Starting from root, at each level:
   - Try exact-match child first (e.g., "Transfer")
   - Then try wildcard child `"*"`
2. **Candidate Collection**: Gather all matching rules at leaf nodes
3. **Best Match Selection**:
   - Primary: Highest specificity (most non-null columns)
   - Tie-break: Lowest `rule.id` (earlier inserted)
4. **Fallback**: Return suspense GL if no match

### Specificity Calculation
```
specificity = count of non-null columns in rule
```

Examples:
- All wildcards: `specificity = 0`
- Transfer + Savings: `specificity = 2`
- Transfer + Savings + Credit + USD + LedgerBalance: `specificity = 5`
- Transfer + Savings + 4000 + Credit + USD + LedgerBalance: `specificity = 6` (max)

## Examples from Your Screenshot

### Example 1: Request without ProductCode
**Request:**
```json
{
  "financialOperationType": "Transfer",
  "productType": "Savings",
  "productCode": null,
  "paymentType": "Credit",
  "currency": "USD",
  "balanceType": "LedgerBalance"
}
```

**Tree Traversal:**
1. Transfer → exact match
2. Savings → exact match
3. null → matches `[*]` wildcard
4. Credit → exact match
5. USD → exact match
6. LedgerBalance → exact match
→ **Result: GL002** (specificity=5)

**Why not GL001?** GL001 requires productCode="4000", but request has no productCode, so exact branch fails. Rule GL002 uses wildcard for productCode, so it matches.

### Example 2: Request with ProductCode=4200 (not in rules)
**Request:**
```json
{
  "financialOperationType": "Transfer",
  "productType": "Savings",
  "productCode": "4200",
  "paymentType": "Credit",
  "currency": "USD",
  "balanceType": "LedgerBalance"
}
```

**Tree Traversal:**
1. Transfer → exact
2. Savings → exact
3. "4200" → no exact child for "4200", try wildcard `[*]`
4. Credit → exact (within wildcard branch)
5. USD → exact
6. LedgerBalance → exact
→ **Result: GL002** (specificity=5)

**Why not GL001?** GL001 path requires productCode="4000", which doesn't match "4200". GL002 uses wildcard, so it matches any productCode.

### Example 3: Request with ProductCode=4000
**Request:**
```json
{
  "financialOperationType": "Transfer",
  "productType": "Savings",
  "productCode": "4000",
  "paymentType": "Credit",
  "currency": "USD",
  "balanceType": "LedgerBalance"
}
```

**Tree Traversal (finds 2 candidates):**
1. Exact path: Transfer → Savings → 4000 → Credit → USD → LedgerBalance → **GL001** (specificity=6)
2. Wildcard path: Transfer → Savings → `*` → Credit → USD → LedgerBalance → **GL002** (specificity=5)

→ **Result: GL001** (higher specificity wins)

### Example 4: No Match
**Request:**
```json
{
  "financialOperationType": "Withdraw",
  "productType": "Checking",
  ...
}
```
→ **Result: SUSPENCE** (from most generic rule or configured fallback)

## Database Schema

```sql
CREATE TABLE gl_rule (
    id BIGSERIAL PRIMARY KEY,
    financial_operation_type VARCHAR(50),  -- NULL = wildcard
    product_type VARCHAR(50),               -- NULL = wildcard
    product_code VARCHAR(50),               -- NULL = wildcard
    payment_type VARCHAR(50),               -- NULL = wildcard
    currency VARCHAR(10),                   -- NULL = wildcard
    balance_type VARCHAR(50),               -- NULL = wildcard
    gl_code VARCHAR(50) NOT NULL
);
```

## REST API

### Resolve GL Code
```bash
POST /gl/resolve
Content-Type: application/json

{
  "financialOperationType": "Transfer",
  "productType": "Savings",
  "paymentType": "Credit",
  "currency": "USD",
  "balanceType": "LedgerBalance"
}
```

**Response:**
```json
{
  "glCode": "GL002",
  "request": { ... }
}
```

### Reload Rules (Admin)
```bash
POST /gl/reload
```

### Get Stats
```bash
GET /gl/stats
```

**Response:**
```json
{
  "ruleCount": 5,
  "suspenseGl": "SUSPENCE",
  "treeDepth": 6
}
```

## Performance Characteristics

- **Insertion**: O(6) per rule (constant depth tree)
- **Lookup**: O(2^6) = O(64) worst-case paths (very fast)
- **Memory**: ~O(R × 6) where R = number of rules
- **Cache**: Built once on startup, refreshed on demand

### Optimization Notes
1. **Early Exit**: If exact match with max specificity (6) found, stop searching
2. **Pruning**: Could add heuristic to skip low-specificity branches if better match already found
3. **Caching**: For ultra-high throughput, add LRU cache keyed by request fingerprint

## Why Tree vs SQL?

| Aspect | Tree (This) | SQL ORDER BY specificity |
|--------|-------------|-------------------------|
| Speed | O(64) paths | Full table scan or index |
| Caching | In-memory, instant | Per-request DB hit |
| Complexity | ~200 LOC | 1 query |
| Flexibility | Easy to extend (e.g., add 7th attribute) | Easy to modify |
| Best for | High-throughput, rarely-changing rules | Moderate throughput, frequently-changing rules |

## Extension Points

### Add a 7th Attribute (e.g., "region")
1. Add column to `gl_rule` table
2. Add field to `GlRuleRequest`
3. Update `MAX_LEVEL = 7` in `GlRuleResolver`
4. Add case in `getAttributeValue()`
5. Update `insertRule()` to navigate 7th level

### Custom Tie-Breaking
Change `isBetter()` method to use different logic (e.g., most recent `updated_at`).

### Monitoring
Inject metrics to track:
- Lookup latency
- Cache hit rate
- Specificity distribution of matched rules

## Testing

See `gl_rules_init.sql` for sample data matching your screenshot.

Test cases:
```bash
# Case 1: No productCode → GL002
curl -X POST http://localhost:8080/gl/resolve \
  -H "Content-Type: application/json" \
  -d '{
    "financialOperationType": "Transfer",
    "productType": "Savings",
    "paymentType": "Credit",
    "currency": "USD",
    "balanceType": "LedgerBalance"
  }'

# Case 2: ProductCode 4200 (not configured) → GL002
curl -X POST http://localhost:8080/gl/resolve \
  -H "Content-Type: application/json" \
  -d '{
    "financialOperationType": "Transfer",
    "productType": "Savings",
    "productCode": "4200",
    "paymentType": "Credit",
    "currency": "USD",
    "balanceType": "LedgerBalance"
  }'

# Case 3: ProductCode 4000 (exact match) → GL001
curl -X POST http://localhost:8080/gl/resolve \
  -H "Content-Type: application/json" \
  -d '{
    "financialOperationType": "Transfer",
    "productType": "Savings",
    "productCode": "4000",
    "paymentType": "Credit",
    "currency": "USD",
    "balanceType": "LedgerBalance"
  }'
```

## Troubleshooting

### Rules not loading
- Check logs for "Loading GL rules into tree..."
- Verify database connection
- Check `gl_rule` table exists and has data

### Wrong GL returned
- Enable debug logging: `quarkus.log.category."com.example.rules".level=DEBUG`
- Check rule specificity calculation
- Verify tie-break logic (lower ID wins)

### Suspense returned unexpectedly
- Ensure at least one rule with all wildcards exists
- Check for typos in request attribute values
- Verify case-sensitivity (current impl is case-sensitive)

## Summary

The tree-based resolver provides:
✅ **Fast lookups** (O(64) paths max)  
✅ **Wildcard support** (NULL = any)  
✅ **Specificity-based best match**  
✅ **Deterministic tie-breaking**  
✅ **In-memory caching** (built on startup)  
✅ **Easy to extend** (add attributes, change tie-break)  

Perfect for high-throughput GL resolution with complex matching rules!
