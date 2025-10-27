-- =====================================================
-- GL_RULE_CONFIG - Quick Setup Script
-- =====================================================

-- Create table
CREATE TABLE gl_rule_config (
    id BIGSERIAL PRIMARY KEY,
    balance_type VARCHAR(50),
    currency VARCHAR(10),
    financial_operation_type VARCHAR(50),
    gl_code VARCHAR(50) NOT NULL,
    product_code VARCHAR(50),
    product_type VARCHAR(50)
);

-- Create indexes
CREATE INDEX idx_gl_rule_lookup ON gl_rule_config(product_code, product_type, financial_operation_type, currency, balance_type);

-- Insert 8 sample rules for DecisionTree
INSERT INTO gl_rule_config (balance_type, currency, financial_operation_type, gl_code, product_code, product_type) VALUES
('PrincipalBalance', 'USD', 'Clearing', 'CD001', '3500', 'TermDeposit'),
('PrincipalBalance', 'NZ', 'Clearing', 'CD002', '3000', 'TermDeposit'),
('LedgerBalance', 'USD', 'Transfer', 'GL001', '4000', 'Savings'),
('LedgerBalance', 'NZ', 'Transfer', 'GL002', '4000', 'Savings'),
('LedgerBalance', 'USD', 'Cash', 'GL003', '4000', 'Savings'),
('PrincipalBalance', 'USD', 'Clearing', 'SAV001', '4000', 'Savings'),
('PrincipalBalance', 'NZ', 'Clearing', 'SAV002', '4000', 'Savings'),
('PrincipalBalance', 'USD', 'Transfer', 'SAV003', '4000', 'Savings');

-- Verify
SELECT COUNT(*) AS total_rules FROM gl_rule_config;
SELECT product_code, product_type, financial_operation_type, currency, balance_type, gl_code FROM gl_rule_config ORDER BY product_code;

-- Grant permissions to mytrnuser (the user configured in quarkus-transaction)
GRANT ALL PRIVILEGES ON TABLE gl_rule_config TO mytrnuser;
GRANT ALL PRIVILEGES ON SEQUENCE gl_rule_config_id_seq TO mytrnuser;
