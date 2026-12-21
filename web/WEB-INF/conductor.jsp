<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.InspeccionDAO.VehiculoDisponible" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Inspección preoperacional | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4" style="max-width: 720px">
    <h1 class="h3">Inspección preoperacional</h1>
    <a href="CerrarSesion" class="btn btn-outline-secondary mb-3">Cerrar sesión</a>

    <%
        if (Boolean.TRUE.equals(session.getAttribute("inspeccionGuardada"))) {
            session.removeAttribute("inspeccionGuardada");
    %>
        <p class="alert alert-success" role="status">Inspección guardada correctamente.</p>
    <%
        }

        java.util.List<?> vehiculos =
            (java.util.List<?>) request.getAttribute("vehiculos");

        if (vehiculos.isEmpty()) {
    %>
        <p class="alert alert-info">Tu empresa aún no tiene vehículos registrados.</p>
    <%
        } else {
            if (session.getAttribute("tokenInspeccion") == null) {
                session.setAttribute("tokenInspeccion", java.util.UUID.randomUUID().toString());
            }
            String[][] puntos = {
                {"frenos", "Frenos"},
                {"llantas", "Llantas"},
                {"luces", "Luces"},
                {"fluidos", "Fluidos"},
                {"equipo_carretera", "Equipo de carretera"}
            };
    %>
    <form id="formInspeccion" method="post" action="InspeccionServlet" class="card card-body">
      <input type="hidden" name="token" value="<%= session.getAttribute("tokenInspeccion") %>">
      <input type="hidden" name="firma" id="firma">

      <label for="id_vehiculo" class="form-label">Vehículo</label>
      <select id="id_vehiculo" name="id_vehiculo" class="form-select mb-3" required>
        <option value="">Selecciona una placa</option>
        <%
            for (Object elemento : vehiculos) {
                VehiculoDisponible vehiculo = (VehiculoDisponible) elemento;
                String placa = vehiculo.placa().replace("&", "&amp;")
                    .replace("<", "&lt;").replace(">", "&gt;");
        %>
          <option value="<%= vehiculo.id() %>"><%= placa %></option>
        <% } %>
      </select>

      <% for (String[] punto : puntos) { %>
        <label for="<%= punto[0] %>" class="form-label"><%= punto[1] %></label>
        <select id="<%= punto[0] %>" name="<%= punto[0] %>" class="form-select mb-3" required>
          <option value="">Selecciona el estado</option>
          <option value="OK">En buen estado</option>
          <option value="NOVEDAD">Con novedad</option>
        </select>
      <% } %>

      <label for="observaciones" class="form-label">Observaciones</label>
      <textarea id="observaciones" name="observaciones" maxlength="2000"
                rows="3" class="form-control mb-3"></textarea>

      <p id="firmaEtiqueta" class="form-label">Firma con el dedo o el mouse</p>
      <canvas id="lienzoFirma" width="600" height="180" aria-labelledby="firmaEtiqueta"
              class="border rounded bg-white"
              style="width: 100%; height: auto; touch-action: none"></canvas>
      <button type="button" id="borrarFirma" class="btn btn-outline-secondary mt-2 align-self-start">
        Borrar firma
      </button>
      <p id="errorFirma" class="text-danger mt-2 mb-0" role="alert"></p>

      <button type="submit" class="btn btn-primary mt-3">Guardar inspección</button>
    </form>

    <script>
      const lienzo = document.getElementById('lienzoFirma');
      const dibujo = lienzo.getContext('2d');
      dibujo.lineWidth = 3;
      dibujo.lineCap = 'round';

      let punteroActivo = null;
      let hayFirma = false;

      function punto(evento) {
        const area = lienzo.getBoundingClientRect();
        return {
          x: (evento.clientX - area.left) * lienzo.width / area.width,
          y: (evento.clientY - area.top) * lienzo.height / area.height
        };
      }

      lienzo.addEventListener('pointerdown', evento => {
        if (punteroActivo !== null || evento.button !== 0) return;
        punteroActivo = evento.pointerId;
        lienzo.setPointerCapture(punteroActivo);
        const inicio = punto(evento);
        dibujo.beginPath();
        dibujo.moveTo(inicio.x, inicio.y);
      });

      lienzo.addEventListener('pointermove', evento => {
        if (evento.pointerId !== punteroActivo) return;
        const posicion = punto(evento);
        dibujo.lineTo(posicion.x, posicion.y);
        dibujo.stroke();
        dibujo.beginPath();
        dibujo.moveTo(posicion.x, posicion.y);
        hayFirma = true;
        document.getElementById('errorFirma').textContent = '';
      });

      lienzo.addEventListener('lostpointercapture', evento => {
        if (evento.pointerId === punteroActivo) punteroActivo = null;
      });

      document.getElementById('borrarFirma').addEventListener('click', () => {
        dibujo.clearRect(0, 0, lienzo.width, lienzo.height);
        hayFirma = false;
      });

      document.getElementById('formInspeccion').addEventListener('submit', evento => {
        if (!hayFirma) {
          evento.preventDefault();
          document.getElementById('errorFirma').textContent = 'Dibuja tu firma antes de guardar.';
          return;
        }
        document.getElementById('firma').value = lienzo.toDataURL('image/png');
        evento.submitter.disabled = true;
      });
    </script>
    <% } %>
  </main>
</body>
</html>