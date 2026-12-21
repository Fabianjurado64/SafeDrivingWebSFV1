<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.AlertaDAO.Vencimiento" %>
<%!
    private String escapar(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Alertas de vencimiento | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3">Alertas de vencimiento</h1>
    <p class="text-secondary">Los documentos que vencen hoy o dentro de 30 días se marcan como próximos a vencer.</p>
<%
    if (Boolean.TRUE.equals(session.getAttribute("documentoGuardado"))) {
        session.removeAttribute("documentoGuardado");
%>
    <p class="alert alert-success" role="status">Documento guardado correctamente.</p>
<%
    }

    java.util.List<?> vehiculos =
        (java.util.List<?>) request.getAttribute("vehiculos");

    if (vehiculos.isEmpty()) {
%>
    <p class="alert alert-info">Registra un vehículo para poder agregarle documentos.</p>
<% } else { %>
    <details class="card card-body mb-4">
      <summary class="fw-semibold">Registrar o renovar documento</summary>

      <form action="Alertas" method="post" class="mt-3">
        <input type="hidden" name="token"
               value="<%= session.getAttribute("tokenDocumento") %>">

        <label for="id_vehiculo" class="form-label">Vehículo</label>
        <select id="id_vehiculo" name="id_vehiculo" class="form-select mb-3" required>
          <option value="">Selecciona una placa</option>
          <%
              for (Object elemento : vehiculos) {
                  com.safedriving.dao.InspeccionDAO.VehiculoDisponible vehiculo =
                      (com.safedriving.dao.InspeccionDAO.VehiculoDisponible) elemento;
          %>
              <option value="<%= vehiculo.id() %>"><%= escapar(vehiculo.placa()) %></option>
          <% } %>
        </select>

        <label for="id_tipo_documento" class="form-label">Tipo de documento</label>
        <select id="id_tipo_documento" name="id_tipo_documento" class="form-select mb-3" required>
          <option value="">Selecciona el tipo</option>
          <option value="1">SOAT</option>
          <option value="2">Tecnomecánica</option>
        </select>

        <label for="numero_documento" class="form-label">Número de documento</label>
        <input id="numero_documento" name="numero_documento"
               class="form-control mb-3" maxlength="50" required>

        <label for="fecha_expedicion" class="form-label">Fecha de expedición</label>
        <input id="fecha_expedicion" name="fecha_expedicion"
               type="date" class="form-control mb-3" required>

        <label for="fecha_vencimiento" class="form-label">Fecha de vencimiento</label>
        <input id="fecha_vencimiento" name="fecha_vencimiento"
               type="date" class="form-control mb-3" required>

        <button type="submit" class="btn btn-primary">Guardar documento</button>
      </form>
    </details>
<% } %>
    <%
        java.util.List<?> vencimientos =
            (java.util.List<?>) request.getAttribute("vencimientos");

        if (vencimientos.isEmpty()) {
    %>
        <p class="alert alert-info">Tu empresa aún no tiene vencimientos registrados.</p>
    <% } else { %>
        <div class="table-responsive">
          <table class="table table-striped align-middle">
            <thead>
              <tr>
                <th>Documento</th><th>Vehículo o conductor</th>
                <th>Vencimiento</th><th>Estado</th><th>Seguimiento</th>
              </tr>
            </thead>
            <tbody>
              <%
                  java.util.Set<?> avisosRevisados =
    (java.util.Set<?>) request.getAttribute("avisosRevisados");
                  for (Object elemento : vencimientos) {
                      Vencimiento fila = (Vencimiento) elemento;
                      String estado = "Vigente";
                      String color = "success";

                      if (fila.dias() < 0) {
                          estado = "Vencido";
                          color = "danger";
                      } else if (fila.dias() <= 30) {
                          estado = "Próximo a vencer";
                          color = "warning";
                      }
              %>
              <tr>
                <td><%= escapar(fila.tipo()) %></td>
                <td><%= escapar(fila.titular()) %></td>
                <td><%= escapar(fila.fecha()) %></td>
                <td><span class="badge text-bg-<%= color %>"><%= estado %></span></td>
                <td>
  <% if (avisosRevisados.contains(fila.claveAviso())) { %>
    <span class="badge text-bg-secondary">Revisada</span>
  <% } else if (fila.dias() <= 30) { %>
    <form action="Alertas" method="post">
      <input type="hidden" name="accion" value="revisar">
      <input type="hidden" name="token"
             value="<%= session.getAttribute("tokenDocumento") %>">
      <input type="hidden" name="aviso" value="<%= fila.claveAviso() %>">
      <button type="submit" class="btn btn-sm btn-outline-primary">
        Marcar como revisada
      </button>
    </form>
  <% } else { %>
    —
  <% } %>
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