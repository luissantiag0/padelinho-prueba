package com.mycompany.padelinho.modelo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    // Lista las reservas confirmadas de un día (para el calendario)
    public List<Reserva> listarPorDia(LocalDate fecha) throws SQLException {
        String consulta = "SELECT * FROM RESERVA WHERE fechaReserva = ? AND estado = 'confirmada'";
        List<Reserva> reservas = new ArrayList<>();

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setDate(1, java.sql.Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservas.add(leerReserva(rs));
                }
            }
        }

        return reservas;
    }

    // Lista todas las reservas (confirmadas y canceladas) con el nombre del cliente
    // para la pantalla de gestión de reservas del admin
    public List<ReservaAdmin> listarParaAdmin() throws SQLException {
        String consulta = "SELECT r.*, u.nombre, u.apellido, p.estado AS estadoPista "
                + "FROM RESERVA r "
                + "JOIN USUARIO u ON u.dni = r.dni "
                + "JOIN PISTA p ON p.idPista = r.idPista "
                + "ORDER BY r.fechaReserva DESC, r.horaInicio";
        List<ReservaAdmin> lista = new ArrayList<>();

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reserva reserva = leerReserva(rs);
                String cliente = rs.getString("nombre") + " " + rs.getString("apellido");

                boolean pistaActiva = false;

                if (rs.getString("estadoPista").equals("activa")) pistaActiva = true;

                String motivo = rs.getString("motivoCancelacion");
                lista.add(new ReservaAdmin(reserva, cliente, pistaActiva, motivo));
            }
        }

        return lista;
    }

    // Lo mismo que listarParaAdmin, pero solo las reservas de un usuario (para su historial)
    public List<ReservaAdmin> listarPorUsuario(String dni) throws SQLException {
        String consulta = "SELECT r.*, u.nombre, u.apellido, p.estado AS estadoPista "
                + "FROM RESERVA r "
                + "JOIN USUARIO u ON u.dni = r.dni "
                + "JOIN PISTA p ON p.idPista = r.idPista "
                + "WHERE r.dni = ? "
                + "ORDER BY r.fechaReserva DESC, r.horaInicio";
        List<ReservaAdmin> lista = new ArrayList<>();

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, dni);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reserva reserva = leerReserva(rs);
                    String cliente = rs.getString("nombre") + " " + rs.getString("apellido");

                    boolean pistaActiva = false;

                    if (rs.getString("estadoPista").equals("activa")) pistaActiva = true;

                    String motivo = rs.getString("motivoCancelacion");
                    lista.add(new ReservaAdmin(reserva, cliente, pistaActiva, motivo));
                }
            }
        }

        return lista;
    }

    public boolean confirmarPago(int idReserva) throws SQLException {
        String consulta = "UPDATE RESERVA SET pagada = TRUE "
                + "WHERE idReserva = ? AND estado = 'confirmada' AND pagada = FALSE";
        boolean confirmado;

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setInt(1, idReserva);
            confirmado = ps.executeUpdate() == 1;
        }

        return confirmado;
    }

    // Cancela una reserva confirmada. El motivo puede ir vacío
    public void cancelar(int idReserva, String motivo) throws SQLException {
        String consulta = "UPDATE RESERVA SET estado = 'cancelada', fechaCancelacion = NOW(), motivoCancelacion = ? "
                + "WHERE idReserva = ? AND estado = 'confirmada'";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            if (motivo == null || motivo.trim().isEmpty()) ps.setNull(1, java.sql.Types.VARCHAR);
            else ps.setString(1, motivo.trim());
            
            ps.setInt(2, idReserva);

            ps.executeUpdate();
        }
    }

    // Vuelve a confirmar una reserva cancelada.
    // Devuelve el mensaje de error, o null si se ha podido activar
    public String reactivar(Reserva reserva) throws SQLException {
        String error = null;

        LocalDateTime inicio = reserva.getFechaReserva().atTime(reserva.getHoraInicio());
        LocalDateTime fin = reserva.getFechaReserva().atTime(reserva.getHoraFin());

        if (inicio.isBefore(LocalDateTime.now())) error = "No se puede activar una reserva que ya ha pasado.";

        try (Connection c = ConexionBD.conectar()) {

            if (error == null && !pistaActiva(c, reserva.getIdPista())) error = "La pista está de baja. Actívala antes de recuperar la reserva.";
            
            if (error == null && hayOtraReserva(c, reserva)) error = "Ya hay otra reserva en esa pista a la misma hora.";
            
            if (error == null && hayMantenimiento(c, reserva.getIdPista(), inicio, fin)) error = "La pista tiene un mantenimiento a esa hora.";

            if (error == null) {
                String consulta = "UPDATE RESERVA SET estado = 'confirmada', fechaCancelacion = NULL, motivoCancelacion = NULL "
                        + "WHERE idReserva = ? AND estado = 'cancelada'";

                try (PreparedStatement ps = c.prepareStatement(consulta)) {
                    ps.setInt(1, reserva.getIdReserva());
                    ps.executeUpdate();
                }
            }
        }

        return error;
    }

    // Guarda una reserva nueva. Antes comprueba que se pueda hacer.
    // Devuelve el mensaje de error, o null si se ha guardado bien
    public String crear(Reserva reserva) throws SQLException {
        String error = null;

        LocalDateTime inicio = reserva.getFechaReserva().atTime(reserva.getHoraInicio());
        LocalDateTime fin = reserva.getFechaReserva().atTime(reserva.getHoraFin());

        // la reserva tiene que caber dentro del horario del club de ese día
        LocalTime[] horario = new HorarioDAO().obtenerPorDia(reserva.getFechaReserva());

        if (inicio.isBefore(LocalDateTime.now())) error = "No se puede reservar una hora que ya ha pasado.";
        else if (reserva.getHoraInicio().isBefore(horario[0]) || reserva.getHoraFin().isAfter(horario[1])) {
            error = "Ese día el club abre de " + horario[0] + " a " + horario[1] + ". La reserva tiene que caber dentro.";
        }

        try (Connection c = ConexionBD.conectar()) {

            if (error == null && !pistaActiva(c, reserva.getIdPista())) error = "La pista está de baja.";

            if (error == null && hayOtraReserva(c, reserva)) error = "Ya hay otra reserva en esa pista a esa hora.";

            if (error == null && hayMantenimiento(c, reserva.getIdPista(), inicio, fin)) error = "La pista está bloqueada por mantenimiento a esa hora.";

            if (error == null) {
                String consulta = "INSERT INTO RESERVA (fechaReserva, horaInicio, horaFin, pagada, estado, importe, dni, idPista) "
                        + "VALUES (?, ?, ?, ?, 'confirmada', ?, ?, ?)";

                try (PreparedStatement ps = c.prepareStatement(consulta)) {
                    ps.setDate(1, java.sql.Date.valueOf(reserva.getFechaReserva()));
                    ps.setTime(2, java.sql.Time.valueOf(reserva.getHoraInicio()));
                    ps.setTime(3, java.sql.Time.valueOf(reserva.getHoraFin()));
                    ps.setBoolean(4, reserva.isPagada());
                    ps.setBigDecimal(5, reserva.getImporte());
                    ps.setString(6, reserva.getDni());
                    ps.setInt(7, reserva.getIdPista());
                    ps.executeUpdate();
                }
            }
        }

        return error;
    }

    // Precio total: precio por hora de la pista (laborable, o finde y festivo) por las horas
    public BigDecimal calcularImporte(int idPista, LocalDate fecha, int horas) throws SQLException {
        BigDecimal importe = BigDecimal.ZERO;

        // sábado, domingo o un día de la tabla FESTIVO usan el precio de fin de semana
        boolean finde = fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
        String consulta = "SELECT precioLaborable, precioFinde, "
                + "EXISTS (SELECT 1 FROM FESTIVO WHERE fecha = ?) AS festivo FROM PISTA WHERE idPista = ?";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setDate(1, java.sql.Date.valueOf(fecha));
            ps.setInt(2, idPista);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal precioHora = rs.getBigDecimal("precioLaborable");

                    if (finde || rs.getBoolean("festivo")) precioHora = rs.getBigDecimal("precioFinde");

                    importe = precioHora.multiply(BigDecimal.valueOf(horas));
                }
            }
        }

        return importe;
    }

    private boolean pistaActiva(Connection c, int idPista) throws SQLException {
        boolean activa = false;
        String consulta = "SELECT estado FROM PISTA WHERE idPista = ?";

        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setInt(1, idPista);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("estado").equals("activa")) activa = true;
            }
        }

        return activa;
    }

    // mira si otra reserva confirmada de la misma pista y día se cruza con estas horas
    private boolean hayOtraReserva(Connection c, Reserva reserva) throws SQLException {
        boolean hay = false;
        String consulta = "SELECT 1 FROM RESERVA WHERE idPista = ? AND fechaReserva = ? AND estado = 'confirmada' "
                + "AND idReserva <> ? AND horaInicio < ? AND horaFin > ?";

        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setInt(1, reserva.getIdPista());
            ps.setDate(2, java.sql.Date.valueOf(reserva.getFechaReserva()));
            ps.setInt(3, reserva.getIdReserva());
            ps.setTime(4, java.sql.Time.valueOf(reserva.getHoraFin()));
            ps.setTime(5, java.sql.Time.valueOf(reserva.getHoraInicio()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) hay = true;
            }
        }

        return hay;
    }

    // mira si la pista tiene algún mantenimiento que se cruce con estas horas
    private boolean hayMantenimiento(Connection c, int idPista, LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        boolean hay = false;
        String consulta = "SELECT 1 FROM MANTENIMIENTO WHERE idPista = ? AND fechaIni < ? AND fechaFin > ?";

        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setInt(1, idPista);
            ps.setTimestamp(2, Timestamp.valueOf(fin));
            ps.setTimestamp(3, Timestamp.valueOf(inicio));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) hay = true;
            }
        }

        return hay;
    }

    private Reserva leerReserva(ResultSet rs) throws SQLException {
        Reserva reserva = new Reserva(rs.getInt("idReserva"), rs.getDate("fechaReserva").toLocalDate(),
                rs.getTime("horaInicio").toLocalTime(), rs.getTime("horaFin").toLocalTime(),
                rs.getBoolean("pagada"), rs.getString("estado"), rs.getBigDecimal("importe"),
                rs.getString("dni"), rs.getInt("idPista"));
        return reserva;
    }
}