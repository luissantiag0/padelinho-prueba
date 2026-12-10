package com.mycompany.padelinho.util;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navegador {

    public static void ir(Node origen, String fxml) throws IOException {
        Stage stage = (Stage) origen.getScene().getWindow();

        Parent root = cargarVista(fxml);

        double ancho = stage.getScene().getWidth();
        double alto = stage.getScene().getHeight();
        stage.setScene(new Scene(root, ancho, alto));
        stage.show();
    }

    public static void mostrarInicial(Stage stage, String fxml,
            double ancho, double alto) throws IOException {

        Parent root = cargarVista(fxml);

        stage.setScene(new Scene(root, ancho, alto));
        stage.show();
    }

    private static Parent cargarVista(String fxml) throws IOException {
        // pantallas que se pueden abrir sin haber iniciado sesión
        boolean publica = fxml.equals("login.fxml") || fxml.equals("registro.fxml");

        // pantallas que solo puede abrir el administrador
        boolean administracion = fxml.equals("usuarios.fxml") || fxml.equals("pistas.fxml") || fxml.equals("reservas.fxml");

        if (!publica && !Sesion.haySesion()) {
            throw new IOException("Debes iniciar sesión para abrir esta pantalla.");
        }
        if (administracion && !Sesion.esAdmin()) {
            throw new IOException("Esta pantalla es solo para administradores.");
        }

        URL recurso = Navegador.class.getResource("/com/mycompany/padelinho/" + fxml);
        if (recurso == null) {
            throw new IOException("No existe la vista " + fxml);
        }
        return FXMLLoader.load(recurso);
    }
}
