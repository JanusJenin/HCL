# Day 22 - Transactions

## Objective
Understand ACID properties, COMMIT, ROLLBACK, SAVEPOINT and transaction isolation. Use transactions to keep a bank transfer consistent.

## Folder structure
```text
Day22/
├── code/BankTransactions.sql
├── output/
├── PROJECT-REVIEW.md
└── README.md
```

## Exercise
Create a bank account database. Transfer money between two accounts using a transaction, commit a successful transfer, roll back a second transfer, and practise SAVEPOINT. Use SELECT ... FOR UPDATE to lock account rows.

## How to run
1. Start MySQL 8.x. The tables use InnoDB.
2. Run `code/BankTransactions.sql`.
3. Query the balances after COMMIT and ROLLBACK to verify the changes.
4. For the concurrency activity, open two MySQL Workbench sessions and lock the same account row in the first session before trying to update it in the second.

## ACID properties
- Atomicity: all transfer steps succeed together or are rolled back.
- Consistency: constraints keep account balances valid.
- Isolation: concurrent transactions should not interfere incorrectly.
- Durability: committed changes remain stored.

## Submission checklist
- [x] Bank account and transfer log tables.
- [x] Successful transfer with COMMIT.
- [x] Transfer rollback example.
- [x] SAVEPOINT example.
- [x] Row-locking example.
- [ ] Capture screenshots from two live MySQL sessions.