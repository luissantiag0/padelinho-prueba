package com.mycompany.padelinho.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Decide en qué estado está una pista en una hora concreta de un día.
// Ocupada y Mantenimiento no se guardan en la pista: se calculan mirando
// las reservas y los mantenimientos de ese día.
public class CalculadoraEstado {

    // devuelve el estado de una pista en la franja que empieza a esa hora
    public EstadoHora calcular(int idPista, LocalDate fecha, int hora,
            List<Reserva> reservas, List<Mantenimiento> mantenimientos) {

        // la franja dura una hora: por ejemplo de 18:00 a 19:00
        LocalDateTime inicioFranja = fecha.atTime(hora, 0);
        LocalDateTime finFranja = inicioFranja.plusHours(1);

        EstadoHora estado = EstadoHora.DISPONIBLE;
        if (hayMantenimiento(idPista, inicioFranja, finFranja, mantenimientos)) estado = EstadoHora.MANTENIMIENTO;
        else if (hayReserva(idPista, inicioFranja, finFranja, reservas)) estado = EstadoHora.OCUPADA;

        return estado;
    }

    // mira si alguna reserva confirmada de esa pista pisa la franja
    private boolean hayReserva(int idPista, LocalDateTime inicioFranja,
            LocalDateTime finFranja, List<Reserva> reservas) {
        boolean encontrada = false;
        for (int i = 0; i < reservas.size() && !encontrada; i++) {
            Reserva reserva = reservas.get(i);
            // juntamos la fecha y la hora de la reserva para poder compararlas con la franja
            LocalDateTime inicioReserva = reserva.getFechaReserva().atTime(reserva.getHoraInicio());
            LocalDateTime finReserva = reserva.getFechaReserva().atTime(reserva.getHoraFin());

            encontrada = reserva.getIdPista() == idPista && reserva.getEstado().equals("confirmada") && seSolapan(inicioReserva, finReserva, inicioFranja, finFranja);
        }

        return encontrada;
    }

    // mira si algún mantenimiento de esa pista pisa la franja
    private boolean hayMantenimiento(int idPista, LocalDateTime inicioFranja,
            LocalDateTime finFranja, List<Mantenimiento> mantenimientos) {
        boolean encontrado = false;
        for (int i = 0; i < mantenimientos.size() && !encontrado; i++) {
            Mantenimiento mantenimiento = mantenimientos.get(i);
            encontrado = mantenimiento.getIdPista() == idPista && seSolapan(mantenimiento.getFechaIni(), mantenimiento.getFechaFin(), inicioFranja, finFranja);
        }

        return encontrado;
    }

    /**
     * dos periodos se solapan si cada uno empieza antes de que acabe el otro.
     * Si uno acaba justo cuando empieza el otro (09:00 y 09:00) no se solapan.
     */
    private boolean seSolapan(LocalDateTime inicioA, LocalDateTime finA,
            LocalDateTime inicioB, LocalDateTime finB) {
        return inicioA.isBefore(finB) && finA.isAfter(inicioB);
    }
}
