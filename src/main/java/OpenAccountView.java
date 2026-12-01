import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class OpenAccountView {

    private VBox root = new VBox(15);

    private ComboBox<String> accountTypeBox = new ComboBox<>();
    private TextField openingDepositField = new TextField();
    private TextField branchField = new TextField();
    private Button submitButton = new Button("OPEN ACCOUNT");
    private Button backButton = new Button("Back to My Account");
    private Label messageLabel = new Label();

    public OpenAccountView() {

        Label title = new Label("OPEN A NEW ACCOUNT");
        title.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #A00000;"
        );

        accountTypeBox.getItems().addAll("Savings", "Investment", "Cheque");
        accountTypeBox.setPromptText("Select Account Type");
        accountTypeBox.setMaxWidth(250);

        openingDepositField.setPromptText("Opening Deposit (BWP)");
        openingDepositField.setMaxWidth(250);

        branchField.setPromptText("Branch");
        branchField.setText("Gaborone");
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
            accountTypeBox,
            openingDepositField,
            branchField,
            submitButton,
            messageLabel,
            backButton
        );

        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #F5F5F5;");
    }

    public VBox getRoot() {
        return root;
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
