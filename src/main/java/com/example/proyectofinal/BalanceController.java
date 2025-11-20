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
import java.sql.ResultSet;
import java.sql.Statement;

public class BalanceController {

    @FXML private Label balanceLabel;
    @FXML private Label accountInfoLabel;
    @FXML private Button backBtn;

    private String pin;

    public void setPin(String pin) {
        this.pin = pin;
        consultarBalance();
    }

    @FXML
    public void initialize() {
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
            showError("Error al volver a transacciones: " + ex.getMessage());
        }
    }

    private void consultarBalance() {
        int balance = 0;
        String cardNumber = "";

        try {
            Conn conn = Conn.getInstance();
            Connection connection = conn.getConnection();
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT * FROM bank WHERE pin = '" + pin + "'"
            );
            while (rs.next()) {
                String mode = rs.getString("mode");
                int amount = rs.getInt("amount");

                if ("Deposit".equalsIgnoreCase(mode)) {
                    balance += amount;
                } else {
                    balance -= amount;
                }
            }
            rs.close();


            ResultSet rs2 = stmt.executeQuery(
                    "SELECT cardnumber FROM login WHERE pin = '" + pin + "'"
            );
            if (rs2.next()) {
                cardNumber = rs2.getString("cardnumber");
            }
            rs2.close();


            balanceLabel.setText("$ " + balance + ".00");
            accountInfoLabel.setText(
                    "Número de tarjeta: " + formatCardNumber(cardNumber) +
                            "\nPIN: " + pin
            );

        } catch (Exception e) {
            e.printStackTrace();
            balanceLabel.setText("⚠️ Error al consultar el saldo");
            showError("Error de base de datos: " + e.getMessage());
        }
    }


    private String formatCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return cardNumber;
        }
        return cardNumber.substring(0, 4) + "-" +
                cardNumber.substring(4, 8) + "-" +
                cardNumber.substring(8, 12) + "-" +
                cardNumber.substring(12, 16);
    }

    private void closeCurrentWindow() {
        Stage stage = (Stage) backBtn.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



}