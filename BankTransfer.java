import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class BankTransfer {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        String sender = prompt("Sender account number: ");
        String receiver = prompt("Receiver account number: ");
        BigDecimal amount;
        try {
            amount = readPositiveAmount("Transfer amount: ");
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid input: " + e.getMessage());
            return;
        }

        if (sender.equals(receiver)) {
            System.err.println("Sender and receiver accounts must be different.");
            return;
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal senderBalance = lockAndReadBalance(connection, sender);
                lockAndReadBalance(connection, receiver);

                if (senderBalance.compareTo(amount) < 0) {
                    throw new SQLException("Insufficient funds in sender account.");
                }

                try (PreparedStatement debit = connection.prepareStatement("""
                        UPDATE accounts SET balance = balance - ?
                        WHERE account_number = ? AND balance >= ?
                        """)) {
                    debit.setBigDecimal(1, amount);
                    debit.setString(2, sender);
                    debit.setBigDecimal(3, amount);
                    if (debit.executeUpdate() != 1) {
                        throw new SQLException("Could not debit sender account.");
                    }
                }

                try (PreparedStatement credit = connection.prepareStatement("""
                        UPDATE accounts SET balance = balance + ? WHERE account_number = ?
                        """)) {
                    credit.setBigDecimal(1, amount);
                    credit.setString(2, receiver);
                    if (credit.executeUpdate() != 1) {
                        throw new SQLException("Could not credit receiver account.");
                    }
                }

                connection.commit();
                System.out.println("Transfer completed successfully.");
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Transfer failed; transaction rolled back: " + e.getMessage());
        }
    }

    private static BigDecimal lockAndReadBalance(Connection connection, String accountNumber)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT balance FROM accounts WHERE account_number = ? FOR UPDATE")) {
            statement.setString(1, accountNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new SQLException("Account not found: " + accountNumber);
                }
                return results.getBigDecimal("balance");
            }
        }
    }

    private static Connection openConnection() throws SQLException {
        String url = System.getenv("BANK_DB_URL");
        if (url == null || url.isBlank()) {
            throw new SQLException("Set BANK_DB_URL to the bank_db JDBC connection URL.");
        }
        return DriverManager.getConnection(url,
                System.getenv().getOrDefault("BANK_DB_USER", ""),
                System.getenv().getOrDefault("BANK_DB_PASSWORD", ""));
    }

    private static String prompt(String message) {
        System.out.print(message);
        return INPUT.nextLine().trim();
    }

    private static BigDecimal readPositiveAmount(String message) {
        String value = prompt(message);
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Transfer amount must be greater than zero.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount: " + value, e);
        }
    }
}
