import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

public class BankingController {

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;

    public BankingController() throws SQLException {
        customerDAO = new CustomerDAO();
        accountDAO = new AccountDAO();
        transactionDAO = new TransactionDAO();
    }

    // Register a customer
    public boolean registerCustomer(int customerId, String fullnames,
                                    String address, String phone,
                                    String password) {
        if (fullnames == null || fullnames.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            System.out.println("Name and password are required.");
            return false;
        }

        try {
            customerDAO.addCustomer(customerId, fullnames,
                    address, phone, password);
            return true;
        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    // Authenticate a customer
    public boolean loginCustomer(int customerId, String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }

        try {
            return customerDAO.authenticateCustomer(customerId, password);
        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    // Open an account
    public boolean openAccount(String accountNumber, double balance,
                               String branch, Date openDate,
                               String accountType, int customerId) {
        if (accountNumber == null || accountNumber.trim().isEmpty()
                || balance < 0 || openDate == null
                || branch == null || branch.trim().isEmpty()) {
            System.out.println("Invalid account information.");
            return false;
        }

        try {
            accountDAO.addAccount(accountNumber, balance, branch,
                    openDate, accountType, customerId);
            return true;
        } catch (SQLException e) {
            System.out.println("Account creation failed: " + e.getMessage());
            return false;
        }
    }

    // Record a transaction (used by BankingControllerTest)
    public boolean recordTransaction(String transactionId, String type,
                                     double amount, Date date,
                                     String accountNumber) {
        if (transactionId == null || transactionId.trim().isEmpty()
                || type == null || type.trim().isEmpty()
                || amount <= 0 || date == null
                || accountNumber == null || accountNumber.trim().isEmpty()) {
            System.out.println("Invalid transaction information.");
            return false;
        }

        try {
            transactionDAO.addTransaction(transactionId, type,
                    amount, date, accountNumber);
            return true;
        } catch (SQLException e) {
            System.out.println("Transaction failed: " + e.getMessage());
            return false;
        }
    }

    // Deposit or withdraw money. type must be "deposit" or "withdrawal".
    // Returns a message that the GUI shows to the user.
    public String processTransaction(int customerId, String accountNumber,
                                     String type, double amount) {
        try {
            // Step 1: look the account up in the database
            String accountType = accountDAO.getAccountType(accountNumber);
            if (accountType == null) {
                return "Account not found.";
            }

            // Step 2: make sure the account belongs to the logged-in customer
            int ownerId = accountDAO.getOwnerId(accountNumber);
            if (ownerId != customerId) {
                return "That account does not belong to you.";
            }

            // Step 3: rebuild the right Account object from the database data
            double balance = accountDAO.getBalance(accountNumber);
            String branch = accountDAO.getBranch(accountNumber);
            Customer owner = new Customer(customerId, "", "", "", "");

            Account account = null;
            if (accountType.equals("Savings")) {
                account = new SavingsAccount(accountNumber, balance, branch, owner);
            } else if (accountType.equals("Investment")) {
                account = new InvestmentAccount(accountNumber, balance, branch, owner, true);
            } else if (accountType.equals("Cheque")) {
                account = new ChequeAccount(accountNumber, balance, branch, owner,
                        "On file", "On file");
            }

            if (account == null) {
                return "Unknown account type: " + accountType;
            }

            // Step 4: the Account object applies its own rules
            if (type.equals("deposit")) {
                account.deposit(amount);
            } else if (type.equals("withdrawal")) {
                account.withdraw(amount);
            } else {
                return "Type must be deposit or withdrawal.";
            }

            // Step 5: save the new balance and record the transaction
            accountDAO.updateBalance(accountNumber, account.getBalance());
            String transactionId = "TXN" + System.currentTimeMillis();
            transactionDAO.addTransaction(transactionId, type, amount,
                    new Date(), accountNumber);

            return "Success! New balance: BWP " + account.getBalance();

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (Exception e) {
            // The rules throw exceptions with messages such as
            // "Insufficient funds." or "Savings accounts do not allow withdrawals."
            return e.getMessage();
        }
    }

    // ---------- Methods used by the My Account screen ----------

    // All account numbers that belong to this customer
    public ArrayList<String> getAccountNumbers(int customerId) {
        try {
            return accountDAO.getAccountNumbers(customerId);
        } catch (SQLException e) {
            System.out.println("Could not load accounts: " + e.getMessage());
            return new ArrayList<String>();
        }
    }

    public String getAccountType(String accountNumber) {
        try {
            return accountDAO.getAccountType(accountNumber);
        } catch (SQLException e) {
            return "Unknown";
        }
    }

    public double getBalance(String accountNumber) {
        try {
            return accountDAO.getBalance(accountNumber);
        } catch (SQLException e) {
            return 0;
        }
    }

    public String getBranch(String accountNumber) {
        try {
            return accountDAO.getBranch(accountNumber);
        } catch (SQLException e) {
            return "Unknown";
        }
    }

    public String getOpenDate(String accountNumber) {
        try {
            return accountDAO.getOpenDate(accountNumber);
        } catch (SQLException e) {
            return "Unknown";
        }
    }

    // ---------- Method used by the Transaction History screen ----------

    // Every transaction on this customer's accounts, newest first
    public ArrayList<String> getTransactionHistory(int customerId) {
        try {
            return transactionDAO.getTransactionsForCustomer(customerId);
        } catch (SQLException e) {
            System.out.println("Could not load transactions: " + e.getMessage());
            return new ArrayList<String>();
        }
    }

    // ---------- Method used by the Open an Account screen ----------

    // Register a NEW customer and open their first account.
    // The customer ID and the account number are created automatically.
    // Returns a message that the GUI shows to the user.
    public String registerNewCustomer(String fullnames, String address,
                                      String phone, String password,
                                      String accountType, double openingBalance,
                                      String branch) {

        // Step 1: check the details
        if (fullnames == null || fullnames.trim().isEmpty()) {
            return "Please enter your full names.";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Please enter a password.";
        }
        if (accountType == null) {
            return "Please choose an account type.";
        }
        if (branch == null || branch.trim().isEmpty()) {
            return "Please enter a branch.";
        }
        if (openingBalance < 0) {
            return "The opening deposit cannot be negative.";
        }

        try {
            // Step 2: find a free customer ID and build an account number
            int customerId = customerDAO.getNextCustomerId();

            String prefix = "CHQ";
            if (accountType.equals("Savings")) {
                prefix = "SAV";
            } else if (accountType.equals("Investment")) {
                prefix = "INV";
            }
            String accountNumber = prefix + customerId;

            // Step 3: let the Account classes check their own opening rules
            // (for example, Investment accounts need BWP500 to open)
            Customer owner = new Customer(customerId, fullnames, address, phone, password);

            if (accountType.equals("Savings")) {
                new SavingsAccount(accountNumber, openingBalance, branch, owner);
            } else if (accountType.equals("Investment")) {
                new InvestmentAccount(accountNumber, openingBalance, branch, owner);
            } else if (accountType.equals("Cheque")) {
                new ChequeAccount(accountNumber, openingBalance, branch, owner,
                        "On file", "On file");
            } else {
                return "Unknown account type.";
            }

            // Step 4: save the customer, then the account
            boolean customerSaved = registerCustomer(customerId, fullnames,
                    address, phone, password);
            if (!customerSaved) {
                return "Could not register the customer.";
            }

            boolean accountSaved = openAccount(accountNumber, openingBalance,
                    branch, new Date(), accountType, customerId);
            if (!accountSaved) {
                // A customer must have an account, so undo the registration
                customerDAO.deleteCustomer(customerId);
                return "The account could not be opened, so the registration was cancelled.";
            }

            return "Success! Your Customer ID is " + customerId
                    + " and your account number is " + accountNumber
                    + ". Go back and log in with your ID and password.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (Exception e) {
            // The rules throw exceptions with clear messages,
            // for example "Investment accounts need BWP500 to open."
            return e.getMessage();
        }
    }

    // ---------- Method used by the Open New Account screen ----------

    // The account number is created automatically.
    public String openNewAccount(int customerId, String accountType,
                                 double openingBalance, String branch) {

        // Step 1: check the details
        if (accountType == null) {
            return "Please choose an account type.";
        }
        if (branch == null || branch.trim().isEmpty()) {
            return "Please enter a branch.";
        }
        if (openingBalance < 0) {
            return "The opening deposit cannot be negative.";
        }

        try {
            // Step 2: build an account number that is not used yet
            String prefix = "CHQ";
            if (accountType.equals("Savings")) {
                prefix = "SAV";
            } else if (accountType.equals("Investment")) {
                prefix = "INV";
            }

            String accountNumber = prefix + customerId;
            int count = 2;
            while (accountDAO.getAccountType(accountNumber) != null) {
                accountNumber = prefix + customerId + "-" + count;
                count++;
            }

            // Step 3: let the Account classes check their own opening rules
            Customer owner = new Customer(customerId, "", "", "", "");

            if (accountType.equals("Savings")) {
                new SavingsAccount(accountNumber, openingBalance, branch, owner);
            } else if (accountType.equals("Investment")) {
                new InvestmentAccount(accountNumber, openingBalance, branch, owner);
            } else if (accountType.equals("Cheque")) {
                new ChequeAccount(accountNumber, openingBalance, branch, owner,
                        "On file", "On file");
            } else {
                return "Unknown account type.";
            }

            // Step 4: save the account
            boolean saved = openAccount(accountNumber, openingBalance, branch,
                    new Date(), accountType, customerId);
            if (!saved) {
                return "The account could not be opened.";
            }

            return "Success! Your new account number is " + accountNumber + ".";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (Exception e) {
            // For example "Investment accounts need BWP500 to open."
            return e.getMessage();
        }
    }

    // Close database connections
    public void close() {
        try {
            customerDAO.close();
            accountDAO.close();
            transactionDAO.close();
        } catch (SQLException e) {
            System.out.println("Error closing database: " + e.getMessage());
        }
    }
}