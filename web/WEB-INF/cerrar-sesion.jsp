<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Cerrar sesión | Safe Driving</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
        rel="stylesheet">
</head>
<body class="bg-light">
  <main class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 420px">
      <div class="card-body p-4">
        <h1 class="h3">¿Quieres cerrar sesión?</h1>

        <form action="CerrarSesion" method="post" class="d-flex flex-wrap gap-2 mt-3">
          <input type="hidden" name="token"
                 value="<%= session.getAttribute("tokenCerrarSesion") %>">
          <a href="IngresoServlet" class="btn btn-outline-secondary">Volver al panel</a>
          <button type="submit" class="btn btn-primary">Cerrar sesión</button>
        </form>
      </div>
    </div>
  </main>
</body>
</html>