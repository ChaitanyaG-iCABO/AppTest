# Package Refactoring Script: com.example -> com.icabo
# This script will:
# 1. Update all package declarations in Java files
# 2. Update all imports in Java files
# 3. Move files to new directory structure
# 4. Update POM files with new groupId
# 5. Update proto files and other configurations

$ErrorActionPreference = "Stop"
$rootDir = "c:\Users\ChaitanyaKumarGoddu\Documents\AppTest"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Package Refactoring: com.example -> com.icabo" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Update all Java files (package declarations and imports)
Write-Host "[Step 1/5] Updating Java files..." -ForegroundColor Yellow

$javaFiles = Get-ChildItem -Path $rootDir -Recurse -Filter "*.java" | Where-Object { 
    $_.FullName -notlike "*\target\*" 
}

$totalFiles = $javaFiles.Count
$current = 0

foreach ($file in $javaFiles) {
    $current++
    Write-Progress -Activity "Updating Java files" -Status "$current of $totalFiles" -PercentComplete (($current / $totalFiles) * 100)
    
    $content = Get-Content $file.FullName -Raw
    $updated = $false
    
    # Replace package declarations
    if ($content -match "package com\.example") {
        $content = $content -replace "package com\.example", "package com.icabo"
        $updated = $true
    }
    
    # Replace imports
    if ($content -match "import com\.example") {
        $content = $content -replace "import com\.example", "import com.icabo"
        $updated = $true
    }
    
    # Replace fully qualified class names in code
    if ($content -match "com\.example\.") {
        $content = $content -replace "com\.example\.", "com.icabo."
        $updated = $true
    }
    
    if ($updated) {
        Set-Content -Path $file.FullName -Value $content -NoNewline
        Write-Host "  Updated: $($file.Name)" -ForegroundColor Green
    }
}

Write-Host "  ✓ Updated $totalFiles Java files" -ForegroundColor Green
Write-Host ""

# Step 2: Update POM files
Write-Host "[Step 2/5] Updating POM files..." -ForegroundColor Yellow

$pomFiles = Get-ChildItem -Path $rootDir -Recurse -Filter "pom.xml"

foreach ($pom in $pomFiles) {
    $content = Get-Content $pom.FullName -Raw
    $updated = $false
    
    # Replace groupId
    if ($content -match "<groupId>com\.example</groupId>") {
        $content = $content -replace "<groupId>com\.example</groupId>", "<groupId>com.icabo</groupId>"
        $updated = $true
    }
    
    # Replace artifactId prefix if any
    if ($content -match "<artifactId>com\.example") {
        $content = $content -replace "<artifactId>com\.example", "<artifactId>com.icabo"
        $updated = $true
    }
    
    if ($updated) {
        Set-Content -Path $pom.FullName -Value $content -NoNewline
        Write-Host "  Updated: $($pom.FullName)" -ForegroundColor Green
    }
}

Write-Host "  ✓ Updated POM files" -ForegroundColor Green
Write-Host ""

# Step 3: Update proto files
Write-Host "[Step 3/5] Updating proto files..." -ForegroundColor Yellow

$protoFiles = Get-ChildItem -Path $rootDir -Recurse -Filter "*.proto" | Where-Object { 
    $_.FullName -notlike "*\target\*" 
}

foreach ($proto in $protoFiles) {
    $content = Get-Content $proto.FullName -Raw
    $updated = $false
    
    if ($content -match "package com\.example") {
        $content = $content -replace "package com\.example", "package com.icabo"
        $updated = $true
    }
    
    if ($content -match "option java_package = ""com\.example") {
        $content = $content -replace 'option java_package = "com\.example', 'option java_package = "com.icabo'
        $updated = $true
    }
    
    if ($updated) {
        Set-Content -Path $proto.FullName -Value $content -NoNewline
        Write-Host "  Updated: $($proto.Name)" -ForegroundColor Green
    }
}

Write-Host "  ✓ Updated proto files" -ForegroundColor Green
Write-Host ""

# Step 4: Update application.properties and other config files
Write-Host "[Step 4/5] Updating configuration files..." -ForegroundColor Yellow

$configFiles = Get-ChildItem -Path $rootDir -Recurse -Include "application.properties", "application.yml", "application.yaml" | Where-Object { 
    $_.FullName -notlike "*\target\*" 
}

foreach ($config in $configFiles) {
    $content = Get-Content $config.FullName -Raw
    $updated = $false
    
    if ($content -match "com\.example") {
        $content = $content -replace "com\.example", "com.icabo"
        $updated = $true
    }
    
    if ($updated) {
        Set-Content -Path $config.FullName -Value $content -NoNewline
        Write-Host "  Updated: $($config.FullName)" -ForegroundColor Green
    }
}

Write-Host "  ✓ Updated configuration files" -ForegroundColor Green
Write-Host ""

# Step 5: Move files to new directory structure
Write-Host "[Step 5/5] Moving files to new directory structure..." -ForegroundColor Yellow

$modules = @("quarkus-account", "quarkus-transaction", "quarkus-rule-engine-api", "quarkus-rule-engine-core", "grpc-contracts")

foreach ($module in $modules) {
    $modulePath = Join-Path $rootDir $module
    
    if (Test-Path $modulePath) {
        # Process main sources
        $mainJavaPath = Join-Path $modulePath "src\main\java\com\example"
        if (Test-Path $mainJavaPath) {
            $newMainPath = Join-Path $modulePath "src\main\java\com\icabo"
            $parentPath = Split-Path $newMainPath -Parent
            
            if (-not (Test-Path $parentPath)) {
                New-Item -Path $parentPath -ItemType Directory -Force | Out-Null
            }
            
            Move-Item -Path $mainJavaPath -Destination $newMainPath -Force
            Write-Host "  Moved: $module\src\main\java\com\example -> icabo" -ForegroundColor Green
        }
        
        # Process test sources
        $testJavaPath = Join-Path $modulePath "src\test\java\com\example"
        if (Test-Path $testJavaPath) {
            $newTestPath = Join-Path $modulePath "src\test\java\com\icabo"
            $parentPath = Split-Path $newTestPath -Parent
            
            if (-not (Test-Path $parentPath)) {
                New-Item -Path $parentPath -ItemType Directory -Force | Out-Null
            }
            
            Move-Item -Path $testJavaPath -Destination $newTestPath -Force
            Write-Host "  Moved: $module\src\test\java\com\example -> icabo" -ForegroundColor Green
        }
        
        # Clean up empty com directory
        $comDir = Join-Path $modulePath "src\main\java\com"
        if ((Test-Path $comDir) -and ((Get-ChildItem $comDir | Measure-Object).Count -eq 0)) {
            Remove-Item $comDir -Force
        }
        $comTestDir = Join-Path $modulePath "src\test\java\com"
        if ((Test-Path $comTestDir) -and ((Get-ChildItem $comTestDir | Measure-Object).Count -eq 0)) {
            Remove-Item $comTestDir -Force
        }
    }
}

Write-Host "  ✓ Moved all files to new package structure" -ForegroundColor Green
Write-Host ""

# Summary
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Refactoring Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "  • Java files updated: $totalFiles" -ForegroundColor White
Write-Host "  • POM files updated: $($pomFiles.Count)" -ForegroundColor White
Write-Host "  • Proto files updated: $($protoFiles.Count)" -ForegroundColor White
Write-Host "  • Config files updated: $($configFiles.Count)" -ForegroundColor White
Write-Host "  • Modules refactored: $($modules.Count)" -ForegroundColor White
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Clean and rebuild all modules:" -ForegroundColor White
Write-Host "     mvn clean install -DskipTests" -ForegroundColor Cyan
Write-Host "  2. Verify build success" -ForegroundColor White
Write-Host "  3. Run tests to ensure everything works" -ForegroundColor White
Write-Host ""
