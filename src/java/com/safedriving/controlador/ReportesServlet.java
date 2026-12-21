package com.safedriving.controlador;

import com.safedriving.dao.AlertaDAO;
import com.safedriving.dao.VehiculoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/Reportes")
public class ReportesServlet extends HttpServlet {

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
            request.setAttribute("vehiculosPorMarca",
                    new VehiculoDAO().contarVehiculosPorMarca(idEmpresa));

            var documentos = new AlertaDAO().listarVencimientos(idEmpresa);
            long vencidos = documentos.stream().filter(d -> d.dias() < 0).count();
            long proximos = documentos.stream()
                    .filter(d -> d.dias() >= 0 && d.dias() <= 30).count();

            request.setAttribute("totalVencidos", vencidos);
            request.setAttribute("totalProximos", proximos);
            request.setAttribute("totalVigentes", documentos.size() - vencidos - proximos);
        } catch (SQLException e) {
            throw new ServletException("No se pudieron consultar los reportes.", e);
        }

        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/reportes.jsp").forward(request, response);
    }
}