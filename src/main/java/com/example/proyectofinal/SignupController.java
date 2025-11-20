package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.util.Random;

public class SignupController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField nameField, emailField, addressField, cityField;
    @FXML
    private DatePicker dobPicker;

    @FXML
    private ToggleGroup genderGroup;
    @FXML
    private ToggleGroup maritalGroup;

    @FXML
    private RadioButton maleRadio, femaleRadio;
    @FXML
    private RadioButton marriedRadio, unmarriedRadio, otherRadio;

    @FXML
    private Button nextBtn;
    @FXML
    private Label messageLabel;

    private String formNo;

    @FXML
    public void initialize() {

        if (genderGroup == null || maritalGroup == null) {
            System.out.println(" ERROR: los ToggleGroup no fueron inyectados desde el FXML.");
        }

        formNo = generateFormNumber();
        titleLabel.setText("APPLICATION FORM NO. " + formNo);

        nextBtn.setOnAction(e -> saveToDatabase());
    }

    private String generateFormNumber() {
        Random ran = new Random();
        long formNum = (ran.nextLong() % 9000L) + 1000L;
        return "" + Math.abs(formNum);
    }

    private void saveToDatabase() {
        String name = nameField.getText();
        LocalDate dob = dobPicker.getValue();
        Toggle selectedGender = genderGroup.getSelectedToggle();
        Toggle selectedMarital = maritalGroup.getSelectedToggle();
        String email = emailField.getText();
        String address = addressField.getText();
        String city = cityField.getText();

        if (name.isEmpty() || dob == null || selectedGender == null ||
                email.isEmpty() || selectedMarital == null ||
                address.isEmpty() || city.isEmpty()) {

            messageLabel.setText(" Please fill all fields.");
            return;
        }

        String gender = ((RadioButton) selectedGender).getText();
        String marital = ((RadioButton) selectedMarital).getText();

        try {
            Conn conn = Conn.getInstance();
            Connection c = conn.getConnection();

            String query = "INSERT INTO signup (formno, name, dob, gender, email, marital, address, city) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = c.prepareStatement(query);

            stmt.setString(1, formNo);
            stmt.setString(2, name);
            stmt.setDate(3, Date.valueOf(dob));
            stmt.setString(4, gender);
            stmt.setString(5, email);
            stmt.setString(6, marital);
            stmt.setString(7, address);
            stmt.setString(8, city);

            stmt.executeUpdate();
            stmt.close();


            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("✔ Saved! Opening next page...");

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("signup2-view.fxml"));
                Parent root = loader.load();

                Object controller = loader.getController();

                try {
                    java.lang.reflect.Method setFormNoMethod =
                            controller.getClass().getMethod("setFormNo", String.class);
                    setFormNoMethod.invoke(controller, formNo);
                } catch (Exception e) {
                    System.out.println("⚠️ El controlador no tiene método setFormNo, continuando...");
                }

                Stage stage2 = new Stage();
                stage2.setScene(new Scene(root));
                stage2.setTitle("Signup - Page 2");
                stage2.show();

                Stage currentStage = (Stage) nextBtn.getScene().getWindow();
                currentStage.close();

            } catch (Exception ex) {
                messageLabel.setText(" Error opening next page: " + ex.getMessage());
                ex.printStackTrace();
            }

        } catch (SQLException ex) {
            messageLabel.setText(" Database error: " + ex.getMessage());
        }
    }
}