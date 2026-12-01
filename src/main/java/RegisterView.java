import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterView {

    private VBox root = new VBox(10);

    private TextField fullnamesField = new TextField();
    private TextField addressField = new TextField();
    private TextField phoneField = new TextField();
    private PasswordField passwordField = new PasswordField();
    private ComboBox<String> accountTypeBox = new ComboBox<>();
    private TextField openingDepositField = new TextField();
    private TextField branchField = new TextField();
    private Button submitButton = new Button("REGISTER");
    private Button backButton = new Button("Back to Login");
    private Label messageLabel = new Label();

    public RegisterView() {

        Label title = new Label("REGISTER AS A NEW CUSTOMER");
        title.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #A00000;"
        );

        Label note = new Label("Every new customer must open a first account.");
        note.setStyle("-fx-font-size: 11px;");

        fullnamesField.setPromptText("Full Names");
        addressField.setPromptText("Address");
        phoneField.setPromptText("Phone Number");
        passwordField.setPromptText("Choose a Password");

        accountTypeBox.getItems().addAll("Savings", "Investment", "Cheque");
        accountTypeBox.setPromptText("Select Account Type");

        openingDepositField.setPromptText("Opening Deposit (BWP)");

        branchField.setPromptText("Branch");
        branchField.setText("Gaborone");

        fullnamesField.setMaxWidth(250);
        addressField.setMaxWidth(250);
        phoneField.setMaxWidth(250);
        passwordField.setMaxWidth(250);
        accountTypeBox.setMaxWidth(250);
        openingDepositField.setMaxWidth(250);
        branchField.setMaxWidth(250);

        submitButton.setMaxWidth(250);
        submitButton.setStyle(
            "-fx-background-color: #A00000;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(320);

        root.getChildren().addAll(
            title,
            note,
            fullnamesField,
            addressField,
            phoneField,
            passwordField,
            accountTypeBox,
            openingDepositField,
            branchField,
            submitButton,
            messageLabel,
            backButton
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #F5F5F5;");
    }

    public VBox getRoot() {
        return root;
    }

    public String getFullnames() {
        return fullnamesField.getText();
    }

    public String getAddress() {
        return addressField.getText();
    }

    public String getPhone() {
        return phoneField.getText();
    }

    public String getPassword() {
        return passwordField.getText();
    }

    public String getAccountType() {
        return accountTypeBox.getValue();
    }

    public String getOpeningDeposit() {
        return openingDepositField.getText();
    }

    public String getBranch() {
        return branchField.getText();
    }

    public Button getSubmitButton() {
        return submitButton;
    }

    public Button getBackButton() {
        return backButton;
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }
}
