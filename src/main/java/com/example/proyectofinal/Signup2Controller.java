package com.example.proyectofinal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Signup2Controller {

    @FXML private ComboBox<String> religionBox;
    @FXML private TextField incomeField;
    @FXML private TextField educationField;
    @FXML private TextField occupationField;
    @FXML private Button nextBtn;
    @FXML private Label messageLabel;

    private String formno;

    public void setFormNo(String formno) {
        this.formno = formno;
    }

    @FXML
    public void initialize() {
        religionBox.getItems().addAll("Hindu", "Muslim", "Christian", "Other");

        nextBtn.setOnAction(e -> saveToDatabase());
    }

    private void saveToDatabase()  {
        String religion = religionBox.getValue();
        String income = incomeField.getText();
        String education = educationField.getText();
        String occupation = occupationField.getText();

        if (religion == null || income.isEmpty() || education.isEmpty() || occupation.isEmpty()) {
            messageLabel.setText(" Please fill all fields.");
            return;
        }

        try {
            Conn conn = Conn.getInstance();
            Connection c = conn.getConnection();

            String query = "INSERT INTO signup2 (formno, religion, income, education, occupation) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = c.prepareStatement(query);

            stmt.setString(1, formno);
            stmt.setString(2, religion);
            stmt.setString(3, income);
            stmt.setString(4, education);
            stmt.setString(5, occupation);

            stmt.executeUpdate();
            stmt.close();

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("✔ Page 2 saved successfully!");

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("signup3-view.fxml"));
                Parent root = loader.load();

                Signup3Controller controller = loader.getController();
                controller.setFormNo(formno);

                Stage stage3 = new Stage();
                stage3.setScene(new Scene(root));
                stage3.setTitle("NEW ACCOUNT APPLICATION FORM - PAGE 3");
                stage3.show();

                Stage currentStage = (Stage) nextBtn.getScene().getWindow();
                currentStage.close();

            } catch (Exception ex) {
                messageLabel.setText(" Error opening next page: " + ex.getMessage());
                ex.printStackTrace();
            }

        } catch (SQLException ex) {
            messageLabel.setText(" Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

}