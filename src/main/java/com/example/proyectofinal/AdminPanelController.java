package com.example.proyectofinal;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class AdminPanelController implements Initializable {

    @FXML private TableView<Empleado> empleadosTable;
    @FXML private TableColumn<Empleado, Integer> idColumn;
    @FXML private TableColumn<Empleado, String> nombreColumn;
    @FXML private TableColumn<Empleado, String> usuarioColumn;

    @FXML private Label contadorLabel;
    @FXML private Label mensajeLabel;

    @FXML private Button agregarBtn;
    @FXML private Button eliminarBtn;
    @FXML private Button transaccionesBtn;
    @FXML private Button reportesBtn;
    @FXML private Button actualizarBtn;
    @FXML private Button salirBtn;

    private EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final ObservableList<Empleado> empleadosData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        loadEmpleados();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        usuarioColumn.setCellValueFactory(new PropertyValueFactory<>("usuario"));

        empleadosTable.setStyle("-fx-font-size: 14px;");
        empleadosTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        empleadosTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates()
        );
    }

    private void loadEmpleados() {
        empleadosData.setAll(empleadoDAO.obtenerEmpleados());
        empleadosTable.setItems(empleadosData);
        updateCounter();
        clearMessage();
    }

    private void updateCounter() {
        int total = empleadosData.size();
        contadorLabel.setText("Total: " + total + " empleado" + (total != 1 ? "s" : ""));
    }

    private void updateButtonStates() {
        Empleado seleccionado = empleadosTable.getSelectionModel().getSelectedItem();
        boolean haySeleccion = seleccionado != null;

        eliminarBtn.setDisable(!haySeleccion);
        transaccionesBtn.setDisable(!haySeleccion);
    }

    @FXML
    private void handleAgregarEmpleado() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("signup3-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Registrar Nuevo Empleado");
            stage.show();

            showMessage("✅ Abriendo formulario de registro...", "info");

        } catch (Exception e) {
            try {
                new Signup3Controller().wait();
            } catch (Exception ex) {
                showMessage("❌ Error al abrir formulario de registro", "error");
            }
        }
    }

    @FXML
    private void handleEliminarEmpleado() {
        Empleado seleccionado = empleadosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            showMessage("⚠️ Seleccione un empleado primero", "error");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar este empleado?");
        confirmacion.setContentText("Empleado: " + seleccionado.getNombre() + "\nUsuario: " + seleccionado.getUsuario());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean eliminado = empleadoDAO.eliminarEmpleado(seleccionado.getId());
            if (eliminado) {
                showMessage("✅ Empleado eliminado correctamente", "success");
                loadEmpleados();
            } else {
                showMessage("❌ Error al eliminar empleado", "error");
            }
        }
    }

    @FXML
    private void handleVerTransacciones() {
        Empleado seleccionado = empleadosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            showMessage("⚠️ Seleccione un empleado primero", "error");
            return;
        }

        try {
            TransactionsController transactions = new TransactionsController();
            transactions.setEmpleado(seleccionado);
            transactions.wait();

            showMessage("✅ Abriendo transacciones para: " + seleccionado.getNombre(), "info");

        } catch (Exception e) {
            showMessage("❌ Error al abrir transacciones", "error");
        }
    }

    @FXML
    private void handleGenerarReporte() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("reportes-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Reportes del Sistema");
            stage.show();

            showMessage("✅ Generando reporte completo...", "info");

        } catch (Exception e) {
            try {
                new ReportesController().wait();
            } catch (Exception ex) {
                showMessage("❌ Error al generar reporte", "error");
            }
        }
    }

    @FXML
    private void handleActualizar() {
        loadEmpleados();
        showMessage("✅ Datos actualizados correctamente", "success");
    }

    @FXML
    private void handleSalir() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Salida");
        confirmacion.setHeaderText("¿Está seguro de salir del panel administrativo?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            closeCurrentWindow();
        }
    }

    private void showMessage(String message, String type) {
        mensajeLabel.setText(message);
        switch (type) {
            case "success":
                mensajeLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "error":
                mensajeLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
            case "info":
                mensajeLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                break;
        }
    }

    private void clearMessage() {
        mensajeLabel.setText("");
    }

    private void closeCurrentWindow() {
        Stage stage = (Stage) salirBtn.getScene().getWindow();
        stage.close();
    }
}