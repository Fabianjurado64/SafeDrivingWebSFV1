<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="referrer" content="no-referrer">
  <title>Restablecer contraseña | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 420px">
      <div class="card-body p-4">
        <h1 class="h3 mb-3">Restablecer contraseña</h1>
        <p>Usa al menos 12 caracteres.</p>

        <form action="RestablecerClave" method="post">
          <input type="hidden" name="tokenFormulario"
                 value="<%= request.getAttribute("tokenFormulario") %>">

          <label for="clave" class="form-label">Contraseña nueva</label>
          <input id="clave" name="clave" type="password" class="form-control mb-3"
                 autocomplete="new-password" minlength="12" maxlength="256" required>

          <label for="confirmacion" class="form-label">Confirma la contraseña</label>
          <input id="confirmacion" name="confirmacion" type="password"
                 class="form-control mb-3" autocomplete="new-password"
                 minlength="12" maxlength="256" required>

          <button type="submit" class="btn btn-primary w-100">Cambiar contraseña</button>
        </form>

        <a href="login.html" class="d-inline-block mt-3">Volver al inicio de sesión</a>
      </div>
    </div>
  </main>
</body>
</html>