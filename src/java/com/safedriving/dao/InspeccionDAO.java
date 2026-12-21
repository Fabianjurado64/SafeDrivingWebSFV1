package com.safedriving.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.safedriving.conexion.ConexionBD;

public class InspeccionDAO {

    public record VehiculoDisponible(int id, String placa) {}

    public List<VehiculoDisponible> listarVehiculos(int idEmpresa) throws SQLException {
        String sql = """
            SELECT id_vehiculo, placa
            FROM vehiculo
            WHERE id_empresa = ?
            ORDER BY placa
            """;

        List<VehiculoDisponible> vehiculos = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conn.prepareStatement(sql)) {
            consulta.setInt(1, idEmpresa);

            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    vehiculos.add(new VehiculoDisponible(
                        resultado.getInt("id_vehiculo"),
                        resultado.getString("placa")
                    ));
                }
            }
        }
        return vehiculos;
    }
    public boolean guardar(int idConductor, int idVehiculo, String[] estados,
                       String observaciones, byte[] firma) throws SQLException {
    String sql = """
        INSERT INTO inspeccion_preoperacional
            (id_vehiculo, id_conductor, frenos, llantas, luces,
             fluidos, equipo_carretera, observaciones, firma_png)
        SELECT v.id_vehiculo, u.id_usuario, ?, ?, ?, ?, ?, ?, ?
        FROM vehiculo v
        JOIN usuario u ON u.id_empresa = v.id_empresa
        WHERE v.id_vehiculo = ? AND u.id_usuario = ? AND u.rol = 'CONDUCTOR'
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        for (int i = 0; i < estados.length; i++) {
            consulta.setString(i + 1, estados[i]);
        }
        consulta.setString(6, observaciones);
        consulta.setBytes(7, firma);
        consulta.setInt(8, idVehiculo);
        consulta.setInt(9, idConductor);
        return consulta.executeUpdate() == 1;
    }
}
    public record FilaHistorial(
        int idInspeccion, String fecha, String placa, String conductor, String frenos,
        String llantas, String luces, String fluidos, String equipo,
        String observaciones) {}

public List<FilaHistorial> listarHistorial(int idEmpresa) throws SQLException {
    String sql = """
        SELECT i.id_inspeccion, i.fecha_hora, v.placa,
               CONCAT(u.nombre, ' ', u.apellido) AS conductor,
               i.frenos, i.llantas, i.luces, i.fluidos,
               i.equipo_carretera, i.observaciones
        FROM inspeccion_preoperacional i
        JOIN vehiculo v ON v.id_vehiculo = i.id_vehiculo
        JOIN usuario u ON u.id_usuario = i.id_conductor
        WHERE v.id_empresa = ? AND u.id_empresa = ?
        ORDER BY i.fecha_hora DESC, i.id_inspeccion DESC
        LIMIT 50
        """;

    List<FilaHistorial> historial = new ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);
        consulta.setInt(2, idEmpresa);

        try (ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                historial.add(new FilaHistorial(
                    resultado.getInt("id_inspeccion"),
                    resultado.getString("fecha_hora"),
                    resultado.getString("placa"),
                    resultado.getString("conductor"),
                    resultado.getString("frenos"),
                    resultado.getString("llantas"),
                    resultado.getString("luces"),
                    resultado.getString("fluidos"),
                    resultado.getString("equipo_carretera"),
                    resultado.getString("observaciones")
                ));
            }
        }
    }
    return historial;
}
public byte[] obtenerFirmaDeInspeccion(int idEmpresa, int idInspeccion)
        throws SQLException {
    String sql = """
        SELECT i.firma_png
        FROM inspeccion_preoperacional i
        JOIN vehiculo v ON v.id_vehiculo = i.id_vehiculo
        JOIN usuario u ON u.id_usuario = i.id_conductor
        WHERE i.id_inspeccion = ?
          AND v.id_empresa = ?
          AND u.id_empresa = ?
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idInspeccion);
        consulta.setInt(2, idEmpresa);
        consulta.setInt(3, idEmpresa);

        try (ResultSet resultado = consulta.executeQuery()) {
            return resultado.next() ? resultado.getBytes("firma_png") : null;
        }
    }
}
}