package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.HorarioDAO;
import com.mycompany.padelinho.modelo.Mantenimiento;
import com.mycompany.padelinho.modelo.MantenimientoDAO;
import com.mycompany.padelinho.modelo.Pista;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Ventanas;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

final class DialogosMantenimiento {

    private static final String MOTIVO_POR_DEFECTO = "Mantenimiento programado";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm");

    private final MantenimientoDAO mantenimientoDAO;
    private final HorarioDAO horarioDAO = new HorarioDAO();
    private final Runnable alCambiar;

    DialogosMantenimiento(MantenimientoDAO mantenimientoDAO, Runnable alCambiar) {
        this.mantenimientoDAO = mantenimientoDAO;
        this.alCambiar = alCambiar;
    }

    void listar(Pista pista, List<Mantenimiento> mantenimientos) {
        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);
        Label titulo = etiqueta("Mantenimientos de la pista", "dialogo-resumen");
        titulo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titulo, Priority.ALWAYS);
        int cantidad = mantenimientos.size();
        Label contador = etiqueta(cantidad == 1 ? "1 registro" : cantidad + " registros", "dialogo-contador");
        HBox resumen = new HBox(8, titulo, contador);
        resumen.setAlignment(Pos.CENTER_LEFT);

        VBox tarjetas = new VBox(12);
        if (mantenimientos.isEmpty()) tarjetas.getChildren().add(etiqueta("No hay mantenimientos programados para esta pista.", "dialogo-texto"));

        for (Mantenimiento mantenimiento : mantenimientos) {
            tarjetas.getChildren().add(tarjeta(pista, mantenimiento, ventana));
        }
        ScrollPane scroll = new ScrollPane(tarjetas);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMaxHeight(340);
        scroll.getStyleClass().add("scroll-transparente");

        Button cerrar = Ventanas.boton("Cerrar", "principal");
        cerrar.setOnAction(evento -> ventana.close());
        contenido.getChildren().addAll(Ventanas.cabecera("Mantenimientos", subtitulo(pista), ventana),
        new VBox(12, resumen, scroll), cerrar);
        ventana.showAndWait();
    }

    private HBox tarjeta(Pista pista, Mantenimiento mantenimiento, Stage ventana) {
        String motivo = mantenimiento.getMotivo();
        if (motivo == null || motivo.trim().isEmpty()) motivo = MOTIVO_POR_DEFECTO;

        VBox datos = new VBox(4, etiqueta(motivo, "tarjeta-motivo"),
            etiqueta("Inicio   " + mantenimiento.getFechaIni().format(FORMATO_FECHA), "tarjeta-fecha"),
            etiqueta("Fin        " + mantenimiento.getFechaFin().format(FORMATO_FECHA), "tarjeta-fecha"));
        HBox.setHgrow(datos, Priority.ALWAYS);

        Button editar = new Button("Editar");
        editar.getStyleClass().add("tarjeta-editar");
        editar.setOnAction(evento -> {
            ventana.close();
            Platform.runLater(() -> formulario(pista, mantenimiento, List.of()));
        });
        Button quitar = new Button("Quitar");
        quitar.getStyleClass().add("tarjeta-quitar");
        quitar.setOnAction(evento -> quitar(mantenimiento, ventana));

        HBox tarjeta = new HBox(12, datos, new VBox(8, editar, quitar));
        tarjeta.getStyleClass().add("tarjeta-mantenimiento");
        return tarjeta;
    }

    private void quitar(Mantenimiento mantenimiento, Stage ventana) {
        if (Avisos.confirmar("¿Quieres quitar este mantenimiento?", "Esta acción no se puede deshacer.", "Quitar")) {
            try {
                mantenimientoDAO.eliminar(mantenimiento.getIdMantenimiento());
                alCambiar.run();
                ventana.close();
            } catch (SQLException e) {
                System.out.println("Error al quitar el bloqueo: " + e.getMessage());
                Avisos.error("No se ha podido quitar el bloqueo. Comprueba la conexión.");
            }
        }
    }

    void nuevo(Pista pista, List<Mantenimiento> mantenimientos) {
        formulario(pista, null, mantenimientos);
    }

    private void formulario(Pista pista, Mantenimiento actual, List<Mantenimiento> mantenimientos) {
        boolean nuevo = actual == null;
        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);
        String titulo = nuevo ? "Mantenimiento" : "Editar mantenimiento";
        contenido.getChildren().add(Ventanas.cabecera(titulo, subtitulo(pista), ventana));

        CampoFechaHora inicio = new CampoFechaHora(true, nuevo ? null : actual.getFechaIni());
        CampoFechaHora fin = new CampoFechaHora(false, nuevo ? null : actual.getFechaFin());
        TextField motivo = new TextField();
        VBox datos = new VBox(16, Ventanas.campo("Motivo", motivo), inicio, fin);
        Button guardar = Ventanas.boton(nuevo ? "Confirmar mantenimiento" : "Guardar cambios", "principal");
        guardar.setOnAction(evento -> guardar(ventana, pista, actual, inicio, fin, motivo.getText()));

        if (nuevo) {
            inicio.fecha.setOnAction(evento -> {
                if (fin.fecha.getValue() == null) fin.fecha.setValue(inicio.fecha.getValue());
            });
            contenido.getChildren().addAll(datos, avisoBloqueo(),
                    accionesNuevo(pista, mantenimientos, ventana, guardar));
        } else {
            motivo.setText(actual.getMotivo());
            Button cancelar = Ventanas.boton("Cancelar", "secundario");
            cancelar.setOnAction(evento -> ventana.close());
            contenido.getChildren().addAll(datos,
                    Ventanas.filaBotones(cancelar, guardar));
        }
        ventana.showAndWait();
    }

    private VBox avisoBloqueo() {
        Label titulo = etiqueta("Bloqueo por mantenimiento", "dialogo-aviso-titulo");
        Label texto = etiqueta("La pista no estará disponible para reservas durante el periodo seleccionado.", "dialogo-texto");
        texto.setWrapText(true);
        VBox aviso = new VBox(4, titulo, texto);
        aviso.getStyleClass().add("dialogo-aviso");
        return aviso;
    }

    private VBox accionesNuevo(Pista pista, List<Mantenimiento> mantenimientos, Stage ventana, Button guardar) {
        VBox acciones = new VBox(10);
        if (!mantenimientos.isEmpty()) {
            Button ver = Ventanas.boton("Ver mantenimientos (" + mantenimientos.size() + ")", "secundario");
            ver.setOnAction(evento -> {
                ventana.close();
                Platform.runLater(() -> listar(pista, mantenimientos));
            });
            acciones.getChildren().add(ver);
        }
        Label nota = etiqueta("Revisa la fecha y el horario antes de confirmar.", "dialogo-nota");
        nota.setMaxWidth(Double.MAX_VALUE);
        nota.setAlignment(Pos.CENTER);
        acciones.getChildren().addAll(guardar, nota);
        return acciones;
    }

    private void guardar(Stage ventana, Pista pista, Mantenimiento actual, CampoFechaHora inicio,
            CampoFechaHora fin, String motivo) {
        String motivoGuardado = motivo == null || motivo.trim().isEmpty() ? MOTIVO_POR_DEFECTO : motivo.trim();

        if (inicio.fecha.getValue() == null || fin.fecha.getValue() == null) Avisos.error("Elige la fecha de inicio y la de fin.");
        else if (inicio.hora.getValue() == null || fin.hora.getValue() == null) Avisos.error("Elige la hora de inicio y la de fin.");
        else if (!fin.valor().isAfter(inicio.valor())) Avisos.error("El fin tiene que ser después del inicio.");
        else if (motivoGuardado.length() > 255) Avisos.error("El motivo no puede superar los 255 caracteres.");
        else {
            int id = actual == null ? 0 : actual.getIdMantenimiento();
            Mantenimiento mantenimiento = new Mantenimiento(id, inicio.valor(), fin.valor(), motivoGuardado, pista.getIdPista());
            try {
                // si hay reservas en ese horario se avisa antes, porque se van a cancelar
                boolean seguir = true;
                int afectadas = mantenimientoDAO.contarReservasAfectadas(pista.getIdPista(), inicio.valor(), fin.valor());

                if (afectadas > 0) {
                    String pregunta = "Hay " + afectadas + " reservas en ese horario.";

                    if (afectadas == 1) {
                        pregunta = "Hay 1 reserva en ese horario.";
                    }

                    seguir = Avisos.confirmar(pregunta,
                            "Se cancelarán automáticamente con el motivo del mantenimiento.", "Cancelar y guardar");
                }

                if (seguir) {
                    if (actual == null) {
                        mantenimientoDAO.insertar(mantenimiento);
                    } else {
                        mantenimientoDAO.actualizar(mantenimiento);
                    }
                    ventana.close();
                    alCambiar.run();
                }
            } catch (IllegalArgumentException e) {
                Avisos.error(e.getMessage());
            } catch (SQLException e) {
                e.printStackTrace();
                Avisos.error("No se ha podido guardar el mantenimiento. Comprueba la conexión.");
            }
        }
    }

    private String subtitulo(Pista pista) {
        return "Gestión de pistas · Pista " + pista.getIdPista();
    }

    private Label etiqueta(String texto, String estilo) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add(estilo);
        return etiqueta;
    }

    private final class CampoFechaHora extends HBox {

        private final DatePicker fecha = new DatePicker();
        private final ComboBox<LocalTime> hora = new ComboBox<>();
        private final boolean esInicio;

        CampoFechaHora(boolean esInicio, LocalDateTime valorInicial) {
            super(12);
            this.esInicio = esInicio;
            fecha.setPromptText("Selecciona una fecha");
            hora.setPromptText("--:--");
            hora.setDisable(true);
            if (valorInicial != null) {
                fecha.setValue(valorInicial.toLocalDate());
                cargarHoras(valorInicial.toLocalTime());
            }
            fecha.valueProperty().addListener((obs, anterior, elegida) -> cargarHoras(hora.getValue()));
            String extremo = esInicio ? "inicio" : "fin";
            VBox campoFecha = Ventanas.campo("Fecha de " + extremo, fecha);
            VBox campoHora = Ventanas.campo("Hora de " + extremo, hora);
            campoFecha.setPrefWidth(234);
            HBox.setHgrow(campoHora, Priority.ALWAYS);
            getChildren().addAll(campoFecha, campoHora);
        }

        private void cargarHoras(LocalTime seleccionada) {
            hora.getSelectionModel().clearSelection();
            hora.getItems().clear();
            hora.setDisable(true);
            if (fecha.getValue() != null) {
                try {
                    LocalTime[] horario = horarioDAO.obtenerPorDia(fecha.getValue());
                    LocalTime primera = esInicio ? horario[0] : horario[0].plusMinutes(30);
                    LocalTime ultima = esInicio ? horario[1].minusMinutes(30) : horario[1];
                    for (LocalTime turno = primera; !turno.isAfter(ultima); turno = turno.plusMinutes(30)) {
                        hora.getItems().add(turno);
                    }
                    // Un mantenimiento antiguo puede tener una hora válida fuera de los turnos de media hora.
                    if (seleccionada != null && HorarioDAO.permiteHora(horario, seleccionada, esInicio)) {
                        if (!hora.getItems().contains(seleccionada)) {
                            hora.getItems().add(seleccionada);
                            hora.getItems().sort(null);
                        }
                        hora.setValue(seleccionada);
                    }
                    hora.setDisable(false);
                } catch (SQLException e) {
                    Avisos.error("No se ha podido cargar el horario del club para esa fecha.");
                }
            }
        }

        LocalDateTime valor() {
            return fecha.getValue().atTime(hora.getValue());
        }
    }
}
