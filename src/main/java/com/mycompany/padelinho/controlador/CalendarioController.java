package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.CalculadoraEstado;
import com.mycompany.padelinho.modelo.EstadoHora;
import com.mycompany.padelinho.modelo.HorarioDAO;
import com.mycompany.padelinho.modelo.Mantenimiento;
import com.mycompany.padelinho.modelo.MantenimientoDAO;
import com.mycompany.padelinho.modelo.Pista;
import com.mycompany.padelinho.modelo.PistaDAO;
import com.mycompany.padelinho.modelo.Reserva;
import com.mycompany.padelinho.modelo.ReservaAdmin;
import com.mycompany.padelinho.modelo.ReservaDAO;
import com.mycompany.padelinho.modelo.UsuarioDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Navegador;
import com.mycompany.padelinho.util.Sesion;
import com.mycompany.padelinho.util.Ventanas;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class CalendarioController extends MenuController {

    @FXML
    private Label lblHorario;

    @FXML
    private Label lblFecha;

    @FXML
    private Button btnHoy;

    @FXML
    private HBox mapaPistas;

    @FXML
    private VBox calendarioMes;

    @FXML
    private VBox recordatorios;

    @FXML
    private VBox tablaHorario;

    private final PistaDAO pistaDAO = new PistaDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final HorarioDAO horarioDAO = new HorarioDAO();
    private final CalculadoraEstado calculadora = new CalculadoraEstado();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // ancho de la columna con el nombre de la pista en la tabla
    private static final double ANCHO_NOMBRE = 80;

    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    // fotos que hay de cada tipo de pista y cuál se está enseñando en la ventana
    // ancho de cada una de las dos fotos del mapa
    private static final double ANCHO_FOTO_MAPA = 300;

    private static final String[] FOTOS = {"01_vista_superior.jpg", "02_perfil.jpg", "03_cristal.jpg"};
    private int fotoActual = 0;

    // día que se está viendo (al abrir es hoy)
    private LocalDate fechaActual = LocalDate.now();

    // mes que enseña el calendario pequeño (siempre el día 1 de ese mes)
    private LocalDate mesVisto = LocalDate.now().withDayOfMonth(1);

    // datos del día: se piden una vez al cambiar de día
    private List<Pista> pistas = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();
    private List<Mantenimiento> mantenimientos = new ArrayList<>();
    private LocalTime[] horario;

    @FXML
    private void initialize() {
        aplicarRol();
        // separación entre las filas de la tabla y con el borde
        tablaHorario.setSpacing(3);
        tablaHorario.setPadding(new Insets(8, 10, 8, 10));
        cargarDia();
    }

    @FXML
    private void diaAnterior() {
        fechaActual = fechaActual.minusDays(1);
        cargarDia();
    }

    @FXML
    private void diaSiguiente() {
        fechaActual = fechaActual.plusDays(1);
        cargarDia();
    }

    @FXML
    private void irAHoy() {
        fechaActual = LocalDate.now();
        cargarDia();
    }

    // pide a la base de datos lo del día que se está viendo y pinta la tabla
    private void cargarDia() {
        mostrarFecha();
        // el calendario pequeño enseña el mes del día elegido
        mesVisto = fechaActual.withDayOfMonth(1);
        pintarCalendarioMes();
        pintarRecordatorios();
        tablaHorario.getChildren().clear();

        try {
            pistas = pistasActivas();
            reservas = reservaDAO.listarPorDia(fechaActual);
            mantenimientos = mantenimientoDAO.listarPorDia(fechaActual);
            horario = horarioDAO.obtenerPorDia(fechaActual);
            lblHorario.setText("Disponibilidad de pistas · " + horario[0] + " a " + horario[1]);

            if (pistas.isEmpty()) {
                tablaHorario.getChildren().add(new Label("No hay pistas activas."));
            } else {
                crearLeyenda();
                crearCabecera();
                // una fila por cada pista
                for (int i = 0; i < pistas.size(); i++) {
                    crearFilaPista(pistas.get(i));
                }
            }

            // el mapa tiene un botón por pista, así que se pinta después de cargarlas
            pintarMapa();

        } catch (SQLException e) {
            horario = null;
            lblHorario.setText("Disponibilidad de pistas");
            tablaHorario.getChildren().add(new Label("No se ha podido cargar la disponibilidad. Comprueba la conexión."));
            System.out.println("Error al cargar el calendario: " + e.getMessage());
        }
    }

    // escribe la fecha completa, por ejemplo "Miércoles, 2 de diciembre de 2026"
    private void mostrarFecha() {
        lblFecha.setText(primeraMayuscula(fechaActual.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", ESPANOL))));

        // el botón dice qué día es respecto a hoy. Al pulsarlo siempre se vuelve a hoy
        LocalDate hoy = LocalDate.now();
        String textoBoton = "Volver a hoy";

        if (fechaActual.equals(hoy)) {
            textoBoton = "Hoy";
        } else if (fechaActual.equals(hoy.plusDays(1))) {
            textoBoton = "Mañana";
        } else if (fechaActual.equals(hoy.plusDays(2))) {
            textoBoton = "Pasado mañana";
        } else if (fechaActual.equals(hoy.minusDays(1))) {
            textoBoton = "Ayer";
        }

        btnHoy.setText(textoBoton);
    }

    // las pistas dadas de baja no salen en el calendario
    private List<Pista> pistasActivas() throws SQLException {
        List<Pista> todas = pistaDAO.listar();
        List<Pista> activas = new ArrayList<>();

        for (int i = 0; i < todas.size(); i++) {
            if (todas.get(i).getEstado().equals("activa")) {
                activas.add(todas.get(i));
            }
        }

        return activas;
    }

    private void pintarCalendarioMes() {
        calendarioMes.getChildren().clear();

        // cabecera: el mes ("Diciembre 2026") y las flechas para cambiar de mes
        Label titulo = new Label(primeraMayuscula(mesVisto.format(DateTimeFormatter.ofPattern("MMMM yyyy", ESPANOL))));
        titulo.getStyleClass().add("mes-titulo");
        titulo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titulo, Priority.ALWAYS);

        Button anterior = new Button("‹");
        anterior.getStyleClass().add("mes-flecha");
        anterior.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                mesVisto = mesVisto.minusMonths(1);
                pintarCalendarioMes();
            }
        });

        Button siguiente = new Button("›");
        siguiente.getStyleClass().add("mes-flecha");
        siguiente.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                mesVisto = mesVisto.plusMonths(1);
                pintarCalendarioMes();
            }
        });

        HBox cabecera = new HBox(2);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.getChildren().addAll(titulo, anterior, siguiente);

        // cuadrícula de 7 columnas: lunes a domingo
        GridPane dias = new GridPane();
        dias.setHgap(3);
        dias.setVgap(3);

        String[] letras = {"L", "M", "X", "J", "V", "S", "D"};
        for (int i = 0; i < letras.length; i++) {
            Label letra = new Label(letras[i]);
            letra.setPrefWidth(27);
            letra.setAlignment(Pos.CENTER);
            letra.getStyleClass().add("mes-letra");
            dias.add(letra, i, 0);
        }

        // huecos que hay antes del día 1 (si el mes empieza en miércoles, hay 2: lunes y martes)
        int huecos = mesVisto.getDayOfWeek().getValue() - 1;

        // solo los días de este mes
        for (int numero = 1; numero <= mesVisto.lengthOfMonth(); numero++) {
            LocalDate dia = mesVisto.withDayOfMonth(numero);
            int posicion = huecos + numero - 1;
            dias.add(crearCasillaDia(dia), posicion % 7, posicion / 7 + 1);
        }

        calendarioMes.getChildren().addAll(cabecera, dias);
    }

    // una casilla del calendario pequeño. Al pulsarla, la tabla salta a ese día
    private Label crearCasillaDia(LocalDate dia) {
        Label casilla = new Label(String.valueOf(dia.getDayOfMonth()));
        casilla.setPrefSize(27, 22);
        casilla.setAlignment(Pos.CENTER);
        casilla.getStyleClass().add("mes-dia");

        if (dia.equals(fechaActual)) {
            casilla.getStyleClass().add("mes-dia-elegido");
        }

        if (dia.equals(LocalDate.now())) {
            casilla.getStyleClass().add("mes-dia-hoy");
        }

        casilla.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                fechaActual = dia;
                cargarDia();
            }
        });

        return casilla;
    }

    // botón "+ Nueva reserva": se abre con el día que se está viendo
    @FXML
    private void nuevaReserva() {
        abrirReserva(null, null);
    }

    // abre la ventana de reservar. Si se ha reservado, la tabla se vuelve a cargar
    private void abrirReserva(Integer idPista, Integer hora) {
        DialogoReserva dialogo = new DialogoReserva();

        if (dialogo.mostrar(pistas, idPista, fechaActual, hora)) {
            cargarDia();
        }
    }

    // debajo del calendario pequeño: las próximas reservas del socio y las que le ha cancelado el club
    private void pintarRecordatorios() {
        recordatorios.getChildren().clear();

        Label titulo = new Label("Recordatorios");
        titulo.getStyleClass().add("mes-titulo");
        recordatorios.getChildren().add(titulo);

        // el admin tiene sus propios avisos: socios pendientes, reservas de hoy y mantenimientos
        if (Sesion.esAdmin()) {
            pintarAvisosAdmin();
        } else {
            try {
                // vienen ordenadas de la más nueva a la más antigua
                List<ReservaAdmin> misReservas = reservaDAO.listarPorUsuario(Sesion.getUsuario().getDni());
                LocalDateTime ahora = LocalDateTime.now();
                int proximas = 0;

                // se recorren al revés para que salgan primero las más cercanas
                for (int i = misReservas.size() - 1; i >= 0; i--) {
                    Reserva reserva = misReservas.get(i).getReserva();
                    LocalDateTime inicio = reserva.getFechaReserva().atTime(reserva.getHoraInicio());
                    String motivo = misReservas.get(i).getMotivoCancelacion();

                    if (reserva.getEstado().equals("confirmada") && inicio.isAfter(ahora) && proximas < 3) {
                        // próxima reserva (como mucho se enseñan 3)
                        recordatorios.getChildren().add(etiquetaRecordatorio(textoCuando(reserva) + " · Pista " + reserva.getIdPista(), "recordatorio"));
                        proximas++;
                    } else if (reserva.getEstado().equals("cancelada") && motivo != null && !reserva.getFechaReserva().isBefore(LocalDate.now())) {
                        // se la ha cancelado el club (las que cancela el socio no tienen motivo)
                        recordatorios.getChildren().add(etiquetaRecordatorio("Cancelada: " + textoCuando(reserva) + " · Pista " + reserva.getIdPista() + "\n" + motivo, "recordatorio-cancelada"));
                    }
                }

                if (recordatorios.getChildren().size() == 1) {
                    recordatorios.getChildren().add(etiquetaRecordatorio("No tienes reservas próximas.", "recordatorio"));
                }
            } catch (SQLException e) {
                System.out.println("Error al cargar los recordatorios: " + e.getMessage());
            }
        }
    }

    // avisos del admin. Cada uno lleva a la pantalla donde se resuelve
    private void pintarAvisosAdmin() {
        try {
            // socios esperando aprobación (en amarillo porque hay que hacer algo)
            int pendientes = usuarioDAO.contarPendientes();
            if (pendientes == 1) {
                recordatorios.getChildren().add(avisoPulsable("1 socio espera aprobación", "recordatorio-aviso", "usuarios.fxml"));
            } else if (pendientes > 1) {
                recordatorios.getChildren().add(avisoPulsable(pendientes + " socios esperan aprobación", "recordatorio-aviso", "usuarios.fxml"));
            }

            // reservas de hoy y cuál es la siguiente
            List<Reserva> deHoy = reservaDAO.listarPorDia(LocalDate.now());
            Reserva proxima = null;
            for (int i = 0; i < deHoy.size(); i++) {
                Reserva reserva = deHoy.get(i);
                boolean todaviaNo = reserva.getHoraInicio().isAfter(LocalTime.now());
                if (todaviaNo && (proxima == null || reserva.getHoraInicio().isBefore(proxima.getHoraInicio()))) {
                    proxima = reserva;
                }
            }

            String textoHoy = "Hoy no hay reservas";
            if (deHoy.size() > 0) {
                textoHoy = "Hoy hay " + deHoy.size() + " reservas";
                if (deHoy.size() == 1) {
                    textoHoy = "Hoy hay 1 reserva";
                }
                if (proxima != null) {
                    textoHoy = textoHoy + " · la próxima a las " + proxima.getHoraInicio() + " (Pista " + proxima.getIdPista() + ")";
                }
            }
            recordatorios.getChildren().add(avisoPulsable(textoHoy, "recordatorio", "reservas.fxml"));

            // mantenimientos: los que están en marcha ahora y el próximo que va a empezar
            List<Mantenimiento> todos = mantenimientoDAO.listar();
            LocalDateTime ahora = LocalDateTime.now();
            Mantenimiento siguiente = null;

            for (int i = 0; i < todos.size(); i++) {
                Mantenimiento m = todos.get(i);
                if (m.getFechaIni().isBefore(ahora) && m.getFechaFin().isAfter(ahora)) {
                    recordatorios.getChildren().add(avisoPulsable("Pista " + m.getIdPista() + " bloqueada hasta el "
                            + m.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM · HH:mm")), "recordatorio", "pistas.fxml"));
                } else if (m.getFechaIni().isAfter(ahora) && (siguiente == null || m.getFechaIni().isBefore(siguiente.getFechaIni()))) {
                    siguiente = m;
                }
            }

            if (siguiente != null) {
                recordatorios.getChildren().add(avisoPulsable("Próximo mantenimiento: Pista " + siguiente.getIdPista() + ", "
                        + siguiente.getFechaIni().format(DateTimeFormatter.ofPattern("dd/MM · HH:mm")), "recordatorio", "pistas.fxml"));
            }

        } catch (SQLException e) {
            System.out.println("Error al cargar los avisos: " + e.getMessage());
        }
    }

    // un aviso que al pulsarlo lleva a otra pantalla
    private Label avisoPulsable(String texto, String estilo, String fxml) {
        Label aviso = etiquetaRecordatorio(texto, estilo);
        aviso.getStyleClass().add("recordatorio-enlace");
        aviso.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Navegador.ir(aviso, fxml);
                } catch (IOException e) {
                    Avisos.error("No se ha podido abrir la pantalla.");
                }
            }
        });
        return aviso;
    }

    // "Hoy · 17:00", "Mañana · 10:00" o "10/12 · 18:00"
    private String textoCuando(Reserva reserva) {
        String dia = reserva.getFechaReserva().format(DateTimeFormatter.ofPattern("dd/MM"));

        if (reserva.getFechaReserva().equals(LocalDate.now())) {
            dia = "Hoy";
        } else if (reserva.getFechaReserva().equals(LocalDate.now().plusDays(1))) {
            dia = "Mañana";
        }

        return dia + " · " + reserva.getHoraInicio();
    }

    private Label etiquetaRecordatorio(String texto, String estilo) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add(estilo);
        etiqueta.setWrapText(true);
        return etiqueta;
    }

    // dos fotos, una de las pistas exteriores y otra de las interiores (son todas iguales).
    // Al pulsar una se abren las fotos de ese tipo
    private void pintarMapa() {
        mapaPistas.getChildren().clear();
        mapaPistas.getChildren().addAll(crearZona("Exteriores", "Exterior"), crearZona("Interiores", "Interior"));
    }

    // el título de la zona con su foto debajo. carpeta: "Exterior" o "Interior"
    private VBox crearZona(String titulo, String carpeta) {
        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("mapa-grupo");

        ImageView foto = new ImageView(new Image(getClass().getResourceAsStream("/images/Padelinho_pistas/" + carpeta + "/mapa.jpg")));
        foto.setFitWidth(ANCHO_FOTO_MAPA);
        foto.setPreserveRatio(true);

        // las esquinas redondas se hacen recortando la foto con un rectángulo redondeado
        // (las fotos son de 960 x 540, así que el alto es el ancho * 540 / 960)
        Rectangle recorte = new Rectangle(ANCHO_FOTO_MAPA, ANCHO_FOTO_MAPA * 540 / 960);
        recorte.setArcWidth(24);
        recorte.setArcHeight(24);
        foto.setClip(recorte);

        // marco con el borde y el efecto al pasar el ratón (clase foto-mapa del CSS)
        StackPane marco = new StackPane(foto);
        marco.getStyleClass().add("foto-mapa");
        marco.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                mostrarFotos(titulo, carpeta);
            }
        });

        VBox zona = new VBox(8);
        zona.getChildren().addAll(etiqueta, marco);
        return zona;
    }

    // ventana con las fotos de un tipo de pista y las flechas para pasarlas
    private void mostrarFotos(String titulo, String carpetaTipo) {
        VBox contenido = Ventanas.contenido();
        Stage ventana = Ventanas.crear(contenido);
        contenido.getChildren().add(Ventanas.cabecera("Pistas " + titulo.toLowerCase(), "Mapa de pistas", ventana));

        String carpeta = "/images/Padelinho_pistas/" + carpetaTipo + "/";
        fotoActual = 0;

        ImageView foto = new ImageView(new Image(getClass().getResourceAsStream(carpeta + FOTOS[0])));
        foto.setFitWidth(392);
        foto.setPreserveRatio(true);

        // las flechas pasan a la foto anterior o a la siguiente (y de la última vuelven a la primera)
        Button anterior = Ventanas.boton("‹", "secundario");
        anterior.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                fotoActual = fotoActual - 1;
                if (fotoActual < 0) {
                    fotoActual = FOTOS.length - 1;
                }
                foto.setImage(new Image(getClass().getResourceAsStream(carpeta + FOTOS[fotoActual])));
            }
        });

        Button siguiente = Ventanas.boton("›", "secundario");
        siguiente.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                fotoActual = fotoActual + 1;
                if (fotoActual == FOTOS.length) {
                    fotoActual = 0;
                }
                foto.setImage(new Image(getClass().getResourceAsStream(carpeta + FOTOS[fotoActual])));
            }
        });

        contenido.getChildren().addAll(foto, Ventanas.filaBotones(anterior, siguiente));

        Button cerrar = Ventanas.boton("Cerrar", "principal");
        cerrar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ventana.close();
            }
        });
        contenido.getChildren().add(cerrar);

        ventana.showAndWait();
    }

    // leyenda encima de la tabla: qué significa cada color
    private void crearLeyenda() {
        HBox leyenda = new HBox(16);
        leyenda.setAlignment(Pos.CENTER_RIGHT);

        String[] textos = {"Disponible", "Ocupada", "Bloqueada"};
        String[] clases = {"celda-disponible", "celda-ocupada", "celda-mantenimiento"};

        for (int i = 0; i < textos.length; i++) {
            Label cuadrado = new Label();
            cuadrado.setPrefSize(14, 14);
            cuadrado.getStyleClass().addAll("celda", clases[i]);

            Label texto = new Label(textos[i]);
            texto.getStyleClass().add("leyenda-texto");

            HBox elemento = new HBox(6);
            elemento.setAlignment(Pos.CENTER_LEFT);
            elemento.getChildren().addAll(cuadrado, texto);
            leyenda.getChildren().add(elemento);
        }

        tablaHorario.getChildren().add(leyenda);
    }

    // primera fila de la tabla: un hueco encima de los nombres de las pistas y una columna por hora
    private void crearCabecera() {
        HBox fila = nuevaFila();
        Label hueco = new Label();
        hueco.setPrefWidth(ANCHO_NOMBRE);
        hueco.setMinWidth(ANCHO_NOMBRE);
        fila.getChildren().add(hueco);

        // una columna por cada hora en la que el club está abierto
        for (int hora = horario[0].getHour(); hora < horario[1].getHour(); hora++) {
            Label etiquetaHora = nuevaCelda(LocalTime.of(hora, 0).toString());
            etiquetaHora.getStyleClass().add("etiqueta-columna");
            fila.getChildren().add(etiquetaHora);
        }

        tablaHorario.getChildren().add(fila);
    }

    // fila de una pista: el nombre a la izquierda y su estado en cada hora
    private void crearFilaPista(Pista pista) {
        HBox fila = nuevaFila();
        Label nombre = new Label("Pista " + pista.getIdPista());
        nombre.setPrefWidth(ANCHO_NOMBRE);
        nombre.setMinWidth(ANCHO_NOMBRE);
        nombre.getStyleClass().add("etiqueta-columna");
        fila.getChildren().add(nombre);

        for (int hora = horario[0].getHour(); hora < horario[1].getHour(); hora++) {
            EstadoHora estado = calculadora.calcular(pista.getIdPista(), fechaActual, hora, reservas, mantenimientos);
            Label celda = nuevaCelda(textoCorto(estado));
            celda.getStyleClass().addAll("celda", "celda-pequena", claseDelEstado(estado));

            // las casillas libres que todavía no han pasado se pueden pulsar para reservar
            boolean yaHaPasado = fechaActual.atTime(hora, 0).isBefore(LocalDateTime.now());
            if (estado == EstadoHora.DISPONIBLE && !yaHaPasado) {
                int horaCasilla = hora;
                celda.getStyleClass().add("celda-reservable");
                celda.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        abrirReserva(pista.getIdPista(), horaCasilla);
                    }
                });
            }

            fila.getChildren().add(celda);
        }

        tablaHorario.getChildren().add(fila);
    }

    // fila vacía que se estira para que todas ocupen la misma altura
    private HBox nuevaFila() {
        HBox fila = new HBox(4);
        fila.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(fila, Priority.ALWAYS);
        return fila;
    }

    // celda que se estira para que todas las columnas tengan el mismo ancho
    private Label nuevaCelda(String texto) {
        Label celda = new Label(texto);
        celda.setAlignment(Pos.CENTER);
        celda.setPrefWidth(40);
        celda.setMinWidth(0);
        celda.setMaxWidth(Double.MAX_VALUE);
        celda.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(celda, Priority.ALWAYS);
        return celda;
    }

    // texto de las casillas de la tabla ("Bloqueada" no cabe entera)
    private String textoCorto(EstadoHora estado) {
        String texto = "Libre";

        if (estado == EstadoHora.OCUPADA) {
            texto = "Ocupada";
        } else if (estado == EstadoHora.MANTENIMIENTO) {
            texto = "Bloq.";
        }

        return texto;
    }

    // verde, rojo o amarillo (las mismas clases que ya usaba la tabla)
    private String claseDelEstado(EstadoHora estado) {
        String clase = "celda-disponible";

        if (estado == EstadoHora.OCUPADA) {
            clase = "celda-ocupada";
        } else if (estado == EstadoHora.MANTENIMIENTO) {
            clase = "celda-mantenimiento";
        }

        return clase;
    }

    // "miércoles, 3 de..." -> "Miércoles, 3 de..."
    private String primeraMayuscula(String texto) {
        String resultado = texto.substring(0, 1).toUpperCase() + texto.substring(1);
        return resultado;
    }
}
