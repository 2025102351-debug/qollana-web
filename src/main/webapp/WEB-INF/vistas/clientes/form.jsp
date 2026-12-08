<%--
  Vista: vistas/clientes/form.jsp
  Controlador: ClientesServlet
  CUS-05: formulario de cliente (DNI o RUC, nombre, teléfono y correo).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Cliente"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${c.id == 0 ? 'Nuevo cliente' : 'Editar cliente'}</h1>
<form method="post" action="${ctx}/clientes" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${c.id}"><input type="hidden" name="volver" value="${fn:escapeXml(volver)}">
  <div class="dos"><label>DNI o RUC<input name="documento" value="${fn:escapeXml(c.documento)}" inputmode="numeric" maxlength="11" required></label>
  <label>Nombre o razón social<input name="nombre" value="${fn:escapeXml(c.nombre)}" required></label></div>
  <div class="dos"><label>Teléfono<input name="telefono" value="${fn:escapeXml(c.telefono)}" inputmode="tel"></label>
  <label>Correo<input name="email" type="email" value="${fn:escapeXml(c.email)}"></label></div>
  <div class="acciones-form"><a class="btn" href="${ctx}${empty volver ? '/clientes' : volver}">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar cliente</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
