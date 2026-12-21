<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.VehiculoDAO.Mantenimiento" %>
<%!
    private String mostrar(Object valor) {
        if (valor == null) {
            return "—";
        }
        return valor.toString().replace("&", "&amp;")
            .replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Historial de mantenimiento | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="Vehiculos" class="btn btn-outline-primary mb-3">Volver a vehículos</a>
    <h1 class="h3">Historial de mantenimiento</h1>
    <p>Placa: <strong><%= mostrar(request.getAttribute("placaMantenimiento")) %></strong></p>

    <% if (Boolean.TRUE.equals(session.getAttribute("mantenimientoGuardado"))) {
           session.removeAttribute("mantenimientoGuardado"); %>
      <p class="alert alert-success" role="status">Mantenimiento guardado correctamente.</p>
    <% } %>

    <details class="card card-body mb-4">
      <summary class="fw-semibold">Registrar mantenimiento</summary>

      <form action="Vehiculos" method="post" class="mt-3">
        <input type="hidden" name="token"
               value="<%= mostrar(session.getAttribute("tokenMantenimiento")) %>">
        <input type="hidden" name="placa"
               value="<%= mostrar(request.getAttribute("placaMantenimiento")) %>">

        <label for="fecha" class="form-label">Fecha</label>
        <input id="fecha" name="fecha" type="date" class="form-control mb-3" required>

        <label for="tipo" class="form-label">Tipo de mantenimiento</label>
        <input id="tipo" name="tipo" class="form-control mb-3" maxlength="50" required>

        <label for="descripcion" class="form-label">Descripción</label>
        <textarea id="descripcion" name="descripcion" class="form-control mb-3"
                  rows="3" maxlength="255"></textarea>

        <label for="kilometraje" class="form-label">Kilometraje</label>
        <input id="kilometraje" name="kilometraje" type="number" min="0"
               max="2147483647" step="1" class="form-control mb-3">

        <label for="costo" class="form-label">Costo</label>
        <input id="costo" name="costo" type="number" min="0"
               max="99999999.99" step="0.01" class="form-control mb-3">

        <button type="submit" class="btn btn-primary">Guardar mantenimiento</button>
      </form>
    </details>

    <%
        java.util.List<?> mantenimientos =
            (java.util.List<?>) request.getAttribute("mantenimientos");

        if (mantenimientos.isEmpty()) {
    %>
      <p class="alert alert-info">No hay mantenimientos disponibles para esta placa.</p>
    <% } else { %>
      <div class="table-responsive">
        <table class="table table-striped align-middle">
          <thead>
            <tr>
              <th>Fecha</th><th>Tipo</th><th>Descripción</th>
              <th>Kilometraje</th><th>Costo</th>
            </tr>
          </thead>
          <tbody>
            <% for (Object elemento : mantenimientos) {
                   Mantenimiento fila = (Mantenimiento) elemento; %>
              <tr>
                <td><%= mostrar(fila.fecha()) %></td>
                <td><%= mostrar(fila.tipo()) %></td>
                <td><%= mostrar(fila.descripcion()) %></td>
                <td><%= mostrar(fila.kilometraje()) %></td>
                <td><%= mostrar(fila.costo()) %></td>
              </tr>
            <% } %>
          </tbody>
        </table>
      </div>
    <% } %>
  </main>
</body>
</html>