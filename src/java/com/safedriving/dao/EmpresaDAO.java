package com.safedriving.dao;

import com.safedriving.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmpresaDAO {

    public record DatosEmpresa(String nombre, String nit) {}

    public DatosEmpresa buscarPorId(int idEmpresa) throws SQLException {
        String sql = "SELECT nombre, nit FROM empresa WHERE id_empresa = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conn.prepareStatement(sql)) {
            consulta.setInt(1, idEmpresa);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return new DatosEmpresa(
                        resultado.getString("nombre"),
                        resultado.getString("nit")
                    );
                }
                return null;
            }
        }
    }

    public boolean actualizar(int idEmpresa, String nombre, String nit)
            throws SQLException {
        String sql = "UPDATE empresa SET nombre = ?, nit = ? WHERE id_empresa = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conn.prepareStatement(sql)) {
            consulta.setString(1, nombre);
            consulta.setString(2, nit);
            consulta.setInt(3, idEmpresa);
            return consulta.executeUpdate() == 1;
        }
    }
}