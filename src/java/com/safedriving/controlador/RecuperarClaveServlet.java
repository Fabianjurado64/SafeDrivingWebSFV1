package com.safedriving.controlador;

import com.safedriving.dao.UsuarioDAO;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@WebServlet("/RecuperarClave")
public class RecuperarClaveServlet extends HttpServlet {

    private final SecureRandom aleatorio = new SecureRandom();
    private final ThreadPoolExecutor envios = new ThreadPoolExecutor(
            1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(32));

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");

        HttpSession sesion = request.getSession();
        if (sesion.getAttribute("tokenSolicitudClave") == null) {
            sesion.setAttribute("tokenSolicitudClave", UUID.randomUUID().toString());
        }

        request.setAttribute("tokenSolicitud", sesion.getAttribute("tokenSolicitudClave"));
        request.getRequestDispatcher("/WEB-INF/recuperar-clave.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession sesion = request.getSession(false);
        Object tokenFormulario = sesion == null ? null : sesion.getAttribute("tokenSolicitudClave");

        if (tokenFormulario == null || !tokenFormulario.equals(request.getParameter("tokenSolicitud"))) {
            response.sendError(403, "Vuelve a abrir el formulario de recuperación.");
            return;
        }

        String correo = Objects.toString(request.getParameter("correo"), "").trim();
        if (correo.length() > 100 || !correo.matches("[^\\s@]+@[^\\s@]+")) {
            response.sendError(400, "Escribe un correo válido.");
            return;
        }

        String urlBase = System.getenv().getOrDefault(
                "SAFEDRIVING_URL_PUBLICA", "http://localhost:8080" + request.getContextPath());
        String rutaRestablecer = urlBase.replaceFirst("/+$", "") + "/RestablecerClave?token=";

        try {
            envios.execute(() -> prepararYEnviar(correo, rutaRestablecer));
        } catch (RejectedExecutionException e) {
            response.sendError(503, "Intenta de nuevo dentro de un momento.");
            return;
        }

        request.setAttribute("solicitudRecibida", true);
        request.getRequestDispatcher("/WEB-INF/recuperar-clave.jsp").forward(request, response);
    }

    private void prepararYEnviar(String correo, String rutaRestablecer) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);

        try {
            byte[] hash = RestablecerClaveServlet.hashToken(token);
            String destino = new UsuarioDAO().crearSolicitudRecuperacion(correo, hash);

            if (destino != null) {
                CorreoRecuperacion.enviar(destino, rutaRestablecer + token);
            }
        } catch (SQLException | GeneralSecurityException | MessagingException e) {
            getServletContext().log("Falló una solicitud de recuperación: "
                    + e.getClass().getSimpleName());
        }
    }

    @Override
    public void destroy() {
        envios.shutdownNow();
    }
}