# REST API Examples for Rule Engine

This document provides comprehensive examples for using the Rule Engine REST API with the new unified JSON format.

## Base URL
```
POST http://localhost:8080/rules/evaluate
Content-Type: application/json
```

---

## 1. BOOLEAN Rule Examples

### Example 1.1: Age Verification (Single Condition)

**Request:**
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "definition": {
    "logic": "AND",
    "conditions": [
      {
        "field": "age",
        "operator": ">=",
        "value": 18,
        "valueType": "number"
      }
    ]
  },
  "fieldValues": {
    "age": 25
  }
}
```

**Response:**
```json
{
  "ruleType": "BOOLEAN",
  "result": true
}
```

### Example 1.2: Loan Eligibility (Multiple Conditions with AND)

**Request:**
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "definition": {
    "logic": "AND",
    "conditions": [
      {
        "field": "age",
        "operator": ">=",
        "value": 21,
        "valueType": "number"
      },
      {
        "field": "creditScore",
        "operator": ">=",
        "value": 650,
        "valueType": "number"
      },
      {
        "field": "income",
        "operator": ">",
        "value": 50000,
        "valueType": "number"
      }
    ]
  },
  "fieldValues": {
    "age": 30,
    "creditScore": 720,
    "income": 80000
  }
}
```

**Response:**
```json
{
  "ruleType": "BOOLEAN",
  "result": true
}
```

### Example 1.3: Account Status Check (OR Logic)

**Request:**
```json
{
  "type": "rule",
  "ruleType": "BOOLEAN",
  "definition": {
    "logic": "OR",
    "conditions": [
      {
        "field": "accountStatus",
        "operator": "==",
        "value": "ACTIVE",
        "valueType": "string"
      },
      {
        "field": "accountStatus",
        "operator": "==",
        "value": "PENDING",
        "valueType": "string"
      }
    ]
  },
  "fieldValues": {
    "accountStatus": "PENDING"
  }
}
```

**Response:**
```json
{
  "ruleType": "BOOLEAN",
  "result": true
}
```

---

## 2. DATE_PERIOD Rule Examples

### Example 2.1: Term Deposit Maturity Date (Simple)

**Request:**
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "definition": {
    "baseDate": "accountOpeningDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "YEARS",
        "durationValue": 2
      }
    ]
  },
  "fieldValues": {
    "accountOpeningDate": "2024-01-15"
  }
}
```

**Response:**
```json
{
  "ruleType": "DATE_PERIOD",
  "result": "2026-01-15"
}
```

### Example 2.2: Contract End Date (Multiple Operations)

**Request:**
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "definition": {
    "baseDate": "contractStartDate",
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
  },
  "fieldValues": {
    "contractStartDate": "2024-06-01"
  }
}
```

**Response:**
```json
{
  "ruleType": "DATE_PERIOD",
  "result": "2025-05-31"
}
```

### Example 2.3: Grace Period Calculation

**Request:**
```json
{
  "type": "rule",
  "ruleType": "DATE_PERIOD",
  "definition": {
    "baseDate": "dueDate",
    "operations": [
      {
        "operation": "ADD",
        "durationType": "DAYS",
        "durationValue": 30
      }
    ]
  },
  "fieldValues": {
    "dueDate": "2024-10-24"
  }
}
```

**Response:**
```json
{
  "ruleType": "DATE_PERIOD",
  "result": "2024-11-23"
}
```

---

## 3. GL_LOOKUP Rule Examples

### Example 3.1: Interest Credit GL Code

**Request:**
```json
{
  "type": "rule",
  "ruleType": "GL_LOOKUP",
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

**Response:**
```json
{
  "ruleType": "GL_LOOKUP",
  "result": "GL-INT-TD-USD"
}
```

### Example 3.2: Fee Debit GL Code

**Request:**
```json
{
  "type": "rule",
  "ruleType": "GL_LOOKUP",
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

**Response:**
```json
{
  "ruleType": "GL_LOOKUP",
  "result": "GL-FEE-SAV-USD"
}
```

---

## 4. RuleSet Examples

### Example 4.1: Loan Eligibility RuleSet (Homogeneous - Boolean AND)

**Request:**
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
  ],
  "sharedFieldValues": {
    "age": 30,
    "creditScore": 720,
    "income": 80000
  }
}
```

**Response:**
```json
{
  "ruleSetName": "LoanEligibility",
  "returnType": "boolean",
  "aggregatedResult": true,
  "results": {
    "CheckAge": true,
    "CheckCreditScore": true,
    "CheckIncome": true
  }
}
```

### Example 4.2: Premium Customer Check (Homogeneous - Boolean OR)

**Request:**
```json
{
  "type": "ruleSet",
  "name": "PremiumCustomerCheck",
  "returnType": "boolean",
  "logic": "OR",
  "rules": [
    { "ref": "HighBalance" },
    { "ref": "LongTermCustomer" },
    { "ref": "GoldCardHolder" }
  ],
  "sharedFieldValues": {
    "balance": 50000,
    "customerSince": "2018-01-01",
    "cardType": "SILVER"
  }
}
```

**Response:**
```json
{
  "ruleSetName": "PremiumCustomerCheck",
  "returnType": "boolean",
  "aggregatedResult": true,
  "results": {
    "HighBalance": false,
    "LongTermCustomer": true,
    "GoldCardHolder": false
  }
}
```

### Example 4.3: Customer Profile (Heterogeneous - Context)

**Request:**
```json
{
  "type": "ruleSet",
  "name": "CustomerProfile",
  "returnType": "context",
  "logic": "none",
  "rules": [
    { "ref": "IsCustomerActive" },
    { "ref": "CalculateMaturityDate" },
    { "ref": "GetAccountBalance" },
    { "ref": "GetInterestGLCode" }
  ],
  "sharedFieldValues": {
    "customerId": "C12345",
    "accountOpeningDate": "2022-01-15"
  },
  "ruleSpecificValues": {
    "GetAccountBalance": {
      "accountType": "TERM_DEPOSIT"
    },
    "GetInterestGLCode": {
      "productType": "TERM_DEPOSIT",
      "currency": "USD"
    }
  }
}
```

**Response:**
```json
{
  "ruleSetName": "CustomerProfile",
  "returnType": "context",
  "results": {
    "IsCustomerActive": true,
    "CalculateMaturityDate": "2024-01-15",
    "GetAccountBalance": 15000.0,
    "GetInterestGLCode": "GL-INT-TD-USD"
  }
}
```

### Example 4.4: Account Validation with Rule Parameters

**Request:**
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
        "threshold": 1000,
        "accountType": "SAVINGS"
      }
    },
    {
      "ref": "AccountAge",
      "params": {
        "minimumMonths": 6
      }
    },
    {
      "ref": "RecentActivity",
      "params": {
        "daysInactive": 30
      }
    }
  ],
  "sharedFieldValues": {
    "balance": 1500,
    "accountOpenDate": "2024-01-01",
    "lastTransactionDate": "2024-10-10"
  }
}
```

**Response:**
```json
{
  "ruleSetName": "AccountValidation",
  "returnType": "boolean",
  "aggregatedResult": true,
  "results": {
    "MinimumBalance": true,
    "AccountAge": true,
    "RecentActivity": true
  }
}
```

### Example 4.5: Transaction Processing Workflow (Heterogeneous)

**Request:**
```json
{
  "type": "ruleSet",
  "name": "TransactionProcessing",
  "returnType": "context",
  "logic": "none",
  "rules": [
    { "ref": "ValidateTransaction" },
    { "ref": "CalculateFees" },
    { "ref": "DetermineDebitGLCode" },
    { "ref": "DetermineCreditGLCode" },
    { "ref": "CalculateValueDate" }
  ],
  "sharedFieldValues": {
    "transactionType": "WITHDRAWAL",
    "amount": 5000.00,
    "accountType": "SAVINGS",
    "currency": "USD",
    "transactionDate": "2024-10-24"
  },
  "ruleSpecificValues": {
    "DetermineDebitGLCode": {
      "balanceType": "PRINCIPAL"
    },
    "DetermineCreditGLCode": {
      "paymentType": "CASH"
    }
  }
}
```

**Response:**
```json
{
  "ruleSetName": "TransactionProcessing",
  "returnType": "context",
  "results": {
    "ValidateTransaction": true,
    "CalculateFees": 2.50,
    "DetermineDebitGLCode": "GL-SAV-PRINCIPAL-USD",
    "DetermineCreditGLCode": "GL-CASH-USD",
    "CalculateValueDate": "2024-10-24"
  }
}
```

---

## 5. cURL Examples

### BOOLEAN Rule
```bash
curl -X POST http://localhost:8080/rules/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "type": "rule",
    "ruleType": "BOOLEAN",
    "definition": {
      "logic": "AND",
      "conditions": [
        {
          "field": "age",
          "operator": ">=",
          "value": 18,
          "valueType": "number"
        }
      ]
    },
    "fieldValues": {
      "age": 25
    }
  }'
```

### DATE_PERIOD Rule
```bash
curl -X POST http://localhost:8080/rules/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "type": "rule",
    "ruleType": "DATE_PERIOD",
    "definition": {
      "baseDate": "accountOpeningDate",
      "operations": [
        {
          "operation": "ADD",
          "durationType": "YEARS",
          "durationValue": 2
        }
      ]
    },
    "fieldValues": {
      "accountOpeningDate": "2024-01-15"
    }
  }'
```

### RuleSet (Homogeneous)
```bash
curl -X POST http://localhost:8080/rules/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "type": "ruleSet",
    "name": "LoanEligibility",
    "returnType": "boolean",
    "logic": "AND",
    "rules": [
      { "ref": "CheckAge" },
      { "ref": "CheckCreditScore" }
    ],
    "sharedFieldValues": {
      "age": 30,
      "creditScore": 720
    }
  }'
```

### RuleSet (Heterogeneous)
```bash
curl -X POST http://localhost:8080/rules/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "type": "ruleSet",
    "name": "CustomerProfile",
    "returnType": "context",
    "logic": "none",
    "rules": [
      { "ref": "IsCustomerActive" },
      { "ref": "CalculateMaturityDate" }
    ],
    "sharedFieldValues": {
      "customerId": "C12345",
      "accountOpeningDate": "2022-01-15"
    }
  }'
```

---

## 6. Error Handling Examples

### Missing Required Field
**Request:**
```json
{
  "type": "rule"
}
```

**Response (400 Bad Request):**
```json
{
  "error": "Missing 'ruleType' field"
}
```

### Invalid Rule Type
**Request:**
```json
{
  "type": "rule",
  "ruleType": "INVALID_TYPE",
  "definition": {}
}
```

**Response (400 Bad Request):**
```json
{
  "error": "No enum constant com.example.rules.RuleType.INVALID_TYPE"
}
```

### Invalid Execution Type
**Request:**
```json
{
  "type": "invalidType"
}
```

**Response (400 Bad Request):**
```json
{
  "error": "Invalid type: invalidType. Use 'rule' or 'ruleSet'."
}
```

---

## 7. Testing with Postman

### Collection Setup

1. **Create Collection**: "Rule Engine API"
2. **Set Base URL Variable**: `{{baseUrl}}` = `http://localhost:8080`
3. **Create Folders**:
   - BOOLEAN Rules
   - DATE_PERIOD Rules
   - GL_LOOKUP Rules
   - RuleSets - Homogeneous
   - RuleSets - Heterogeneous

### Sample Request Configuration

- **Method**: POST
- **URL**: `{{baseUrl}}/rules/evaluate`
- **Headers**: 
  - `Content-Type`: `application/json`
- **Body**: Raw JSON (copy from examples above)

---

## 8. Key Points

### Individual Rules
- Use `"type": "rule"`
- Specify `"ruleType"` (BOOLEAN, DATE_PERIOD, GL_LOOKUP)
- Put rule logic in `"definition"` object
- Provide runtime data in `"fieldValues"`

### RuleSets
- Use `"type": "ruleSet"`
- Specify `"returnType"` (boolean, context)
- Specify `"logic"` (AND, OR, none)
- List rules in `"rules"` array
- Use `"sharedFieldValues"` for common data
- Use `"ruleSpecificValues"` for rule-specific data
- Use `"params"` in rule references for overrides

### Response Structure
- Individual rules: `{ "ruleType": "...", "result": ... }`
- Homogeneous ruleSets: Includes `"aggregatedResult"` + `"results"` map
- Heterogeneous ruleSets: Only includes `"results"` map (no aggregation)

