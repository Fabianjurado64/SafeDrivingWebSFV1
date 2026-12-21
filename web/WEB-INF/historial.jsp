<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.InspeccionDAO.FilaHistorial" %>
<%!
    private String escapar(String valor) {
        if (valor == null || valor.isBlank()) {
            return "—";
        }
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Historial de inspecciones | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3">Historial de inspecciones</h1>

    <%
        java.util.List<?> historial = (java.util.List<?>) request.getAttribute("historial");
        if (historial.isEmpty()) {
    %>
        <p class="alert alert-info">Tu empresa aún no tiene inspecciones registradas.</p>
    <% } else { %>
        <p class="text-secondary">Hasta 50 inspecciones recientes de tu empresa.</p>
        <div class="table-responsive">
          <table class="table table-striped align-middle">
            <thead>
              <tr>
                <th>Fecha y hora</th><th>Placa</th><th>Conductor</th>
                <th>Frenos</th><th>Llantas</th><th>Luces</th>
                <th>Fluidos</th><th>Equipo de carretera</th><th>Observaciones</th>
                <th>Firma</th>
              </tr>
            </thead>
            <tbody>
              <%
                  for (Object elemento : historial) {
                      FilaHistorial fila = (FilaHistorial) elemento;
              %>
              <tr>
                <td><%= escapar(fila.fecha()) %></td>
                <td><%= escapar(fila.placa()) %></td>
                <td><%= escapar(fila.conductor()) %></td>
                <td><%= escapar(fila.frenos()) %></td>
                <td><%= escapar(fila.llantas()) %></td>
                <td><%= escapar(fila.luces()) %></td>
                <td><%= escapar(fila.fluidos()) %></td>
                <td><%= escapar(fila.equipo()) %></td>
                <td><%= escapar(fila.observaciones()) %></td>
                <td>
  <a class="btn btn-sm btn-outline-primary"
     href="HistorialInspecciones?firma=<%= fila.idInspeccion() %>"
     target="_blank" rel="noopener">
    Ver firma
  </a>
</td>
              </tr>
              <% } %>
            </tbody>
          </table>
        </div>
    <% } %>
  </main>
</body>
</html>