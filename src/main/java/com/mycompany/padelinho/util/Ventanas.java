package com.mycompany.padelinho.util;

import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

// Piezas que se repiten en las ventanas pequeñas (mantenimientos, confirmar...)
// para que todas tengan el mismo diseño que en Figma.
public class Ventanas {

    // caja principal de la ventana: 440 de ancho, 24 de margen y 24 de separación
    public static VBox contenido() {
        VBox contenido = new VBox(24);
        contenido.setPadding(new Insets(24));
        contenido.setPrefWidth(440);
        contenido.getStyleClass().add("dialogo");
        return contenido;
    }

    // ventana sin la barra del sistema (la cabecera la ponemos nosotros),
    // con el CSS de la aplicación y que no deja tocar la pantalla de atrás
    public static Stage crear(VBox contenido) {
        Stage ventana = new Stage();
        ventana.initStyle(StageStyle.TRANSPARENT);
        ventana.initModality(Modality.APPLICATION_MODAL);

        // la ventana de la que sale es su "dueña": así siempre se queda delante de ella
        // y no se esconde detrás al hacer clic en la ventana grande
        Window duena = ventanaActiva();
        if (duena != null) {
            ventana.initOwner(duena);
        }

        Scene escena = new Scene(contenido);
        // fondo transparente para que se vean las esquinas redondeadas
        escena.setFill(Color.TRANSPARENT);
        escena.getStylesheets().add(Ventanas.class.getResource("/com/mycompany/padelinho/padelinho.css").toExternalForm());

        ventana.setScene(escena);
        return ventana;
    }

    // la ventana que está usando el usuario (la que tiene el foco), o null si no hay ninguna
    public static Window ventanaActiva() {
        Window activa = null;
        List<Window> ventanas = Window.getWindows();

        for (int i = 0; i < ventanas.size(); i++) {
            if (ventanas.get(i).isFocused()) {
                activa = ventanas.get(i);
            }
        }

        return activa;
    }

    // título grande, subtítulo pequeño (si no hay, se pasa null) y la X para cerrar
    public static HBox cabecera(String titulo, String subtitulo, Stage ventana) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("dialogo-titulo");

        VBox textos = new VBox(4, lblTitulo);

        if (subtitulo != null) {
            Label lblSubtitulo = new Label(subtitulo);
            lblSubtitulo.getStyleClass().add("dialogo-subtitulo");
            textos.getChildren().add(lblSubtitulo);
        }

        Button cerrar = new Button("×");
        cerrar.getStyleClass().add("dialogo-cerrar");

        cerrar.setOnAction(evento -> ventana.close());

        HBox cabecera = new HBox(12, textos, cerrar);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textos, Priority.ALWAYS);
        return cabecera;
    }

    // etiqueta encima y la caja (TextField, DatePicker, ComboBox...) debajo
    public static VBox campo(String etiqueta, Control control) {
        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.getStyleClass().add("dialogo-etiqueta");

        control.getStyleClass().add("dialogo-campo");
        control.setMaxWidth(Double.MAX_VALUE);

        return new VBox(8, lblEtiqueta, control);
    }

    // botón que ocupa todo el ancho que le den. estilo: principal, secundario o peligro
    public static Button boton(String texto, String estilo) {
        Button boton = new Button(texto);
        boton.getStyleClass().add("dialogo-boton-" + estilo);
        boton.setMaxWidth(Double.MAX_VALUE);
        return boton;
    }

    // fila con dos botones del mismo ancho (por ejemplo Cancelar y Guardar)
    public static HBox filaBotones(Button izquierda, Button derecha) {
        HBox.setHgrow(izquierda, Priority.ALWAYS);
        HBox.setHgrow(derecha, Priority.ALWAYS);
        return new HBox(12, izquierda, derecha);
    }
}
