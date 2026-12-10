package com.mycompany.padelinho.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Validacion {

    public static boolean dniValido(String dni) {
        boolean valido = false;
        if (dni != null && dni.matches("[0-9]{8}[A-Z]")) {
            String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
            int numero = Integer.parseInt(dni.substring(0, 8));
            valido = dni.charAt(8) == letras.charAt(numero % 23);
        }
        return valido;
    }

    // Devuelve null cuando todos los datos son válidos.
    public static String datosUsuario(String nombre, String apellido, String telefono, String email) {
        String error = null;
        if (nombre.isBlank() || apellido.isBlank() || email.isBlank()) {
            error = "Nombre, apellido y correo son obligatorios";
        } else if (nombre.length() > 50 || apellido.length() > 50 || email.length() > 100) {
            error = "Nombre y apellido: máximo 50 caracteres. Correo: máximo 100";
        } else if (!emailValido(email)) {
            error = "Correo electrónico inválido";
        } else if (!telefono.isEmpty() && !telefono.matches("[0-9]{9}")) {
            error = "Teléfono inválido. Debe tener 9 dígitos";
        }
        return error;
    }

    public static boolean emailValido(String email) {
        return email != null && email.length() <= 100
                && email.matches("[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+");
    }

    public static BigDecimal precio(String texto) {
        String valor = texto.trim().replace(',', '.');
        if (!valor.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Introduce un precio positivo con un máximo de dos decimales.");
        }
        BigDecimal precio = new BigDecimal(valor);
        if (precio.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("El precio no puede superar 99999999.99 €.");
        }
        return precio.setScale(2, RoundingMode.UNNECESSARY);
    }
}
