# PowerShell script to test Handler Resolution API

$baseUrl = "http://localhost:8081/transactions"

Write-Host "`n=== Handler Resolution API Tests ===" -ForegroundColor Cyan
Write-Host "Base URL: $baseUrl" -ForegroundColor Gray

# Test 1: All NULL (Most Generic - should return AlertHandlerIMPL)
Write-Host "`n--- Test 1: All NULL qualifiers (should return AlertHandlerIMPL) ---" -ForegroundColor Yellow
$body1 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = $null
        type = $null
        subtype = $null
        accountorgunit = $null
    }
} | ConvertTo-Json

$response1 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body1 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response1 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 2: ProductType=TermDeposit, others NULL (should return TDAlertHandlerImpl)
Write-Host "`n--- Test 2: ProductType=TermDeposit, others NULL (should return TDAlertHandlerImpl) ---" -ForegroundColor Yellow
$body2 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "TermDeposit"
        type = $null
        subtype = $null
        accountorgunit = $null
    }
} | ConvertTo-Json

$response2 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body2 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response2 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 3: ProductType=Checking, others NULL (should return CASAAlertHandlerImpl)
Write-Host "`n--- Test 3: ProductType=Checking, others NULL (should return CASAAlertHandlerImpl) ---" -ForegroundColor Yellow
$body3 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "Checking"
        type = $null
        subtype = $null
        accountorgunit = $null
    }
} | ConvertTo-Json

$response3 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body3 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response3 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 4: ProductType=TermDeposit, Type=Alert, others NULL (should return TDAlertHandlerImpl)
Write-Host "`n--- Test 4: ProductType=TermDeposit, Type=Alert, others NULL (should return TDAlertHandlerImpl) ---" -ForegroundColor Yellow
$body4 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "TermDeposit"
        type = "Alert"
        subtype = $null
        accountorgunit = $null
    }
} | ConvertTo-Json

$response4 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body4 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response4 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 5: Full match - TermDeposit + Alert + AccountOpenAlert + OU001
Write-Host "`n--- Test 5: Full match (should return TDAccountOpenAlertHandler.impl) ---" -ForegroundColor Yellow
$body5 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "TermDeposit"
        type = "Alert"
        subtype = "AccountOpenAlert"
        accountorgunit = "OU001"
    }
} | ConvertTo-Json

$response5 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body5 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response5 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 6: Full match - Checking + Alert + AccountTerminationAlert + OU001
Write-Host "`n--- Test 6: Full match CASA termination (should return CASAAccountTerminationAlertHandler.impl) ---" -ForegroundColor Yellow
$body6 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "Checking"
        type = "Alert"
        subtype = "AccountTerminationAlert"
        accountorgunit = "OU001"
    }
} | ConvertTo-Json

$response6 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body6 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response6 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 7: Partial match - Invalid subtype (should fallback to product+type level)
Write-Host "`n--- Test 7: Invalid subtype (should fallback to TDAlertHandlerImpl) ---" -ForegroundColor Yellow
$body7 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "TermDeposit"
        type = "Alert"
        subtype = "SomeNewSubtype"
        accountorgunit = "OU001"
    }
} | ConvertTo-Json

$response7 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body7 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response7 | ConvertTo-Json -Depth 5
Write-Host ""

# Test 8: Invalid ProductType (should fallback to global default)
Write-Host "`n--- Test 8: Invalid ProductType (should fallback to AlertHandlerIMPL) ---" -ForegroundColor Yellow
$body8 = @{
    type = "decisionTree"
    treeName = "HANDLER_MATCHING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productType = "SavingsAccount"
        type = "Alert"
        subtype = "AccountOpenAlert"
        accountorgunit = "OU001"
    }
} | ConvertTo-Json

$response8 = Invoke-RestMethod -Uri "$baseUrl/handler-resolve" -Method POST -Body $body8 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response8 | ConvertTo-Json -Depth 5
Write-Host ""

Write-Host "`n=== All Tests Completed ===" -ForegroundColor Cyan
