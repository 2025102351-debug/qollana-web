<%--
  Vista: vistas/proveedores/form.jsp
  Controlador: ProveedoresServlet
  CUS-16: formulario de proveedor (RUC, razón social, teléfono, dirección, activo).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Proveedor"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${p.id == 0 ? 'Nuevo proveedor' : 'Editar proveedor'}</h1>
<form method="post" action="${ctx}/proveedores" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${p.id}">
  <div class="dos"><label>RUC<input name="ruc" value="${fn:escapeXml(p.ruc)}" inputmode="numeric" maxlength="11" required></label>
  <label>Razón social o nombre<input name="razonSocial" value="${fn:escapeXml(p.razonSocial)}" required></label></div>
  <div class="dos"><label>Teléfono<input name="telefono" value="${fn:escapeXml(p.telefono)}" inputmode="tel"></label>
  <label>Dirección<input name="direccion" value="${fn:escapeXml(p.direccion)}"></label></div>
  <label class="check"><input type="checkbox" name="activo" value="1" ${p.activo ? 'checked' : ''}><span>Proveedor activo</span></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/proveedores">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar proveedor</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
