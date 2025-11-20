package com.example.proyectofinal;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionsClienteFX {

    private final String cardnumber;
    private final String pin;
    private final String clienteName;

    public TransactionsClienteFX(String cardnumber, String pin, String clienteName) {
        this.cardnumber = cardnumber;
        this.pin = pin;
        this.clienteName = clienteName;
    }

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("Transacciones - " + clienteName + " (" + maskCard(cardnumber) + ")");

        TableView<BankTransaction> tabla = new TableView<>();
        tabla.setPrefHeight(400);

        TableColumn<BankTransaction, String> colDate = new TableColumn<>("Fecha");
        colDate.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colDate.setPrefWidth(140);

        TableColumn<BankTransaction, String> colMode = new TableColumn<>("Tipo");
        colMode.setCellValueFactory(new PropertyValueFactory<>("modo"));
        colMode.setPrefWidth(160);

        TableColumn<BankTransaction, Integer> colAmount = new TableColumn<>("Monto");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(120);

        tabla.getColumns().addAll(colDate, colMode, colAmount);

        try {
            Conn c = Conn.getInstance();
            Connection conn = c.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT date, mode, amount FROM bank WHERE pin = ? ORDER BY date DESC"
            );

            ps.setString(1, pin);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                tabla.getItems().add(new BankTransaction(
                        rs.getString("date"),
                        rs.getString("mode"),
                        rs.getInt("amount")
                ));
            }

            rs.close();
            ps.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        VBox layout = new VBox(10, tabla);
        layout.setPadding(new Insets(20));

        Scene scene = new Scene(layout, 480, 500);
        stage.setScene(scene);
        stage.show();
    }


    private String maskCard(String c) {
        if (c == null || c.length() < 8) return c;
        return "**** **** **** " + c.substring(c.length() - 4);
    }
}

