package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.HorarioDAO;
import com.mycompany.padelinho.modelo.Pista;
import com.mycompany.padelinho.modelo.Reserva;
import com.mycompany.padelinho.modelo.ReservaDAO;
import com.mycompany.padelinho.modelo.Usuario;
import com.mycompany.padelinho.modelo.UsuarioDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Sesion;
import com.mycompany.padelinho.util.Ventanas;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Ventana "Nueva reserva": se elige pista, día, hora y duración, y se ve el precio antes de reservar.
// El admin además elige para qué socio es la reserva.
public class DialogoReserva {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final HorarioDAO horarioDAO = new HorarioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // socios que salen en el desplegable del admin (en el mismo orden)
    private List<Usuario> socios = new ArrayList<>();

    // true si al cerrar la ventana se ha guardado la reserva
    private boolean reservada;

    // pistas: las pistas activas. idPista, fecha y hora: lo que ya viene elegido (pueden ser null)
    public boolean mostrar(List<Pista> pistas, Integer idPista, LocalDate fecha, Integer hora) {
        reservada = false;

        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);

        // el admin elige el socio. Un socio reserva para él mismo
        ComboBox<String> socio = new ComboBox<>();
        socio.setPromptText("Elige un socio");
        boolean admin = Sesion.esAdmin();
        if (admin) {
            cargarSocios(socio);
        }

        ComboBox<Integer> pista = new ComboBox<>();
        for (int i = 0; i < pistas.size(); i++) {
            pista.getItems().add(pistas.get(i).getIdPista());
        }
        pista.setValue(idPista);

        DatePicker dia = new DatePicker(fecha);

        ComboBox<String> horaInicio = new ComboBox<>();
        cargarHoras(horaInicio, fecha);
        if (hora != null) {
            horaInicio.setValue(LocalTime.of(hora, 0).toString());
        }

        ComboBox<String> duracion = new ComboBox<>();
        duracion.getItems().addAll("1 hora", "2 horas");
        duracion.setValue("1 hora");

        // recuadro con el precio, que cambia al cambiar la pista, el día o la duración
        Label tituloPrecio = new Label("Precio total");
        tituloPrecio.getStyleClass().add("dialogo-aviso-titulo");
        Label precio = new Label();
        precio.getStyleClass().add("dialogo-texto");
        VBox cajaPrecio = new VBox(4);
        cajaPrecio.getStyleClass().add("dialogo-aviso");
        cajaPrecio.getChildren().addAll(tituloPrecio, precio);
        mostrarPrecio(precio, pista.getValue(), dia.getValue(), duracion.getValue());

        ChangeListener<Object> alCambiar = new ChangeListener<Object>() {
            @Override
            public void changed(ObservableValue<? extends Object> campo, Object antes, Object ahora) {
                mostrarPrecio(precio, pista.getValue(), dia.getValue(), duracion.getValue());
            }
        };
        pista.valueProperty().addListener(alCambiar);
        duracion.valueProperty().addListener(alCambiar);

        // al cambiar el día cambian las horas (entre semana y en fin de semana el club no abre igual)
        dia.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> campo, LocalDate antes, LocalDate ahora) {
                cargarHoras(horaInicio, ahora);
                mostrarPrecio(precio, pista.getValue(), ahora, duracion.getValue());
            }
        });

        // colocación: pista y día en una fila, hora y duración en otra
        VBox datos = new VBox(14);
        if (admin) {
            datos.getChildren().add(Ventanas.campo("Socio", socio));
        }
        datos.getChildren().addAll(dosCampos(Ventanas.campo("Pista", pista), Ventanas.campo("Día", dia)),
                dosCampos(Ventanas.campo("Hora de inicio", horaInicio), Ventanas.campo("Duración", duracion)),
                cajaPrecio);

        Button cancelar = Ventanas.boton("Cancelar", "secundario");
        cancelar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ventana.close();
            }
        });

        Button reservar = Ventanas.boton("Reservar", "principal");
        reservar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (admin && socio.getValue() == null) Avisos.error("Elige el socio.");
                else if (pista.getValue() == null) Avisos.error("Elige una pista.");
                else if (dia.getValue() == null) Avisos.error("Elige el día.");
                else if (horaInicio.getValue() == null) Avisos.error("Elige la hora de inicio.");
                else {
                    // el dni de quien reserva: el socio elegido o el usuario que ha entrado
                    String dni = Sesion.getUsuario().getDni();
                    if (admin) {
                        dni = socios.get(socio.getSelectionModel().getSelectedIndex()).getDni();
                    }

                    if (guardar(pista.getValue(), dia.getValue(), horaInicio.getValue(), duracion.getValue(), dni)) {
                        reservada = true;
                        ventana.close();
                    }
                }
            }
        });

        contenido.getChildren().addAll(Ventanas.cabecera("Nueva reserva", "Calendario · elige pista, día y hora", ventana),
                datos, Ventanas.filaBotones(cancelar, reservar));

        ventana.showAndWait();
        return reservada;
    }

    // guarda la reserva. Devuelve true si ha ido bien
    private boolean guardar(int idPista, LocalDate fecha, String hora, String duracion, String dni) {
        boolean guardada = false;
        int horas = numeroDeHoras(duracion);
        LocalTime inicio = LocalTime.parse(hora);
        LocalTime fin = inicio.plusHours(horas);

        try {
            boolean yaTieneReserva = reservaDAO.listarPorDia(fecha).stream()
                    .anyMatch(reserva -> dni.equals(reserva.getDni())
                            && reserva.getIdPista() != idPista
                            && reserva.getHoraInicio().isBefore(fin)
                            && reserva.getHoraFin().isAfter(inicio));

            if (!yaTieneReserva || Avisos.confirmar(
                    "Ya hay una reserva en otra pista para este usuario en la misma franja.",
                    "¿Quieres reservar también la pista " + idPista + " de " + inicio + " a " + fin + "?",
                    "Reservar igualmente")) {
                BigDecimal importe = reservaDAO.calcularImporte(idPista, fecha, horas);
                Reserva reserva = new Reserva(0, fecha, inicio, fin, false, "confirmada", importe, dni, idPista);
                String error = reservaDAO.crear(reserva);

                if (error != null) {
                    Avisos.error(error);
                } else {
                    Avisos.informacion("Reserva hecha: pista " + idPista + ", " + fecha + " de " + inicio + " a " + fin
                            + ". Precio: " + importe + " €.");
                    guardada = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al guardar la reserva: " + e.getMessage());
            Avisos.error("No se ha podido guardar la reserva. Comprueba la conexión.");
        }

        return guardada;
    }

    // en el desplegable del admin salen los socios activos: "Nombre Apellido · DNI"
    private void cargarSocios(ComboBox<String> socio) {
        try {
            List<Usuario> todos = usuarioDAO.listar();
            for (int i = 0; i < todos.size(); i++) {
                Usuario usuario = todos.get(i);
                if (usuario.getEstadoUsu().equals("activa")) {
                    socios.add(usuario);
                    socio.getItems().add(usuario.getNombre() + " " + usuario.getApellido() + " · " + usuario.getDni());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar los socios: " + e.getMessage());
        }
    }

    // pone en el desplegable las horas en punto en las que se puede empezar ese día
    private void cargarHoras(ComboBox<String> hora, LocalDate fecha) {
        String elegida = hora.getValue();
        hora.getItems().clear();

        if (fecha != null) {
            try {
                LocalTime[] horario = horarioDAO.obtenerPorDia(fecha);
                // la última hora para empezar es una hora antes de cerrar
                for (int h = horario[0].getHour(); h < horario[1].getHour(); h++) {
                    hora.getItems().add(LocalTime.of(h, 0).toString());
                }
            } catch (SQLException e) {
                System.out.println("Error al cargar el horario: " + e.getMessage());
            }
        }

        // si la hora que había sigue valiendo se deja
        if (elegida != null && hora.getItems().contains(elegida)) {
            hora.setValue(elegida);
        } else {
            hora.setValue(null);
        }
    }

    private void mostrarPrecio(Label precio, Integer idPista, LocalDate fecha, String duracion) {
        if (idPista == null || fecha == null) {
            precio.setText("Elige la pista y el día para ver el precio.");
        } else {
            try {
                BigDecimal importe = reservaDAO.calcularImporte(idPista, fecha, numeroDeHoras(duracion));
                precio.setText(importe + " € (" + duracion + ")");
            } catch (SQLException e) {
                precio.setText("No se ha podido calcular el precio.");
            }
        }
    }

    // "2 horas" -> 2, cualquier otra cosa -> 1
    private int numeroDeHoras(String duracion) {
        int horas = 1;
        if (duracion.equals("2 horas")) {
            horas = 2;
        }
        return horas;
    }

    // dos campos uno al lado del otro y del mismo ancho
    private HBox dosCampos(VBox izquierda, VBox derecha) {
        HBox fila = new HBox(12);
        HBox.setHgrow(izquierda, Priority.ALWAYS);
        HBox.setHgrow(derecha, Priority.ALWAYS);
        fila.getChildren().addAll(izquierda, derecha);
        return fila;
    }
}