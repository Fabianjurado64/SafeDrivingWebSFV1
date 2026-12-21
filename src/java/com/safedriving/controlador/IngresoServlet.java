package com.safedriving.controlador;

import com.safedriving.dao.UsuarioDAO;
import com.safedriving.dao.InspeccionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@WebServlet("/IngresoServlet")
public class IngresoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String correo = request.getParameter("correo");
        String clave = request.getParameter("clave");

        if (correo == null || correo.isBlank() || correo.length() > 100
                || clave == null || clave.isEmpty() || clave.length() > 256) {
            response.sendError(401, "Correo o contraseña incorrectos.");
            return;
        }

        try {
            UsuarioDAO.Cuenta cuenta = new UsuarioDAO().buscarParaIngreso(correo.trim());

            if (cuenta == null || !verificarClave(clave, cuenta.passwordHash())) {
                response.sendError(401, "Correo o contraseña incorrectos.");
                return;
            }

            HttpSession anterior = request.getSession(false);
            if (anterior != null) {
                anterior.invalidate();
            }

            HttpSession sesion = request.getSession();
            sesion.setAttribute("idUsuario", cuenta.idUsuario());
            sesion.setAttribute("idEmpresa", cuenta.idEmpresa());
            sesion.setAttribute("rol", cuenta.rol());

            response.sendRedirect(request.getContextPath() + "/IngresoServlet");
        } catch (SQLException | GeneralSecurityException e) {
            throw new ServletException("No se pudo completar el ingreso.", e);
        }
    }

    @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    HttpSession sesion = request.getSession(false);

    if (sesion == null || sesion.getAttribute("idUsuario") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html");
        return;
    }

    if ("ADMINISTRADOR".equals(sesion.getAttribute("rol"))) {
        response.sendRedirect(request.getContextPath() + "/panel.html");
        return;
    }

    if ("CONDUCTOR".equals(sesion.getAttribute("rol"))) {
    int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");

    try {
        request.setAttribute("vehiculos", new InspeccionDAO().listarVehiculos(idEmpresa));
    } catch (SQLException e) {
        throw new ServletException("No se pudieron consultar los vehículos.", e);
    }

    response.setHeader("Cache-Control", "no-store");
    request.getRequestDispatcher("/WEB-INF/conductor.jsp").forward(request, response);
    return;
}

    response.sendError(HttpServletResponse.SC_FORBIDDEN);
}

    private boolean verificarClave(String clave, String hashGuardado)
            throws GeneralSecurityException {
        if (!hashGuardado.matches("[0-9a-fA-F]{32}:[0-9a-fA-F]{64}")) {
            return false;
        }

        HexFormat hex = HexFormat.of();
        String[] partes = hashGuardado.split(":");
        byte[] sal = hex.parseHex(partes[0]);
        byte[] hashEsperado = hex.parseHex(partes[1]);

        PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(), sal, 600_000, 256);
        try {
            byte[] hashCalculado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } finally {
            especificacion.clearPassword();
        }
    }
}