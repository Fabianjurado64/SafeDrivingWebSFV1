package com.safedriving.controlador;

import com.safedriving.dao.EmpresaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;

@WebServlet("/MiEmpresa")
public class EmpresaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))) {
            response.sendError(403);
            return;
        }

        int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");
        try {
            EmpresaDAO.DatosEmpresa empresa = new EmpresaDAO().buscarPorId(idEmpresa);

            if (empresa == null) {
                response.sendError(404, "No se encontró tu empresa.");
                return;
            }

            request.setAttribute("empresa", empresa);
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar la empresa.", e);
        }

        if (sesion.getAttribute("tokenEmpresa") == null) {
            sesion.setAttribute("tokenEmpresa", UUID.randomUUID().toString());
        }

        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/empresa.jsp").forward(request, response);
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

        Object token = sesion.getAttribute("tokenEmpresa");
        if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))
                || token == null || !token.equals(request.getParameter("token"))) {
            response.sendError(403);
            return;
        }

        String nombre = Objects.toString(request.getParameter("nombre"), "").trim();
        String nit = Objects.toString(request.getParameter("nit"), "").trim();

        if (nombre.isEmpty() || nombre.length() > 100 || nit.isEmpty() || nit.length() > 20) {
            response.sendError(400, "Ingresa un nombre y un NIT válidos.");
            return;
        }

        int idEmpresa = (Integer) sesion.getAttribute("idEmpresa");
        EmpresaDAO dao = new EmpresaDAO();

        try {
            if (!dao.actualizar(idEmpresa, nombre, nit) && dao.buscarPorId(idEmpresa) == null) {
                response.sendError(404, "No se encontró tu empresa.");
                return;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                response.sendError(409, "Ese NIT ya está registrado para otra empresa.");
                return;
            }
            throw new ServletException("No se pudo actualizar la empresa.", e);
        }

        sesion.setAttribute("empresaActualizada", true);
        response.sendRedirect(request.getContextPath() + "/MiEmpresa");
    }
}