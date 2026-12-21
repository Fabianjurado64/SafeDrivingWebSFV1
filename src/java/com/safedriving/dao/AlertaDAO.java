package com.safedriving.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.safedriving.conexion.ConexionBD;

public class AlertaDAO {

    public record Vencimiento(
        String tipo, String titular, String fecha, int dias,
        Integer idDocumento, Integer idConductor) {

    public String claveAviso() {
        if (idDocumento != null) {
            return "documento:" + idDocumento + ":" + fecha;
        }
        return "licencia:" + idConductor + ":" + fecha;
    }
}

public List<Vencimiento> listarVencimientos(int idEmpresa) throws SQLException {
    String sql = """
        SELECT tipo, titular, fecha, DATEDIFF(fecha, CURDATE()) AS dias,
               id_documento, id_conductor
        FROM (
            SELECT t.nombre AS tipo, v.placa AS titular,
                   d.fecha_vencimiento AS fecha,
                   d.id_documento, NULL AS id_conductor
            FROM documentolegal d
            JOIN tipodocumento t ON t.id_tipo_documento = d.id_tipo_documento
            JOIN vehiculo v ON v.id_vehiculo = d.id_vehiculo
            WHERE v.id_empresa = ?
              AND t.nombre IN ('SOAT', 'Tecnomecánica')
              AND NOT EXISTS (
                  SELECT 1
                  FROM documentolegal otro
                  WHERE otro.id_vehiculo = d.id_vehiculo
                    AND otro.id_tipo_documento = d.id_tipo_documento
                    AND (otro.fecha_expedicion > d.fecha_expedicion
                         OR (otro.fecha_expedicion = d.fecha_expedicion
                             AND otro.id_documento > d.id_documento))
              )
            UNION ALL
            SELECT 'Licencia de conducción', CONCAT(u.nombre, ' ', u.apellido),
                   u.fecha_vencimiento_licencia, NULL, u.id_usuario
            FROM usuario u
            WHERE u.id_empresa = ?
              AND u.rol = 'CONDUCTOR'
              AND u.fecha_vencimiento_licencia IS NOT NULL
        ) AS documentos
        ORDER BY fecha, tipo, titular
        """;

    List<Vencimiento> vencimientos = new ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);
        consulta.setInt(2, idEmpresa);

        try (ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                vencimientos.add(new Vencimiento(
                    resultado.getString("tipo"),
                    resultado.getString("titular"),
                    resultado.getString("fecha"),
                    resultado.getInt("dias"),
                    resultado.getObject("id_documento", Integer.class),
                    resultado.getObject("id_conductor", Integer.class)
                ));
            }
        }
    }
    return vencimientos;
}
    
    public boolean guardarDocumento(int idEmpresa, int idVehiculo, int idTipo,
                                String numero, java.sql.Date expedicion,
                                java.sql.Date vencimiento) throws SQLException {
    String sql = """
        INSERT INTO documentolegal
            (numero_documento, fecha_expedicion, fecha_vencimiento,
             estado, id_tipo_documento, id_vehiculo)
        SELECT ?, ?, ?,
               CASE
                   WHEN DATEDIFF(?, CURDATE()) < 0 THEN 'Vencido'
                   WHEN DATEDIFF(?, CURDATE()) <= 30 THEN 'Próximo a vencer'
                   ELSE 'Vigente'
               END,
               t.id_tipo_documento, v.id_vehiculo
        FROM vehiculo v
        JOIN tipodocumento t ON t.id_tipo_documento = ?
        WHERE v.id_vehiculo = ?
          AND v.id_empresa = ?
          AND t.nombre IN ('SOAT', 'Tecnomecánica')
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setString(1, numero);
        consulta.setDate(2, expedicion);
        consulta.setDate(3, vencimiento);
        consulta.setDate(4, vencimiento);
        consulta.setDate(5, vencimiento);
        consulta.setInt(6, idTipo);
        consulta.setInt(7, idVehiculo);
        consulta.setInt(8, idEmpresa);
        return consulta.executeUpdate() == 1;
    }
}
    public void marcarRevisada(int idAdministrador, Vencimiento aviso)
        throws SQLException {
    String sql = """
        INSERT INTO notificacion
            (asunto, mensaje, fecha_envio, estado,
             id_documento, id_usuario, id_conductor, fecha_vencimiento_aviso)
        VALUES (?, ?, CURRENT_TIMESTAMP, 'REVISADA', ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE estado = 'REVISADA'
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setString(1, "Vencimiento de " + aviso.tipo());
        consulta.setString(2, "Fecha de vencimiento: " + aviso.fecha());
        consulta.setObject(3, aviso.idDocumento(), java.sql.Types.INTEGER);
        consulta.setInt(4, idAdministrador);
        consulta.setObject(5, aviso.idConductor(), java.sql.Types.INTEGER);
        consulta.setDate(6, java.sql.Date.valueOf(aviso.fecha()));
        consulta.executeUpdate();
    }
}
    public java.util.Set<String> listarAvisosRevisados(int idAdministrador)
        throws SQLException {
    String sql = """
        SELECT CONCAT(
            CASE WHEN id_documento IS NOT NULL
                 THEN CONCAT('documento:', id_documento)
                 ELSE CONCAT('licencia:', id_conductor)
            END,
            ':', fecha_vencimiento_aviso
        ) AS clave
        FROM notificacion
        WHERE id_usuario = ?
          AND estado = 'REVISADA'
          AND fecha_vencimiento_aviso IS NOT NULL
          AND (id_documento IS NOT NULL OR id_conductor IS NOT NULL)
        """;

    java.util.Set<String> revisados = new java.util.HashSet<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idAdministrador);

        try (ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                revisados.add(resultado.getString("clave"));
            }
        }
    }
    return revisados;
}
}