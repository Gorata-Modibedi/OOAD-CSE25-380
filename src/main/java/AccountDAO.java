import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;

public class AccountDAO {

    private Connection connection;

    public AccountDAO() throws SQLException {
        connection = BankingDatabase.getConnection();
    }

    // CREATE: Add a new account
    public void addAccount(String accountNumber, double balance,
                           String branch, Date openDate,
                           String accountType, int customerId)
            throws SQLException {

        String sql = "INSERT INTO accounts "
                + "(account_number, balance, branch, open_date, account_type, customer_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setDouble(2, balance);
            statement.setString(3, branch);
            statement.setTimestamp(4, new Timestamp(openDate.getTime()));
            statement.setString(5, accountType);
            statement.setInt(6, customerId);

            statement.executeUpdate();

            System.out.println("Account added successfully!");
        }
    }

    public void findAccount(String accountNumber) throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    System.out.println("Account Number: " + result.getString("account_number"));
                    System.out.println("Balance: " + result.getDouble("balance"));
                    System.out.println("Branch: " + result.getString("branch"));
                    System.out.println("Account Type: " + result.getString("account_type"));
                    System.out.println("Customer ID: " + result.getInt("customer_id"));
                } else {
                    System.out.println("Account not found!");
                }
            }
        }
    }

    public String getAccountType(String accountNumber) throws SQLException {

        String sql = "SELECT account_type FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("account_type");
                }
                return null;
            }
        }
    }

    public String getBranch(String accountNumber) throws SQLException {

        String sql = "SELECT branch FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("branch");
                }
                return null;
            }
        }
    }
    public double getBalance(String accountNumber) throws SQLException {

        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getDouble("balance");
                }
                return -1;
            }
        }
    }

    public int getOwnerId(String accountNumber) throws SQLException {

        String sql = "SELECT customer_id FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("customer_id");
                }
                return -1;
            }
        }
    }


    public String getOpenDate(String accountNumber) throws SQLException {

        String sql = "SELECT open_date FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return String.valueOf(result.getTimestamp("open_date"));
                }
                return null;
            }
        }
    }

    
    public ArrayList<String> getAccountNumbers(int customerId) throws SQLException {

        ArrayList<String> numbers = new ArrayList<String>();
        String sql = "SELECT account_number FROM accounts "
                + "WHERE customer_id = ? ORDER BY account_number";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    numbers.add(result.getString("account_number"));
                }
            }
        }
        return numbers;
    }

    public void updateAccount(String accountNumber, double balance,
                              String branch, String accountType)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ?, branch = ?, "
                + "account_type = ? WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, balance);
            statement.setString(2, branch);
            statement.setString(3, accountType);
            statement.setString(4, accountNumber);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Account updated successfully!");
            } else {
                System.out.println("Account not found!");
            }
        }
    }

    // UPDATE: change only the balance (used after a deposit or withdrawal)
    public void updateBalance(String accountNumber, double newBalance)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, newBalance);
            statement.setString(2, accountNumber);
            statement.executeUpdate();
        }
    }

    // DELETE: Delete an account
    public void deleteAccount(String accountNumber) throws SQLException {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Account deleted successfully!");
            } else {
                System.out.println("Account not found!");
            }
        }
    }

    // Close the database connection
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}