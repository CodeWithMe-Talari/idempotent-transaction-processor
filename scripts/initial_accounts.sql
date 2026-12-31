-- Initialize a sample account for transaction processing.
-- Existing accounts are not overwritten when this script is rerun.

INSERT INTO accounts (
    account_id,
    balance,
    next_expected_sequence,
    version
)
SELECT
    'ACC01',
    1000.00,
    1,
    0
    WHERE NOT EXISTS (
    SELECT 1
    FROM accounts
    WHERE account_id = 'ACC01'
);