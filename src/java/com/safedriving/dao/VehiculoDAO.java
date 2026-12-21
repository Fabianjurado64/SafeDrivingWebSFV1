package com.safedriving.dao;

import com.safedriving.conexion.ConexionBD;
import com.safedriving.modelo.Vehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    // 1. INSERTAR (Create) - Incluye el id_empresa para evitar errores de restricción
    public boolean insertarVehiculo(Vehiculo vehiculo) {
        String sql = "INSERT INTO vehiculo (placa, marca, modelo, id_empresa) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, vehiculo.getPlaca());
            pstmt.setString(2, vehiculo.getMarca());
            pstmt.setString(3, vehiculo.getModelo());
            pstmt.setInt(4, vehiculo.getIdEmpresa());
            
            pstmt.executeUpdate();
            System.out.println("¡Vehículo registrado con éxito!");
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error al insertar vehículo: " + e.getMessage());
            return false;
        }
    }

    // 2. CONSULTAR / LISTAR (Read) - Extrae los datos incluyendo el id_empresa
    public List<Vehiculo> listarVehiculos() {
        List<Vehiculo> listaVehiculos = new ArrayList<>();
        String sql = "SELECT id_vehiculo, placa, marca, modelo, id_empresa FROM vehiculo";

        try (Connection conn = ConexionBD.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vehiculo v = new Vehiculo();
                v.setId(rs.getInt("id_vehiculo"));
                v.setPlaca(rs.getString("placa"));
                v.setMarca(rs.getString("marca"));
                v.setModelo(rs.getString("modelo"));
                v.setIdEmpresa(rs.getInt("id_empresa"));
                listaVehiculos.add(v);
            }
            System.out.println("¡Vehículos consultados con éxito!");

        } catch (SQLException e) {
            System.err.println("Error al listar vehículos: " + e.getMessage());
        }

        return listaVehiculos;
    }

    // 3. ACTUALIZAR (Update)
    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        String sql = "UPDATE vehiculo SET marca = ?, modelo = ?, id_empresa = ? WHERE placa = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehiculo.getMarca());
            pstmt.setString(2, vehiculo.getModelo());
            pstmt.setInt(3, vehiculo.getIdEmpresa());
            pstmt.setString(4, vehiculo.getPlaca());

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Vehículo actualizado con éxito!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error al actualizar vehículo: " + e.getMessage());
        }
        return false;
    }

    // 4. ELIMINAR (Delete)
    public boolean eliminarVehiculo(String placa) {
        String sql = "DELETE FROM vehiculo WHERE placa = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, placa);
            int filasAfectadas = pstmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("¡Vehículo eliminado con éxito!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar vehículo: " + e.getMessage());
        }
        return false;
    }
    public java.util.List<Vehiculo> listarPorEmpresa(int idEmpresa) throws SQLException {
    String sql = """
        SELECT id_vehiculo, placa, marca, modelo, id_empresa
        FROM vehiculo
        WHERE id_empresa = ?
        ORDER BY placa
        """;

    java.util.List<Vehiculo> vehiculos = new java.util.ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);

        try (java.sql.ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                vehiculos.add(new Vehiculo(
                    resultado.getInt("id_vehiculo"),
                    resultado.getString("placa"),
                    resultado.getString("marca"),
                    resultado.getString("modelo"),
                    resultado.getInt("id_empresa")
                ));
            }
        }
    }
    return vehiculos;
}
    public record Mantenimiento(
        String fecha, String tipo, String descripcion,
        Integer kilometraje, java.math.BigDecimal costo) {}

public java.util.List<Mantenimiento> listarMantenimientosPorPlaca(
        int idEmpresa, String placa) throws SQLException {
    String sql = """
        SELECT m.fecha, m.tipo, m.descripcion, m.kilometraje, m.costo
        FROM mantenimiento m
        JOIN vehiculo v ON v.id_vehiculo = m.id_vehiculo
        WHERE v.id_empresa = ? AND v.placa = ?
        ORDER BY m.fecha DESC, m.id_mantenimiento DESC
        """;

    java.util.List<Mantenimiento> mantenimientos = new java.util.ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);
        consulta.setString(2, placa);

        try (java.sql.ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                mantenimientos.add(new Mantenimiento(
                    resultado.getString("fecha"),
                    resultado.getString("tipo"),
                    resultado.getString("descripcion"),
                    resultado.getObject("kilometraje", Integer.class),
                    resultado.getBigDecimal("costo")
                ));
            }
        }
    }

    return mantenimientos;
}
public boolean registrarMantenimiento(
        int idEmpresa, String placa, java.sql.Date fecha, String tipo,
        String descripcion, Integer kilometraje, java.math.BigDecimal costo)
        throws SQLException {
    String sql = """
        INSERT INTO mantenimiento
            (fecha, tipo, descripcion, kilometraje, costo, id_vehiculo)
        SELECT ?, ?, ?, ?, ?, v.id_vehiculo
        FROM vehiculo v
        WHERE v.id_empresa = ? AND v.placa = ?
        """;

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setDate(1, fecha);
        consulta.setString(2, tipo);
        consulta.setString(3, descripcion);
        consulta.setObject(4, kilometraje, java.sql.Types.INTEGER);
        consulta.setBigDecimal(5, costo);
        consulta.setInt(6, idEmpresa);
        consulta.setString(7, placa);
        return consulta.executeUpdate() == 1;
    }
}
public record TotalPorMarca(String marca, long total) {}

public java.util.List<TotalPorMarca> contarVehiculosPorMarca(int idEmpresa)
        throws SQLException {
    String sql = """
        SELECT marca, COUNT(*) AS total
        FROM vehiculo
        WHERE id_empresa = ?
        GROUP BY marca
        ORDER BY total DESC, marca
        """;

    java.util.List<TotalPorMarca> resultados = new java.util.ArrayList<>();

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement consulta = conn.prepareStatement(sql)) {
        consulta.setInt(1, idEmpresa);

        try (java.sql.ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                resultados.add(new TotalPorMarca(
                    filas.getString("marca"),
                    filas.getLong("total")
                ));
            }
        }
    }

    return resultados;
}
}