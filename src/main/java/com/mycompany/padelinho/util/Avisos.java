package com.mycompany.padelinho.util;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Avisos {

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", mensaje);
    }

    public static void informacion(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Información", mensaje);
    }

    // ventana de "Confirmar" del diseño de Figma. Devuelve true solo si pulsa el botón rojo.
    // pregunta: texto en blanco. detalle: texto pequeño de debajo. textoBoton: lo que pone el botón rojo
    public static boolean confirmar(String pregunta, String detalle, String textoBoton) {
        SimpleBooleanProperty aceptado = new SimpleBooleanProperty(false);

        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);

        Label lblPregunta = new Label(pregunta);
        lblPregunta.getStyleClass().add("dialogo-pregunta");
        lblPregunta.setWrapText(true);

        Label lblDetalle = new Label(detalle);
        lblDetalle.getStyleClass().add("dialogo-detalle");
        lblDetalle.setWrapText(true);

        VBox mensaje = new VBox(8, lblPregunta, lblDetalle);

        Button cancelar = Ventanas.boton("Cancelar", "secundario");
        Button confirmar = Ventanas.boton(textoBoton, "peligro");

        cancelar.setOnAction(evento -> ventana.close());
        confirmar.setOnAction(evento -> {
            aceptado.set(true);
            ventana.close();
        });

        contenido.getChildren().addAll(
                Ventanas.cabecera("Confirmar", null, ventana),
                mensaje,
                Ventanas.filaBotones(cancelar, confirmar));

        // esperamos a que se cierre la ventana (con un botón o con la X)
        ventana.showAndWait();

        return aceptado.get();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert aviso = new Alert(tipo);
        // igual que en Ventanas: el aviso se queda delante de la ventana de la que sale
        if (Ventanas.ventanaActiva() != null) {
            aviso.initOwner(Ventanas.ventanaActiva());
        }
        aviso.setTitle(titulo);
        aviso.setHeaderText(null);
        aviso.setContentText(mensaje);
        aviso.showAndWait();
    }
}
