package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Usuario;
import com.mycompany.padelinho.modelo.UsuarioDAO;
import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Sesion;
import com.mycompany.padelinho.util.Validacion;
import com.mycompany.padelinho.util.Ventanas;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class UsuariosController extends MenuController {

    @FXML
    private VBox filasUsuarios;

    @FXML
    private TextField buscadorUsuarios;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private List<Usuario> usuarios = List.of();

    @FXML
    public void initialize() {
        if (!Sesion.esAdmin()) throw new IllegalStateException("Acceso solo para administradores.");
        aplicarRol();
        buscadorUsuarios.textProperty().addListener((observable, anterior, actual) -> filtrarUsuarios());
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        try {
            usuarios = usuarioDAO.listar();
            filtrarUsuarios();
        } catch (SQLException e) {
            System.out.println("Error al cargar usuarios: " + e.getMessage());
            Avisos.error("No se ha podido completar la operación. Comprueba la conexión.");
        }
    }

    private void filtrarUsuarios() {
        String consulta = buscadorUsuarios.getText().strip().toLowerCase(Locale.ROOT);
        filasUsuarios.getChildren().clear();

        for (Usuario usuario : usuarios) {
            String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();
            if (nombreCompleto.toLowerCase(Locale.ROOT).contains(consulta) || usuario.getDni().toLowerCase(Locale.ROOT).contains(consulta)) crearFila(usuario);
        }
    }

    private void editarUsuario(Usuario usuario) {

        VBox contenido = Ventanas.contenido();
        contenido.getStyleClass().add("editar-usuario");
        Stage ventana = Ventanas.crear(contenido);
        ventana.setTitle("Editar usuario");
        ventana.setResizable(false);

        TextField nombre = new TextField(usuario.getNombre());
        TextField apellido = new TextField(usuario.getApellido());
        TextField email = new TextField(usuario.getEmail());
        TextField telefono = new TextField(usuario.getTelefono());

        Label etiquetaDni = new Label("DNI");
        etiquetaDni.getStyleClass().addAll("dialogo-etiqueta", "editar-usuario-dni-etiqueta");
        Label valorDni = new Label(usuario.getDni());
        valorDni.getStyleClass().add("editar-usuario-dni");
        VBox dni = new VBox(8, etiquetaDni, valorDni);

        VBox campoNombre = Ventanas.campo("Nombre", nombre);
        VBox campoApellido = Ventanas.campo("Apellido", apellido);
        HBox nombreCompleto = new HBox(12, campoNombre, campoApellido);
        HBox.setHgrow(campoNombre, Priority.ALWAYS);
        HBox.setHgrow(campoApellido, Priority.ALWAYS);

        VBox formulario = new VBox(16, dni, nombreCompleto,
                Ventanas.campo("Teléfono", telefono), Ventanas.campo("Email", email));

        Button cancelar = Ventanas.boton("Cancelar", "secundario");
        cancelar.setCancelButton(true);
        cancelar.setOnAction(evento -> ventana.close());

        Button botonGuardar = Ventanas.boton("Guardar", "principal");
        botonGuardar.setDefaultButton(true);

        contenido.getChildren().addAll(
                Ventanas.cabecera("Editar usuario", "Gestión de usuarios", ventana),
                formulario, Ventanas.filaBotones(cancelar, botonGuardar));

        botonGuardar.setOnAction(evento -> {
            String nombreTxt = nombre.getText().trim().toUpperCase(Locale.ROOT);
            String apellidoTxt = apellido.getText().trim().toUpperCase(Locale.ROOT);
            String emailTxt = email.getText().trim().toUpperCase(Locale.ROOT);

            // el teléfono puede venir vacío de la base de datos
            String telefonoTxt = telefono.getText() == null ? "" : telefono.getText().trim();

            String error = Validacion.datosUsuario(nombreTxt, apellidoTxt, telefonoTxt, emailTxt);

            try {
                if (error == null && !emailTxt.equalsIgnoreCase(usuario.getEmail()) && usuarioDAO.existeEmail(emailTxt)) error = "Este correo ya está registrado";

                if (error != null) Avisos.error(error);
                else {
                    // Creamos una copia: si falla MySQL, el usuario original no cambia.
                    Usuario modificado = new Usuario(usuario.getDni(), nombreTxt, apellidoTxt,
                            telefonoTxt, emailTxt, "", usuario.getRol(), usuario.getEstadoUsu());
                    usuarioDAO.actualizar(modificado);
                    ventana.close();
                    cargarUsuarios();
                }
            } catch (SQLException e) {
                Avisos.error("No se ha podido guardar el usuario. Comprueba la conexión y el correo.");
                e.printStackTrace();
            }
        });

        ventana.showAndWait();
    }

    private void crearFila(Usuario usuario) {
        HBox fila = new HBox(15);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setPrefHeight(80);
        fila.setMinHeight(80);
        fila.getStyleClass().add("fila");

        Label nombre = celda(usuario.getNombre() + " " + usuario.getApellido(), 180);
        Label dni = celda(usuario.getDni(), 120);
        Label telefono = celda(usuario.getTelefono(), 100);
        Label estado = new Label();
        estado.getStyleClass().add("estado");
        estado.setPrefWidth(100);

        String estadoUsuario = usuario.getEstadoUsu();
        if (estadoUsuario.equals("activa")) {
            estado.setText("Activa");
            estado.getStyleClass().add("estado-activa");
        } else if (estadoUsuario.equals("pendiente")) {
            estado.setText("Pendiente");
            estado.getStyleClass().add("estado-pendiente");
        } else if (estadoUsuario.equals("baja")) {
            estado.setText("Baja");
            estado.getStyleClass().add("estado-baja");
        }

        fila.getChildren().addAll(nombre, dni, telefono, estado);

        Button editar = new Button("Editar");
        editar.getStyleClass().addAll("boton-accion", "boton-editar");
        editar.setPrefWidth(80);
        HBox.setMargin(editar, new Insets(0, 0, 0, 20));
        editar.setOnAction(evento -> editarUsuario(usuario));
        fila.getChildren().add(editar);

        if (estadoUsuario.equals("pendiente") || estadoUsuario.equals("baja")) {
            Button aprobar = new Button("Aprobar");
            aprobar.getStyleClass().addAll("boton-accion", "boton-aprobar");

            aprobar.setOnAction(evento -> {
                try {
                    usuarioDAO.aprobar(usuario.getDni());
                    cargarUsuarios();
                } catch (SQLException e) {
                    System.out.println("Error al aprobar usuario: " + e.getMessage());
                    Avisos.error("No se ha podido completar la operación. Comprueba la conexión.");
                }
            });

            fila.getChildren().add(aprobar);
        }

        if (estadoUsuario.equals("activa") || estadoUsuario.equals("pendiente")) {
            Button baja = new Button("Dar de baja");
            baja.getStyleClass().addAll("boton-accion", "boton-baja");

            // el admin no se puede dar de baja a sí mismo
            baja.setDisable(usuario.getDni().equals(Sesion.getUsuario().getDni()));

            baja.setOnAction(evento -> {
                // solo se da de baja si el admin confirma
                if (Avisos.confirmar("¿Quieres dar de baja a " + usuario.getNombre() + " " + usuario.getApellido() + "?", "No podrá iniciar sesión hasta que lo vuelvas a aprobar.", "Dar de baja")) {
                    try {
                        usuarioDAO.darDeBaja(usuario.getDni());
                        cargarUsuarios();
                    } catch (SQLException e) {
                        System.out.println("Error al dar de baja: " + e.getMessage());
                        Avisos.error("No se ha podido completar la operación. Comprueba la conexión.");
                    }
                }
            });

            fila.getChildren().add(baja);
        }

        filasUsuarios.getChildren().add(fila);
    }

    private Label celda(String texto, int ancho) {
        Label etiqueta = new Label(texto);
        etiqueta.setPrefWidth(ancho);
        etiqueta.getStyleClass().add("texto-fila");
        return etiqueta;
    }
}
