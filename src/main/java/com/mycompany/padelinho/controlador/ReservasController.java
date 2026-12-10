package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Reserva;
import com.mycompany.padelinho.modelo.ReservaAdmin;
import com.mycompany.padelinho.modelo.ReservaDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Sesion;
import com.mycompany.padelinho.util.Ventanas;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ReservasController extends MenuController {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private TextField txtBuscar;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private ComboBox<Integer> cmbPista;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private VBox filasReservas;

    private final ReservaDAO reservaDAO = new ReservaDAO();

    // todas las reservas que se han cargado (null si ha fallado la conexión)
    private List<ReservaAdmin> reservas = new ArrayList<>();

    // lo que se ha contestado en la última ventana de cancelar
    private boolean cancelacionAceptada;
    private String motivoCancelacion;

    @FXML
    private void initialize() {
        if (!Sesion.esAdmin()) {
            throw new IllegalStateException("Acceso solo para administradores.");
        }
        aplicarRol();
        cmbEstado.getItems().addAll("Confirmada", "Cancelada");

        // cada vez que cambia un filtro se vuelve a pintar la lista
        ChangeListener<Object> alCambiar = new ChangeListener<Object>() {
            @Override
            public void changed(ObservableValue<? extends Object> campo, Object antes, Object ahora) {
                mostrarReservas();
            }
        };

        txtBuscar.textProperty().addListener(alCambiar);
        dpFecha.valueProperty().addListener(alCambiar);
        cmbPista.valueProperty().addListener(alCambiar);
        cmbEstado.valueProperty().addListener(alCambiar);

        cargarReservas();
        actualizarCadaPoco();
    }

    // cada 10 segundos se vuelven a pedir las reservas a la base de datos,
    // así salen solas las que hagan o cancelen otros
    private void actualizarCadaPoco() {
        Timeline recarga = new Timeline();
        recarga.setCycleCount(Timeline.INDEFINITE);

        recarga.getKeyFrames().add(new KeyFrame(Duration.seconds(10), new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                // si ya nos hemos ido a otra pantalla, se para
                if (filasReservas.getScene() == null || filasReservas.getScene().getWindow() == null) {
                    recarga.stop();
                } else {
                    cargarReservas();
                }
            }
        }));

        recarga.play();
    }

    private void cargarReservas() {
        try {
            // aquí solo se gestionan las reservas de hoy en adelante (las pasadas están en el historial)
            List<ReservaAdmin> todas = reservaDAO.listarParaAdmin();
            reservas = new ArrayList<>();

            for (int i = 0; i < todas.size(); i++) {
                if (!todas.get(i).getReserva().getFechaReserva().isBefore(LocalDate.now())) {
                    reservas.add(todas.get(i));
                }
            }

            // en el filtro de pista solo salen las pistas que tienen alguna reserva
            List<Integer> pistas = new ArrayList<>();

            for (int i = 0; i < reservas.size(); i++) {
                int idPista = reservas.get(i).getReserva().getIdPista();

                if (!pistas.contains(idPista)) {
                    pistas.add(idPista);
                }
            }
            pistas.sort(null);

            Integer seleccion = cmbPista.getValue();
            cmbPista.getItems().setAll(pistas);

            if (seleccion != null && pistas.contains(seleccion)) {
                cmbPista.setValue(seleccion);
            } else {
                cmbPista.setValue(null);
            }

        } catch (SQLException e) {
            reservas = null;
            System.out.println("Error al cargar las reservas: " + e.getMessage());
        }

        mostrarReservas();
    }

    private void mostrarReservas() {
        filasReservas.getChildren().clear();

        if (reservas == null) {
            filasReservas.getChildren().add(etiqueta("No se han podido cargar las reservas. Se volverá a intentar en unos segundos.", "texto-fila"));
        } else {
            String busqueda = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);

            for (int i = 0; i < reservas.size(); i++) {
                ReservaAdmin fila = reservas.get(i);

                if (cumpleFiltros(fila, busqueda)) {
                    filasReservas.getChildren().add(crearFila(fila));
                }
            }

            if (filasReservas.getChildren().isEmpty()) {
                String mensaje = "No hay reservas con estos filtros.";

                if (reservas.isEmpty()) {
                    mensaje = "No hay reservas de hoy en adelante.";
                }

                filasReservas.getChildren().add(etiqueta(mensaje, "texto-fila"));
            }
        }
    }

    private boolean cumpleFiltros(ReservaAdmin fila, String busqueda) {
        Reserva reserva = fila.getReserva();
        boolean cumple = true;

        LocalDate fecha = dpFecha.getValue();
        if (fecha != null && !fecha.equals(reserva.getFechaReserva())) {
            cumple = false;
        }

        Integer pista = cmbPista.getValue();
        if (pista != null && pista != reserva.getIdPista()) {
            cumple = false;
        }

        // el filtro pone "Confirmada" y en la base de datos está "confirmada"
        String estado = cmbEstado.getValue();
        if (estado != null && !estado.equalsIgnoreCase(reserva.getEstado())) {
            cumple = false;
        }

        // se busca por el nombre del cliente o por el número de reserva
        String nombre = fila.getCliente().toLowerCase(Locale.ROOT);
        String numero = String.valueOf(reserva.getIdReserva());
        if (!nombre.contains(busqueda) && !numero.contains(busqueda)) {
            cumple = false;
        }

        return cumple;
    }

    private HBox crearFila(ReservaAdmin fila) {
        Reserva reserva = fila.getReserva();

        String pista = "Pista " + reserva.getIdPista();
        if (!fila.isPistaActiva()) {
            pista = pista + " (de baja)";
        }

        String franja = pista + " · " + reserva.getFechaReserva().format(FECHA) + " · "
                + reserva.getHoraInicio() + "–" + reserva.getHoraFin();

        Label cliente = etiqueta("Reserva " + reserva.getIdReserva() + " · " + fila.getCliente(), "etiqueta-columna");

        // precio y si ya está pagada
        String pago = "Pendiente de pago";
        if (reserva.isPagada()) pago = "Pagada";
        Label importe = etiqueta(reserva.getImporte() + " € · " + pago, "texto-fila");

        VBox datos = new VBox(4);
        datos.getChildren().addAll(cliente, etiqueta(franja, "texto-fila"), importe);
        HBox.setHgrow(datos, Priority.ALWAYS);

        boolean cancelada = reserva.getEstado().equals("cancelada");

        // en las canceladas se ve el motivo debajo, si lo pusieron
        if (cancelada && fila.getMotivoCancelacion() != null) {
            datos.getChildren().add(etiqueta("Motivo: " + fila.getMotivoCancelacion(), "texto-proximo"));
        }

        Label estado = etiqueta("", "estado");
        estado.setMinWidth(Region.USE_PREF_SIZE);

        if (cancelada) {
            estado.setText("Cancelada");
            estado.getStyleClass().add("estado-baja");
        } else {
            estado.setText("Confirmada");
            estado.getStyleClass().add("estado-activa");
        }

        HBox renglon = new HBox(12);
        renglon.getChildren().addAll(datos, estado);
        renglon.setAlignment(Pos.CENTER_LEFT);
        renglon.getStyleClass().add("fila");

        if (cancelada) {
            Button activar = new Button("Activar");
            activar.getStyleClass().addAll("boton-accion", "boton-aprobar");
            activar.setMinWidth(Region.USE_PREF_SIZE);

            activar.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    activarReserva(reserva);
                }
            });

            renglon.getChildren().add(activar);
        } else {
            Button cancelar = new Button("Cancelar reserva");
            cancelar.getStyleClass().addAll("boton-accion", "boton-baja");
            cancelar.setMinWidth(Region.USE_PREF_SIZE);

            cancelar.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    cancelarReserva(fila, franja);
                }
            });

            HBox acciones = new HBox(8);
            acciones.setAlignment(Pos.CENTER_RIGHT);

            if ("confirmada".equals(reserva.getEstado()) && !reserva.isPagada()) {
                Button botonPago = new Button("Confirmar pago");
                botonPago.getStyleClass().addAll("boton-accion", "boton-aprobar");
                botonPago.setMinWidth(Region.USE_PREF_SIZE);
                botonPago.setOnAction(evento -> confirmarPago(reserva));
                acciones.getChildren().add(botonPago);
            }

            acciones.getChildren().add(cancelar);
            renglon.getChildren().add(acciones);
        }

        return renglon;
    }

    private void confirmarPago(Reserva reserva) {
        try {
            boolean confirmado = reservaDAO.confirmarPago(reserva.getIdReserva());
            cargarReservas();

            if (!confirmado) {
                Avisos.error("La reserva ya no está pendiente de pago.");
            }
        } catch (SQLException e) {
            System.out.println("Error al confirmar el pago: " + e.getMessage());
            Avisos.error("No se ha podido confirmar el pago. Comprueba la conexión.");
        }
    }

    private void cancelarReserva(ReservaAdmin fila, String franja) {
        Reserva reserva = fila.getReserva();

        if (pedirCancelacion(fila, franja)) {
            try {
                reservaDAO.cancelar(reserva.getIdReserva(), motivoCancelacion);
                cargarReservas();
            } catch (SQLException e) {
                System.out.println("Error al cancelar la reserva: " + e.getMessage());
                Avisos.error("No se ha podido cancelar la reserva. Comprueba la conexión.");
            }
        }
    }

    private void activarReserva(Reserva reserva) {
        if (Avisos.confirmar("¿Quieres volver a activar la reserva " + reserva.getIdReserva() + "?",
                "La pista volverá a estar ocupada a esa hora.", "Activar")) {
            try {
                String error = reservaDAO.reactivar(reserva);

                if (error != null) {
                    Avisos.error(error);
                }
                cargarReservas();
            } catch (SQLException e) {
                System.out.println("Error al activar la reserva: " + e.getMessage());
                Avisos.error("No se ha podido activar la reserva. Comprueba la conexión.");
            }
        }
    }

    // ventana "Cancelar reserva" con el motivo. Devuelve true si se pulsa "Cancelar reserva"
    private boolean pedirCancelacion(ReservaAdmin fila, String franja) {
        cancelacionAceptada = false;
        motivoCancelacion = null;

        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);

        Label pregunta = new Label("¿Quieres cancelar la reserva de " + fila.getCliente() + "?");
        pregunta.getStyleClass().add("dialogo-pregunta");
        pregunta.setWrapText(true);

        Label detalle = new Label(franja + "\nEl hueco volverá a quedar libre en el calendario.");
        detalle.getStyleClass().add("dialogo-detalle");
        detalle.setWrapText(true);

        VBox mensaje = new VBox(8);
        mensaje.getChildren().addAll(pregunta, detalle);

        TextField motivo = new TextField();
        motivo.setPromptText("Opcional");

        Button volver = Ventanas.boton("Volver", "secundario");
        Button cancelar = Ventanas.boton("Cancelar reserva", "peligro");

        volver.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ventana.close();
            }
        });

        cancelar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (motivo.getText().length() > 255) {
                    Avisos.error("El motivo no puede tener más de 255 caracteres.");
                } else {
                    motivoCancelacion = motivo.getText();
                    cancelacionAceptada = true;
                    ventana.close();
                }
            }
        });

        contenido.getChildren().addAll(
                Ventanas.cabecera("Cancelar reserva", "Gestión de reservas · Reserva " + fila.getReserva().getIdReserva(), ventana),
                mensaje,
                Ventanas.campo("Motivo", motivo),
                Ventanas.filaBotones(volver, cancelar));

        ventana.showAndWait();

        return cancelacionAceptada;
    }

    private Label etiqueta(String texto, String estilo) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add(estilo);
        etiqueta.setWrapText(true);
        return etiqueta;
    }

    @FXML
    private void limpiarFiltros() {
        txtBuscar.clear();
        dpFecha.setValue(null);
        cmbPista.setValue(null);
        cmbEstado.setValue(null);
    }
}
