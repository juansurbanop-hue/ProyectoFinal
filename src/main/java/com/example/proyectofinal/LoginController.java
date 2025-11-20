package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;

public class LoginController {

    @FXML private TextField cardField;
    @FXML private PasswordField pinField;
    @FXML private Label messageLabel;

    @FXML private Button signInBtn;
    @FXML private Button clearBtn;
    @FXML private Button signUpBtn;
    @FXML private Button adminBtn;

    @FXML
    public void initialize() {
        clearBtn.setOnAction(e -> {
            cardField.clear();
            pinField.clear();
            messageLabel.setText("");
        });

        signInBtn.setOnAction(e -> handleLogin());
        signUpBtn.setOnAction(e -> openSignUp());
        adminBtn.setOnAction(e -> openAdmin());
    }

    private void handleLogin() {
        String cardno = cardField.getText().trim();
        String pin = pinField.getText().trim();

        if (cardno.isEmpty() || pin.isEmpty()) {
            messageLabel.setText(" Please enter both Card No and PIN");
            return;
        }

        try {
            Conn conn = Conn.getInstance();
            String query = "SELECT * FROM login WHERE cardnumber = ? AND pin = ?";
            PreparedStatement ps = conn.getConnection().prepareStatement(query);
            ps.setString(1, cardno);
            ps.setString(2, pin);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText(" Login successful!");

                // Abrir transacciones con FXML
                openTransactions(pin);

                // Cerrar ventana de login
                ((Stage) cardField.getScene().getWindow()).close();
            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText(" Incorrect Card Number or PIN");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("⚠️ Database error.");
        }

    }

    private void openTransactions(String pin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("transactions-view.fxml"));
            Parent root = loader.load();

            TransactionsController controller = loader.getController();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Bank Transactions");
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error", "Cannot open transactions window: " + ex.getMessage());
        }
    }

    private void openSignUp() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("signup-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Sign Up - Page 1");
            stage.show();

            ((Stage) signUpBtn.getScene().getWindow()).close();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error", "Cannot open signup window: " + ex.getMessage());
        }
    }

    private void openAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin-login-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Admin Login");
            stage.show();

            ((Stage) adminBtn.getScene().getWindow()).close();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error", "Cannot open admin login: " + ex.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}