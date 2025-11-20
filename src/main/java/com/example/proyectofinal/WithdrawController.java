package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Date;

public class WithdrawController {

    @FXML private TextField amountField;
    @FXML private Label messageLabel;
    @FXML private Button withdrawBtn;
    @FXML private Button backBtn;
    @FXML private VBox mainPanel;

    private String pin;

    public void setPin(String pin) {
        this.pin = pin;
    }

    @FXML
    public void initialize() {
        amountField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                amountField.setText(oldValue);
            }
            clearMessage();
        });
    }

    @FXML
    private void handleWithdraw() {
        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {
            showMessage(" Por favor ingrese la cantidad a retirar.", "error");
            return;
        }

        try {
            int amount = Integer.parseInt(amountText);

            // Validar límite de retiro
            if (amount <= 0) {
                showMessage(" Por favor ingrese una cantidad positiva.", "error");
                return;
            }

            if (amount > 10000) {
                showMessage(" El retiro máximo permitido es $10,000", "error");
                return;
            }

            if (realizarRetiro(amount)) {
                showMessage(" Retiro de $" + amount + " realizado exitosamente!", "success");
                amountField.clear();

            }

        } catch (NumberFormatException e) {
            showMessage(" Por favor ingrese un número válido.", "error");
        } catch (Exception e) {
            showMessage(" Error en la transacción: " + e.getMessage(), "error");
        }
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

    private boolean realizarRetiro(int amount) {
        try {
            Conn conn = Conn.getInstance();
            Connection connection = conn.getConnection();
            Statement stmt = connection.createStatement();

            // Calcular saldo actual
            ResultSet rs = stmt.executeQuery("SELECT mode, amount FROM bank WHERE pin = '" + pin + "'");
            int balance = 0;

            while (rs.next()) {
                String mode = rs.getString("mode");
                int amt = rs.getInt("amount");
                balance += mode.equalsIgnoreCase("Deposit") ? amt : -amt;
            }
            rs.close();

            if (balance < amount) {
                showMessage(" Fondos insuficientes. Su saldo actual es: $" + balance, "error");
                return false;
            }

            String insertSQL = "INSERT INTO bank (pin, date, mode, amount) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(insertSQL);
            ps.setString(1, pin);
            ps.setString(2, new Date().toString());
            ps.setString(3, "Withdraw");
            ps.setString(4, String.valueOf(amount));

            int rows = ps.executeUpdate();
            ps.close();

            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(" Error de base de datos: " + e.getMessage(), "error");
            return false;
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