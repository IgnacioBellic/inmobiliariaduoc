package cl.duoc.inmobiliaria.dao;

import cl.duoc.inmobiliaria.conexion.ConexionBD;
import cl.duoc.inmobiliaria.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PropietarioDAO {

    public Propietario buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM propietario WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Propietario(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );
            }
        }
        return null;
    }

    public void insertar(Propietario propietario) throws SQLException {
        String sql = "INSERT INTO propietario (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, propietario.getRut());
            ps.setString(2, propietario.getNombreCompleto());
            ps.setString(3, propietario.getTelefono());
            ps.setString(4, propietario.getCorreo());
            ps.executeUpdate();
        }
    }

    public int contarPropiedades(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM propiedad WHERE rut_propietario = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
