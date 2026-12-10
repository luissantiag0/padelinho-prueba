package com.mycompany.padelinho.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Pista {

    private int idPista;
    private String tipo;
    private String estado;
    private BigDecimal precioLaborable;
    private BigDecimal precioFinde;
    private List<Mantenimiento> mantenimientos;

    public Pista(int idPista, String tipo, String estado, BigDecimal precioLaborable, BigDecimal precioFinde) {
        this(idPista, tipo, estado, precioLaborable, precioFinde, null);
    }

    public Pista(int idPista, String tipo, String estado, BigDecimal precioLaborable, BigDecimal precioFinde,
            List<Mantenimiento> mantenimientos) {
        this.idPista = idPista;
        this.tipo = tipo;
        this.estado = estado;
        this.precioLaborable = precioLaborable;
        this.precioFinde = precioFinde;
        this.mantenimientos = mantenimientos == null ? new ArrayList<>() : mantenimientos;
    }

    public int getIdPista() {
        return idPista;
    }

    public String getTipo() {
        return tipo;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getPrecioLaborable() {
        return precioLaborable;
    }

    public BigDecimal getPrecioFinde() {
        return precioFinde;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setPrecioLaborable(BigDecimal precioLaborable) {
        this.precioLaborable = precioLaborable;
    }

    public void setPrecioFinde(BigDecimal precioFinde) {
        this.precioFinde = precioFinde;
    }

    public List<Mantenimiento> getMantenimientos() {
        return mantenimientos;
    }

    public void setMantenimientos(List<Mantenimiento> mantenimientos) {
        this.mantenimientos = mantenimientos == null ? new ArrayList<>() : mantenimientos;
    }

    @Override
    public String toString() {
        return "Pista " + idPista + " (" + tipo + ")";
    }
}
