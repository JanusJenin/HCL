# Day 22 - Project Review

## Work completed
- Created InnoDB bank_account and transfer_log tables.
- Added balance, amount, account and transfer-status constraints.
- Demonstrated a committed transfer between two accounts.
- Demonstrated ROLLBACK to undo a second transfer.
- Added a SAVEPOINT and rollback-to-savepoint example.
- Used SELECT ... FOR UPDATE to lock account rows before changing balances.
- Added a transaction isolation-level check.

## Transaction decisions
The transfer reads and locks both account rows before updating balances. The debit is restricted to accounts with sufficient funds. Both balance updates and the transfer log insert are committed together.

## Review notes
Run the script in MySQL 8.x with InnoDB. The concurrency exercise requires two database sessions to observe blocking and isolation behaviour. Output notes are expected values, not proof of a live run.