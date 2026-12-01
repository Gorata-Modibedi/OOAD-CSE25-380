import java.util.ArrayList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AccountView {

    private VBox root;

    private ComboBox<String> accountBox;
    private Button backButton;
    private Button openAccountButton;

    private Label accountNumberLabel;
    private Label accountTypeLabel;
    private Label balanceLabel;
    private Label branchLabel;
    private Label openingDateLabel;

    public AccountView() {

        root = new VBox(15);

        Label title = new Label("ACCOUNT DETAILS");
        title.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #A00000;"
        );

        accountBox = new ComboBox<>();
        accountBox.setPromptText("Select an account");
        accountBox.setMaxWidth(250);

        accountNumberLabel = new Label("Account Number: ");
        accountTypeLabel = new Label("Account Type: ");
        balanceLabel = new Label("Account Balance: ");
        branchLabel = new Label("Branch: ");
        openingDateLabel = new Label("Opening Date: ");

        backButton = new Button("Back");
        openAccountButton = new Button("Open New Account");

        root.getChildren().addAll(
            title,
            accountBox,
            accountNumberLabel,
            accountTypeLabel,
            balanceLabel,
            branchLabel,
            openingDateLabel,
            openAccountButton,
            backButton
        );

        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #F5F5F5;");
    }

    public VBox getRoot() {
        return root;
    }

    public ComboBox<String> getAccountBox() {
        return accountBox;
    }

    public Button getBackButton() {
        return backButton;
    }

    public Button getOpenAccountButton() {
        return openAccountButton;
    }

    // Fill the drop-down list with the customer's account numbers
    public void setAccountNumbers(ArrayList<String> numbers) {
        accountBox.getItems().addAll(numbers);
    }

    public String getSelectedAccount() {
        return accountBox.getValue();
    }

    public void displayAccountDetails(
            String accountNumber,
            String accountType,
            double balance,
            String branch,
            String openingDate) {

        accountNumberLabel.setText("Account Number: " + accountNumber);
        accountTypeLabel.setText("Account Type: " + accountType);
        balanceLabel.setText("Account Balance: BWP " + String.format("%.2f", balance));
        branchLabel.setText("Branch: " + branch);
        openingDateLabel.setText("Opening Date: " + openingDate);
    }
}