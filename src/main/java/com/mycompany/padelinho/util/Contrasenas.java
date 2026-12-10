package com.mycompany.padelinho.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Contrasenas {

    // la contraseña tiene que tener al menos 8 caracteres
    public static boolean valida(String contrasena) {
        boolean valida = false;

        if (contrasena != null && contrasena.length() >= 8) valida = true;

        return valida;
    }

    // convierte la contraseña en su hash SHA-256 (64 letras y números)
    // para no guardarla tal cual en la base de datos
    public static String hashear(String contrasena) {
        String hash = "";

        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] bytes = sha.digest(contrasena.getBytes(StandardCharsets.UTF_8));

            // cada byte se escribe como 2 caracteres en hexadecimal
            for (int i = 0; i < bytes.length; i++) {
                hash = hash + String.format("%02x", bytes[i]);
            }

        } catch (NoSuchAlgorithmException e) {
            System.out.println("No se ha podido hashear la contraseña: " + e.getMessage());
        }

        return hash;
    }

    // mira si la contraseña escrita es la misma que la guardada (comparando los hash)
    public static boolean comprobar(String contrasena, String guardada) {
        boolean correcta = false;

        if (contrasena != null && guardada != null && hashear(contrasena).equals(guardada)) correcta = true;

        return correcta;
    }
}
