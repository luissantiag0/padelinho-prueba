package com.mycompany.padelinho.util;

import java.time.LocalDate;

// Guarda lo que el usuario ha elegido en el calendario
// para que la pantalla de reservar lo pueda leer.
public class SeleccionReserva {

    private static LocalDate fecha;
    private static int hora;
    private static int idPista;

    public static void guardar(LocalDate nuevaFecha, int nuevaHora, int nuevaPista) {
        fecha = nuevaFecha;
        hora = nuevaHora;
        idPista = nuevaPista;
    }

    public static void limpiar() {
        fecha = null;
        hora = 0;
        idPista = 0;
    }

    public static LocalDate getFecha() {
        return fecha;
    }

    public static int getHora() {
        return hora;
    }

    public static int getIdPista() {
        return idPista;
    }
}
