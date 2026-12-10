package com.mycompany.padelinho;

import com.mycompany.padelinho.util.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Padelinho");
        Navegador.mostrarInicial(stage, "login.fxml", 1440, 1024);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
