package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.sql.PreparedStatement;

public class PinChangeController {

    @FXML private PasswordField newPinField;
    @FXML private PasswordField confirmPinField;
    @FXML private Label messageLabel;
    @FXML private Button changeBtn;
    @FXML private Button backBtn;

    private String currentPin;

    public void setPin(String pin) {
        this.currentPin = pin;
    }

    @FXML
    public void initialize() {
        setupPinValidation(newPinField);
        setupPinValidation(confirmPinField);
    }

    private void setupPinValidation(PasswordField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(oldValue);
            }
            if (newValue.length() > 4) {
                field.setText(oldValue);
            }
            clearMessage();
        });
    }

    @FXML
    private void handleChangePin() {
        String newPin = newPinField.getText().trim();
        String confirmPin = confirmPinField.getText().trim();

        if (newPin.isEmpty() || confirmPin.isEmpty()) {
            showMessage("❌ Por favor complete ambos campos.", "error");
            return;
        }

        if (newPin.length() != 4) {
            showMessage("❌ El PIN debe tener exactamente 4 dígitos.", "error");
            return;
        }

        if (!newPin.equals(confirmPin)) {
            showMessage("❌ Los PINs no coinciden.", "error");
            return;
        }

        if (newPin.equals(currentPin)) {
            showMessage("❌ El nuevo PIN no puede ser igual al actual.", "error");
            return;
        }

        if (isConsecutive(newPin)) {
            showMessage("⚠️ No use números consecutivos (ej: 1234).", "warning");
            return;
        }

        if (isAllSame(newPin)) {
            showMessage("⚠️ No use el mismo número repetido.", "warning");
            return;
        }

        if (cambiarPin(newPin)) {
            showMessage("✅ PIN cambiado exitosamente!", "success");
            clearFields();

        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("transactions-view.fxml"));
            Parent root = loader.load();

            TransactionsController controller = loader.getController();
            controller.setPin(currentPin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Transacciones Bancarias");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showAlert("Error", "No se pudo volver a transacciones: " + ex.getMessage());
        }
    }

    private boolean cambiarPin(String newPin) {
        try {
            Conn conn = Conn.getInstance();
            var connection = conn.getConnection();

            String[] tables = {"bank", "login", "signup3"};

            for (String table : tables) {
                String updateSQL = "UPDATE " + table + " SET pin = ? WHERE pin = ?";
                PreparedStatement stmt = connection.prepareStatement(updateSQL);
                stmt.setString(1, newPin);
                stmt.setString(2, currentPin);

                int rows = stmt.executeUpdate();
                stmt.close();

                if (rows == 0 && !table.equals("bank")) {
                    System.out.println("Advertencia: 0 filas actualizadas en " + table);
                }
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("❌ Error al actualizar el PIN: " + e.getMessage(), "error");
            return false;
        }
    }

    private boolean isConsecutive(String pin) {
        try {
            int num = Integer.parseInt(pin);
            for (int i = 0; i < pin.length() - 1; i++) {
                int current = Character.getNumericValue(pin.charAt(i));
                int next = Character.getNumericValue(pin.charAt(i + 1));
                if (next != current + 1) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isAllSame(String pin) {
        char first = pin.charAt(0);
        for (int i = 1; i < pin.length(); i++) {
            if (pin.charAt(i) != first) {
                return false;
            }
        }
        return true;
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

    private void clearFields() {
        newPinField.clear();
        confirmPinField.clear();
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