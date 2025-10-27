# ==============================================================================
# GL DecisionTree API Test Script - EXACT_MATCH and BEST_MATCH
# ==============================================================================
# Purpose: Test GL code resolution using /transactions/gl-validate endpoint
# Port: 8080 (quarkus-transaction)
# Date: October 26, 2025
# ==============================================================================

$baseUrl = "http://localhost:8080"
$headers = @{
    "Content-Type" = "application/json"
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "GL DecisionTree Validation Test Suite" -ForegroundColor Cyan
Write-Host "Endpoint: POST /transactions/gl-validate" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# ==============================================================================
# Test 1: EXACT_MATCH - CD001
# ==============================================================================
Write-Host "Test 1: EXACT_MATCH - Term Deposit CD001" -ForegroundColor Yellow
Write-Host "Expected: CD001 (3500 -> TermDeposit -> Clearing -> USD -> PrincipalBalance)`n" -ForegroundColor Gray

$exactMatchRequest = @{
    type = "decisionTree"
    treeName = "GL_ACCOUNT_MAPPING"
    matchingStrategy = "EXACT_MATCH"
    inputValues = @{
        productCode = "3500"
        productType = "TermDeposit"
        financialOperationType = "Clearing"
        currency = "USD"
        balanceType = "PrincipalBalance"
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $exactMatchRequest
    Write-Host "✓ Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
    Write-Host ""
} catch {
    Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.ErrorDetails.Message)`n" -ForegroundColor Red
}

# ==============================================================================
# Test 2: EXACT_MATCH - GL001
# ==============================================================================
Write-Host "`nTest 2: EXACT_MATCH - Savings GL001" -ForegroundColor Yellow
Write-Host "Expected: GL001 (4000 -> Savings -> Transfer -> USD -> LedgerBalance)`n" -ForegroundColor Gray

$exactMatch2 = @{
    type = "decisionTree"
    treeName = "GL_ACCOUNT_MAPPING"
    matchingStrategy = "EXACT_MATCH"
    inputValues = @{
        productCode = "4000"
        productType = "Savings"
        financialOperationType = "Transfer"
        currency = "USD"
        balanceType = "LedgerBalance"
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $exactMatch2
    Write-Host "✓ Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
    Write-Host ""
} catch {
    Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.ErrorDetails.Message)`n" -ForegroundColor Red
}

# ==============================================================================
# Test 3: EXACT_MATCH - NZ Currency CD002
# ==============================================================================
Write-Host "`nTest 3: EXACT_MATCH - NZ Currency CD002" -ForegroundColor Yellow
Write-Host "Expected: CD002 (3000 -> TermDeposit -> Clearing -> NZ -> PrincipalBalance)`n" -ForegroundColor Gray

$exactMatch3 = @{
    type = "decisionTree"
    treeName = "GL_ACCOUNT_MAPPING"
    matchingStrategy = "EXACT_MATCH"
    inputValues = @{
        productCode = "3000"
        productType = "TermDeposit"
        financialOperationType = "Clearing"
        currency = "NZ"
        balanceType = "PrincipalBalance"
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $exactMatch3
    Write-Host "✓ Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
    Write-Host ""
} catch {
    Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.ErrorDetails.Message)`n" -ForegroundColor Red
}

# ==============================================================================
# Test 4: BEST_MATCH - Should find best matching rule
# ==============================================================================
Write-Host "`nTest 4: BEST_MATCH - Partial Match" -ForegroundColor Yellow
Write-Host "Expected: Best matching GL code with match details`n" -ForegroundColor Gray

$bestMatch1 = @{
    type = "decisionTree"
    treeName = "GL_ACCOUNT_MAPPING"
    matchingStrategy = "BEST_MATCH"
    inputValues = @{
        productCode = "4000"
        productType = "Savings"
        financialOperationType = "Cash"
        currency = "USD"
        balanceType = "LedgerBalance"
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $bestMatch1
    Write-Host "✓ Response:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
    Write-Host ""
} catch {
    Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.ErrorDetails.Message)`n" -ForegroundColor Red
}

# ==============================================================================
# Test 5: EXACT_MATCH - No match (should fail)
# ==============================================================================
Write-Host "`nTest 5: EXACT_MATCH - No Match Expected" -ForegroundColor Yellow
Write-Host "Expected: success=false, glCode=NOT_FOUND`n" -ForegroundColor Gray

$noMatch = @{
    type = "decisionTree"
    treeName = "GL_ACCOUNT_MAPPING"
    matchingStrategy = "EXACT_MATCH"
    inputValues = @{
        productCode = "9999"
        productType = "Unknown"
        financialOperationType = "Unknown"
        currency = "EUR"
        balanceType = "Unknown"
    }
} | ConvertTo-Json -Depth 10

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $noMatch
    Write-Host "✓ Response (no match expected):" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
    Write-Host ""
} catch {
    Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.ErrorDetails.Message)`n" -ForegroundColor Red
}

# ==============================================================================
# Test 6: All 8 GL Codes - EXACT_MATCH
# ==============================================================================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Testing All 8 GL Codes (EXACT_MATCH)" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$allTests = @(
    @{ productCode="3500"; productType="TermDeposit"; financialOperationType="Clearing"; currency="USD"; balanceType="PrincipalBalance"; expected="CD001" },
    @{ productCode="3000"; productType="TermDeposit"; financialOperationType="Clearing"; currency="NZ"; balanceType="PrincipalBalance"; expected="CD002" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Transfer"; currency="USD"; balanceType="LedgerBalance"; expected="GL001" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Transfer"; currency="NZ"; balanceType="LedgerBalance"; expected="GL002" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Cash"; currency="USD"; balanceType="LedgerBalance"; expected="GL003" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Clearing"; currency="USD"; balanceType="PrincipalBalance"; expected="SAV001" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Clearing"; currency="NZ"; balanceType="PrincipalBalance"; expected="SAV002" },
    @{ productCode="4000"; productType="Savings"; financialOperationType="Transfer"; currency="USD"; balanceType="PrincipalBalance"; expected="SAV003" }
)

$passed = 0
$failed = 0

foreach ($test in $allTests) {
    $testName = "$($test.productCode) | $($test.productType) | $($test.financialOperationType) | $($test.currency) | $($test.balanceType)"
    Write-Host "Testing: $testName" -ForegroundColor Cyan
    Write-Host "Expected: $($test.expected)" -ForegroundColor Gray
    
    $testRequest = @{
        type = "decisionTree"
        treeName = "GL_ACCOUNT_MAPPING"
        matchingStrategy = "EXACT_MATCH"
        inputValues = @{
            productCode = $test.productCode
            productType = $test.productType
            financialOperationType = $test.financialOperationType
            currency = $test.currency
            balanceType = $test.balanceType
        }
    } | ConvertTo-Json -Depth 10
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/transactions/gl-validate" -Method Post -Headers $headers -Body $testRequest
        $actualGlCode = $response.glCode
        
        if ($actualGlCode -eq $test.expected) {
            Write-Host "✓ PASS - Got: $actualGlCode" -ForegroundColor Green
            $passed++
        } else {
            Write-Host "✗ FAIL - Expected: $($test.expected), Got: $actualGlCode" -ForegroundColor Red
            $failed++
        }
    } catch {
        Write-Host "✗ Error: $($_.Exception.Message)" -ForegroundColor Red
        $failed++
    }
    Write-Host ""
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Test Summary: $passed Passed, $failed Failed" -ForegroundColor $(if ($failed -eq 0) { "Green" } else { "Yellow" })
Write-Host "========================================`n" -ForegroundColor Cyan

# ==============================================================================
# Additional Endpoints
# ==============================================================================
Write-Host "`nAdditional Endpoints:" -ForegroundColor Cyan
Write-Host "  View tree (text):  GET  $baseUrl/transactions/gl-tree" -ForegroundColor Gray
Write-Host "  View tree (HTML):  GET  $baseUrl/transactions/gl-tree-html" -ForegroundColor Gray
Write-Host "  Create transaction: POST $baseUrl/transactions" -ForegroundColor Gray
Write-Host ""
