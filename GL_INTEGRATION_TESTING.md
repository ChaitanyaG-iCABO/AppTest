# GL Integration Testing Guide

## Prerequisites

1. **PostgreSQL databases running**:
   - `mytrndb` on port 5432 (for quarkus-transaction)
   - GL_RULE table populated with test data

2. **Both applications started**:
   - quarkus-rule-engine on port 8080
   - quarkus-transaction on port 8081

## Test Data Setup

Run the GL rules initialization script in the transaction database:

```sql
-- From quarkus-transaction/src/main/resources/gl_rules_init.sql
INSERT INTO gl_rule (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES 
    ('TRANSFER', 'SAVINGS', '4000', 'CREDIT', 'USD', 'AVAILABLE', 'GL001'),
    ('TRANSFER', 'SAVINGS', NULL, 'CREDIT', 'USD', 'AVAILABLE', 'GL002'),
    ('TRANSFER', 'SAVINGS', '4200', 'CREDIT', 'USD', 'AVAILABLE', 'GL003'),
    ('TRANSFER', 'SAVINGS', NULL, 'CREDIT', NULL, NULL, 'GL004'),
    (NULL, NULL, NULL, NULL, NULL, NULL, 'SUSPENCE');
```

## Test Cases

### Test 1: Exact Match (productCode=4000)
**Expected GL Code**: GL001 (specificity=6)

```powershell
$body = @{
    accountId = 12345
    paymentType = "CREDIT"
    amount = 1000.00
    transactionDate = "2025-10-15"
    financialOperationType = "TRANSFER"
    productType = "SAVINGS"
    productCode = "4000"
    currency = "USD"
    balanceType = "AVAILABLE"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response**:
```json
{
  "transactionId": 1,
  "accountId": 12345,
  "paymentType": "CREDIT",
  "amount": 1000.0,
  "transactionDate": "2025-10-15",
  "financialOperationType": "TRANSFER",
  "productType": "SAVINGS",
  "productCode": "4000",
  "currency": "USD",
  "balanceType": "AVAILABLE",
  "glCode": "GL001"
}
```

---

### Test 2: Partial Match (productCode=4200)
**Expected GL Code**: GL003 (specificity=6)

```powershell
$body = @{
    accountId = 12346
    paymentType = "CREDIT"
    amount = 2000.00
    transactionDate = "2025-10-15"
    financialOperationType = "TRANSFER"
    productType = "SAVINGS"
    productCode = "4200"
    currency = "USD"
    balanceType = "AVAILABLE"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response**:
```json
{
  ...
  "glCode": "GL003"
}
```

---

### Test 3: Wildcard Match (productCode=null)
**Expected GL Code**: GL002 (specificity=5, matches wildcard productCode)

```powershell
$body = @{
    accountId = 12347
    paymentType = "CREDIT"
    amount = 3000.00
    transactionDate = "2025-10-15"
    financialOperationType = "TRANSFER"
    productType = "SAVINGS"
    productCode = $null
    currency = "USD"
    balanceType = "AVAILABLE"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response**:
```json
{
  ...
  "productCode": null,
  "glCode": "GL002"
}
```

---

### Test 4: Lower Specificity Match
**Expected GL Code**: GL004 (specificity=3, only financialOp/productType/paymentType match)

```powershell
$body = @{
    accountId = 12348
    paymentType = "CREDIT"
    amount = 4000.00
    transactionDate = "2025-10-15"
    financialOperationType = "TRANSFER"
    productType = "SAVINGS"
    productCode = "9999"
    currency = "EUR"
    balanceType = "LEDGER"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response**:
```json
{
  ...
  "currency": "EUR",
  "glCode": "GL004"
}
```

---

### Test 5: Suspense Fallback (no match)
**Expected GL Code**: SUSPENCE (specificity=0, catch-all rule)

```powershell
$body = @{
    accountId = 12349
    paymentType = "DEBIT"
    amount = 5000.00
    transactionDate = "2025-10-15"
    financialOperationType = "WITHDRAWAL"
    productType = "CHECKING"
    productCode = $null
    currency = "GBP"
    balanceType = $null
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response**:
```json
{
  ...
  "financialOperationType": "WITHDRAWAL",
  "productType": "CHECKING",
  "glCode": "SUSPENCE"
}
```

---

## Verification Queries

### Check all created transactions
```sql
SELECT 
    transaction_id,
    account_id,
    financial_operation_type,
    product_type,
    product_code,
    gl_code,
    amount
FROM transactions
ORDER BY transaction_id;
```

**Expected Results**:
| transaction_id | account_id | financial_operation_type | product_type | product_code | gl_code | amount |
|---------------|-----------|-------------------------|--------------|--------------|---------|--------|
| 1 | 12345 | TRANSFER | SAVINGS | 4000 | GL001 | 1000 |
| 2 | 12346 | TRANSFER | SAVINGS | 4200 | GL003 | 2000 |
| 3 | 12347 | TRANSFER | SAVINGS | null | GL002 | 3000 |
| 4 | 12348 | TRANSFER | SAVINGS | 9999 | GL004 | 4000 |
| 5 | 12349 | WITHDRAWAL | CHECKING | null | SUSPENCE | 5000 |

---

## Direct Rule Engine Testing (Optional)

You can also test the rule engine directly via its REST API:

```powershell
$body = @{
    type = "GL_LOOKUP"
    financialOperationType = "TRANSFER"
    productType = "SAVINGS"
    productCode = "4000"
    paymentType = "CREDIT"
    currency = "USD"
    balanceType = "AVAILABLE"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/rules/evaluate?format=evaluation" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response (evaluation format)**:
```json
{
  "value": "GL001",
  "valueType": "String"
}
```

**Compact format** (for rule definition storage):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/rules/evaluate?format=definition" -Method POST -Body $body -ContentType "application/json"
```

**Expected Response (definition format)**:
```json
{
  "type": "GL_LOOKUP",
  "financialOperationType": "TRANSFER",
  "productType": "SAVINGS",
  "productCode": "4000",
  "paymentType": "CREDIT",
  "currency": "USD",
  "balanceType": "AVAILABLE"
}
```

---

## Troubleshooting

### Issue: "SUSPENCE" always returned
**Cause**: GL_RULE table empty or GlRuleResolver not loaded
**Solution**: 
1. Check `gl_rules_init.sql` was executed
2. Restart quarkus-transaction app (triggers `@Observes StartupEvent`)
3. Check logs for "Loading GL rules into tree..."

### Issue: NullPointerException
**Cause**: GLResolverService not injected
**Solution**: 
1. Verify `GLResolverServiceImpl` has `@ApplicationScoped`
2. Check both apps are in same CDI context (same JVM if using dev mode)
3. Verify quarkus-transaction depends on quarkus-rule-engine in pom.xml

### Issue: GL code not stored in database
**Cause**: Database schema not updated
**Solution**: 
1. Quarkus auto-update should add columns (`quarkus.hibernate-orm.database.generation=update`)
2. Or manually run ALTER TABLE commands (see GL_INTEGRATION_SUMMARY.md)

---

## Performance Testing

### Load Test (100 transactions)
```powershell
1..100 | ForEach-Object {
    $body = @{
        accountId = (Get-Random -Minimum 10000 -Maximum 99999)
        paymentType = @("CREDIT", "DEBIT")[Get-Random -Maximum 2]
        amount = (Get-Random -Minimum 100 -Maximum 10000)
        transactionDate = "2025-10-15"
        financialOperationType = "TRANSFER"
        productType = "SAVINGS"
        productCode = @("4000", "4200", $null)[Get-Random -Maximum 3]
        currency = "USD"
        balanceType = "AVAILABLE"
    } | ConvertTo-Json
    
    Invoke-RestMethod -Uri "http://localhost:8081/transactions" -Method POST -Body $body -ContentType "application/json" | Out-Null
    Write-Host "Created transaction $_"
}
```

**Check distribution**:
```sql
SELECT gl_code, COUNT(*) as count
FROM transactions
GROUP BY gl_code
ORDER BY count DESC;
```

---

## Success Criteria

✅ All 5 test cases return expected GL codes  
✅ GL attributes stored correctly in transactions table  
✅ Rule engine logs show GL resolution flow  
✅ No errors in application logs  
✅ Performance: <100ms per transaction for GL resolution

---

**Last Updated**: October 15, 2025
