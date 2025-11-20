package com.example.proyectofinal;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class ReportesController implements Initializable {

    @FXML private Label empleadosCount;
    @FXML private Label clientesCount;
    @FXML private Label transaccionesTotal;

    @FXML private TableView<Empleado> empleadosTable;
    @FXML private TableColumn<Empleado, Integer> empIdCol;
    @FXML private TableColumn<Empleado, String> empNombreCol;
    @FXML private TableColumn<Empleado, String> empUsuarioCol;

    @FXML private TableView<ClienteRow> clientesTable;
    @FXML private TableColumn<ClienteRow, String> cliCardCol;
    @FXML private TableColumn<ClienteRow, String> cliNombreCol;

    @FXML private TableView<BankTransaction> transaccionesTable;
    @FXML private TableColumn<BankTransaction, String> transFechaCol;
    @FXML private TableColumn<BankTransaction, String> transTipoCol;
    @FXML private TableColumn<BankTransaction, Integer> transMontoCol;

    @FXML private Button refreshBtn;
    @FXML private Button exportBtn;
    @FXML private Button closeBtn;

    private final ObservableList<Empleado> empleadosData = FXCollections.observableArrayList();
    private final ObservableList<ClienteRow> clientesData = FXCollections.observableArrayList();
    private final ObservableList<BankTransaction> transaccionesData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTables();
        loadData();
    }

    private void setupTables() {
        empIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        empNombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        empUsuarioCol.setCellValueFactory(new PropertyValueFactory<>("usuario"));

        cliCardCol.setCellValueFactory(new PropertyValueFactory<>("cardnumber"));
        cliNombreCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        transFechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        transTipoCol.setCellValueFactory(new PropertyValueFactory<>("modo"));
        transMontoCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        transMontoCol.setCellFactory(column -> new TableCell<BankTransaction, Integer>() {
            @Override
            protected void updateItem(Integer amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("$ " + amount);
                    BankTransaction transaction = getTableView().getItems().get(getIndex());
                    if ("Deposit".equalsIgnoreCase(transaction.getModo())) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadData();
        showAlert("Éxito", "Datos actualizados correctamente.");
    }

    @FXML
    private void handleExport() {
        showAlert("Exportar", "Funcionalidad de exportación en desarrollo.");
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }

    private void loadData() {
        clearData();

        try {
            Conn conn = Conn.getInstance();
            var connection = conn.getConnection();

            loadEmpleados(connection);

            loadClientes(connection);

            loadTransacciones(connection);

            updateEstadisticas();


        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error", "Error al cargar los datos: " + ex.getMessage());
        }
    }


    private void loadEmpleados(java.sql.Connection connection) throws Exception {
        String query = "SELECT id, nombre, usuario FROM empleados ORDER BY id";
        PreparedStatement stmt = connection.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            empleadosData.add(new Empleado(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("usuario"),
                    ""
            ));
        }

        empleadosTable.setItems(empleadosData);
        rs.close();
        stmt.close();
    }

    private void loadClientes(java.sql.Connection connection) throws Exception {
        String query = "SELECT s3.cardnumber, s.name FROM signup3 s3 LEFT JOIN signup s ON s3.formno = s.formno ORDER BY s.name";
        PreparedStatement stmt = connection.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            clientesData.add(new ClienteRow(
                    rs.getString("cardnumber"),
                    null,
                    rs.getString("name")
            ));
        }

        clientesTable.setItems(clientesData);
        rs.close();
        stmt.close();
    }

    private void loadTransacciones(java.sql.Connection connection) throws Exception {
        String query = "SELECT date, mode, amount FROM bank ORDER BY date DESC LIMIT 50";
        PreparedStatement stmt = connection.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();

        int totalTransacciones = 0;
        while (rs.next()) {
            int amount = rs.getInt("amount");
            totalTransacciones += amount;
            transaccionesData.add(new BankTransaction(
                    rs.getString("date"),
                    rs.getString("mode"),
                    amount
            ));
        }

        transaccionesTable.setItems(transaccionesData);
        transaccionesTotal.setText("$ " + totalTransacciones);

        rs.close();
        stmt.close();
    }

    private void updateEstadisticas() {
        empleadosCount.setText(String.valueOf(empleadosData.size()));
        clientesCount.setText(String.valueOf(clientesData.size()));
    }

    private void clearData() {
        empleadosData.clear();
        clientesData.clear();
        transaccionesData.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class ClienteRow {
        private final String cardnumber;
        private final String pin;
        private final String name;

        public ClienteRow(String cardnumber, String pin, String name) {
            this.cardnumber = cardnumber;
            this.pin = pin;
            this.name = name;
        }

        public String getCardnumber() { return cardnumber; }
        public String getPin() { return pin; }
        public String getName() { return name; }
    }

    public static class BankTransaction {
        private final String fecha;
        private final String modo;
        private final int amount;

        public BankTransaction(String fecha, String modo, int amount) {
            this.fecha = fecha;
            this.modo = modo;
            this.amount = amount;
        }

        public String getFecha() { return fecha; }
        public String getModo() { return modo; }
        public int getAmount() { return amount; }
    }
}