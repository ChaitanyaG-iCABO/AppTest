-- =====================================================
-- GL_RULE_CONFIG Table Setup Script
-- =====================================================
-- Purpose: Store GL code mapping rules for decision tree
-- Database: PostgreSQL
-- Date: October 26, 2025
-- =====================================================

-- Drop table if exists (use with caution in production)
DROP TABLE IF EXISTS gl_rule_config CASCADE;

-- Create gl_rule_config table
-- Note: Column order matches PanacheEntity expectations
CREATE TABLE gl_rule_config (
    id BIGSERIAL PRIMARY KEY,
    balance_type VARCHAR(50),
    currency VARCHAR(10),
    financial_operation_type VARCHAR(50),
    gl_code VARCHAR(50) NOT NULL,
    product_code VARCHAR(50),
    product_type VARCHAR(50)
);

-- Add comments for documentation
COMMENT ON TABLE gl_rule_config IS 'GL code mapping rules for DecisionTree pattern';
COMMENT ON COLUMN gl_rule_config.id IS 'Primary key';
COMMENT ON COLUMN gl_rule_config.financial_operation_type IS 'Financial operation type (Clearing, Transfer, Cash)';
COMMENT ON COLUMN gl_rule_config.product_type IS 'Product type (TermDeposit, Savings)';
COMMENT ON COLUMN gl_rule_config.product_code IS 'Product code (3000, 3500, 4000)';
COMMENT ON COLUMN gl_rule_config.payment_type IS 'Payment type (DEPOSIT, TRANSFER, CASH) - Optional';
COMMENT ON COLUMN gl_rule_config.currency IS 'Currency code (USD, NZ)';
COMMENT ON COLUMN gl_rule_config.balance_type IS 'Balance type (PrincipalBalance, LedgerBalance)';
COMMENT ON COLUMN gl_rule_config.gl_code IS 'GL account code (CD001, GL001, SAV001, etc.)';
COMMENT ON COLUMN gl_rule_config.created_at IS 'Record creation timestamp';
COMMENT ON COLUMN gl_rule_config.updated_at IS 'Record last update timestamp';

-- Create indexes for better query performance
CREATE INDEX idx_gl_rule_product_code ON gl_rule_config(product_code);
CREATE INDEX idx_gl_rule_product_type ON gl_rule_config(product_type);
CREATE INDEX idx_gl_rule_financial_op ON gl_rule_config(financial_operation_type);
CREATE INDEX idx_gl_rule_currency ON gl_rule_config(currency);
CREATE INDEX idx_gl_rule_balance_type ON gl_rule_config(balance_type);
CREATE INDEX idx_gl_rule_gl_code ON gl_rule_config(gl_code);

-- Composite index for common lookup patterns
CREATE INDEX idx_gl_rule_lookup ON gl_rule_config(
    product_code, 
    product_type, 
    financial_operation_type, 
    currency, 
    balance_type
);

-- =====================================================
-- INSERT SAMPLE DATA
-- =====================================================
-- These rules map to the 5-level decision tree:
-- Level 0: ProductCode (3000, 3500, 4000)
-- Level 1: ProductType (TermDeposit, Savings)
-- Level 2: FinancialOperationType (Clearing, Transfer, Cash)
-- Level 3: Currency (USD, NZ)
-- Level 4: BalanceType (PrincipalBalance, LedgerBalance)
-- Leaf: GlCode
-- =====================================================

-- Term Deposit Rules (ProductCode: 3500)
-- =====================================================

-- 3500 -> TermDeposit -> Clearing -> USD -> PrincipalBalance -> CD001
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'PrincipalBalance',
    'USD',
    'Clearing',
    'CD001',
    '3500',
    'TermDeposit'
);

-- Term Deposit Rules (ProductCode: 3000)
-- =====================================================

-- 3000 -> TermDeposit -> Clearing -> NZ -> PrincipalBalance -> CD002
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'PrincipalBalance',
    'NZ',
    'Clearing',
    'CD002',
    '3000',
    'TermDeposit'
);

-- Savings Account Rules (ProductCode: 4000)
-- =====================================================

-- 4000 -> Savings -> Transfer -> USD -> LedgerBalance -> GL001
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'LedgerBalance',
    'USD',
    'Transfer',
    'GL001',
    '4000',
    'Savings'
);

-- 4000 -> Savings -> Transfer -> NZ -> LedgerBalance -> GL002
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'LedgerBalance',
    'NZ',
    'Transfer',
    'GL002',
    '4000',
    'Savings'
);

-- 4000 -> Savings -> Cash -> USD -> LedgerBalance -> GL003
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'LedgerBalance',
    'USD',
    'Cash',
    'GL003',
    '4000',
    'Savings'
);

-- 4000 -> Savings -> Clearing -> USD -> PrincipalBalance -> SAV001
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'PrincipalBalance',
    'USD',
    'Clearing',
    'SAV001',
    '4000',
    'Savings'
);

-- 4000 -> Savings -> Clearing -> NZ -> PrincipalBalance -> SAV002
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'PrincipalBalance',
    'NZ',
    'Clearing',
    'SAV002',
    '4000',
    'Savings'
);

-- 4000 -> Savings -> Transfer -> USD -> PrincipalBalance -> SAV003
INSERT INTO gl_rule_config (
    balance_type,
    currency,
    financial_operation_type,
    gl_code,
    product_code,
    product_type
) VALUES (
    'PrincipalBalance',
    'USD',
    'Transfer',
    'SAV003',
    '4000',
    'Savings'
);

-- =====================================================
-- VERIFICATION QUERIES
-- =====================================================

-- Count total rules
SELECT COUNT(*) AS total_rules FROM gl_rule_config;

-- View all rules
SELECT 
    id,
    product_code,
    product_type,
    financial_operation_type,
    currency,
    balance_type,
    gl_code
FROM gl_rule_config
ORDER BY product_code, product_type, financial_operation_type, currency, balance_type;

-- View rules grouped by product code
SELECT 
    product_code,
    COUNT(*) AS rule_count
FROM gl_rule_config
GROUP BY product_code
ORDER BY product_code;

-- View decision tree structure
SELECT 
    product_code AS "Level 0: ProductCode",
    product_type AS "Level 1: ProductType",
    financial_operation_type AS "Level 2: FinancialOp",
    currency AS "Level 3: Currency",
    balance_type AS "Level 4: BalanceType",
    gl_code AS "Leaf: GlCode"
FROM gl_rule_config
ORDER BY product_code, product_type, financial_operation_type, currency, balance_type;

-- =====================================================
-- ADDITIONAL SAMPLE RULES (Optional)
-- =====================================================
-- Uncomment and modify as needed for your use case

/*
-- Example: Additional term deposit rules
INSERT INTO gl_rule_config (product_code, product_type, financial_operation_type, currency, balance_type, gl_code) 
VALUES ('3500', 'TermDeposit', 'Transfer', 'USD', 'LedgerBalance', 'CD003');

-- Example: Additional savings rules
INSERT INTO gl_rule_config (product_code, product_type, financial_operation_type, currency, balance_type, gl_code) 
VALUES ('4000', 'Savings', 'Cash', 'NZ', 'LedgerBalance', 'SAV004');

-- Example: Money Market rules
INSERT INTO gl_rule_config (product_code, product_type, financial_operation_type, currency, balance_type, gl_code) 
VALUES ('5000', 'MoneyMarket', 'Clearing', 'USD', 'PrincipalBalance', 'MM001');

-- Example: Checking account rules
INSERT INTO gl_rule_config (product_code, product_type, financial_operation_type, currency, balance_type, gl_code) 
VALUES ('6000', 'Checking', 'Transfer', 'USD', 'LedgerBalance', 'CHK001');
*/

-- =====================================================
-- TRIGGER FOR AUTOMATIC updated_at
-- =====================================================

CREATE OR REPLACE FUNCTION update_gl_rule_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_gl_rule_updated_at
    BEFORE UPDATE ON gl_rule_config
    FOR EACH ROW
    EXECUTE FUNCTION update_gl_rule_updated_at();

-- =====================================================
-- GRANT PERMISSIONS (Adjust for your environment)
-- =====================================================

-- Grant access to mytrnuser (the user configured in quarkus-transaction)
GRANT ALL PRIVILEGES ON TABLE gl_rule_config TO mytrnuser;
GRANT ALL PRIVILEGES ON SEQUENCE gl_rule_config_id_seq TO mytrnuser;

-- Also grant to postgres superuser for admin access
GRANT ALL PRIVILEGES ON TABLE gl_rule_config TO postgres;
GRANT ALL PRIVILEGES ON SEQUENCE gl_rule_config_id_seq TO postgres;

-- =====================================================
-- SCRIPT COMPLETE
-- =====================================================

-- Verify setup
SELECT 
    'GL_RULE_CONFIG table created successfully with ' || COUNT(*) || ' rules' AS status
FROM gl_rule_config;
