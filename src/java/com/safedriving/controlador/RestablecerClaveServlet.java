package com.safedriving.controlador;

import com.safedriving.dao.UsuarioDAO;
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
import java.util.UUID;

@WebServlet("/RestablecerClave")
public class RestablecerClaveServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");

        String token = request.getParameter("token");

        if (token != null) {
            if (!token.matches("[0-9a-f]{64}")) {
                response.sendError(400, "El enlace de recuperación no es válido.");
                return;
            }

            HttpSession sesion = request.getSession();
            try {
                sesion.setAttribute("hashRecuperacion", hashToken(token));
            } catch (GeneralSecurityException e) {
                throw new ServletException("No se pudo abrir el enlace de recuperación.", e);
            }

            sesion.setAttribute("tokenFormularioRecuperacion", UUID.randomUUID().toString());
            response.sendRedirect(request.getContextPath() + "/RestablecerClave");
            return;
        }

        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("hashRecuperacion") == null) {
            response.sendError(400, "Abre el enlace de recuperación que recibiste.");
            return;
        }

        request.setAttribute("tokenFormulario",
                sesion.getAttribute("tokenFormularioRecuperacion"));
        request.getRequestDispatcher("/WEB-INF/restablecer-clave.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");

        HttpSession sesion = request.getSession(false);
        if (sesion == null
                || !(sesion.getAttribute("hashRecuperacion") instanceof byte[] hash)
                || sesion.getAttribute("tokenFormularioRecuperacion") == null
                || !sesion.getAttribute("tokenFormularioRecuperacion")
                        .equals(request.getParameter("tokenFormulario"))) {
            response.sendError(403, "Vuelve a abrir el enlace de recuperación.");
            return;
        }

        String clave = request.getParameter("clave");
        String confirmacion = request.getParameter("confirmacion");

        if (clave == null || clave.isBlank() || clave.length() < 12 || clave.length() > 256) {
            response.sendError(400, "La contraseña debe tener entre 12 y 256 caracteres.");
            return;
        }

        if (!clave.equals(confirmacion)) {
            response.sendError(400, "Las contraseñas no coinciden.");
            return;
        }

        try {
            boolean cambiada = new UsuarioDAO().restablecerClave(hash, Claves.generarHash(clave));
            if (!cambiada) {
                response.sendError(400, "El enlace venció, ya se usó o no es válido.");
                return;
            }
        } catch (SQLException | GeneralSecurityException e) {
            throw new ServletException("No se pudo restablecer la contraseña.", e);
        }

        sesion.invalidate();
        response.sendRedirect(request.getContextPath() + "/login.html?clave=cambiada");
    }

    static byte[] hashToken(String token) throws GeneralSecurityException {
        return MessageDigest.getInstance("SHA-256").digest(HexFormat.of().parseHex(token));
    }
}