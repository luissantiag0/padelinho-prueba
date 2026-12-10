package com.mycompany.padelinho.modelo;

import java.time.LocalDateTime;

public class Mantenimiento {

    private int idMantenimiento;
    private LocalDateTime fechaIni;
    private LocalDateTime fechaFin;
    private String motivo;
    private int idPista;

    public Mantenimiento(int idMantenimiento, LocalDateTime fechaIni, LocalDateTime fechaFin, String motivo, int idPista) {
        this.idMantenimiento = idMantenimiento;
        this.fechaIni = fechaIni;
        this.fechaFin = fechaFin;
        this.motivo = motivo;
        this.idPista = idPista;
    }   

    public int getIdMantenimiento() {
        return idMantenimiento;
    }

    public LocalDateTime getFechaIni() {
        return fechaIni;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public String getMotivo() {
        return motivo;
    }

    public int getIdPista() {
        return idPista;
    }
}
