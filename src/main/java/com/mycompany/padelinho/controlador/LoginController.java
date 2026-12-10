package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.modelo.Usuario;
import com.mycompany.padelinho.modelo.UsuarioDAO;
import com.mycompany.padelinho.util.Navegador;
import com.mycompany.padelinho.util.Sesion;
import com.mycompany.padelinho.util.Validacion;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LoginController {

    @FXML
    private TextField email;

    @FXML
    private PasswordField contrasena;

    @FXML
    private TextField txtContrasenaVisible;

    @FXML
    private ImageView imgOjo;

    @FXML
    private Label mensaje;

    @FXML
    private Hyperlink enlaceRegistro;

    @FXML
    private Button botonLogin;

    private Image ojoCerrado;
    private Image ojoAbierto;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void initialize() {
        // Unimos el texto de la contraseña visible con la contraseña real
        txtContrasenaVisible.textProperty().bindBidirectional(contrasena.textProperty());

        ojoCerrado = imgOjo.getImage();
        ojoAbierto = new Image(getClass().getResourceAsStream("/images/ver.png"));
    }

    @FXML
    private void alternarContrasena() {
        boolean ver = !txtContrasenaVisible.isVisible();

        txtContrasenaVisible.setVisible(ver);
        contrasena.setVisible(!ver);

        imgOjo.setImage(ver ? ojoAbierto : ojoCerrado);
    }

    @FXML
    public void iniciarSesion() {
        String correo = email.getText().trim().toUpperCase(Locale.ROOT);
        String clave = contrasena.getText();

        // Si falta algo, avisamos
        if (correo.isEmpty() || clave.isEmpty()) mensaje.setText("Rellena correo y contraseña");
        else if (!Validacion.emailValido(correo)) mensaje.setText("Correo electrónico inválido");
        else {
            Task<Usuario> tarea = new Task<>() {
                @Override
                protected Usuario call() throws SQLException {
                    return usuarioDAO.autenticar(correo, clave);
                }
            };
            botonLogin.setDisable(true);
            enlaceRegistro.setDisable(true);
            mensaje.setText("Comprobando cuenta...");
            tarea.setOnSucceeded(evento -> {
                botonLogin.setDisable(false);
                enlaceRegistro.setDisable(false);
                Usuario usuario = tarea.getValue();
                if (usuario == null) mensaje.setText("Credenciales incorrectas o cuenta pendiente de aprobación o de baja");
                else {
                    try {
                        Sesion.iniciar(usuario);
                        Navegador.ir(email, "calendario.fxml");
                    } catch (IOException e) {
                        Sesion.cerrar();
                        mensaje.setText("No se ha podido abrir el calendario");
                        e.printStackTrace();
                    }
                }
            });
            tarea.setOnFailed(evento -> {
                botonLogin.setDisable(false);
                enlaceRegistro.setDisable(false);
                mensaje.setText("No se ha podido iniciar sesión. Comprueba la conexión");
                tarea.getException().printStackTrace();
            });
            Thread hilo = new Thread(tarea);
            hilo.setDaemon(true);
            hilo.start();
        }
    }

    @FXML
    public void irARegistro() {
        try {
            Navegador.ir(enlaceRegistro, "registro.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            mensaje.setText("Error al abrir el registro: " + e.getMessage());
        }
    }
}
