package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class TransactionsController {

    @FXML private Button depositBtn;
    @FXML private Button withdrawBtn;
    @FXML private Button fastCashBtn;
    @FXML private Button balanceBtn;
    @FXML private Button miniStateBtn;
    @FXML private Button pinChangeBtn;
    @FXML private Button exitBtn;

    private String pin;
    private Empleado empleado;

    public void setPin(String pin) {
        this.pin = pin;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    @FXML
    public void initialize() {
    }

    @FXML
    private void handleDeposit() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("deposit-view.fxml"));
            Parent root = loader.load();

            DepositController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Depósito");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al abrir depósito: " + ex.getMessage());
        }
    }

    @FXML
    private void handleWithdraw() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("withdraw-view.fxml"));
            Parent root = loader.load();

            WithdrawController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Retiro");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al abrir retiro: " + ex.getMessage());
        }
    }

    @FXML
    private void handleFastCash() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("fastcash-view.fxml"));
            Parent root = loader.load();

            FastCashController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Retiros Rápidos");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al abrir retiros rápidos: " + ex.getMessage());
        }
    }

    @FXML
    private void handleBalance() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("balance-view.fxml"));
            Parent root = loader.load();

            BalanceController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Consultar Saldo");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al consultar saldo: " + ex.getMessage());
        }
    }

    @FXML
    private void handleMiniStatement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ministatement-view.fxml"));
            Parent root = loader.load();

            MiniStatementController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Mini Statement");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al abrir mini statement: " + ex.getMessage());
        }
    }

    @FXML
    private void handlePinChange() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("pinchange-view.fxml"));
            Parent root = loader.load();

            PinChangeController controller = loader.getController();
            controller.setPin(pin);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Cambiar PIN");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showError("Error al cambiar PIN: " + ex.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        closeCurrentWindow();
    }

    private void closeCurrentWindow() {
        Stage stage = (Stage) exitBtn.getScene().getWindow();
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