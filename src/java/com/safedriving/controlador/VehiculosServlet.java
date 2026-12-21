package com.safedriving.controlador;

import com.safedriving.dao.VehiculoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/Vehiculos")
public class VehiculosServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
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
        try {String placa = request.getParameter("mantenimiento");

if (placa != null) {
    placa = placa.trim();

    if (placa.isEmpty() || placa.length() > 10) {
        response.sendError(400, "La placa no es válida.");
        return;
    }
if (sesion.getAttribute("tokenMantenimiento") == null) {
    sesion.setAttribute("tokenMantenimiento", java.util.UUID.randomUUID().toString());
}
    request.setAttribute("placaMantenimiento", placa);
    request.setAttribute("mantenimientos",
            new VehiculoDAO().listarMantenimientosPorPlaca(idEmpresa, placa));

    response.setHeader("Cache-Control", "no-store");
    request.getRequestDispatcher("/WEB-INF/mantenimientos.jsp").forward(request, response);
    return;
}
            var vehiculos = new VehiculoDAO().listarPorEmpresa(idEmpresa);

if ("1".equals(request.getParameter("resumen"))) {
    response.setHeader("Cache-Control", "no-store");
    response.setContentType("application/json;charset=UTF-8");
    response.getWriter().print("{\"total\":" + vehiculos.size() + "}");
    return;
}

request.setAttribute("vehiculos", vehiculos);
        } catch (SQLException e) {
            throw new ServletException("No se pudieron consultar los vehículos.", e);
        }

        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/vehiculos.jsp").forward(request, response);
    }
    @Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException {
    request.setCharacterEncoding("UTF-8");
    HttpSession sesion = request.getSession(false);

    if (sesion == null || sesion.getAttribute("idUsuario") == null) {
        response.sendRedirect(request.getContextPath() + "/login.html");
        return;
    }

    Object token = sesion.getAttribute("tokenMantenimiento");
    if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))
            || token == null || !token.equals(request.getParameter("token"))) {
        response.sendError(403);
        return;
    }

    String placa = java.util.Objects.toString(request.getParameter("placa"), "").trim();
    String tipo = java.util.Objects.toString(request.getParameter("tipo"), "").trim();
    String descripcion = java.util.Objects.toString(request.getParameter("descripcion"), "").trim();
    String km = java.util.Objects.toString(request.getParameter("kilometraje"), "").trim();
    String valor = java.util.Objects.toString(request.getParameter("costo"), "")
            .trim().replace(',', '.');

    if (placa.isEmpty() || placa.length() > 10) {
    response.sendError(400, "El formulario no envió una placa válida.");
    return;
}
if (tipo.isEmpty() || tipo.length() > 50) {
    response.sendError(400, "El tipo de mantenimiento es obligatorio y admite hasta 50 caracteres.");
    return;
}
if (descripcion.length() > 255) {
    response.sendError(400, "La descripción admite hasta 255 caracteres.");
    return;
}
if (!valor.isEmpty() && !valor.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
    response.sendError(400, "El costo debe ser un número con hasta dos decimales.");
    return;
}

    java.time.LocalDate fecha;
    Integer kilometraje;
    try {
        fecha = java.time.LocalDate.parse(
                java.util.Objects.toString(request.getParameter("fecha"), ""));
        kilometraje = km.isEmpty() ? null : Integer.valueOf(km);
    } catch (java.time.format.DateTimeParseException | NumberFormatException e) {
        response.sendError(400, "Ingresa una fecha y un kilometraje válidos.");
        return;
    }

    if (fecha.getYear() < 1000 || fecha.getYear() > 9999
            || (kilometraje != null && kilometraje < 0)) {
        response.sendError(400, "Revisa la fecha y el kilometraje.");
        return;
    }

    java.math.BigDecimal costo = valor.isEmpty() ? null : new java.math.BigDecimal(valor);
    int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");

    try {
        boolean guardado = new VehiculoDAO().registrarMantenimiento(
                idEmpresa, placa, java.sql.Date.valueOf(fecha), tipo,
                descripcion.isEmpty() ? null : descripcion, kilometraje, costo);

        if (!guardado) {
            response.sendError(404, "El vehículo no está disponible para tu empresa.");
            return;
        }
    } catch (SQLException e) {
        throw new ServletException("No se pudo registrar el mantenimiento.", e);
    }

    sesion.setAttribute("mantenimientoGuardado", true);
    String placaEnlace = java.net.URLEncoder.encode(
            placa, java.nio.charset.StandardCharsets.UTF_8);
    response.sendRedirect(request.getContextPath() + "/Vehiculos?mantenimiento=" + placaEnlace);
}
}