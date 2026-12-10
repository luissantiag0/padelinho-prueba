package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Mantenimiento;
import com.mycompany.padelinho.modelo.MantenimientoDAO;
import com.mycompany.padelinho.modelo.Pista;
import com.mycompany.padelinho.modelo.PistaDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Sesion;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PistasController extends MenuController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM · HH:mm");

    @FXML
    private VBox filasPistas;

    private final PistaDAO pistaDAO = new PistaDAO();
    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final DialogosMantenimiento dialogos = new DialogosMantenimiento(mantenimientoDAO, this::cargarPistas);

    @FXML
    public void initialize() {
        if (!Sesion.esAdmin()) throw new IllegalStateException("Acceso solo para administradores.");
        aplicarRol();
        cargarPistas();
    }

    private void cargarPistas() {
        filasPistas.getChildren().clear();
        try {
            List<Pista> pistas = pistaDAO.listar();
            List<Mantenimiento> todos = mantenimientoDAO.listar();
            LocalDateTime ahora = LocalDateTime.now();
            for (Pista pista : pistas) {
                List<Mantenimiento> pendientes = todos.stream()
                        .filter(m -> m.getIdPista() == pista.getIdPista() && m.getFechaFin().isAfter(ahora))
                        .toList();
                filasPistas.getChildren().add(crearFila(pista, pendientes, ahora));
            }
        } catch (SQLException e) {
            avisarError("cargar pistas", e);
        }
    }

    private HBox crearFila(Pista pista, List<Mantenimiento> pendientes, LocalDateTime ahora) {
        HBox fila = new HBox(10,
                celda("Pista " + pista.getIdPista(), 70), celda(pista.getTipo(), 80),
                celda(pista.getPrecioLaborable() + " €", 100), celda(pista.getPrecioFinde() + " €", 100),
                columnaEstado(pista, pendientes, ahora));
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setPrefHeight(80);
        fila.setMinHeight(80);
        fila.getStyleClass().add("fila");

        boolean activa = "activa".equals(pista.getEstado());
        Button mantenimiento = boton("Mantenimiento", "estado-mantenimiento", () -> dialogos.nuevo(pista, pendientes));
        mantenimiento.setDisable(!activa);
        fila.getChildren().add(mantenimiento);
        if (activa) {
            fila.getChildren().addAll(
                    boton("Dar de baja", "boton-baja", () -> cambiarEstado(pista)),
                    boton("Editar", "boton-editar", () -> editarPista(pista)));
        } else if ("baja".equals(pista.getEstado())) fila.getChildren().add(boton("Activar", "boton-aprobar", () -> cambiarEstado(pista)));
        return fila;
    }

    private VBox columnaEstado(Pista pista, List<Mantenimiento> pendientes, LocalDateTime ahora) {
        Mantenimiento actual = null;
        Mantenimiento proximo = null;
        for (Mantenimiento mantenimiento : pendientes) {
            if (mantenimiento.getFechaIni().isAfter(ahora)) {
                if (proximo == null || mantenimiento.getFechaIni().isBefore(proximo.getFechaIni())) proximo = mantenimiento;
            } else if (actual == null || mantenimiento.getFechaFin().isAfter(actual.getFechaFin())) {
                // Si ya había bloqueos solapados, se muestra el que acaba más tarde.
                actual = mantenimiento;
            }
        }

        Label estado = new Label();
        estado.setPrefWidth(180);
        estado.getStyleClass().add("estado");
        if ("baja".equals(pista.getEstado())) {
            estado.setText("Baja");
            estado.getStyleClass().add("estado-baja");
        } else if (actual != null) {
            estado.setText("Mantenimiento");
            estado.getStyleClass().add("estado-mantenimiento");
            estado.setOnMouseClicked(evento -> dialogos.listar(pista, pendientes));
            estado.setStyle("-fx-cursor: hand;");
        } else if ("activa".equals(pista.getEstado())) {
            estado.setText("Activa");
            estado.getStyleClass().add("estado-activa");
        }

        VBox columna = new VBox(4, estado);
        columna.setAlignment(Pos.CENTER_LEFT);
        String detalle = null;
        if (actual != null) detalle = "Hasta el " + actual.getFechaFin().format(FORMATO_FECHA);
        else if (proximo != null) detalle = "Próximo mantenimiento: " + proximo.getFechaIni().format(FORMATO_FECHA);

        if (detalle != null) {
            Label fecha = new Label(detalle);
            fecha.getStyleClass().add("texto-proximo");
            columna.getChildren().add(fecha);
        }
        return columna;
    }

    private Label celda(String texto, int ancho) {
        Label label = new Label(texto);
        label.setPrefWidth(ancho);
        label.getStyleClass().add("texto-fila");
        return label;
    }

    private Button boton(String texto, String estilo, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().addAll("boton-accion", estilo);
        boton.setOnAction(evento -> accion.run());
        return boton;
    }

    // si la pista está activa la da de baja (preguntando antes), y si está de baja la activa
    private void cambiarEstado(Pista pista) {
        try {
            if (pista.getEstado().equals("activa")) {
                // avisamos de cuántas reservas futuras se van a cancelar
                int reservas = pistaDAO.contarReservasFuturas(pista.getIdPista());
                String detalle = "No se podrá reservar hasta que la vuelvas a activar.";

                if (reservas == 1) {
                    detalle = detalle + "\nSe cancelará 1 reserva que tiene pendiente.";
                } else if (reservas > 1) {
                    detalle = detalle + "\nSe cancelarán " + reservas + " reservas que tiene pendientes.";
                }

                if (Avisos.confirmar("¿Quieres dar de baja la pista " + pista.getIdPista() + "?", detalle, "Dar de baja")) {
                    pistaDAO.darDeBaja(pista.getIdPista());
                    cargarPistas();
                }
            } else {
                pistaDAO.activar(pista.getIdPista());
                cargarPistas();
            }
        } catch (SQLException e) {
            avisarError("cambiar el estado de la pista", e);
        }
    }

    private void avisarError(String accion, SQLException e) {
        System.out.println("Error al " + accion + ": " + e.getMessage());
        Avisos.error("No se ha podido completar la operación. Comprueba la conexión.");
    }

    @FXML
    private void nuevaPista() {
        editarPista(null);
    }

    private void editarPista(Pista pista) {
        DialogoPista.mostrar(pista, pistaDAO, this::cargarPistas);
    }
}
