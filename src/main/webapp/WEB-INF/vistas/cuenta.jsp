<%--
  Vista: vistas/cuenta.jsp
  Controlador: CuentaServlet
  Formulario para que el usuario cambie su contraseña.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Mi contraseña"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Cambiar mi contraseña</h1>
<form method="post" action="${ctx}/cuenta" class="form">
  <q:csrf/>
  <label>Contraseña actual<input type="password" name="actual" autocomplete="current-password" required></label>
  <label>Contraseña nueva<input type="password" name="nueva" autocomplete="new-password" minlength="6" required><span class="ayuda">Mínimo 6 caracteres.</span></label>
  <label>Repite la nueva<input type="password" name="repite" autocomplete="new-password" required></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/inicio">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar contraseña</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
