package com.safedriving.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.safedriving.conexion.ConexionBD;

public class UsuarioDAO {

    public record Cuenta(int idUsuario, int idEmpresa, String rol, String passwordHash) {}

    public Cuenta buscarParaIngreso(String correo) throws SQLException {
        String sql = """
            SELECT id_usuario, id_empresa, rol, password_hash
            FROM usuario
            WHERE correo = ?
              AND rol IS NOT NULL
              AND password_hash IS NOT NULL
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conn.prepareStatement(sql)) {
            consulta.setString(1, correo);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return new Cuenta(
                        resultado.getInt("id_usuario"),
                        resultado.getInt("id_empresa"),
                        resultado.getString("rol"),
                        resultado.getString("password_hash")
                    );
                }
                return null;
            }
        }
    }
    public record Conductor(
        String nombre, String correo, String telefono, String vencimientoLicencia) {}

public java.util.List<Conductor> listarConductoresPorEmpresa(int idEmpresa)
        throws SQLException {
    String sql = """
        SELECT CONCAT(nombre, ' ', apellido) AS nombre_completo,
               correo, telefono, fecha_vencimiento_licencia
        FROM usuario
        WHERE id_empresa = ?
          AND rol = 'CONDUCTOR'
        ORDER BY apellido, nombre
        """;

    java.util.List<Conductor> conductores = new java.util.ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);

        try (ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                conductores.add(new Conductor(
                    resultado.getString("nombre_completo"),
                    resultado.getString("correo"),
                    resultado.getString("telefono"),
                    resultado.getString("fecha_vencimiento_licencia")
                ));
            }
        }
    }
    return conductores;
}
public boolean registrarConductor(
        int idEmpresa, String nombre, String apellido, String correo,
        String telefono, java.sql.Date vencimientoLicencia, String hash)
        throws SQLException {
    String sql = """
        INSERT INTO usuario
            (nombre, apellido, cargo, correo, telefono,
             fecha_vencimiento_licencia, id_empresa, rol, password_hash)
        VALUES (?, ?, 'Conductor', ?, ?, ?, ?, 'CONDUCTOR', ?)
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setString(1, nombre);
        consulta.setString(2, apellido);
        consulta.setString(3, correo);
        consulta.setString(4, telefono);
        consulta.setDate(5, vencimientoLicencia);
        consulta.setInt(6, idEmpresa);
        consulta.setString(7, hash);

        return consulta.executeUpdate() == 1;
    }
}
public String crearSolicitudRecuperacion(String correo, byte[] tokenHash)
        throws SQLException {
    String buscarCuenta = """
        SELECT id_usuario, correo
        FROM usuario
        WHERE correo = ?
          AND rol IS NOT NULL
          AND password_hash IS NOT NULL
        FOR UPDATE
        """;

    String buscarReciente = """
        SELECT 1
        FROM recuperacion_clave
        WHERE id_usuario = ?
          AND creado_en > CURRENT_TIMESTAMP - INTERVAL 1 MINUTE
        LIMIT 1
        """;

    String guardarSolicitud = """
        INSERT INTO recuperacion_clave (token_hash, id_usuario, vence_en)
        VALUES (?, ?, CURRENT_TIMESTAMP + INTERVAL 30 MINUTE)
        """;

    try (Connection conn = ConexionBD.obtenerConexion()) {
        conn.setAutoCommit(false);

        try {
            int idUsuario;
            String correoRegistrado;

            try (PreparedStatement consulta = conn.prepareStatement(buscarCuenta)) {
                consulta.setString(1, correo);

                try (ResultSet resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        conn.commit();
                        return null;
                    }
                    idUsuario = resultado.getInt("id_usuario");
                    correoRegistrado = resultado.getString("correo");
                }
            }

            try (PreparedStatement consulta = conn.prepareStatement(buscarReciente)) {
                consulta.setInt(1, idUsuario);

                try (ResultSet resultado = consulta.executeQuery()) {
                    if (resultado.next()) {
                        conn.commit();
                        return null;
                    }
                }
            }

            try (PreparedStatement consulta = conn.prepareStatement(guardarSolicitud)) {
                consulta.setBytes(1, tokenHash);
                consulta.setInt(2, idUsuario);
                consulta.executeUpdate();
            }

            conn.commit();
            return correoRegistrado;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }
}
public boolean restablecerClave(byte[] tokenHash, String nuevoHash)
        throws SQLException {
    String buscarSolicitud = """
        SELECT id_usuario
        FROM recuperacion_clave
        WHERE token_hash = ?
          AND usado_en IS NULL
          AND vence_en > CURRENT_TIMESTAMP
        """;

    String bloquearCuenta = """
        SELECT id_usuario
        FROM usuario
        WHERE id_usuario = ?
          AND rol IS NOT NULL
          AND password_hash IS NOT NULL
        FOR UPDATE
        """;

    String usarEnlace = """
        UPDATE recuperacion_clave
        SET usado_en = CURRENT_TIMESTAMP
        WHERE token_hash = ?
          AND id_usuario = ?
          AND usado_en IS NULL
          AND vence_en > CURRENT_TIMESTAMP
        """;

    try (Connection conn = ConexionBD.obtenerConexion()) {
        conn.setAutoCommit(false);

        try {
            int idUsuario;

            try (PreparedStatement consulta = conn.prepareStatement(buscarSolicitud)) {
                consulta.setBytes(1, tokenHash);
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        conn.rollback();
                        return false;
                    }
                    idUsuario = resultado.getInt("id_usuario");
                }
            }

            try (PreparedStatement consulta = conn.prepareStatement(bloquearCuenta)) {
                consulta.setInt(1, idUsuario);
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement consulta = conn.prepareStatement(usarEnlace)) {
                consulta.setBytes(1, tokenHash);
                consulta.setInt(2, idUsuario);
                if (consulta.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement consulta = conn.prepareStatement(
                    "UPDATE usuario SET password_hash = ? WHERE id_usuario = ?")) {
                consulta.setString(1, nuevoHash);
                consulta.setInt(2, idUsuario);
                consulta.executeUpdate();
            }

            try (PreparedStatement consulta = conn.prepareStatement("""
                    UPDATE recuperacion_clave
                    SET usado_en = CURRENT_TIMESTAMP
                    WHERE id_usuario = ? AND usado_en IS NULL
                    """)) {
                consulta.setInt(1, idUsuario);
                consulta.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }
}
public boolean actualizarVencimientoLicencia(
        int idEmpresa, String correo, java.sql.Date vencimiento)
        throws SQLException {
    String sql = """
        UPDATE usuario
        SET fecha_vencimiento_licencia = ?
        WHERE id_empresa = ?
          AND correo = ?
          AND rol = 'CONDUCTOR'
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setDate(1, vencimiento);
        consulta.setInt(2, idEmpresa);
        consulta.setString(3, correo);
        return consulta.executeUpdate() == 1;
    }
}
}
