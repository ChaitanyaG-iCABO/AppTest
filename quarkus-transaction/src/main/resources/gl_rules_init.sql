-- GL Rule table initialization
-- NULL columns act as wildcards (match any value)

-- Create table (if using schema migration; otherwise define in application)
CREATE TABLE IF NOT EXISTS gl_rule (
    id BIGSERIAL PRIMARY KEY,
    financial_operation_type VARCHAR(50),
    product_type VARCHAR(50),
    product_code VARCHAR(50),
    payment_type VARCHAR(50),
    currency VARCHAR(10),
    balance_type VARCHAR(50),
    gl_code VARCHAR(50) NOT NULL
);

-- Clear existing data
TRUNCATE TABLE gl_rule_config;

-- Insert sample rules from screenshot
-- Row 1: Most generic suspense (all wildcards)
INSERT INTO gl_rule_config (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES ('Transfer', NULL, NULL, NULL, NULL, NULL, 'SUSPENCE');

-- Row 2: Transfer + Savings (suspense for this combination)
INSERT INTO gl_rule_config (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES ('Transfer', 'SAVINGS', NULL, NULL, NULL, NULL, 'SUSPENCE');

-- Row 3: Transfer + Savings + Credit + USD + LedgerBalance → GL002
INSERT INTO gl_rule_config (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES ('Transfer', 'SAVINGS', NULL, 'Credit', 'USD', 'LedgerBalance', 'GL002');

-- Row 4: Transfer + Savings + 4000 + Credit + USD + LedgerBalance → GL001 (most specific)
INSERT INTO gl_rule_config (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES ('Transfer', 'SAVINGS', '4000', 'Credit', 'USD', 'LedgerBalance', 'GL001');

-- Row 5: Transfer + Savings + 4000 + (any payment) + USD + LedgerBalance → GL003
INSERT INTO gl_rule_config (financial_operation_type, product_type, product_code, payment_type, currency, balance_type, gl_code)
VALUES ('Transfer', 'SAVINGS', '4000', NULL, 'USD', 'LedgerBalance', 'GL003');

-- Verification query
SELECT 
    id,
    financial_operation_type,
    product_type,
    product_code,
    payment_type,
    currency,
    balance_type,
    gl_code,
    -- Compute specificity (count non-null columns)
    (CASE WHEN financial_operation_type IS NULL THEN 0 ELSE 1 END +
     CASE WHEN product_type IS NULL THEN 0 ELSE 1 END +
     CASE WHEN product_code IS NULL THEN 0 ELSE 1 END +
     CASE WHEN payment_type IS NULL THEN 0 ELSE 1 END +
     CASE WHEN currency IS NULL THEN 0 ELSE 1 END +
     CASE WHEN balance_type IS NULL THEN 0 ELSE 1 END) AS specificity
FROM gl_rule
ORDER BY specificity DESC, id ASC;
