package com.safedriving.controlador;

import com.safedriving.dao.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.UUID;

@WebServlet("/Conductores")
public class ConductoresServlet extends HttpServlet {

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
        response.setHeader("Cache-Control", "no-store");

        try {
            var conductores = new UsuarioDAO().listarConductoresPorEmpresa(idEmpresa);

            if ("1".equals(request.getParameter("resumen"))) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().print("{\"total\":" + conductores.size() + "}");
                return;
            }

            request.setAttribute("conductores", conductores);
            if (sesion.getAttribute("tokenConductor") == null) {
    sesion.setAttribute("tokenConductor", UUID.randomUUID().toString());
}
        } catch (SQLException e) {
            throw new ServletException("No se pudieron consultar los conductores.", e);
        }

        request.getRequestDispatcher("/WEB-INF/conductores.jsp").forward(request, response);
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

    Object token = sesion.getAttribute("tokenConductor");
    if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))
            || token == null || !token.equals(request.getParameter("token"))) {
        response.sendError(403);
        return;
    }

    
    if ("actualizarLicencia".equals(request.getParameter("accion"))) {
    String correoLicencia = Objects.toString(request.getParameter("correo"), "").trim();
    String fecha = Objects.toString(request.getParameter("vencimientoLicencia"), "");

    LocalDate nuevoVencimiento;
    try {
        nuevoVencimiento = LocalDate.parse(fecha);
    } catch (DateTimeParseException e) {
        response.sendError(400, "Selecciona una fecha de vencimiento válida.");
        return;
    }

    if (correoLicencia.isEmpty() || correoLicencia.length() > 100
            || nuevoVencimiento.getYear() < 1000 || nuevoVencimiento.getYear() > 9999) {
        response.sendError(400, "Revisa el conductor y la fecha de vencimiento.");
        return;
    }

    int empresa = (Integer) sesion.getAttribute("idEmpresa");

    try {
        boolean actualizada = new UsuarioDAO().actualizarVencimientoLicencia(
                empresa, correoLicencia, java.sql.Date.valueOf(nuevoVencimiento));

        if (!actualizada) {
            response.sendError(404, "No se pudo actualizar la licencia de ese conductor.");
            return;
        }
    } catch (SQLException e) {
        throw new ServletException("No se pudo guardar el vencimiento de la licencia.", e);
    }

    sesion.setAttribute("licenciaActualizada", true);
    response.sendRedirect(request.getContextPath() + "/Conductores");
    return;
}
    String nombre = Objects.toString(request.getParameter("nombre"), "").trim();
    String apellido = Objects.toString(request.getParameter("apellido"), "").trim();
    String correo = Objects.toString(request.getParameter("correo"), "").trim();
    String telefono = Objects.toString(request.getParameter("telefono"), "").trim();
    String clave = Objects.toString(request.getParameter("clave"), "");
    String fecha = Objects.toString(request.getParameter("vencimientoLicencia"), "").trim();

    if (nombre.isEmpty() || nombre.length() > 100
            || apellido.isEmpty() || apellido.length() > 100
            || correo.length() > 100 || !correo.matches("[^\\s@]+@[^\\s@]+")
            || telefono.isEmpty() || telefono.length() > 20) {
        response.sendError(400, "Revisa el nombre, el apellido, el correo y el teléfono.");
        return;
    }

    if (clave.length() < 12 || clave.length() > 256 || clave.isBlank()) {
        response.sendError(400, "La contraseña debe tener entre 12 y 256 caracteres.");
        return;
    }

    java.sql.Date vencimiento = null;
    if (!fecha.isEmpty()) {
        try {
            LocalDate fechaLicencia = LocalDate.parse(fecha);
            if (fechaLicencia.getYear() < 1000 || fechaLicencia.getYear() > 9999) {
                response.sendError(400, "Revisa la fecha de vencimiento de la licencia.");
                return;
            }
            vencimiento = java.sql.Date.valueOf(fechaLicencia);
        } catch (DateTimeParseException e) {
            response.sendError(400, "Revisa la fecha de vencimiento de la licencia.");
            return;
        }
    }

    int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");

    try {
        String hash = Claves.generarHash(clave);
        boolean guardado = new UsuarioDAO().registrarConductor(
                idEmpresa, nombre, apellido, correo, telefono, vencimiento, hash);

        if (!guardado) {
            response.sendError(500, "No se pudo registrar el conductor.");
            return;
        }
    } catch (SQLException e) {
        if (e.getErrorCode() == 1062) {
            response.sendError(409, "Ya hay una cuenta con ese correo.");
            return;
        }
        throw new ServletException("No se pudo registrar el conductor.", e);
    } catch (GeneralSecurityException e) {
        throw new ServletException("No se pudo preparar la contraseña.", e);
    }

    sesion.setAttribute("conductorGuardado", true);
    response.sendRedirect(request.getContextPath() + "/Conductores");
}
}