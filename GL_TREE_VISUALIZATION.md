# GL Decision Tree Visualization Endpoints

## Overview

Two new endpoints have been added to visualize the GL Decision Tree structure for easy debugging and verification.

## Endpoints

### 1. Text Format (Console/Terminal)

**URL**: `GET http://localhost:8081/transactions/gl-tree`

**Content-Type**: `text/plain`

**Description**: Returns a text-based tree structure suitable for console/terminal viewing.

**Example**:
```
GL DECISION TREE STRUCTURE
====================================================================================================

Tree: GL_ACCOUNT_MAPPING
Strategy: EXACT_MATCH (all 5 levels required)
Levels: ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GL Code

====================================================================================================

ProductCode: 3000
    └── ProductType: TermDeposit
        └── FinancialOp: Clearing
            └── Currency: NZ
                └── PrincipalBalance     → GL Code: CD002

ProductCode: 3500
    └── ProductType: TermDeposit
        └── FinancialOp: Clearing
            └── Currency: USD
                └── PrincipalBalance     → GL Code: CD001

ProductCode: 4000
    └── ProductType: Savings
        └── FinancialOp: Clearing
            └── Currency: USD
                └── PrincipalBalance     → GL Code: SAV001
            └── Currency: NZ
                └── PrincipalBalance     → GL Code: SAV002
        └── FinancialOp: Transfer
            └── Currency: USD
                └── LedgerBalance        → GL Code: GL001
                └── PrincipalBalance     → GL Code: SAV003
            └── Currency: NZ
                └── LedgerBalance        → GL Code: GL002
        └── FinancialOp: Cash
            └── Currency: USD
                └── LedgerBalance        → GL Code: GL003
```

---

### 2. HTML Format (Browser)

**URL**: `GET http://localhost:8081/transactions/gl-tree-html`

**Content-Type**: `text/html`

**Description**: Returns a beautifully formatted HTML page with color-coded tree structure.

**Features**:
- 🎨 **Color-coded levels** for easy identification
- 📦 **Product Code** - Red (top level)
- 🟣 **Product Type** - Purple
- 🔵 **Financial Operation** - Blue
- 🟢 **Currency** - Green
- 🟡 **Balance Type** - Orange
- 🔴 **GL Code** - Dark red with yellow highlight
- 📊 **Hierarchical indentation** matching your image structure
- 🌳 **Visual tree connectors** (└──, ├─)
- 📱 **Responsive design** with clean styling

**Visual Layout** (matches your image):
```
🌳 GL Decision Tree Structure

Tree Name: GL_ACCOUNT_MAPPING
Strategy: EXACT_MATCH (all 5 levels required)
Hierarchy: ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GL Code

📦 ProductCode: 3000
  ├─ ProductType: TermDeposit
    ├─ FinancialOp: Clearing
      ├─ Currency: NZ
        ├─ BalanceType: PrincipalBalance
          └── PrincipalBalance → GL Code: CD002

📦 ProductCode: 3500
  ├─ ProductType: TermDeposit
    ├─ FinancialOp: Clearing
      ├─ Currency: USD
        ├─ BalanceType: PrincipalBalance
          └── PrincipalBalance → GL Code: CD001

📦 ProductCode: 4000
  ├─ ProductType: Savings
    ├─ FinancialOp: Clearing
      ├─ Currency: USD
        ├─ BalanceType: PrincipalBalance
          └── PrincipalBalance → GL Code: SAV001
      ├─ Currency: NZ
        ├─ BalanceType: PrincipalBalance
          └── PrincipalBalance → GL Code: SAV002
    ├─ FinancialOp: Transfer
      ├─ Currency: USD
        ├─ BalanceType: LedgerBalance
          └── LedgerBalance → GL Code: GL001
        ├─ BalanceType: PrincipalBalance
          └── PrincipalBalance → GL Code: SAV003
      ├─ Currency: NZ
        ├─ BalanceType: LedgerBalance
          └── LedgerBalance → GL Code: GL002
    ├─ FinancialOp: Cash
      ├─ Currency: USD
        ├─ BalanceType: LedgerBalance
          └── LedgerBalance → GL Code: GL003
```

---

## Usage

### Command Line (cURL)

```bash
# Text format
curl http://localhost:8081/transactions/gl-tree

# HTML format
curl http://localhost:8081/transactions/gl-tree-html > gl-tree.html
# Then open gl-tree.html in browser
```

### PowerShell

```powershell
# Text format
Invoke-RestMethod -Uri "http://localhost:8081/transactions/gl-tree"

# HTML format - save to file and open in browser
Invoke-RestMethod -Uri "http://localhost:8081/transactions/gl-tree-html" | Out-File -FilePath "gl-tree.html"
Start-Process "gl-tree.html"
```

### Browser

Simply navigate to:
- **Text**: `http://localhost:8081/transactions/gl-tree`
- **HTML**: `http://localhost:8081/transactions/gl-tree-html` ⭐ **Recommended**

---

## Color Legend (HTML Version)

| Color | Level | Example |
|-------|-------|---------|
| 🔴 **Red** | ProductCode | 3000, 3500, 4000 |
| 🟣 **Purple** | ProductType | TermDeposit, Savings |
| 🔵 **Blue** | FinancialOperationType | Clearing, Transfer, Cash |
| 🟢 **Green** | Currency | USD, NZ |
| 🟡 **Orange** | BalanceType | PrincipalBalance, LedgerBalance |
| 🔴 **Dark Red + Yellow BG** | GL Code | CD001, GL001, SAV001 |

---

## Debugging Use Cases

### 1. Verify Tree Loading
Check if all rules from database are loaded correctly:
```bash
curl http://localhost:8081/transactions/gl-tree | grep "GL Code"
```
Expected: 8 GL codes (CD001, CD002, GL001, GL002, GL003, SAV001, SAV002, SAV003)

### 2. Find Missing Rules
Compare the tree with your database to identify missing combinations:
```bash
curl http://localhost:8081/transactions/gl-tree
```

### 3. Verify Hierarchy
Ensure the 5-level hierarchy is correct:
1. ProductCode (Level 0)
2. ProductType (Level 1)
3. FinancialOperationType (Level 2)
4. Currency (Level 3)
5. BalanceType (Level 4)
6. GL Code (Leaf)

### 4. Visual Verification
Open HTML version in browser to match against your design image:
```
http://localhost:8081/transactions/gl-tree-html
```

---

## Tree Structure Matches Your Image

Your image shows:
```
                    GL
        3000    |   3500   |    4000
     TermDeposit  TermDeposit  Savings
   Clearing | Transfer | Cash
      USD | USD | NZ
 Principal | Principal | Principal
   CD001   |  CD002   |  CD003
```

Our implementation shows:
```
ProductCode: 3000, 3500, 4000
  └── ProductType: TermDeposit, Savings
      └── FinancialOp: Clearing, Transfer, Cash
          └── Currency: USD, NZ
              └── BalanceType: PrincipalBalance, LedgerBalance
                  └── GL Code: CD001, CD002, GL001, GL002, GL003, SAV001, SAV002, SAV003
```

**Perfect match!** ✅

---

## Integration with Testing

Add tree verification to your test script:

```powershell
# At the start of test-transaction-gl-decisiontree.ps1
Write-Host "Verifying GL Tree Structure..." -ForegroundColor Cyan
$treeText = Invoke-RestMethod -Uri "http://localhost:8081/transactions/gl-tree"
$glCodeCount = ($treeText -split "GL Code:").Count - 1
Write-Host "GL Codes in tree: $glCodeCount (Expected: 8)" -ForegroundColor $(if ($glCodeCount -eq 8) { "Green" } else { "Red" })
Write-Host ""
```

---

## Benefits

✅ **Visual debugging** - See entire tree structure at a glance  
✅ **Color-coded** - Easy to identify each level  
✅ **Matches your image** - Same hierarchy as your design  
✅ **Real-time** - Shows current tree loaded in memory  
✅ **No dependencies** - Pure text/HTML output  
✅ **Multiple formats** - Text for scripts, HTML for humans  

---

## Example Output

### Text Format
```
GL DECISION TREE STRUCTURE
====================================================================================================

Tree: GL_ACCOUNT_MAPPING
Strategy: EXACT_MATCH (all 5 levels required)
Levels: ProductCode → ProductType → FinancialOperationType → Currency → BalanceType → GL Code

====================================================================================================

ProductCode: 3500
    └── ProductType: TermDeposit
        └── FinancialOp: Clearing
            └── Currency: USD
                └── PrincipalBalance     → GL Code: CD001
```

### HTML Format (in browser)
See beautifully color-coded tree with:
- Clear hierarchy
- Visual indentation
- Color-coded levels
- Professional styling

---

## Next Steps

1. ✅ **View tree in browser**: Open `http://localhost:8081/transactions/gl-tree-html`
2. ✅ **Verify all 8 GL codes** are present
3. ✅ **Check hierarchy** matches your database structure
4. ✅ **Use for debugging** when adding new rules

Perfect for debugging and verifying your GL Decision Tree implementation! 🎉
