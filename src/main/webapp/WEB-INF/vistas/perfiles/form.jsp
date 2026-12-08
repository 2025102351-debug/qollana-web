<%--
  Vista: vistas/perfiles/form.jsp
  Controlador: PerfilesServlet
  CUS-18: formulario de usuario: datos, rol, contraseña, activo y módulos (indica los módulos restringidos por rol).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="${u.id == 0 ? 'Nuevo perfil' : 'Editar perfil'}"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${titulo}</h1>
<form method="post" action="${ctx}/perfiles" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${u.id}">
  <label>Nombres y apellidos<input name="nombres" value="${fn:escapeXml(u.nombres)}" required></label>
  <div class="dos">
    <label>Usuario<input name="usuario" value="${fn:escapeXml(u.usuario)}" autocapitalize="none" required></label>
    <label>${u.id == 0 ? 'Contraseña' : 'Nueva contraseña (opcional)'}<input name="clave" type="password" autocomplete="new-password"></label>
  </div>
  <div class="dos">
    <label>DNI<input name="dni" value="${fn:escapeXml(u.dni)}" inputmode="numeric" maxlength="8"></label>
    <label>Teléfono<input name="telefono" value="${fn:escapeXml(u.telefono)}" inputmode="tel" maxlength="15"></label>
  </div>
  <div class="dos">
    <label>Rol<select name="rolId" required><option value="">Elige un rol</option>
      <c:forEach items="${roles}" var="r"><option value="${r.id}" ${r.id == u.rolId ? 'selected' : ''}>${r.nombre}</option></c:forEach></select></label>
    <label>Estado<select name="activo"><option value="1" ${u.activo ? 'selected' : ''}>Activo</option><option value="0" ${u.activo ? '' : 'selected'}>Inactivo</option></select></label>
  </div>
  <fieldset><legend>Módulos habilitados</legend><div class="checks">
    <c:forEach items="${modulos}" var="m"><label class="check"><input type="checkbox" name="modulos" value="${m.id}" ${modulosSel.contains(m.id) ? 'checked' : ''}><span>${m.nombre}<c:if test="${not empty soloRoles[m.clave]}"> <small class="suave">(solo ${soloRoles[m.clave]})</small></c:if></span></label></c:forEach>
  </div></fieldset>
  <div class="acciones-form"><a class="btn" href="${ctx}/perfiles">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar perfil</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
