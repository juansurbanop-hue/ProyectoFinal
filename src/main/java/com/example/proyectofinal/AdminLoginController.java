package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminLoginController {

    @FXML private TextField usuarioField;
    @FXML private PasswordField contrasenaField;
    @FXML private Label messageLabel;
    @FXML private Button loginBtn;
    @FXML private Button backBtn;

    @FXML
    public void initialize() {

        usuarioField.textProperty().addListener((observable, oldValue, newValue) -> clearMessage());
        contrasenaField.textProperty().addListener((observable, oldValue, newValue) -> clearMessage());


        usuarioField.setOnAction(e -> handleLogin());
        contrasenaField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String usuario = usuarioField.getText().trim();
        String contrasena = contrasenaField.getText().trim();


        if (usuario.isEmpty() || contrasena.isEmpty()) {
            showMessage("⚠️ Por favor complete todos los campos", "error");
            return;
        }

        if (usuario.length() < 3) {
            showMessage("❌ El usuario debe tener al menos 3 caracteres", "error");
            return;
        }


        if (autenticarAdmin(usuario, contrasena)) {
            showMessage("✅ Acceso concedido", "success");
            abrirPanelAdmin();
        } else {
            showMessage("❌ Acceso denegado - Credenciales inválidas", "error");
            contrasenaField.clear();
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Login - Sistema Bancario");
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            showAlert("Error", "No se pudo volver al login: " + ex.getMessage());
        }
    }

    private boolean autenticarAdmin(String usuario, String contrasena) {
        try {
            Conn conn = Conn.getInstance();
            Connection connection = conn.getConnection();

            String query = "SELECT * FROM admin WHERE usuario = ? AND contrasena = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, usuario);
            ps.setString(2, contrasena);

            ResultSet rs = ps.executeQuery();
            boolean autenticado = rs.next();

            rs.close();
            ps.close();

            return autenticado;

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("❌ Error de conexión a la base de datos", "error");
            return false;
        }
    }


    private void abrirPanelAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("empleado-manager-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Panel de Administración - Empleados");
            stage.setMaximized(true);
            stage.show();

            closeCurrentWindow();

        } catch (Exception ex) {
            try {
                new EmpleadoManagerController().wait();
                closeCurrentWindow();
            } catch (Exception e) {
                showAlert("Error", "No se pudo abrir el panel de administración: " + ex.getMessage());
            }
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