CREATE DATABASE IF NOT EXISTS bank_transaction_lab;

USE bank_transaction_lab;


-- Start with a clean set of tables
DROP TABLE IF EXISTS transfer_log;
DROP TABLE IF EXISTS bank_account;


CREATE TABLE bank_account (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,

    CHECK (balance >= 0)
) ENGINE = InnoDB;


CREATE TABLE transfer_log (
    transfer_id INT PRIMARY KEY AUTO_INCREMENT,
    from_account INT NOT NULL,
    to_account INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    transfer_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (from_account)
        REFERENCES bank_account(account_id),

    FOREIGN KEY (to_account)
        REFERENCES bank_account(account_id),

    CHECK (amount > 0),
    CHECK (from_account <> to_account),
    CHECK (transfer_status IN ('COMPLETED', 'ROLLED_BACK'))
) ENGINE = InnoDB;


-- Add a few bank accounts for the transaction examples
INSERT INTO bank_account VALUES
    (1001, 'Arun', 10000),
    (1002, 'Meena', 7500),
    (1003, 'Kavin', 5000);


-- Check the starting balances
SELECT *
FROM bank_account
ORDER BY account_id;


-- Transfer 1500 from account 1001 to account 1002
START TRANSACTION;

SELECT account_id, balance
FROM bank_account
WHERE account_id IN (1001, 1002)
FOR UPDATE;

UPDATE bank_account
SET balance = balance - 1500
WHERE account_id = 1001
    AND balance >= 1500;

UPDATE bank_account
SET balance = balance + 1500
WHERE account_id = 1002;

INSERT INTO transfer_log (from_account, to_account, amount, transfer_status)
VALUES (1001, 1002, 1500, 'COMPLETED');

COMMIT;


-- Check the balances after the successful transfer
SELECT *
FROM bank_account
ORDER BY account_id;

SELECT *
FROM transfer_log;


-- Start another transfer and roll it back
START TRANSACTION;

SELECT account_id, balance
FROM bank_account
WHERE account_id = 1002
FOR UPDATE;

UPDATE bank_account
SET balance = balance - 500
WHERE account_id = 1002
    AND balance >= 500;

UPDATE bank_account
SET balance = balance + 500
WHERE account_id = 1003;

ROLLBACK;


-- The balances should remain unchanged after rollback
SELECT *
FROM bank_account
ORDER BY account_id;


-- Use a savepoint to undo part of a transaction
START TRANSACTION;

SAVEPOINT before_second_transfer;

UPDATE bank_account
SET balance = balance - 200
WHERE account_id = 1001
    AND balance >= 200;

UPDATE bank_account
SET balance = balance + 200
WHERE account_id = 1003;

ROLLBACK TO SAVEPOINT before_second_transfer;

ROLLBACK;


-- Display account balances and the total bank balance
SELECT
    account_id,
    account_holder,
    balance,
    SUM(balance) OVER () AS total_bank_balance
FROM bank_account
ORDER BY account_id;


-- Check the current transaction settings
SELECT
    @@transaction_isolation AS current_isolation_level,
    @@autocommit AS autocommit_enabled;
