package com.example.proyectofinal;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;

public class MiniStatementController implements Initializable {

    @FXML private Label cardLabel;
    @FXML private Label balanceLabel;
    @FXML private Label countLabel;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> modeColumn;
    @FXML private TableColumn<Transaction, String> amountColumn;
    @FXML private Button refreshBtn;
    @FXML private Button backBtn;

    private String pin;
    private final ObservableList<Transaction> transactions = FXCollections.observableArrayList();

    public void setPin(String pin) {
        this.pin = pin;
        loadData();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
        modeColumn.setCellValueFactory(cellData -> cellData.getValue().modeProperty());
        amountColumn.setCellValueFactory(cellData -> cellData.getValue().amountProperty());

        amountColumn.setCellFactory(column -> new TableCell<Transaction, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    Transaction transaction = getTableView().getItems().get(getIndex());
                    if ("Deposit".equalsIgnoreCase(transaction.getMode())) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("transactions-view.fxml"));
            Parent root = loader.load();

            TransactionsController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Transacciones Bancarias");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showAlert("Error", "No se pudo volver a transacciones: " + ex.getMessage());
        }
    }

    private void loadData() {
        loadCardNumber();
        loadTransactions();
    }

    private void loadCardNumber() {
        try {
            Conn conn = Conn.getInstance();
            var stmt = conn.getConnection().createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT cardnumber FROM login WHERE pin = '" + pin + "'"
            );

            if (rs.next()) {
                String card = rs.getString("cardnumber");

                if (card != null && card.length() >= 16) {
                    String masked = card.substring(0, 4) + "-XXXX-XXXX-" + card.substring(12);
                    cardLabel.setText("Tarjeta: " + masked);
                } else {
                    cardLabel.setText("Tarjeta: " + card);
                }

            } else {
                cardLabel.setText("Tarjeta: No encontrada");
            }

            rs.close();
            stmt.close();


        } catch (Exception e) {
            e.printStackTrace();
            cardLabel.setText("Error al cargar información de tarjeta");
        }
    }

    private void loadTransactions() {
        transactions.clear();
        int balance = 0;
        int transactionCount = 0;

        try {
            Conn conn = Conn.getInstance();  // 🔥 PATRÓN SINGLETON

            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT * FROM bank WHERE pin = '" + pin + "' ORDER BY date DESC LIMIT 20"
            );

            while (rs.next()) {
                String date = rs.getString("date");
                String mode = rs.getString("mode");
                String amount = rs.getString("amount");

                transactions.add(new Transaction(date, mode, amount));
                transactionCount++;

                if ("Deposit".equalsIgnoreCase(mode)) {
                    balance += Integer.parseInt(amount);
                } else {
                    balance -= Integer.parseInt(amount);
                }
            }

            transactionTable.setItems(transactions);

            balanceLabel.setText("Saldo Actual: $ " + balance);
            countLabel.setText("Últimas " + transactionCount + " transacciones");


        } catch (Exception e) {
            e.printStackTrace();
            balanceLabel.setText("Error al cargar transacciones");
            countLabel.setText("");
        }
    }



    private void closeCurrentWindow() {
        Stage stage = (Stage) backBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Transaction {
        private final javafx.beans.property.SimpleStringProperty date;
        private final javafx.beans.property.SimpleStringProperty mode;
        private final javafx.beans.property.SimpleStringProperty amount;

        public Transaction(String date, String mode, String amount) {
            this.date = new javafx.beans.property.SimpleStringProperty(date);
            this.mode = new javafx.beans.property.SimpleStringProperty(mode);
            this.amount = new javafx.beans.property.SimpleStringProperty("$ " + amount);
        }

        public String getDate() { return date.get(); }
        public String getMode() { return mode.get(); }
        public String getAmount() { return amount.get(); }

        public javafx.beans.property.StringProperty dateProperty() { return date; }
        public javafx.beans.property.StringProperty modeProperty() { return mode; }
        public javafx.beans.property.StringProperty amountProperty() { return amount; }
    }
}