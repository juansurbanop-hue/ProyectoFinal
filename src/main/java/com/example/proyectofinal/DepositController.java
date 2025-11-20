package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Date;

public class DepositController {

    @FXML private TextField amountField;
    @FXML private Label messageLabel;
    @FXML private Button depositBtn;
    @FXML private Button backBtn;

    private String pin;

    public void setPin(String pin) {
        this.pin = pin;
    }

    @FXML
    public void initialize() {
        amountField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                amountField.setText(oldValue);
            }
            clearMessage();
        });
    }

    @FXML
    private void handleDeposit() {
        String amountText = amountField.getText().trim();

        if (amountText.isEmpty()) {
            showMessage("❌ Por favor ingrese la cantidad a depositar.", "error");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                showMessage("❌ Por favor ingrese una cantidad positiva.", "error");
                return;
            }

            if (amount > 100000) {
                showMessage("⚠️ El depósito máximo permitido es $100,000", "warning");
                return;
            }

            if (realizarDeposito(amount)) {
                showMessage("✅ Depósito de $" + amount + " realizado exitosamente!", "success");
                amountField.clear();
            }

        } catch (NumberFormatException e) {
            showMessage("❌ Por favor ingrese un número válido.", "error");
        } catch (Exception e) {
            showMessage("❌ Error en la transacción: " + e.getMessage(), "error");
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

    private boolean realizarDeposito(double amount) {
        try {
            Conn conn = Conn.getInstance();   // 🔥 USAR SINGLETON
            Connection c = conn.getConnection();

            String sql = "INSERT INTO bank (pin, date, mode, amount) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = c.prepareStatement(sql);
            stmt.setString(1, pin);
            stmt.setString(2, new Date().toString());
            stmt.setString(3, "Deposit");
            stmt.setString(4, String.valueOf(amount));

            int rowsAffected = stmt.executeUpdate();
            stmt.close();


            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("❌ Error de base de datos: " + e.getMessage(), "error");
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
            case "warning":
                messageLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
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