package com.safedriving.controlador;

import com.safedriving.dao.InspeccionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/HistorialInspecciones")
public class HistorialInspeccionesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");
        try {String firmaSolicitada = request.getParameter("firma");

if (firmaSolicitada != null) {
    int idInspeccion;
    try {
        idInspeccion = Integer.parseInt(firmaSolicitada);
    } catch (NumberFormatException e) {
        response.sendError(400, "El número de inspección no es válido.");
        return;
    }

    if (idInspeccion <= 0) {
        response.sendError(400, "El número de inspección no es válido.");
        return;
    }

    byte[] firma = new InspeccionDAO().obtenerFirmaDeInspeccion(idEmpresa, idInspeccion);

    if (firma == null || firma.length == 0) {
        response.sendError(404, "La firma no está disponible.");
        return;
    }

    response.setHeader("Cache-Control", "no-store");
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setContentType("image/png");
    response.setContentLength(firma.length);
    response.getOutputStream().write(firma);
    return;
}
            request.setAttribute("historial", new InspeccionDAO().listarHistorial(idEmpresa));
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el historial.", e);
        }

        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/historial.jsp").forward(request, response);
    }
}