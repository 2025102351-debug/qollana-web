<%--
  Vista: vistas/login.jsp
  Controlador: LoginServlet
  Formulario de inicio de sesión (usuario y contraseña).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Ingresar"/><c:set var="clase" value="es-login"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<section class="login">
  <div class="telar telar-alto" aria-hidden="true"></div>
  <h1>Qollana Club</h1>
  <p class="sub">Restobar · Tarma</p>
  <c:if test="${not empty errorBD}"><p class="aviso aviso-error" role="alert">No se pudo conectar con MySQL: ${fn:escapeXml(errorBD)}. Enciende MySQL en XAMPP, revisa <code>db.properties</code> y reinicia la aplicación.</p></c:if>
  <form method="post" action="${ctx}/login" class="form">
    <q:csrf/>
    <label>Usuario<input name="usuario" value="${fn:escapeXml(usuarioEscrito)}" autocomplete="username" autocapitalize="none" required autofocus></label>
    <label>Contraseña<input name="clave" type="password" autocomplete="current-password" required></label>
    <button class="btn btn-fuerte" type="submit">Ingresar</button>
  </form>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
