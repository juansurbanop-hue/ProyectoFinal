package com.example.proyectofinal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    private Conn conn;

    public EmpleadoDAO() {
        conn = Conn.getInstance();
    }

    public boolean registrarEmpleado(Empleado empleado) {
        String sql = "INSERT INTO empleados (nombre, usuario, contrasena) VALUES (?, ?, ?)";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getUsuario());
            ps.setString(3, empleado.getContrasena());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(" Error al registrar empleado: " + e.getMessage());
            return false;
        }
    }

    public List<Empleado> obtenerEmpleados() {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT * FROM empleados ORDER BY id ASC";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Empleado empleado = new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("contrasena")
                );
                lista.add(empleado);
            }

        } catch (SQLException e) {
            System.err.println(" Error al obtener empleados: " + e.getMessage());
        }

        return lista;
    }

    public boolean eliminarEmpleado(int id) {
        String sql = "DELETE FROM empleados WHERE id = ?";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(" Error al eliminar empleado ID " + id + ": " + e.getMessage());
            return false;
        }
    }

    public Empleado buscarPorId(int id) {
        String sql = "SELECT * FROM empleados WHERE id = ?";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("contrasena")
                );
            }

        } catch (SQLException e) {
            System.err.println(" Error al buscar empleado ID " + id + ": " + e.getMessage());
        }

        return null;
    }

    public boolean usuarioExiste(String usuario) {
        String sql = "SELECT COUNT(*) FROM empleados WHERE usuario = ?";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, usuario);
            ResultSet rs = ps.executeQuery();

            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println(" Error al verificar usuario: " + e.getMessage());
        }

        return false;
    }

    public boolean actualizarEmpleado(Empleado empleado) {
        String sql = "UPDATE empleados SET nombre = ?, usuario = ?, contrasena = ? WHERE id = ?";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getUsuario());
            ps.setString(3, empleado.getContrasena());
            ps.setInt(4, empleado.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(" Error al actualizar empleado: " + e.getMessage());
            return false;
        }
    }

    public Empleado autenticar(String usuario, String contrasena) {
        String sql = "SELECT * FROM empleados WHERE usuario = ? AND contrasena = ?";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("contrasena")
                );
            }

        } catch (SQLException e) {
            System.err.println(" Error en autenticación: " + e.getMessage());
        }

        return null;
    }

    public int contarEmpleados() {
        String sql = "SELECT COUNT(*) FROM empleados";

        try {
            Connection connection = conn.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getInt(1) : 0;

        } catch (SQLException e) {
            System.err.println(" Error al contar empleados: " + e.getMessage());
        }

        return 0;
    }
}
