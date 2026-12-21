package com.safedriving.controlador;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/panel.html", "/index.jsp", "/VehiculoServlet"})
public class FiltroAdministrador implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta,
                         FilterChain cadena) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) solicitud;
        HttpServletResponse response = (HttpServletResponse) respuesta;
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        if (!"ADMINISTRADOR".equals(sesion.getAttribute("rol"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        cadena.doFilter(solicitud, respuesta);
    }
}