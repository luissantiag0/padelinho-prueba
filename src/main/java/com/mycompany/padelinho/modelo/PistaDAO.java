package com.mycompany.padelinho.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PistaDAO {

    public List<Pista> listar() throws SQLException {
        List<Pista> lista = new ArrayList<>();

        String consulta = "SELECT * FROM PISTA ORDER BY idPista";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pista pista = new Pista(
                        rs.getInt("idPista"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        rs.getBigDecimal("precioLaborable"),
                        rs.getBigDecimal("precioFinde")
                );

                lista.add(pista);
            }
        }

        return lista;
    }

    public int insertar(Pista pista) throws SQLException {
        int idGenerado = -1;

        String consulta = "INSERT INTO PISTA (tipo, estado, precioLaborable, precioFinde) VALUES (?, ?, ?, ?)";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(
                        consulta, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, pista.getTipo());
            ps.setString(2, pista.getEstado());
            ps.setBigDecimal(3, pista.getPrecioLaborable());
            ps.setBigDecimal(4, pista.getPrecioFinde());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) idGenerado = rs.getInt(1);
            }
        }

        return idGenerado;
    }

    public void actualizar(Pista pista) throws SQLException {
        String consulta = "UPDATE PISTA SET tipo = ?, precioLaborable = ?, precioFinde = ? WHERE idPista = ?";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setString(1, pista.getTipo());
            ps.setBigDecimal(2, pista.getPrecioLaborable());
            ps.setBigDecimal(3, pista.getPrecioFinde());
            ps.setInt(4, pista.getIdPista());

            ps.executeUpdate();
        }
    }

    // Da de baja la pista y cancela sus reservas futuras (las pasadas se quedan como estaban)
    public void darDeBaja(int idPista) throws SQLException {
        String cancelarReservas = "UPDATE RESERVA SET estado = 'cancelada', fechaCancelacion = NOW(), "
                + "motivoCancelacion = 'Pista dada de baja' "
                + "WHERE idPista = ? AND estado = 'confirmada' AND TIMESTAMP(fechaReserva, horaInicio) > NOW()";
        String baja = "UPDATE PISTA SET estado = 'baja' WHERE idPista = ? AND estado != 'baja'";

        try (Connection c = ConexionBD.conectar()) {

            // primero las reservas y luego la pista
            try (PreparedStatement ps = c.prepareStatement(cancelarReservas)) {
                ps.setInt(1, idPista);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(baja)) {
                ps.setInt(1, idPista);
                ps.executeUpdate();
            }
        }
    }

    // Cuenta las reservas confirmadas de la pista que todavía no han empezado
    // (para avisar antes de darla de baja)
    public int contarReservasFuturas(int idPista) throws SQLException {
        int total = 0;
        String consulta = "SELECT COUNT(*) FROM RESERVA WHERE idPista = ? AND estado = 'confirmada' "
                + "AND TIMESTAMP(fechaReserva, horaInicio) > NOW()";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setInt(1, idPista);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            }
        }

        return total;
    }

    public void activar(int idPista) throws SQLException {
        String consulta = "UPDATE PISTA SET estado = 'activa' WHERE idPista = ? AND estado != 'activa'";

        try (Connection c = ConexionBD.conectar();
                PreparedStatement ps = c.prepareStatement(consulta)) {

            ps.setInt(1, idPista);
            ps.executeUpdate();
        }
    }
}