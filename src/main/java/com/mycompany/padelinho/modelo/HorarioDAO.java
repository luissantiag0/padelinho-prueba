package com.mycompany.padelinho.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class HorarioDAO {

    // Lee el horario del día y comprueba también si es festivo.
    public LocalTime[] obtenerPorDia(LocalDate fecha) throws SQLException {
        LocalTime[] horario;
        try (Connection c = ConexionBD.conectar()) {
            horario = obtenerPorDia(c, fecha);
        }
        return horario;
    }

    private static LocalTime[] obtenerPorDia(Connection c, LocalDate fecha) throws SQLException {
        String consulta = "SELECT horaApertura, horaCierre FROM HORARIO_APERTURA "
                + "WHERE tipoDia = CASE WHEN ? OR EXISTS (SELECT 1 FROM FESTIVO WHERE fecha = ?) "
                + "THEN 'finde_festivo' ELSE 'laborable' END";
        boolean finde = fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
        LocalTime[] horario;

        try (PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setBoolean(1, finde);
            ps.setDate(2, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("No hay horario configurado para este día.");

                LocalTime apertura = rs.getTime("horaApertura").toLocalTime();
                LocalTime cierre = rs.getTime("horaCierre").toLocalTime();
                if (!cierre.isAfter(apertura) || apertura.getMinute() != 0 || cierre.getMinute() != 0 || apertura.getSecond() != 0 || cierre.getSecond() != 0) {
                    throw new SQLException("El calendario necesita un horario válido con horas completas.");
                }
                horario = new LocalTime[]{apertura, cierre};
            }
        }
        return horario;
    }

    // El bloqueo puede comenzar al abrir y terminar justo al cerrar.
    public static boolean permiteHora(LocalTime[] horario, LocalTime hora, boolean esInicio) {
        boolean permitida;
        if (esInicio) permitida = !hora.isBefore(horario[0]) && hora.isBefore(horario[1]);
        else permitida = hora.isAfter(horario[0]) && !hora.isAfter(horario[1]);
        
        return permitida;
    }

    static void validarPeriodo(Connection c, LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("El fin tiene que ser después del inicio.");
        }
        // En un mantenimiento de varios días, el calendario solo ofrece las horas abiertas de cada día.
        LocalTime[] horarioInicio = obtenerPorDia(c, inicio.toLocalDate());
        validarExtremo(inicio, horarioInicio, true);
        LocalTime[] horarioFin = inicio.toLocalDate().equals(fin.toLocalDate()) ? horarioInicio : obtenerPorDia(c, fin.toLocalDate());
        validarExtremo(fin, horarioFin, false);
    }

    private static void validarExtremo(LocalDateTime fecha, LocalTime[] horario, boolean esInicio) {
        if (!permiteHora(horario, fecha.toLocalTime(), esInicio)) {
            String dia = fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String extremo = esInicio ? "iniciar" : "finalizar";
            throw new IllegalArgumentException("No se puede " + extremo + " el bloqueo a esa hora. El " + dia + " el club abre de " + horario[0] + " a " + horario[1] + ".");
        }
    }
}
