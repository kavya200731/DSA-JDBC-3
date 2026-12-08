# Task 15 – JDBC Transaction Management

Run `BankTransfer` to transfer money between two accounts. It validates both
accounts, checks available balance, disables auto-commit, locks account rows,
commits on success, and rolls back when any transfer step fails.

Expected table: `accounts(account_number, balance)`, in database `bank_db`.

Set `BANK_DB_URL` to a JDBC URL that connects to `bank_db`, and set
`BANK_DB_USER` and `BANK_DB_PASSWORD`. Add your database's JDBC driver to the
classpath when compiling/running.
