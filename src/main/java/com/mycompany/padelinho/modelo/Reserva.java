package com.mycompany.padelinho.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Reserva {

    private int idReserva;
    private LocalDate fechaReserva;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private boolean pagada;
    private String estado;
    private BigDecimal importe;
    private String dni;
    private int idPista;

    public Reserva(int idReserva, LocalDate fechaReserva, LocalTime horaInicio, LocalTime horaFin, boolean pagada, String estado, BigDecimal importe, String dni, int idPista) {
        this.idReserva = idReserva;
        this.fechaReserva = fechaReserva;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.pagada = pagada;
        this.estado = estado;
        this.importe = importe;
        this.dni = dni;
        this.idPista = idPista;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public boolean isPagada() {
        return pagada;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getDni() {
        return dni;
    }

    public int getIdPista() {
        return idPista;
    }
}