# Quick Test Script for Rule Engine API
# Make sure the application is running on http://localhost:8080

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Rule Engine API Quick Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080/rules/evaluate"
$headers = @{
    "Content-Type" = "application/json"
}

# Test 1: BOOLEAN Rule
Write-Host "Test 1: BOOLEAN Rule (Age >= 18 AND Balance > 1000)" -ForegroundColor Yellow
$booleanRule = Get-Content "test-boolean-rule.json" -Raw
try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Headers $headers -Body $booleanRule
    Write-Host "✓ SUCCESS" -ForegroundColor Green
    Write-Host "Result: $($response.result)" -ForegroundColor White
} catch {
    Write-Host "✗ FAILED: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 2: DATE_PERIOD Rule
Write-Host "Test 2: DATE_PERIOD Rule (Add 2 years 6 months)" -ForegroundColor Yellow
$datePeriodRule = Get-Content "test-date-period-rule.json" -Raw
try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Headers $headers -Body $datePeriodRule
    Write-Host "✓ SUCCESS" -ForegroundColor Green
    Write-Host "Result: $($response.result)" -ForegroundColor White
} catch {
    Write-Host "✗ FAILED: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 3: RuleSet (Homogeneous)
Write-Host "Test 3: RuleSet - Homogeneous (Boolean AND)" -ForegroundColor Yellow
$ruleSetHomogeneous = Get-Content "test-ruleset-homogeneous.json" -Raw
try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Headers $headers -Body $ruleSetHomogeneous
    Write-Host "✓ SUCCESS" -ForegroundColor Green
    Write-Host "Aggregated Result: $($response.aggregatedResult)" -ForegroundColor White
    Write-Host "Individual Results:" -ForegroundColor White
    $response.results.PSObject.Properties | ForEach-Object {
        Write-Host "  - $($_.Name): $($_.Value)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ FAILED: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 4: RuleSet (Heterogeneous)
Write-Host "Test 4: RuleSet - Heterogeneous (Context)" -ForegroundColor Yellow
$ruleSetHeterogeneous = Get-Content "test-ruleset-heterogeneous.json" -Raw
try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Headers $headers -Body $ruleSetHeterogeneous
    Write-Host "✓ SUCCESS" -ForegroundColor Green
    Write-Host "Results:" -ForegroundColor White
    $response.results.PSObject.Properties | ForEach-Object {
        Write-Host "  - $($_.Name): $($_.Value)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ FAILED: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Tests Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
