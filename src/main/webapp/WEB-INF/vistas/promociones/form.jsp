<%--
  Vista: vistas/promociones/form.jsp
  Controlador: PromocionesServlet
  CUS-03: formulario de promoción (título, descripción, descuento y vigencia).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Promoción"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${p.id == 0 ? 'Nueva promoción' : 'Editar promoción'}</h1>
<form method="post" action="${ctx}/promociones" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${p.id}">
  <label>Título<input name="titulo" value="${fn:escapeXml(p.titulo)}" required></label>
  <label>Descripción<input name="descripcion" value="${fn:escapeXml(p.descripcion)}" maxlength="250"></label>
  <div class="tres"><label>Descuento (%)<input name="descuentoPct" value="${p.descuentoPct}" inputmode="decimal" required></label>
    <label>Desde<input type="date" name="desde" value="${p.desde}" required></label><label>Hasta<input type="date" name="hasta" value="${p.hasta}" required></label></div>
  <label class="check"><input type="checkbox" name="activo" value="1" ${p.activo ? 'checked' : ''}><span>Promoción activa</span></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/promociones">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar promoción</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
