# Transaction API - GL Code Resolution Quick Reference

## Endpoint

```
POST http://localhost:8081/transactions
```

## Request Format

```json
{
  "accountId": <number>,
  "paymentType": "<string>",
  "amount": <decimal>,
  "transactionDate": "<YYYY-MM-DD>",
  "productCode": "<string>",
  "productType": "<string>",
  "financialOperationType": "<string>",
  "currency": "<string>",
  "balanceType": "<string>"
}
```

## GL Lookup Parameters (All Required)

| Parameter | Description | Example Values |
|-----------|-------------|----------------|
| **productCode** | Product code | `3000`, `3500`, `4000` |
| **productType** | Type of product | `TermDeposit`, `Savings` |
| **financialOperationType** | Operation type | `Clearing`, `Transfer`, `Cash` |
| **currency** | Currency code | `USD`, `NZ` |
| **balanceType** | Balance type | `PrincipalBalance`, `LedgerBalance` |

## Valid GL Code Mappings

### Term Deposit (ProductCode: 3500)

| ProductType | FinancialOp | Currency | BalanceType | GL Code |
|-------------|-------------|----------|-------------|---------|
| TermDeposit | Clearing | USD | PrincipalBalance | **CD001** |

### Term Deposit (ProductCode: 3000)

| ProductType | FinancialOp | Currency | BalanceType | GL Code |
|-------------|-------------|----------|-------------|---------|
| TermDeposit | Clearing | NZ | PrincipalBalance | **CD002** |

### Savings (ProductCode: 4000)

| ProductType | FinancialOp | Currency | BalanceType | GL Code |
|-------------|-------------|----------|-------------|---------|
| Savings | Transfer | USD | LedgerBalance | **GL001** |
| Savings | Transfer | NZ | LedgerBalance | **GL002** |
| Savings | Cash | USD | LedgerBalance | **GL003** |
| Savings | Clearing | USD | PrincipalBalance | **SAV001** |
| Savings | Clearing | NZ | PrincipalBalance | **SAV002** |
| Savings | Transfer | USD | PrincipalBalance | **SAV003** |

## Example Requests

### Example 1: Term Deposit - USD

```json
{
  "accountId": 12345,
  "paymentType": "DEPOSIT",
  "amount": 5000.00,
  "transactionDate": "2025-01-15",
  "productCode": "3500",
  "productType": "TermDeposit",
  "financialOperationType": "Clearing",
  "currency": "USD",
  "balanceType": "PrincipalBalance"
}
```

**Expected GL Code**: `CD001`

### Example 2: Savings - Transfer - NZ

```json
{
  "accountId": 12346,
  "paymentType": "TRANSFER",
  "amount": 2000.00,
  "transactionDate": "2025-01-16",
  "productCode": "4000",
  "productType": "Savings",
  "financialOperationType": "Transfer",
  "currency": "NZ",
  "balanceType": "LedgerBalance"
}
```

**Expected GL Code**: `GL002`

### Example 3: Invalid Combination

```json
{
  "accountId": 12347,
  "paymentType": "DEPOSIT",
  "amount": 1000.00,
  "transactionDate": "2025-01-17",
  "productCode": "9999",
  "productType": "InvalidType",
  "financialOperationType": "InvalidOp",
  "currency": "EUR",
  "balanceType": "InvalidBalance"
}
```

**Expected GL Code**: `SUSPENSE`

## Response Format

```json
{
  "transactionId": <number>,
  "accountId": <number>,
  "paymentType": "<string>",
  "amount": <decimal>,
  "transactionDate": "<YYYY-MM-DD>",
  "productCode": "<string>",
  "productType": "<string>",
  "financialOperationType": "<string>",
  "currency": "<string>",
  "balanceType": "<string>",
  "glCode": "<string>"
}
```

## cURL Examples

### Create Transaction

```bash
curl -X POST http://localhost:8081/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 12345,
    "paymentType": "DEPOSIT",
    "amount": 5000.00,
    "transactionDate": "2025-01-15",
    "productCode": "3500",
    "productType": "TermDeposit",
    "financialOperationType": "Clearing",
    "currency": "USD",
    "balanceType": "PrincipalBalance"
  }'
```

### Get Transaction

```bash
curl http://localhost:8081/transactions/1
```

## PowerShell Examples

### Create Transaction

```powershell
$body = @{
    accountId = 12345
    paymentType = "DEPOSIT"
    amount = 5000.00
    transactionDate = "2025-01-15"
    productCode = "3500"
    productType = "TermDeposit"
    financialOperationType = "Clearing"
    currency = "USD"
    balanceType = "PrincipalBalance"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/transactions" `
  -Method Post `
  -Body $body `
  -ContentType "application/json"
```

### Get Transaction

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/transactions/1" -Method Get
```

## Test Script

Run all test scenarios:

```powershell
.\test-transaction-gl-decisiontree.ps1
```

## Important Notes

⚠️ **All 5 GL lookup parameters are required** for EXACT_MATCH strategy  
⚠️ **Case-sensitive** - "TermDeposit" ≠ "termdeposit"  
⚠️ **No wildcards** - All levels must match exactly  
⚠️ **Default to SUSPENSE** - If no match found  

## Troubleshooting

### GL Code returns "SUSPENSE"

**Possible causes**:
1. Typo in parameter values (case-sensitive)
2. Combination not in database
3. Missing any of the 5 required parameters

**Solution**:
- Verify exact spelling and case
- Check database: `SELECT * FROM gl_rule_config`
- Ensure all 5 parameters are provided

### 400 Bad Request

**Possible causes**:
1. Missing required field
2. Invalid JSON format
3. Invalid data type

**Solution**:
- Verify all required fields are present
- Validate JSON syntax
- Check data types (numbers, strings, dates)
