package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Reserva;
import com.mycompany.padelinho.modelo.ReservaAdmin;
import com.mycompany.padelinho.modelo.ReservaDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Sesion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

public class HistorialController extends MenuController {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReservaDAO reservaDAO = new ReservaDAO();

    @FXML
    private Label lblRolHbox1;

    @FXML
    private Label lblRolHbox2;

    @FXML
    private VBox filasHistorial;

    @FXML
    private HBox cajaBuscar;

    @FXML
    private TextField txtBuscar;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private ComboBox<Integer> cmbPista;

    // todas las reservas que se pueden ver (las del socio, o todas si es admin)
    private List<ReservaAdmin> reservas = new ArrayList<>();

    private boolean admin;

    @FXML
    private void initialize() {
        if (!Sesion.haySesion()) {
            throw new IllegalStateException("Debes iniciar sesión.");
        }
        aplicarRol();

        admin = Sesion.esAdmin();
        if (admin) {
            lblRolHbox1.setText("Consulta todas las reservas del club");
            lblRolHbox2.setText("·  Administración");
        } else {
            lblRolHbox1.setText("Consulta tus reservas y tu historial de actividad");
            lblRolHbox2.setText("·  " + Sesion.getUsuario().getNombre() + " " + Sesion.getUsuario().getApellido());

            // un socio solo ve sus reservas, así que no necesita buscar por socio
            cajaBuscar.setVisible(false);
            cajaBuscar.setManaged(false);
        }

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

        cargarHistorial();
    }

    // pide las reservas a la base de datos y rellena el filtro de pistas
    private void cargarHistorial() {
        try {
            if (admin) {
                reservas = reservaDAO.listarParaAdmin();
            } else {
                reservas = reservaDAO.listarPorUsuario(Sesion.getUsuario().getDni());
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
            cmbPista.getItems().setAll(pistas);

        } catch (SQLException e) {
            reservas = null;
            System.out.println("Error al cargar el historial: " + e.getMessage());
        }

        mostrarReservas();
    }

    private void mostrarReservas() {
        filasHistorial.getChildren().clear();

        if (reservas == null) {
            filasHistorial.getChildren().add(etiqueta("No se ha podido cargar el historial de reservas.", "texto-fila"));
        } else {
            for (int i = 0; i < reservas.size(); i++) {
                if (cumpleFiltros(reservas.get(i))) {
                    filasHistorial.getChildren().add(crearFila(reservas.get(i)));
                }
            }

            if (filasHistorial.getChildren().isEmpty()) {
                String mensaje = "No hay reservas con estos filtros.";
                if (reservas.isEmpty()) {
                    mensaje = "Todavía no hay reservas.";
                }
                filasHistorial.getChildren().add(etiqueta(mensaje, "texto-fila"));
            }
        }
    }

    // mira si una reserva pasa los tres filtros: socio, fecha y pista
    private boolean cumpleFiltros(ReservaAdmin fila) {
        Reserva reserva = fila.getReserva();
        boolean cumple = true;

        String busqueda = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        if (!fila.getCliente().toLowerCase(Locale.ROOT).contains(busqueda)) {
            cumple = false;
        }

        LocalDate fecha = dpFecha.getValue();
        if (fecha != null && !fecha.equals(reserva.getFechaReserva())) {
            cumple = false;
        }

        Integer pista = cmbPista.getValue();
        if (pista != null && pista != reserva.getIdPista()) {
            cumple = false;
        }

        return cumple;
    }

    @FXML
    private void limpiarFiltros() {
        txtBuscar.clear();
        dpFecha.setValue(null);
        cmbPista.setValue(null);
    }

    private HBox crearFila(ReservaAdmin fila) {
        Reserva reserva = fila.getReserva();

        String titulo = "Reserva " + reserva.getIdReserva();
        if (admin) {
            titulo = titulo + " · " + fila.getCliente();
        }

        String franja = "Pista " + reserva.getIdPista() + " · " + reserva.getFechaReserva().format(FECHA)
                + " · " + reserva.getHoraInicio() + "–" + reserva.getHoraFin();

        String pago = "Pendiente de pago";
        if (reserva.isPagada()) {
            pago = "Pagada";
        }

        VBox datos = new VBox(4);
        datos.getChildren().addAll(etiqueta(titulo, "etiqueta-columna"), etiqueta(franja, "texto-fila"),
                etiqueta(reserva.getImporte() + " € · " + pago, "texto-fila"));
        HBox.setHgrow(datos, Priority.ALWAYS);

        Label estado = etiqueta("Confirmada", "estado");
        estado.setMinWidth(Region.USE_PREF_SIZE);

        if (reserva.getEstado().equals("cancelada")) {
            estado.setText("Cancelada");
            estado.getStyleClass().add("estado-baja");
            // si se canceló, se ve el motivo debajo
            if (fila.getMotivoCancelacion() != null) {
                datos.getChildren().add(etiqueta("Motivo: " + fila.getMotivoCancelacion(), "texto-proximo"));
            }
        } else {
            estado.getStyleClass().add("estado-activa");
        }

        HBox renglon = new HBox(12);
        renglon.getChildren().addAll(datos, estado);
        renglon.getStyleClass().add("fila");
        renglon.setAlignment(Pos.CENTER_LEFT);

        // el socio puede cancelar sus reservas confirmadas que todavía no han empezado
        // (pendiente: que solo se pueda con 24 horas de antelación)
        LocalDateTime inicio = reserva.getFechaReserva().atTime(reserva.getHoraInicio());
        if (!admin && reserva.getEstado().equals("confirmada") && inicio.isAfter(LocalDateTime.now())) {
            Button cancelar = new Button("Cancelar");
            cancelar.getStyleClass().addAll("boton-accion", "boton-baja");
            cancelar.setMinWidth(Region.USE_PREF_SIZE);
            cancelar.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    cancelarReserva(reserva);
                }
            });
            renglon.getChildren().add(cancelar);
        }

        return renglon;
    }

    private void cancelarReserva(Reserva reserva) {
        String pregunta = "¿Quieres cancelar tu reserva del " + reserva.getFechaReserva().format(FECHA)
                + " a las " + reserva.getHoraInicio() + "?";

        if (Avisos.confirmar(pregunta, "Pista " + reserva.getIdPista() + ". La hora quedará libre para otros socios.", "Cancelar reserva")) {
            try {
                // sin motivo: en el historial ya sale "Cancelada"
                reservaDAO.cancelar(reserva.getIdReserva(), null);
                cargarHistorial();
            } catch (SQLException e) {
                System.out.println("Error al cancelar la reserva: " + e.getMessage());
                Avisos.error("No se ha podido cancelar la reserva. Comprueba la conexión.");
            }
        }
    }

    private Label etiqueta(String texto, String estilo) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add(estilo);
        etiqueta.setWrapText(true);
        return etiqueta;
    }
}
