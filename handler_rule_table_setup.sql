-- Handler Rules Table Setup
-- This table stores handler implementations with their qualifiers

-- Drop table if exists
DROP TABLE IF EXISTS handler_rule_config CASCADE;

-- Create table
CREATE TABLE handler_rule_config (
    accountorgunit VARCHAR(50),
    id SERIAL PRIMARY KEY,
    impl_name VARCHAR(255) NOT NULL,
    interface_name VARCHAR(255) NOT NULL,
    product_type VARCHAR(100),
    subtype VARCHAR(100),
    type VARCHAR(100)
);

-- Create index for faster lookups
CREATE INDEX idx_handler_interface ON handler_rule_config(interface_name);
CREATE INDEX idx_handler_product_type ON handler_rule_config(product_type);

-- Insert handler rules from your example
-- NOTE: NULL values represent "default/fallback" handlers

-- Most generic handler (all NULL qualifiers)
INSERT INTO handler_rule_config (interface_name, impl_name, product_type, type, subtype, accountorgunit)
VALUES ('AlertHandler.java', 'AlertHandlerIMPL', NULL, NULL, NULL, NULL);

-- Checking product handlers
INSERT INTO handler_rule_config (interface_name, impl_name, product_type, type, subtype, accountorgunit)
VALUES 
    ('AlertHandler.java', 'CASAAlertHandlerImpl', 'Checking', 'Alert', NULL, NULL),
    ('AlertHandler.java', 'CASAAccountOpenAlertHandler.impl', 'Checking', 'Alert', 'AccountOpenAlert', 'OU001'),
    ('AlertHandler.java', 'CASAAccountTerminationAlertHandler.impl', 'Checking', 'Alert', 'AccountTerminationAlert', 'OU001');

-- TermDeposit product handlers
INSERT INTO handler_rule_config (interface_name, impl_name, product_type, type, subtype, accountorgunit)
VALUES 
    ('AlertHandler.java', 'TDAlertHandlerImpl', 'TermDeposit', 'Alert', NULL, NULL),
    ('AlertHandler.java', 'TDAccountOpenAlertHandler.impl', 'TermDeposit', 'Alert', 'AccountOpenAlert', 'OU001'),
    ('AlertHandler.java', 'TDAccountTerminationAlertHandler.impl', 'TermDeposit', 'Alert', 'AccountTerminationAlert', 'OU001');

-- Verify data
SELECT * FROM handler_rule_config ORDER BY interface_name, product_type NULLS FIRST, type NULLS FIRST, subtype NULLS FIRST;

-- Expected tree structure for AlertHandler.java:
-- Level 0: interface_name = "AlertHandler.java"
-- Level 1: product_type (Checking, TermDeposit, NULL)
-- Level 2: type (Alert, NULL)
-- Level 3: subtype (AccountOpenAlert, AccountTerminationAlert, NULL)
-- Level 4: accountorgunit (OU001, NULL)
-- Leaf: impl_name (handler implementation class)

COMMENT ON TABLE handler_rule_config IS 'Stores handler implementation rules with qualifiers for dynamic resolution';
COMMENT ON COLUMN handler_rule_config.interface_name IS 'Handler interface name (e.g., AlertHandler.java)';
COMMENT ON COLUMN handler_rule_config.impl_name IS 'Handler implementation class name';
COMMENT ON COLUMN handler_rule_config.product_type IS 'Product type qualifier (NULL = default for all)';
COMMENT ON COLUMN handler_rule_config.type IS 'Handler type qualifier (NULL = default for all)';
COMMENT ON COLUMN handler_rule_config.subtype IS 'Handler subtype qualifier (NULL = default for all)';
COMMENT ON COLUMN handler_rule_config.accountorgunit IS 'Account org unit qualifier (NULL = default for all)';
