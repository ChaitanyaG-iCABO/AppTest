# Test script for NestedRuleSet evaluation via REST API
# Make sure quarkus-rule-engine-api is running with: mvn quarkus:dev

$baseUrl = "http://localhost:8080/rules"

Write-Host "Testing NestedRuleSet Evaluation..." -ForegroundColor Cyan
Write-Host ""

# Test 1: AND Logic - Both child rulesets must pass
Write-Host "Test 1: AND Logic (PremiumAccountApproval)" -ForegroundColor Yellow
$body1 = @{
    name = "test-nested-and-logic"
    inputData = @{
        customerAge = 45
        accountBalance = 50000
        customerType = "GOLD"
    }
} | ConvertTo-Json

$response1 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body1 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response1 | ConvertTo-Json -Depth 10
Write-Host ""

# Test 2: OR Logic - At least one child ruleset must pass
Write-Host "Test 2: OR Logic (FlexibleLoanApproval)" -ForegroundColor Yellow
$body2 = @{
    name = "test-nested-or-logic"
    inputData = @{
        customerType = "GOLD"
        loanAmount = 100000
        creditScore = 720
    }
} | ConvertTo-Json

$response2 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body2 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response2 | ConvertTo-Json -Depth 10
Write-Host ""

# Test 3: MAX Strategy - Return maximum interest rate
Write-Host "Test 3: MAX Strategy (BestInterestRateSelection)" -ForegroundColor Yellow
$body3 = @{
    name = "test-nested-max-interest"
    inputData = @{
        customerType = "PLATINUM"
        accountAge = 10
        depositAmount = 100000
    }
} | ConvertTo-Json

$response3 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body3 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response3 | ConvertTo-Json -Depth 10
Write-Host ""

# Test 4: MIN Strategy - Return minimum fee
Write-Host "Test 4: MIN Strategy (LowestFeeSelection)" -ForegroundColor Yellow
$body4 = @{
    name = "test-nested-min-fee"
    inputData = @{
        transactionType = "WIRE"
        customerType = "GOLD"
        transactionAmount = 5000
    }
} | ConvertTo-Json

$response4 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body4 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response4 | ConvertTo-Json -Depth 10
Write-Host ""

# Test 5: PRIORITY Strategy - Return first matching discount
Write-Host "Test 5: PRIORITY Strategy (PriorityBasedDiscount)" -ForegroundColor Yellow
$body5 = @{
    name = "test-nested-priority-discount"
    inputData = @{
        accountType = "SAVINGS"
        monthlyBalance = 75000
        customerType = "VIP"
    }
} | ConvertTo-Json

$response5 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body5 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response5 | ConvertTo-Json -Depth 10
Write-Host ""

# Test 6: AT-LEAST-N Strategy - At least 2 rulesets must pass
Write-Host "Test 6: AT-LEAST-N Strategy (ComprehensiveApproval)" -ForegroundColor Yellow
$body6 = @{
    name = "test-nested-at-least-n"
    inputData = @{
        creditScore = 720
        income = 85000
        debtRatio = 0.25
        customerType = "GOLD"
    }
} | ConvertTo-Json

$response6 = Invoke-RestMethod -Uri "$baseUrl/evaluate/nested" -Method Post -Body $body6 -ContentType "application/json"
Write-Host "Response:" -ForegroundColor Green
$response6 | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "All tests completed!" -ForegroundColor Cyan
