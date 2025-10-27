# Test Decision Tree API

Write-Host "Testing DecisionTree Evaluation..." -ForegroundColor Cyan

# Test 1: EXACT_MATCH - Should return 101001
Write-Host "`n1. Testing EXACT_MATCH (DEPOSIT/USD/SAVINGS)..." -ForegroundColor Yellow
$response1 = Invoke-RestMethod -Uri "http://localhost:8082/rules/evaluate" `
    -Method POST `
    -ContentType "application/json" `
    -Body (Get-Content "test-decisiontree-exact-match.json" -Raw)
Write-Host "Response:" -ForegroundColor Green
$response1 | ConvertTo-Json -Depth 10
Write-Host "Expected value: 101001" -ForegroundColor Magenta

# Test 2: BEST_MATCH with wildcard - Should return 101100 (EUR/*)
Write-Host "`n2. Testing BEST_MATCH with wildcard (DEPOSIT/EUR/BUSINESS)..." -ForegroundColor Yellow
$response2 = Invoke-RestMethod -Uri "http://localhost:8082/rules/evaluate" `
    -Method POST `
    -ContentType "application/json" `
    -Body (Get-Content "test-decisiontree-best-match-wildcard.json" -Raw)
Write-Host "Response:" -ForegroundColor Green
$response2 | ConvertTo-Json -Depth 10
Write-Host "Expected value: 101100, matched path should include '*'" -ForegroundColor Magenta

# Test 3: Partial match - Should return 201999 (WITHDRAWAL/*)
Write-Host "`n3. Testing partial match (WITHDRAWAL/GBP)..." -ForegroundColor Yellow
$response3 = Invoke-RestMethod -Uri "http://localhost:8082/rules/evaluate" `
    -Method POST `
    -ContentType "application/json" `
    -Body (Get-Content "test-decisiontree-partial-match.json" -Raw)
Write-Host "Response:" -ForegroundColor Green
$response3 | ConvertTo-Json -Depth 10
Write-Host "Expected value: 201999 (wildcard match)" -ForegroundColor Magenta

# Test 4: Default fallback - Should return 999999 (global default)
Write-Host "`n4. Testing default fallback (TRANSFER - no match)..." -ForegroundColor Yellow
$response4 = Invoke-RestMethod -Uri "http://localhost:8082/rules/evaluate" `
    -Method POST `
    -ContentType "application/json" `
    -Body (Get-Content "test-decisiontree-default-fallback.json" -Raw)
Write-Host "Response:" -ForegroundColor Green
$response4 | ConvertTo-Json -Depth 10
Write-Host "Expected value: 999999 (global default)" -ForegroundColor Magenta

# Test 5: Get tree structure
Write-Host "`n5. Testing tree structure endpoint..." -ForegroundColor Yellow
$response5 = Invoke-RestMethod -Uri "http://localhost:8082/rules/decision-tree/GL_ACCOUNT_MAPPING" `
    -Method GET
Write-Host "Response:" -ForegroundColor Green
$response5 | ConvertTo-Json -Depth 10
Write-Host "Expected: Full tree structure with levels and nodes" -ForegroundColor Magenta

Write-Host "`nAll DecisionTree tests completed!" -ForegroundColor Cyan
