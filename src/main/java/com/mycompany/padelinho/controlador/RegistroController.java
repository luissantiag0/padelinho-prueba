package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Usuario;
import com.mycompany.padelinho.modelo.UsuarioDAO;
import com.mycompany.padelinho.util.Contrasenas;
import com.mycompany.padelinho.util.Navegador;
import com.mycompany.padelinho.util.Validacion;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegistroController {

    @FXML
    private TextField dni;

    @FXML
    private TextField nombre;

    @FXML
    private TextField apellido;

    @FXML
    private TextField telefono;

    @FXML
    private TextField email;

    @FXML
    private PasswordField contrasena;

    @FXML
    private PasswordField repetirContrasena;

    @FXML
    private Button botonRegistrarse;

    @FXML
    private javafx.scene.control.Hyperlink enlaceLogin;

    @FXML
    private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void registrarse() {
        // Cogemos los datos del formulario y quitamos espacios
        String dniTxt = dni.getText().trim().toUpperCase(Locale.ROOT);
        String nombreTxt = nombre.getText().trim().toUpperCase(Locale.ROOT);
        String apellidoTxt = apellido.getText().trim().toUpperCase(Locale.ROOT);
        String telefonoTxt = telefono.getText().trim();
        String emailTxt = email.getText().trim().toUpperCase(Locale.ROOT);

        String clave = contrasena.getText();
        String error = Validacion.datosUsuario(nombreTxt, apellidoTxt, telefonoTxt, emailTxt);
        if (!Validacion.dniValido(dniTxt)) error = "DNI inválido. Comprueba los 8 números y la letra";
        else if (error == null && !Contrasenas.valida(clave)) error = "La contraseña debe tener al menos 8 caracteres";
        else if (error == null && !clave.equals(repetirContrasena.getText())) error = "Las contraseñas no coinciden";

        if (error != null) mensaje.setText(error);
        else {
            Usuario usuario = new Usuario(dniTxt, nombreTxt, apellidoTxt, telefonoTxt,
                    emailTxt, clave, "cliente", "pendiente");
            Task<String> tarea = new Task<>() {
                @Override
                protected String call() throws SQLException {
                    String resultado = null;
                    if (usuarioDAO.existeEmail(emailTxt)) resultado = "Este correo ya está registrado";
                    else if (usuarioDAO.existeDni(dniTxt)) resultado = "Este DNI ya está registrado";
                    else usuarioDAO.registrar(usuario);

                    return resultado;
                }
            };
            botonRegistrarse.setDisable(true);
            enlaceLogin.setDisable(true);
            mensaje.setText("Registrando usuario...");
            tarea.setOnSucceeded(evento -> {
                botonRegistrarse.setDisable(false);
                enlaceLogin.setDisable(false);
                if (tarea.getValue() != null) mensaje.setText(tarea.getValue());
                else {
                    dni.clear();
                    nombre.clear();
                    apellido.clear();
                    telefono.clear();
                    email.clear();
                    contrasena.clear();
                    repetirContrasena.clear();
                    mensaje.setText("Cuenta registrada. Debes esperar la aprobación del administrador");
                }
            });
            tarea.setOnFailed(evento -> {
                botonRegistrarse.setDisable(false);
                enlaceLogin.setDisable(false);
                mensaje.setText("No se ha podido registrar. Comprueba la conexión, el DNI y el correo");
                tarea.getException().printStackTrace();
            });
            Thread hilo = new Thread(tarea);
            hilo.setDaemon(true);
            hilo.start();
        }
    }

    @FXML
    public void irALogin() {
        try {
            Navegador.ir(mensaje, "login.fxml");
        } catch (IOException e) {
            mensaje.setText("No se ha podido abrir el login");
            e.printStackTrace();
        }
    }
}
