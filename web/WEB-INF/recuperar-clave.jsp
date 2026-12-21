<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Recuperar contraseña | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 420px">
      <div class="card-body p-4">
        <h1 class="h3 mb-3">Recuperar contraseña</h1>

        <% if (Boolean.TRUE.equals(request.getAttribute("solicitudRecibida"))) { %>
          <p class="alert alert-info" role="status">
            Si existe una cuenta con ese correo, recibirás un enlace para cambiar tu contraseña.
          </p>
        <% } else { %>
          <form action="RecuperarClave" method="post">
            <input type="hidden" name="tokenSolicitud"
                   value="<%= request.getAttribute("tokenSolicitud") %>">

            <label for="correo" class="form-label">Correo electrónico</label>
            <input id="correo" name="correo" type="email" class="form-control mb-3"
                   autocomplete="username" maxlength="100" required>

            <button type="submit" class="btn btn-primary w-100">Solicitar enlace</button>
          </form>
        <% } %>

        <a href="login.html" class="d-inline-block mt-3">Volver al inicio de sesión</a>
      </div>
    </div>
  </main>
</body>
</html>