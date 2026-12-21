<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.modelo.Vehiculo" %>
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
  <title>Vehículos | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3">Vehículos de la empresa</h1>

    <%
        java.util.List<?> vehiculos = (java.util.List<?>) request.getAttribute("vehiculos");

        if (vehiculos.isEmpty()) {
    %>
        <p class="alert alert-info">Tu empresa aún no tiene vehículos registrados.</p>
    <% } else { %>
        <div class="table-responsive">
          <table class="table table-striped align-middle">
            <thead>
              <tr><th>Placa</th><th>Marca</th><th>Modelo</th><th>Mantenimiento</th></tr>
            </thead>
            <tbody>
              <%
                  for (Object elemento : vehiculos) {
                      Vehiculo vehiculo = (Vehiculo) elemento;
              %>
              <tr>
                <td><%= escapar(vehiculo.getPlaca()) %></td>
                <td><%= escapar(vehiculo.getMarca()) %></td>
                <td><%= escapar(vehiculo.getModelo()) %></td>
                <td>
  <a class="btn btn-sm btn-outline-primary"
     href="Vehiculos?mantenimiento=<%= java.net.URLEncoder.encode(
         vehiculo.getPlaca(), java.nio.charset.StandardCharsets.UTF_8) %>">
    Ver mantenimientos
  </a>
</td>
              </tr>
              <% } %>
            </tbody>
          </table>
        </div>
    <% } %>

    <a href="index.jsp" class="btn btn-primary">Registrar vehículo</a>
  </main>
</body>
</html>