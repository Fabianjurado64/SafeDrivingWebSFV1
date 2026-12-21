<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.safedriving.dao.EmpresaDAO.DatosEmpresa" %>
<%!
    private String escapar(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<% DatosEmpresa empresa = (DatosEmpresa) request.getAttribute("empresa"); %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Mi empresa | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-4" style="max-width: 640px">
    <a href="panel.html" class="btn btn-outline-primary mb-3">Volver al panel</a>
    <h1 class="h3 mb-3">Mi empresa</h1>

    <% if (Boolean.TRUE.equals(session.getAttribute("empresaActualizada"))) {
           session.removeAttribute("empresaActualizada"); %>
      <p class="alert alert-success" role="status">Datos de la empresa guardados.</p>
    <% } %>

    <form action="MiEmpresa" method="post" class="card card-body">
      <input type="hidden" name="token" value="<%= session.getAttribute("tokenEmpresa") %>">

      <label for="nombre" class="form-label">Nombre de la empresa</label>
      <input id="nombre" name="nombre" class="form-control mb-3"
             maxlength="100" value="<%= escapar(empresa.nombre()) %>" required>

      <label for="nit" class="form-label">NIT</label>
      <input id="nit" name="nit" class="form-control mb-3"
             maxlength="20" value="<%= escapar(empresa.nit()) %>" required>

      <button type="submit" class="btn btn-primary align-self-start">Guardar cambios</button>
    </form>
  </main>
</body>
</html>