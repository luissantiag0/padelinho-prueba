package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Pista;
import com.mycompany.padelinho.modelo.PistaDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Validacion;
import com.mycompany.padelinho.util.Ventanas;
import java.math.BigDecimal;
import java.sql.SQLException;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

final class DialogoPista {

    private DialogoPista() {
    }

    // Con una pista existente se editan sus datos. Con null se abre el alta.
    static void mostrar(Pista pista, PistaDAO pistaDAO, Runnable alGuardar) {
        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);
        ComboBox<String> tipo = new ComboBox<>();
        tipo.getItems().addAll("interior", "exterior");
        TextField precioLaborable = new TextField();
        precioLaborable.setPromptText("Ejemplo: 20.00");
        TextField precioFinde = new TextField();
        precioFinde.setPromptText("Ejemplo: 25.00");

        String titulo;
        String subtitulo;
        if (pista == null) {
            titulo = "Nueva pista";
            subtitulo = "Introduce los datos";
            tipo.setValue("interior");
        } else {
            titulo = "Editar pista";
            subtitulo = "Gestión de pistas · Pista " + pista.getIdPista();
            tipo.setValue(pista.getTipo());
            precioLaborable.setText(pista.getPrecioLaborable().toPlainString());
            precioFinde.setText(pista.getPrecioFinde().toPlainString());
        }

        VBox campoLaborable = Ventanas.campo("Precio laborable", precioLaborable);
        VBox campoFinde = Ventanas.campo("Precio fin de semana", precioFinde);
        HBox.setHgrow(campoLaborable, Priority.ALWAYS);
        HBox.setHgrow(campoFinde, Priority.ALWAYS);
        HBox precios = new HBox(12, campoLaborable, campoFinde);
        VBox datos = new VBox(16, Ventanas.campo("Tipo", tipo), precios);

        Button cancelar = Ventanas.boton("Cancelar", "secundario");
        cancelar.setOnAction(evento -> ventana.close());
        Button guardar = Ventanas.boton("Guardar", "principal");
        guardar.setOnAction(evento -> {
            try {
                BigDecimal laborable = Validacion.precio(precioLaborable.getText());
                BigDecimal finde = Validacion.precio(precioFinde.getText());
                if (pista == null) pistaDAO.insertar(new Pista(0, tipo.getValue(), "activa", laborable, finde));
                else {
                    pistaDAO.actualizar(new Pista(pista.getIdPista(), tipo.getValue(),
                    pista.getEstado(), laborable, finde));
                }
                ventana.close();
                alGuardar.run();
            } catch (IllegalArgumentException e) {
                Avisos.error(e.getMessage());
            } catch (SQLException e) {
                Avisos.error("No se ha podido guardar la pista. Comprueba la conexión.");
                e.printStackTrace();
            }
        });

        contenido.getChildren().addAll(Ventanas.cabecera(titulo, subtitulo, ventana),
        datos, Ventanas.filaBotones(cancelar, guardar));
        ventana.showAndWait();
    }
}
