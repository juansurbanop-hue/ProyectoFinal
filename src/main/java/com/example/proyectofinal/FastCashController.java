package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Date;

public class FastCashController {

    @FXML private Button btn100;
    @FXML private Button btn500;
    @FXML private Button btn1000;
    @FXML private Button btn2000;
    @FXML private Button btn5000;
    @FXML private Button btn10000;
    @FXML private Button backBtn;
    @FXML private Label messageLabel;

    private String pin;

    public void setPin(String pin) {
        this.pin = pin;
    }

    @FXML
    public void initialize() {
        clearMessage();
    }
    @FXML private void handleWithdraw100() { withdraw(100); }
    @FXML private void handleWithdraw500() { withdraw(500); }
    @FXML private void handleWithdraw1000() { withdraw(1000); }
    @FXML private void handleWithdraw2000() { withdraw(2000); }
    @FXML private void handleWithdraw5000() { withdraw(5000); }
    @FXML private void handleWithdraw10000() { withdraw(10000); }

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

    private void withdraw(int amount) {
        clearMessage();

        try {
            Conn conn = Conn.getInstance();
            Connection connection = conn.getConnection();
            Statement statement = connection.createStatement();

            ResultSet rs = statement.executeQuery("SELECT mode, amount FROM bank WHERE pin = '" + pin + "'");
            int balance = 0;

            while (rs.next()) {
                String mode = rs.getString("mode");
                int amt = rs.getInt("amount");
                balance += mode.equalsIgnoreCase("Deposit") ? amt : -amt;
            }
            rs.close();

            // Validar saldo
            if (balance < amount) {
                showMessage(" Saldo insuficiente. Su saldo actual es: $" + balance, "error");
                return;
            }

            // Registrar retiro
            String insertSQL = "INSERT INTO bank (pin, date, mode, amount) VALUES (?, ?, ?, ?)";

            PreparedStatement ps = connection.prepareStatement(insertSQL);
            ps.setString(1, pin);
            ps.setString(2, new Date().toString());
            ps.setString(3, "Withdraw");
            ps.setString(4, String.valueOf(amount));

            int rowsAffected = ps.executeUpdate();
            ps.close();

            if (rowsAffected > 0) {
                showMessage(" Retiro de $" + amount + " realizado exitosamente!", "success");
            } else {
                showMessage(" Error al procesar el retiro", "error");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(" Error en la transacción: " + e.getMessage(), "error");
        }
    }


    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        switch (type) {
            case "success":
                messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "error":
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
        }
    }

    private void clearMessage() {
        messageLabel.setText("");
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
}