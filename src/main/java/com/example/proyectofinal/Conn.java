package com.example.proyectofinal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conn {

    private static Conn instance;
    private Connection connection;

    private final String URL = "jdbc:mysql://localhost:3306/sistemadegestiondebanco";
    private final String USER = "root";
    private final String PASS = "Proyecto67345";

    private Conn() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("✅ Conexión establecida correctamente.");
        } catch (Exception e) {
            System.err.println("❌ Error al conectar con MySQL: " + e.getMessage());
        }
    }


    public static Conn getInstance() {
        if (instance == null) {
            instance = new Conn();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public Statement createStatement() throws SQLException {
        return connection.createStatement();
    }

    public void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
                System.out.println("🔒 Conexión cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
