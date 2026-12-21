<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.UsuarioDAO.Conductor" %>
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
  <title>Conductores | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3">Conductores de la empresa</h1>
    <% if (Boolean.TRUE.equals(session.getAttribute("licenciaActualizada"))) {
       session.removeAttribute("licenciaActualizada"); %>
  <p class="alert alert-success" role="status">Licencia actualizada correctamente.</p>
<% } %>
    <% if (Boolean.TRUE.equals(session.getAttribute("conductorGuardado"))) {
       session.removeAttribute("conductorGuardado"); %>
  <p class="alert alert-success" role="status">Conductor registrado correctamente.</p>
<% } %>

<details class="card card-body mb-4">
  <summary class="fw-semibold">Registrar conductor</summary>

  <form action="Conductores" method="post" class="mt-3">
    <input type="hidden" name="token"
           value="<%= session.getAttribute("tokenConductor") %>">

    <label for="nombre" class="form-label">Nombre</label>
    <input id="nombre" name="nombre" class="form-control mb-3" maxlength="100" required>

    <label for="apellido" class="form-label">Apellido</label>
    <input id="apellido" name="apellido" class="form-control mb-3" maxlength="100" required>

    <label for="correo" class="form-label">Correo electrónico</label>
    <input id="correo" name="correo" type="email"
           class="form-control mb-3" maxlength="100" required>

    <label for="telefono" class="form-label">Teléfono</label>
    <input id="telefono" name="telefono" type="tel"
           class="form-control mb-3" maxlength="20" required>

    <label for="vencimientoLicencia" class="form-label">Vencimiento de licencia (opcional)</label>
    <input id="vencimientoLicencia" name="vencimientoLicencia"
           type="date" class="form-control mb-3">

    <label for="clave" class="form-label">Contraseña inicial</label>
    <input id="clave" name="clave" type="password" autocomplete="new-password"
           class="form-control mb-3" minlength="12" maxlength="256" required>

    <button type="submit" class="btn btn-primary">Guardar conductor</button>
  </form>
</details>

    <%
        java.util.List<?> conductores = (java.util.List<?>) request.getAttribute("conductores");
        if (conductores.isEmpty()) {
    %>
        <p class="alert alert-info">Tu empresa aún no tiene conductores registrados.</p>
    <% } else { %>
        <div class="table-responsive">
          <table class="table table-striped align-middle">
            <thead>
              <tr>
                <th>Nombre</th><th>Correo</th><th>Teléfono</th><th>Vencimiento de licencia</th>
              </tr>
            </thead>
            <tbody>
              <%
                  for (Object elemento : conductores) {
                      Conductor conductor = (Conductor) elemento;
              %>
              <tr>
                <td><%= escapar(conductor.nombre()) %></td>
                <td><%= escapar(conductor.correo()) %></td>
                <td><%= escapar(conductor.telefono()) %></td>
                <td>
  <%= escapar(conductor.vencimientoLicencia()) %>

  <details class="mt-2">
    <summary>Actualizar licencia</summary>

    <form action="Conductores" method="post" class="mt-2">
      <input type="hidden" name="accion" value="actualizarLicencia">
      <input type="hidden" name="token" value="<%= session.getAttribute("tokenConductor") %>">
      <input type="hidden" name="correo"
             value="<%= escapar(conductor.correo()).replace("\"", "&quot;") %>">

      <label class="form-label">
        Nueva fecha de vencimiento
        <input type="date" name="vencimientoLicencia" class="form-control" required
               value="<%= conductor.vencimientoLicencia() == null
                       ? "" : escapar(conductor.vencimientoLicencia()) %>">
      </label>

      <button type="submit" class="btn btn-sm btn-primary">Guardar fecha</button>
    </form>
  </details>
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