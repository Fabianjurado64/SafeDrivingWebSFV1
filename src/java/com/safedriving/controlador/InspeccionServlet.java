package com.safedriving.controlador;

import com.safedriving.dao.InspeccionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Base64;
import javax.imageio.ImageIO;

@WebServlet("/InspeccionServlet")
public class InspeccionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("idUsuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }
        if (!"CONDUCTOR".equals(sesion.getAttribute("rol"))
                || sesion.getAttribute("tokenInspeccion") == null
                || !sesion.getAttribute("tokenInspeccion").equals(request.getParameter("token"))) {
            response.sendError(403);
            return;
        }

        String[] campos = {"frenos", "llantas", "luces", "fluidos", "equipo_carretera"};
        String[] estados = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            estados[i] = request.getParameter(campos[i]);
            if (!"OK".equals(estados[i]) && !"NOVEDAD".equals(estados[i])) {
                response.sendError(400, "Completa todos los puntos de la inspección.");
                return;
            }
        }

        String observaciones = request.getParameter("observaciones");
        if (observaciones == null || observaciones.length() > 2000) {
            response.sendError(400, "Las observaciones admiten hasta 2000 caracteres.");
            return;
        }

        int idVehiculo;
        byte[] firma;
        try {
            idVehiculo = Integer.parseInt(request.getParameter("id_vehiculo"));
            firma = leerFirma(request.getParameter("firma"));
        } catch (IllegalArgumentException | IOException e) {
            response.sendError(400, "Selecciona un vehículo y agrega una firma válida.");
            return;
        }

        int idConductor = (Integer) sesion.getAttribute("idUsuario");
        try {
            boolean guardada = new InspeccionDAO()
                    .guardar(idConductor, idVehiculo, estados, observaciones, firma);
            if (!guardada) {
                response.sendError(403, "El vehículo no está disponible para tu cuenta.");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("No se pudo guardar la inspección.", e);
        }

        sesion.setAttribute("inspeccionGuardada", true);
        response.sendRedirect(request.getContextPath() + "/IngresoServlet");
    }

    private byte[] leerFirma(String valor) throws IOException {
        String prefijo = "data:image/png;base64,";
        if (valor == null || !valor.startsWith(prefijo) || valor.length() > 280_000) {
            throw new IllegalArgumentException("Firma inválida.");
        }

        byte[] datos = Base64.getDecoder().decode(valor.substring(prefijo.length()));
        try (var entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(datos))) {
            var lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) {
                throw new IllegalArgumentException("Firma inválida.");
            }
            var lector = lectores.next();
            try {
                lector.setInput(entrada);
                if (!"png".equalsIgnoreCase(lector.getFormatName())
                        || lector.getWidth(0) != 600 || lector.getHeight(0) != 180) {
                    throw new IllegalArgumentException("Firma inválida.");
                }
                lector.read(0);
            } finally {
                lector.dispose();
            }
        }

        return datos;
    }
}