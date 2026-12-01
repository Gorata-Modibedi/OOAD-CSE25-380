import java.util.ArrayList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

public class TransactionHistoryView {

    private VBox root;
    private ListView<String> historyList;
    private Label countLabel;
    private Button backButton;

    public TransactionHistoryView() {

        root = new VBox(15);

        Label title = new Label("TRANSACTION HISTORY");
        title.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #A00000;"
        );

        Label columns = new Label("ID  |  Type  |  Amount  |  Date  |  Account");
        columns.setStyle("-fx-font-size: 11px;");

        historyList = new ListView<>();
        historyList.setPrefHeight(280);

        countLabel = new Label();

        backButton = new Button("Back");

        root.getChildren().addAll(
            title,
            columns,
            historyList,
            countLabel,
            backButton
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #F5F5F5;");
    }

    public VBox getRoot() {
        return root;
    }

    public Button getBackButton() {
        return backButton;
    }

    // Show the transactions in the list
    public void showTransactions(ArrayList<String> lines) {
        historyList.getItems().clear();
        historyList.getItems().addAll(lines);

        if (lines.isEmpty()) {
            countLabel.setText("No transactions yet.");
        } else {
            countLabel.setText("Total transactions: " + lines.size());
        }
    }
}