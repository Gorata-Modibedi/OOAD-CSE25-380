import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private BankingController controller;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        try {
            // Make sure the database tables exist
            BankingDatabase.createTables();

            controller = new BankingController();

            // Test data. If it already exists, an error is printed. That is fine.
            controller.registerCustomer(1, "Thabo Kgosi", "Plot 45", "71234567", "pass1");
            controller.openAccount("SAV1", 1000, "Gaborone", new Date(), "Savings", 1);
            controller.openAccount("CHQ1", 2000, "Gaborone", new Date(), "Cheque", 1);

            showLogin();
            stage.setTitle("Banking System");
            stage.show();

        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            Platform.exit();   // close the program instead of leaving it hanging
        }
    }

    // Screen 1: login
    private void showLogin() {

        LoginView loginView = new LoginView();

        loginView.getLoginButton().setOnAction(event -> {

            try {
                int customerId = Integer.parseInt(loginView.getIdText().trim());
                String password = loginView.getPasswordText();

                boolean loggedIn = controller.loginCustomer(customerId, password);

                if (loggedIn) {
                    showDashboard(customerId);
                } else {
                    loginView.showMessage("Invalid customer ID or password.");
                }

            } catch (NumberFormatException e) {
                loginView.showMessage("Please enter a valid numeric Customer ID.");
            }
        });

        loginView.getRegisterButton().setOnAction(event -> {
            showRegister();
        });

        stage.setScene(new Scene(loginView.getRoot(), 350, 380));
    }

    // Screen 2: dashboard
    private void showDashboard(int customerId) {

        DashboardView dashboardView = new DashboardView(customerId);

        dashboardView.getAccountButton().setOnAction(event -> {
            showAccount(customerId);
        });

        dashboardView.getHistoryButton().setOnAction(event -> {
            showHistory(customerId);
        });

        dashboardView.getDepositButton().setOnAction(event -> {
            showTransaction(customerId, "Deposit");
        });

        dashboardView.getWithdrawButton().setOnAction(event -> {
            showTransaction(customerId, "Withdrawal");
        });

        dashboardView.getLogoutButton().setOnAction(event -> {
            showLogin();
        });

        stage.setScene(new Scene(dashboardView.getRoot(), 400, 450));
    }

    // Screen 3: My Account (shows the details of one account)
    private void showAccount(int customerId) {

        AccountView accountView = new AccountView();

        // Fill the drop-down with this customer's accounts
        ArrayList<String> numbers = controller.getAccountNumbers(customerId);
        accountView.setAccountNumbers(numbers);

        // When the customer picks an account, show its details
        accountView.getAccountBox().setOnAction(event -> {

            String chosen = accountView.getSelectedAccount();

            if (chosen != null) {
                accountView.displayAccountDetails(
                    chosen,
                    controller.getAccountType(chosen),
                    controller.getBalance(chosen),
                    controller.getBranch(chosen),
                    controller.getOpenDate(chosen)
                );
            }
        });

        // Show the first account straight away
        if (!numbers.isEmpty()) {
            accountView.getAccountBox().setValue(numbers.get(0));
        }

        accountView.getOpenAccountButton().setOnAction(event -> {
            showOpenAccount(customerId);
        });

        accountView.getBackButton().setOnAction(event -> {
            showDashboard(customerId);
        });

        stage.setScene(new Scene(accountView.getRoot(), 400, 450));
    }

    // Screen: Open a New Account (an existing customer opens another account)
    private void showOpenAccount(int customerId) {

        OpenAccountView openView = new OpenAccountView();

        openView.getSubmitButton().setOnAction(event -> {

            try {
                double openingBalance = Double.parseDouble(
                    openView.getOpeningDeposit().trim()
                );

                String message = controller.openNewAccount(
                    customerId,
                    openView.getAccountType(),
                    openingBalance,
                    openView.getBranch().trim()
                );

                openView.showMessage(message);

            } catch (NumberFormatException e) {
                openView.showMessage("Please enter a valid opening deposit.");
            }
        });

        openView.getBackButton().setOnAction(event -> {
            showAccount(customerId);
        });

        stage.setScene(new Scene(openView.getRoot(), 400, 450));
    }

    // Screen: Register (a new customer registers AND must open a first account)
    private void showRegister() {

        RegisterView registerView = new RegisterView();

        registerView.getSubmitButton().setOnAction(event -> {

            try {
                double openingBalance = Double.parseDouble(
                    registerView.getOpeningDeposit().trim()
                );

                String message = controller.registerNewCustomer(
                    registerView.getFullnames().trim(),
                    registerView.getAddress().trim(),
                    registerView.getPhone().trim(),
                    registerView.getPassword(),
                    registerView.getAccountType(),
                    openingBalance,
                    registerView.getBranch().trim()
                );

                registerView.showMessage(message);

                // Stop the same form being submitted twice
                if (message.startsWith("Success")) {
                    registerView.getSubmitButton().setDisable(true);
                }

            } catch (NumberFormatException e) {
                registerView.showMessage("Please enter a valid opening deposit.");
            }
        });

        registerView.getBackButton().setOnAction(event -> {
            showLogin();
        });

        stage.setScene(new Scene(registerView.getRoot(), 420, 680));
    }

    // Screen: Transaction History
    private void showHistory(int customerId) {

        TransactionHistoryView historyView = new TransactionHistoryView();

        historyView.showTransactions(controller.getTransactionHistory(customerId));

        historyView.getBackButton().setOnAction(event -> {
            showDashboard(customerId);
        });

        stage.setScene(new Scene(historyView.getRoot(), 520, 450));
    }

    // Screen 4: deposit / withdraw
    private void showTransaction(int customerId, String type) {

        TransactionView transactionView = new TransactionView();
        transactionView.setTransactionType(type);

        transactionView.getSubmitButton().setOnAction(event -> {

            String chosenType = transactionView.getTransactionType();

            if (chosenType == null) {
                transactionView.showMessage("Please choose a transaction type.");
                return;
            }

            try {
                double amount = Double.parseDouble(transactionView.getAmount().trim());
                String accountNumber = transactionView.getAccountNumber().trim();

                String message = controller.processTransaction(
                    customerId, accountNumber, chosenType.toLowerCase(), amount
                );

                transactionView.showMessage(message);

            } catch (NumberFormatException e) {
                transactionView.showMessage("Please enter a valid amount.");
            }
        });

        transactionView.getBackButton().setOnAction(event -> {
            showDashboard(customerId);
        });

        stage.setScene(new Scene(transactionView.getRoot(), 400, 450));
    }

    public static void main(String[] args) {
        launch(args);
    }
}