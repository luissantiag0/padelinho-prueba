package com.mycompany.padelinho.util;

import com.mycompany.padelinho.modelo.Usuario;

public class Sesion {

    private static Usuario usuarioActual;

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static void cerrar() {
        usuarioActual = null;
        SeleccionReserva.limpiar();
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }

    public static boolean esAdmin() {
        return haySesion() && "admin".equals(usuarioActual.getRol());
    }
}
