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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class EmpleadoManagerController implements Initializable {

    @FXML private TextField nombreField;
    @FXML private TextField usuarioField;
    @FXML private PasswordField contrasenaField;
    @FXML private Label empleadoMessage;
    @FXML private Label empleadosCount;
    @FXML private Label clientesCount;
    @FXML private Label mensajeGlobal;

    @FXML private TableView<Empleado> empleadosTable;
    @FXML private TableColumn<Empleado, Integer> idColumn;
    @FXML private TableColumn<Empleado, String> nombreColumn;
    @FXML private TableColumn<Empleado, String> usuarioColumn;

    @FXML private TableView<ClienteRow> clientesTable;
    @FXML private TableColumn<ClienteRow, String> cardColumn;
    @FXML private TableColumn<ClienteRow, String> clienteColumn;

    @FXML private Button guardarBtn;
    @FXML private Button eliminarBtn;
    @FXML private Button transaccionesBtn;
    @FXML private Button refreshClientesBtn;
    @FXML private Button reporteBtn;
    @FXML private Button actualizarTodoBtn;
    @FXML private Button salirBtn;

    private EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final ObservableList<Empleado> empleadosData = FXCollections.observableArrayList();
    private final ObservableList<ClienteRow> clientesData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTables();
        loadEmpleados();
        loadClientes();
        setupListeners();
    }

    private void setupTables() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        usuarioColumn.setCellValueFactory(new PropertyValueFactory<>("usuario"));

        cardColumn.setCellValueFactory(new PropertyValueFactory<>("cardnumber"));
        clienteColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        empleadosTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        clientesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void setupListeners() {
        empleadosTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates()
        );

        clientesTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates()
        );

        nombreField.textProperty().addListener((observable, oldValue, newValue) -> clearMessages());
        usuarioField.textProperty().addListener((observable, oldValue, newValue) -> clearMessages());
        contrasenaField.textProperty().addListener((observable, oldValue, newValue) -> clearMessages());
    }

    @FXML
    private void handleGuardarEmpleado() {
        String nombre = nombreField.getText().trim();
        String usuario = usuarioField.getText().trim();
        String contrasena = contrasenaField.getText().trim();

        if (nombre.isEmpty() || usuario.isEmpty() || contrasena.isEmpty()) {
            showEmpleadoMessage(" Todos los campos son obligatorios", "error");
            return;
        }

        if (empleadoDAO.usuarioExiste(usuario)) {
            showEmpleadoMessage(" El usuario ya existe", "error");
            return;
        }

        if (contrasena.length() < 4) {
            showEmpleadoMessage(" La contraseña debe tener al menos 4 caracteres", "error");
            return;
        }

        Empleado nuevoEmpleado = new Empleado(0, nombre, usuario, contrasena);
        boolean registrado = empleadoDAO.registrarEmpleado(nuevoEmpleado);

        if (registrado) {
            showEmpleadoMessage(" Empleado registrado exitosamente", "success");
            clearEmpleadoFields();
            loadEmpleados();
        } else {
            showEmpleadoMessage(" Error al registrar empleado", "error");
        }
    }

    @FXML
    private void handleEliminarEmpleado() {
        Empleado seleccionado = empleadosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            showGlobalMessage(" Seleccione un empleado para eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar este empleado?");
        confirmacion.setContentText("Empleado: " + seleccionado.getNombre() + "\nUsuario: " + seleccionado.getUsuario());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean eliminado = empleadoDAO.eliminarEmpleado(seleccionado.getId());
            if (eliminado) {
                showGlobalMessage(" Empleado eliminado correctamente");
                loadEmpleados();
            } else {
                showGlobalMessage(" Error al eliminar empleado");
            }
        }
    }

    @FXML
    private void handleVerTransacciones() {
        ClienteRow clienteSeleccionado = clientesTable.getSelectionModel().getSelectedItem();
        if (clienteSeleccionado == null) {
            showGlobalMessage(" Seleccione un cliente para ver sus transacciones");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("transactions-view.fxml"));
            Parent root = loader.load();

            TransactionsController controller = loader.getController();
            controller.setPin(clienteSeleccionado.getPin());

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Transacciones - " + clienteSeleccionado.getName());
            stage.show();

        } catch (Exception e) {
            try {
                new TransactionsClienteFX(
                        clienteSeleccionado.getCardnumber(),
                        clienteSeleccionado.getPin(),
                        clienteSeleccionado.getName()
                ).mostrar();
            } catch (Exception ex) {
                showGlobalMessage(" Error al abrir transacciones del cliente");
            }
        }
    }

    @FXML
    private void handleRefreshClientes() {
        loadClientes();
        showGlobalMessage(" Lista de clientes actualizada");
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

        } catch (Exception e) {
            // Fallback
            try {
                new ReportesController().wait();
            } catch (Exception ex) {
                showGlobalMessage(" Error al generar reporte");
            }
        }
    }

    @FXML
    private void handleActualizarTodo() {
        loadEmpleados();
        loadClientes();
        showGlobalMessage("✅ Todos los datos han sido actualizados");
    }

    @FXML
    private void handleSalir() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Salida");
        confirmacion.setHeaderText("¿Está seguro de salir del panel de gestión?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            closeCurrentWindow();
        }
    }

    private void loadEmpleados() {
        empleadosData.setAll(empleadoDAO.obtenerEmpleados());
        empleadosTable.setItems(empleadosData);
        empleadosCount.setText("Total: " + empleadosData.size() + " empleados");
        updateButtonStates();
    }

    private void loadClientes() {
        clientesData.clear();

        try {
            Conn conn = Conn.getInstance();
            var connection = conn.getConnection();

            String query = "SELECT s3.cardnumber, s3.pin, s.name " +
                    "FROM signup3 s3 LEFT JOIN signup s ON s3.formno = s.formno " +
                    "ORDER BY s.name";

            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                clientesData.add(new ClienteRow(
                        rs.getString("cardnumber"),
                        rs.getString("pin"),
                        rs.getString("name")
                ));
            }

            clientesTable.setItems(clientesData);
            clientesCount.setText("Total: " + clientesData.size() + " clientes");

            rs.close();
            ps.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            showGlobalMessage(" Error cargando clientes: " + ex.getMessage());
        }
    }


    private void updateButtonStates() {
        boolean empleadoSeleccionado = empleadosTable.getSelectionModel().getSelectedItem() != null;
        boolean clienteSeleccionado = clientesTable.getSelectionModel().getSelectedItem() != null;

        eliminarBtn.setDisable(!empleadoSeleccionado);
        transaccionesBtn.setDisable(!clienteSeleccionado);
    }

    private void clearEmpleadoFields() {
        nombreField.clear();
        usuarioField.clear();
        contrasenaField.clear();
    }

    private void clearMessages() {
        empleadoMessage.setText("");
        mensajeGlobal.setText("");
    }

    private void showEmpleadoMessage(String message, String type) {
        empleadoMessage.setText(message);
        switch (type) {
            case "success":
                empleadoMessage.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "error":
                empleadoMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
        }
    }

    private void showGlobalMessage(String message) {
        mensajeGlobal.setText(message);
        mensajeGlobal.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
    }

    private void closeCurrentWindow() {
        Stage stage = (Stage) salirBtn.getScene().getWindow();
        stage.close();
    }

    public static class ClienteRow {
        private String cardnumber;
        private String pin;
        private String name;

        public ClienteRow(String cardnumber, String pin, String name) {
            this.cardnumber = cardnumber;
            this.pin = pin;
            this.name = name;
        }

        public String getCardnumber() { return cardnumber; }
        public String getPin() { return pin; }
        public String getName() { return name; }
    }
}