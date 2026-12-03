package cl.duoc.inmobiliaria.dao;

import cl.duoc.inmobiliaria.conexion.ConexionBD;
import cl.duoc.inmobiliaria.model.CasaUrbana;
import cl.duoc.inmobiliaria.model.Parcela;
import cl.duoc.inmobiliaria.model.Propiedad;
import cl.duoc.inmobiliaria.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PropiedadDAO {

    public List<Propiedad> obtenerTodos() throws SQLException {
        List<Propiedad> lista = new ArrayList<>();

        String sql = "SELECT p.codigo, p.tipo, p.titulo, p.habitaciones, p.banos, p.gama, " +
                "p.estado_fisico, p.rut_propietario, p.cantidad_pisos, p.tipo_estacionamiento, " +
                "p.superficie_m2, p.tiene_quincho, pr.nombre_completo, pr.telefono, pr.correo " +
                "FROM propiedad p INNER JOIN propietario pr ON p.rut_propietario = pr.rut";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Propietario prop = new Propietario(
                        rs.getString("rut_propietario"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String titulo = rs.getString("titulo");
                int habitaciones = rs.getInt("habitaciones");
                int banos = rs.getInt("banos");
                String gama = rs.getString("gama");
                String estado = rs.getString("estado_fisico");

                if (tipo.equals(CasaUrbana.TIPO)) {
                    int pisos = rs.getInt("cantidad_pisos");
                    String est = rs.getString("tipo_estacionamiento");
                    lista.add(new CasaUrbana(codigo, titulo, habitaciones, banos, gama, estado, prop, pisos, est));
                } else if (tipo.equals(Parcela.TIPO)) {
                    int sup = rs.getInt("superficie_m2");
                    boolean quincho = rs.getBoolean("tiene_quincho");
                    lista.add(new Parcela(codigo, titulo, habitaciones, banos, gama, estado, prop, sup, quincho));
                }
            }
        }
        return lista;
    }

    public void insertar(Propiedad propiedad) throws SQLException {
        String sql = "INSERT INTO propiedad " +
                "(codigo, tipo, titulo, habitaciones, banos, gama, estado_fisico, " +
                "rut_propietario, cantidad_pisos, tipo_estacionamiento, superficie_m2, tiene_quincho) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, propiedad.getCodigo());
            ps.setString(2, propiedad.getTipo());
            ps.setString(3, propiedad.getTitulo());
            ps.setInt(4, propiedad.getHabitaciones());
            ps.setInt(5, propiedad.getBanos());
            ps.setString(6, propiedad.getGama());
            ps.setString(7, propiedad.getEstadoFisico());
            ps.setString(8, propiedad.getPropietario().getRut());

            if (propiedad instanceof CasaUrbana) {
                CasaUrbana casa = (CasaUrbana) propiedad;
                ps.setInt(9, casa.getCantidadPisos());
                ps.setString(10, casa.getTipoEstacionamiento());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.BOOLEAN);
            } else if (propiedad instanceof Parcela) {
                Parcela parcela = (Parcela) propiedad;
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, parcela.getSuperficieM2());
                ps.setBoolean(12, parcela.isTieneQuincho());
            }

            ps.executeUpdate();
        }
    }

    public void actualizar(Propiedad propiedad) throws SQLException {
        String sql = "UPDATE propiedad SET " +
                "titulo = ?, habitaciones = ?, banos = ?, gama = ?, " +
                "estado_fisico = ?, rut_propietario = ?, cantidad_pisos = ?, " +
                "tipo_estacionamiento = ?, superficie_m2 = ?, tiene_quincho = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, propiedad.getTitulo());
            ps.setInt(2, propiedad.getHabitaciones());
            ps.setInt(3, propiedad.getBanos());
            ps.setString(4, propiedad.getGama());
            ps.setString(5, propiedad.getEstadoFisico());
            ps.setString(6, propiedad.getPropietario().getRut());

            if (propiedad instanceof CasaUrbana) {
                CasaUrbana casa = (CasaUrbana) propiedad;
                ps.setInt(7, casa.getCantidadPisos());
                ps.setString(8, casa.getTipoEstacionamiento());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
            } else if (propiedad instanceof Parcela) {
                Parcela parcela = (Parcela) propiedad;
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, parcela.getSuperficieM2());
                ps.setBoolean(10, parcela.isTieneQuincho());
            }

            ps.setString(11, propiedad.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM propiedad WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM propiedad WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public int contarActivasPorTipo(String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM propiedad WHERE tipo = ? AND estado_fisico <> 'Como Nueva'";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
