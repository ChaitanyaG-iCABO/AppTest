# Test script for Transaction API with DecisionTree GL code resolution
# Tests various scenarios from the GL_RULE table to verify EXACT_MATCH behavior

$baseUrl = "http://localhost:8081"
$transactionEndpoint = "$baseUrl/transactions"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Transaction API with DecisionTree GL Resolution Tests" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: TermDeposit + USD + Clearing + PrincipalBalance (ProductCode 3500)
Write-Host "Test 1: TermDeposit + USD + Clearing + PrincipalBalance (ProductCode 3500)" -ForegroundColor Yellow
Write-Host "Expected GL Code: CD001" -ForegroundColor Green
$body1 = @{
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

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body1
$response1 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body1 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response1 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response1.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 2: TermDeposit + NZ + Clearing + PrincipalBalance (ProductCode 3000)
Write-Host "Test 2: TermDeposit + NZ + Clearing + PrincipalBalance (ProductCode 3000)" -ForegroundColor Yellow
Write-Host "Expected GL Code: CD002" -ForegroundColor Green
$body2 = @{
    accountId = 12346
    paymentType = "DEPOSIT"
    amount = 3000.00
    transactionDate = "2025-01-16"
    productCode = "3000"
    productType = "TermDeposit"
    financialOperationType = "Clearing"
    currency = "NZ"
    balanceType = "PrincipalBalance"
} | ConvertTo-Json

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body2
$response2 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body2 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response2 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response2.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 3: Savings + USD + Transfer + LedgerBalance (ProductCode 4000)
Write-Host "Test 3: Savings + USD + Transfer + LedgerBalance (ProductCode 4000)" -ForegroundColor Yellow
Write-Host "Expected GL Code: GL001" -ForegroundColor Green
$body3 = @{
    accountId = 12347
    paymentType = "TRANSFER"
    amount = 1500.00
    transactionDate = "2025-01-17"
    productCode = "4000"
    productType = "Savings"
    financialOperationType = "Transfer"
    currency = "USD"
    balanceType = "LedgerBalance"
} | ConvertTo-Json

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body3
$response3 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body3 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response3 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response3.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 4: Savings + NZ + Transfer + LedgerBalance (ProductCode 4000)
Write-Host "Test 4: Savings + NZ + Transfer + LedgerBalance (ProductCode 4000)" -ForegroundColor Yellow
Write-Host "Expected GL Code: GL002" -ForegroundColor Green
$body4 = @{
    accountId = 12348
    paymentType = "TRANSFER"
    amount = 2000.00
    transactionDate = "2025-01-18"
    productCode = "4000"
    productType = "Savings"
    financialOperationType = "Transfer"
    currency = "NZ"
    balanceType = "LedgerBalance"
} | ConvertTo-Json

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body4
$response4 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body4 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response4 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response4.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 5: Savings + USD + Cash + LedgerBalance (ProductCode 4000)
Write-Host "Test 5: Savings + USD + Cash + LedgerBalance (ProductCode 4000)" -ForegroundColor Yellow
Write-Host "Expected GL Code: GL003" -ForegroundColor Green
$body5 = @{
    accountId = 12349
    paymentType = "CASH"
    amount = 500.00
    transactionDate = "2025-01-19"
    productCode = "4000"
    productType = "Savings"
    financialOperationType = "Cash"
    currency = "USD"
    balanceType = "LedgerBalance"
} | ConvertTo-Json

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body5
$response5 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body5 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response5 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response5.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 6: Invalid combination (should return SUSPENSE)
Write-Host "Test 6: Invalid combination - ProductCode 9999 (should return SUSPENSE)" -ForegroundColor Yellow
Write-Host "Expected GL Code: SUSPENSE" -ForegroundColor Green
$body6 = @{
    accountId = 12350
    paymentType = "DEPOSIT"
    amount = 1000.00
    transactionDate = "2025-01-20"
    productCode = "9999"
    productType = "InvalidType"
    financialOperationType = "InvalidOp"
    currency = "EUR"
    balanceType = "InvalidBalance"
} | ConvertTo-Json

Write-Host "Request:" -ForegroundColor Magenta
Write-Host $body6
$response6 = Invoke-RestMethod -Uri $transactionEndpoint -Method Post -Body $body6 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Magenta
$response6 | ConvertTo-Json -Depth 5
Write-Host "GL Code: $($response6.glCode)" -ForegroundColor Cyan
Write-Host ""

# Test 7: Retrieve one of the created transactions
Write-Host "Test 7: Retrieve transaction by ID" -ForegroundColor Yellow
$txId = $response1.transactionId
Write-Host "Retrieving transaction ID: $txId"
$getResponse = Invoke-RestMethod -Uri "$transactionEndpoint/$txId" -Method Get
Write-Host "Response:" -ForegroundColor Magenta
$getResponse | ConvertTo-Json -Depth 5
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test 1 GL Code: $($response1.glCode) (Expected: CD001)" -ForegroundColor $(if ($response1.glCode -eq "CD001") { "Green" } else { "Red" })
Write-Host "Test 2 GL Code: $($response2.glCode) (Expected: CD002)" -ForegroundColor $(if ($response2.glCode -eq "CD002") { "Green" } else { "Red" })
Write-Host "Test 3 GL Code: $($response3.glCode) (Expected: GL001)" -ForegroundColor $(if ($response3.glCode -eq "GL001") { "Green" } else { "Red" })
Write-Host "Test 4 GL Code: $($response4.glCode) (Expected: GL002)" -ForegroundColor $(if ($response4.glCode -eq "GL002") { "Green" } else { "Red" })
Write-Host "Test 5 GL Code: $($response5.glCode) (Expected: GL003)" -ForegroundColor $(if ($response5.glCode -eq "GL003") { "Green" } else { "Red" })
Write-Host "Test 6 GL Code: $($response6.glCode) (Expected: SUSPENSE)" -ForegroundColor $(if ($response6.glCode -eq "SUSPENSE") { "Green" } else { "Red" })
Write-Host ""
Write-Host "All tests completed!" -ForegroundColor Cyan
