<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.VehiculoDAO.TotalPorMarca" %>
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
  <title>Reportes | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3 mb-4">Reportes de la empresa</h1>

    <section class="mb-4">
      <h2 class="h5">Vehículos por marca</h2>
      <%
          java.util.List<?> marcas =
              (java.util.List<?>) request.getAttribute("vehiculosPorMarca");

          if (marcas.isEmpty()) {
      %>
        <p class="alert alert-info">Tu empresa aún no tiene vehículos registrados.</p>
      <% } else { %>
        <div class="table-responsive">
          <table class="table table-striped">
            <thead>
              <tr><th>Marca</th><th>Total de vehículos</th></tr>
            </thead>
            <tbody>
              <% for (Object elemento : marcas) {
                     TotalPorMarca fila = (TotalPorMarca) elemento; %>
                <tr>
                  <td><%= escapar(fila.marca()) %></td>
                  <td><%= fila.total() %></td>
                </tr>
              <% } %>
            </tbody>
          </table>
        </div>
      <% } %>
    </section>

    <section>
      <h2 class="h5">Estado documental</h2>
      <dl class="list-group">
        <div class="list-group-item d-flex justify-content-between">
          <dt>Vigentes</dt>
          <dd class="mb-0"><%= request.getAttribute("totalVigentes") %></dd>
        </div>
        <div class="list-group-item d-flex justify-content-between">
          <dt>Próximos a vencer</dt>
          <dd class="mb-0"><%= request.getAttribute("totalProximos") %></dd>
        </div>
        <div class="list-group-item d-flex justify-content-between">
          <dt>Vencidos</dt>
          <dd class="mb-0"><%= request.getAttribute("totalVencidos") %></dd>
        </div>
      </dl>
    </section>
  </main>
</body>
</html>