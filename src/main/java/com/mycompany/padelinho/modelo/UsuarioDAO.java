package com.mycompany.padelinho.modelo;

import com.mycompany.padelinho.util.Contrasenas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String email, String contrasena) throws SQLException {
        Usuario usuario = null;
        String consulta = "SELECT * FROM USUARIO WHERE email = ? AND estadoUsu = 'activa'";
        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // en la base de datos está el hash, no la contraseña
                    String guardada = rs.getString("contrasena");

                    if (Contrasenas.comprobar(contrasena, guardada)) usuario = leerUsuario(rs);
                }
            }
        }
        return usuario;
    }

    // cuántos socios están esperando a que el admin los apruebe
    public int contarPendientes() throws SQLException {
        int total = 0;
        String consulta = "SELECT COUNT(*) FROM USUARIO WHERE estadoUsu = 'pendiente'";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }
        }

        return total;
    }

    public boolean existeEmail(String email) throws SQLException {
        return existeUsuario("SELECT 1 FROM USUARIO WHERE email = ?", email);
    }

    public boolean existeDni(String dni) throws SQLException {
        return existeUsuario("SELECT 1 FROM USUARIO WHERE dni = ?", dni);
    }

    private boolean existeUsuario(String consulta, String valor) throws SQLException {
        boolean existe;
        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                existe = rs.next();
            }
        }
        return existe;
    }

    public void registrar(Usuario usuario) throws SQLException {
        String consulta = "INSERT INTO USUARIO " + "(dni, nombre, apellido, telefono, email, contrasena, rol, estadoUsu) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, usuario.getDni());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getApellido());
            ps.setString(4, usuario.getTelefono());
            ps.setString(5, usuario.getEmail());
            ps.setString(6, Contrasenas.hashear(usuario.getContrasena()));
            ps.setString(7, usuario.getRol());
            ps.setString(8, usuario.getEstadoUsu());

            ps.executeUpdate();
        }
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();

        String consulta = "SELECT * FROM USUARIO ORDER BY apellido, nombre";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerUsuario(rs));
            }
        }

        return lista;
    }

    public void actualizar(Usuario usuario) throws SQLException {
        String consulta = "UPDATE USUARIO SET nombre = ?, apellido = ?, telefono = ?, " + "email = ? WHERE dni = ?";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getTelefono());
            ps.setString(4, usuario.getEmail());
            ps.setString(5, usuario.getDni());

            ps.executeUpdate();
        }
    }

    public void darDeBaja(String dni) throws SQLException {
        String consulta = "UPDATE USUARIO SET estadoUsu = 'baja' WHERE dni = ? AND estadoUsu != 'baja'";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, dni);
            ps.executeUpdate();
        }
    }

    public void aprobar(String dni) throws SQLException {
        String consulta = "UPDATE USUARIO SET estadoUsu = 'activa' WHERE dni = ? AND estadoUsu != 'activa'";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, dni);
            ps.executeUpdate();
        }
    }
    private Usuario leerUsuario(ResultSet rs) throws SQLException {
        // Las listas y la sesión no necesitan conservar la contraseña.
        Usuario usuario = new Usuario(rs.getString("dni"), rs.getString("nombre"),
                rs.getString("apellido"), rs.getString("telefono"),
                rs.getString("email"), "", rs.getString("rol"), rs.getString("estadoUsu"));
        return usuario;
    }
}
