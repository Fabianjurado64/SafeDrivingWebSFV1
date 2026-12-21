package com.safedriving.controlador;

import com.safedriving.dao.AlertaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import com.safedriving.dao.InspeccionDAO;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.UUID;

@WebServlet("/Alertas")
public class AlertasServlet extends HttpServlet {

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
        try {
    var vencimientos = new AlertaDAO().listarVencimientos(idEmpresa);

    if ("1".equals(request.getParameter("resumen"))) {
        long total = vencimientos.stream()
                .filter(documento -> documento.dias() <= 30)
                .count();

        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().print("{\"total\":" + total + "}");
        return;
    }

    request.setAttribute("vencimientos", vencimientos);
    int idAdministrador = (Integer) sesion.getAttribute("idUsuario");
request.setAttribute("avisosRevisados",
        new AlertaDAO().listarAvisosRevisados(idAdministrador));
    request.setAttribute("vehiculos", new InspeccionDAO().listarVehiculos(idEmpresa));

if (sesion.getAttribute("tokenDocumento") == null) {
    sesion.setAttribute("tokenDocumento", UUID.randomUUID().toString());
}
} catch (SQLException e) {
    throw new ServletException("No se pudieron consultar los vencimientos.", e);
}

        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/alertas.jsp").forward(request, response);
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

    Object token = sesion.getAttribute("tokenDocumento");
    if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))
            || token == null || !token.equals(request.getParameter("token"))) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
    }
    if ("revisar".equals(request.getParameter("accion"))) {
    int empresa = (Integer) sesion.getAttribute("idEmpresa");
    int administrador = (Integer) sesion.getAttribute("idUsuario");
    String clave = request.getParameter("aviso");
    AlertaDAO dao = new AlertaDAO();

    try {
        var aviso = dao.listarVencimientos(empresa).stream()
                .filter(fila -> fila.dias() <= 30 && fila.claveAviso().equals(clave))
                .findFirst()
                .orElse(null);

        if (aviso == null) {
            response.sendError(404, "La alerta ya no está disponible.");
            return;
        }

        dao.marcarRevisada(administrador, aviso);
    } catch (SQLException e) {
        throw new ServletException("No se pudo guardar la revisión.", e);
    }

    sesion.setAttribute("avisoRevisado", true);
    response.sendRedirect(request.getContextPath() + "/Alertas");
    return;
}

    int idVehiculo;
    int idTipo;
    LocalDate expedicion;
    LocalDate vencimiento;
    String numero = Objects.toString(request.getParameter("numero_documento"), "").trim();

    try {
        idVehiculo = Integer.parseInt(request.getParameter("id_vehiculo"));
        idTipo = Integer.parseInt(request.getParameter("id_tipo_documento"));
        expedicion = LocalDate.parse(
                Objects.toString(request.getParameter("fecha_expedicion"), ""));
        vencimiento = LocalDate.parse(
                Objects.toString(request.getParameter("fecha_vencimiento"), ""));
    } catch (NumberFormatException | DateTimeParseException e) {
        response.sendError(400, "Selecciona un vehículo, un tipo y fechas válidas.");
        return;
    }

    if (idVehiculo <= 0 || idTipo <= 0 || numero.isEmpty() || numero.length() > 50
            || expedicion.getYear() < 1000 || vencimiento.getYear() > 9999
            || vencimiento.isBefore(expedicion)) {
        response.sendError(400, "Revisa el número del documento y las fechas.");
        return;
    }

    int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");
    try {
        boolean guardado = new AlertaDAO().guardarDocumento(
                idEmpresa, idVehiculo, idTipo, numero,
                Date.valueOf(expedicion), Date.valueOf(vencimiento));

        if (!guardado) {
            response.sendError(400, "El vehículo o el tipo de documento no está disponible.");
            return;
        }
    } catch (SQLException e) {
        throw new ServletException("No se pudo guardar el documento.", e);
    }

    sesion.setAttribute("documentoGuardado", true);
    response.sendRedirect(request.getContextPath() + "/Alertas");
}
}