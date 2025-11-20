package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.Random;

public class Signup3Controller implements Initializable {

    @FXML private Label cardValueLabel;
    @FXML private Label pinValueLabel;

    @FXML private ToggleGroup accountTypeGroup;
    @FXML private RadioButton savingAccRadio;
    @FXML private RadioButton fixedAccRadio;
    @FXML private RadioButton currentAccRadio;
    @FXML private RadioButton recurringAccRadio;

    @FXML private CheckBox atmCardCheck;
    @FXML private CheckBox mobileBankingCheck;
    @FXML private CheckBox emailAlertsCheck;
    @FXML private CheckBox chequeBookCheck;

    @FXML private CheckBox declarationCheck;
    @FXML private Button submitBtn;
    @FXML private Button cancelBtn;

    private String formNo;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        generateCardAndPin();

        submitBtn.setOnAction(e -> saveToDatabase());
        cancelBtn.setOnAction(e -> closeWindow());

        declarationCheck.setSelected(true);
    }

    public void setFormNo(String formNo) {
        this.formNo = formNo;
    }

    private void generateCardAndPin() {
        Random ran = new Random();

        long cardNum = (ran.nextLong() % 90000000L) + 5040936000000000L;
        String cardNumber = String.format("%016d", Math.abs(cardNum));
        cardValueLabel.setText(cardNumber);

        long pinNum = (ran.nextLong() % 9000L) + 1000L;
        String pin = String.format("%04d", Math.abs(pinNum));
        pinValueLabel.setText(pin);
    }

    @FXML
    private void saveToDatabase() {

        if (accountTypeGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Please select an account type.");
            return;
        }

        if (!declarationCheck.isSelected()) {
            showAlert(Alert.AlertType.ERROR, "Please accept the declaration.");
            return;
        }

        String accountType = ((RadioButton) accountTypeGroup.getSelectedToggle()).getText();
        String cardNumber = cardValueLabel.getText();
        String pin = pinValueLabel.getText();

        StringBuilder facility = new StringBuilder();
        if (atmCardCheck.isSelected()) facility.append("ATM Card ");
        if (mobileBankingCheck.isSelected()) facility.append("Mobile Banking ");
        if (emailAlertsCheck.isSelected()) facility.append("EMAIL Alerts ");
        if (chequeBookCheck.isSelected()) facility.append("Cheque Book ");

        try {
            Conn conn = Conn.getInstance();
            Connection c = conn.getConnection();

            // --- INSERT A signup3 ---
            String query1 = "INSERT INTO signup3 (formno, cardnumber, pin, accounttype, facility) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt1 = c.prepareStatement(query1);
            stmt1.setString(1, formNo);
            stmt1.setString(2, cardNumber);
            stmt1.setString(3, pin);
            stmt1.setString(4, accountType);
            stmt1.setString(5, facility.toString().trim());
            stmt1.executeUpdate();
            stmt1.close();


            String query2 = "INSERT INTO login (formno, cardnumber, pin) VALUES (?, ?, ?)";
            PreparedStatement stmt2 = c.prepareStatement(query2);
            stmt2.setString(1, formNo);
            stmt2.setString(2, cardNumber);
            stmt2.setString(3, pin);
            stmt2.executeUpdate();
            stmt2.close();



            showAlert(Alert.AlertType.INFORMATION,
                    " Account created successfully!\n\n" +
                            "Card Number: " + cardNumber + "\n" +
                            "PIN: " + pin);

            closeWindow();

        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, " Database error: " + ex.getMessage());
        }
    }


    @FXML
    private void closeWindow() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
