package com.mycompany.padelinho.controlador;

import com.mycompany.padelinho.util.Avisos;
import com.mycompany.padelinho.util.Navegador;
import com.mycompany.padelinho.util.Sesion;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;

public class MenuController {

    @FXML
    protected Button btnUsuarios;

    @FXML
    protected Button btnPistas;

    @FXML
    protected Button btnReservas;

    protected void aplicarRol() {
        if (!Sesion.esAdmin()) {
            ocultar(btnUsuarios);
            ocultar(btnReservas);
            ocultar(btnPistas);
        }
    }

    private void ocultar(Node nodo) {
        if (nodo != null) {
            nodo.setVisible(false);
            nodo.setManaged(false);
        }
    }

    private void ir(ActionEvent event, String archivo) {
        try {
            Navegador.ir((Node) event.getSource(), archivo);
        } catch (IOException e) {
            Avisos.error("No se ha podido abrir la pantalla. " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void botonCalendario(ActionEvent event) {
        ir(event, "calendario.fxml");
    }

    @FXML
    public void botonHistorial(ActionEvent event) {
        ir(event, "historial.fxml");
    }

    @FXML
    public void botonUsuario(ActionEvent event) {
        ir(event, "usuarios.fxml");
    }

    @FXML
    public void botonReservas(ActionEvent event) {
        ir(event, "reservas.fxml");
    }

    @FXML
    public void botonPistas(ActionEvent event) {
        ir(event, "pistas.fxml");
    }

    @FXML
    public void botonCerrarSesion(ActionEvent event) {
        Sesion.cerrar();
        ir(event, "login.fxml");
    }
}
