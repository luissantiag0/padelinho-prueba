package com.mycompany.padelinho.modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    public static Connection conectar() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/padelinho?connectTimeout=5000&socketTimeout=10000";
        String usuario = "phpmyadmin";
        String contrasena = "LaP1n3d4Badalona@";

        Connection conexion = DriverManager.getConnection(url, usuario, contrasena);
        return conexion;
    }
}
