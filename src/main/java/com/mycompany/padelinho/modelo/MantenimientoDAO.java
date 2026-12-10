package com.mycompany.padelinho.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MantenimientoDAO {

    public List<Mantenimiento> listar() throws SQLException {
        List<Mantenimiento> lista = new ArrayList<>();
        String consulta = "SELECT * FROM MANTENIMIENTO ORDER BY fechaIni DESC";
        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerMantenimiento(rs));
            }
        }
        return lista;
    }

    public List<Mantenimiento> listarPorPista(int idPista) throws SQLException {
        List<Mantenimiento> lista = new ArrayList<>();
        String consulta = "SELECT * FROM MANTENIMIENTO WHERE idPista = ? ORDER BY fechaFin DESC";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setInt(1, idPista);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerMantenimiento(rs));
                }
            }
        }

        return lista;
    }

    public void insertar(Mantenimiento mantenimiento) throws SQLException {
        guardar(mantenimiento, false);
    }

    public void actualizar(Mantenimiento mantenimiento) throws SQLException {
        guardar(mantenimiento, true);
    }

    private void guardar(Mantenimiento mantenimiento, boolean editar) throws SQLException {
        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                bloquearPista(c, mantenimiento.getIdPista());
                HorarioDAO.validarPeriodo(c, mantenimiento.getFechaIni(), mantenimiento.getFechaFin());
                comprobarSolapes(c, mantenimiento, editar);
                if (editar) actualizar(c, mantenimiento);
                else insertar(c, mantenimiento);
                
                cancelarReservasAfectadas(c, mantenimiento);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Cuenta las reservas confirmadas de la pista que caen dentro del mantenimiento
    // (para avisar antes de guardarlo)
    public int contarReservasAfectadas(int idPista, LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        int total = 0;
        String consulta = "SELECT COUNT(*) FROM RESERVA WHERE idPista = ? AND estado = 'confirmada' " + "AND TIMESTAMP(fechaReserva, horaInicio) < ? AND TIMESTAMP(fechaReserva, horaFin) > ?";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setInt(1, idPista);
            ps.setTimestamp(2, Timestamp.valueOf(fin));
            ps.setTimestamp(3, Timestamp.valueOf(inicio));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getInt(1);
            }
        }

        return total;
    }

    // Las reservas que caen dentro del mantenimiento se cancelan solas
    // y se les pone como motivo el del mantenimiento
    private void cancelarReservasAfectadas(Connection c, Mantenimiento mantenimiento) throws SQLException {
        String motivo = "Pista en mantenimiento: " + mantenimiento.getMotivo();

        // en la base de datos el motivo tiene como mucho 255 caracteres
        if (motivo.length() > 255) motivo = motivo.substring(0, 255);

        String consulta = "UPDATE RESERVA SET estado = 'cancelada', fechaCancelacion = NOW(), motivoCancelacion = ? "
                + "WHERE idPista = ? AND estado = 'confirmada' "
                + "AND TIMESTAMP(fechaReserva, horaInicio) < ? AND TIMESTAMP(fechaReserva, horaFin) > ?";

        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setString(1, motivo);
            ps.setInt(2, mantenimiento.getIdPista());
            ps.setTimestamp(3, Timestamp.valueOf(mantenimiento.getFechaFin()));
            ps.setTimestamp(4, Timestamp.valueOf(mantenimiento.getFechaIni()));
            ps.executeUpdate();
        }
    }

    // Las dos pantallas bloquean la misma fila antes de leer y escribir los mantenimientos.
    static void bloquearPista(Connection c, int idPista) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT estado FROM PISTA WHERE idPista = ? FOR UPDATE")) {
            ps.setInt(1, idPista);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("La pista ya no existe.");
                
                if (!"activa".equals(rs.getString("estado"))) throw new IllegalArgumentException("La pista está de baja. Actívala antes de bloquear el horario.");
                
            }
        }
    }

    private void comprobarSolapes(Connection c, Mantenimiento mantenimiento, boolean editar) throws SQLException {
        String consulta = "SELECT 1 FROM MANTENIMIENTO WHERE idPista = ? AND fechaIni < ? AND fechaFin > ?" + (editar ? " AND idMantenimiento <> ?" : "") + " LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setInt(1, mantenimiento.getIdPista());
            ps.setTimestamp(2, Timestamp.valueOf(mantenimiento.getFechaFin()));
            ps.setTimestamp(3, Timestamp.valueOf(mantenimiento.getFechaIni()));
            if (editar) ps.setInt(4, mantenimiento.getIdMantenimiento());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) throw new IllegalArgumentException("Ya hay un mantenimiento en esas fechas."); 
            }
        }
    }

    static void insertar(Connection c, Mantenimiento mantenimiento) throws SQLException {
        String consulta = "INSERT INTO MANTENIMIENTO (fechaIni, fechaFin, motivo, idPista) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            completarDatos(ps, mantenimiento);
            ps.executeUpdate();
        }
    }

    private void actualizar(Connection c, Mantenimiento mantenimiento) throws SQLException {
        String consulta = "UPDATE MANTENIMIENTO SET fechaIni = ?, fechaFin = ?, motivo = ?, idPista = ? WHERE idMantenimiento = ?";
        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            completarDatos(ps, mantenimiento);
            ps.setInt(5, mantenimiento.getIdMantenimiento());
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("El mantenimiento ya no existe.");
        }
    }

    private static void completarDatos(PreparedStatement ps, Mantenimiento mantenimiento) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(mantenimiento.getFechaIni()));
        ps.setTimestamp(2, Timestamp.valueOf(mantenimiento.getFechaFin()));
        ps.setString(3, mantenimiento.getMotivo());
        ps.setInt(4, mantenimiento.getIdPista());
    }
    
    public void eliminar(int idMantenimiento)throws SQLException{
        String consulta ="DELETE FROM MANTENIMIENTO WHERE idMantenimiento = ? ";
        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)){
                    ps.setInt(1, idMantenimiento);
                    ps.executeUpdate();
                }
    }
    // Lista los mantenimientos que coinciden con ese día
    public List<Mantenimiento> listarPorDia(LocalDate fecha) throws SQLException {
        List<Mantenimiento> lista = new ArrayList<>();

        String consulta = "SELECT * FROM MANTENIMIENTO " + "WHERE fechaIni < ? AND fechaFin > ?";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            // Establece el inicio del día siguiente y el inicio del día indicado
            ps.setTimestamp(1, Timestamp.valueOf(fecha.plusDays(1).atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(fecha.atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre los resultados y crea los objetos
                while (rs.next()) {
                    lista.add(leerMantenimiento(rs));
                }
            }
        }

        return lista;
    }

    private Mantenimiento leerMantenimiento(ResultSet rs) throws SQLException {
        Mantenimiento mantenimiento = new Mantenimiento(rs.getInt("idMantenimiento"),
                rs.getTimestamp("fechaIni").toLocalDateTime(),
                rs.getTimestamp("fechaFin").toLocalDateTime(),
                rs.getString("motivo"), rs.getInt("idPista"));
        return mantenimiento;
    }
}
