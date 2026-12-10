package com.mycompany.padelinho.modelo;

// Una reserva con los datos que necesita la pantalla de gestión de reservas
public class ReservaAdmin {

    private Reserva reserva;
    private String cliente;
    private boolean pistaActiva;
    private String motivoCancelacion;

    public ReservaAdmin(Reserva reserva, String cliente, boolean pistaActiva, String motivoCancelacion) {
        this.reserva = reserva;
        this.cliente = cliente;
        this.pistaActiva = pistaActiva;
        this.motivoCancelacion = motivoCancelacion;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public String getCliente() {
        return cliente;
    }

    public boolean isPistaActiva() {
        return pistaActiva;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }
}
