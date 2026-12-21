package com.safedriving.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/CerrarSesion")
public class CerrarSesionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        if (sesion.getAttribute("tokenCerrarSesion") == null) {
            sesion.setAttribute("tokenCerrarSesion", UUID.randomUUID().toString());
        }

        request.getRequestDispatcher("/WEB-INF/cerrar-sesion.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        Object token = sesion.getAttribute("tokenCerrarSesion");
        if (token == null || !token.equals(request.getParameter("token"))) {
            response.sendError(403, "Vuelve a abrir la pantalla de cierre de sesión.");
            return;
        }

        sesion.invalidate();
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}