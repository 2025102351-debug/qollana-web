<%--
  Vista: vistas/productos/categoria.jsp
  Controlador: ProductosServlet
  CUS-14: formulario de categoría (nombre y destino: cocina o bar).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Categoría"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${c.id == 0 ? 'Nueva categoría' : 'Editar categoría'}</h1>
<form method="post" action="${ctx}/productos" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="catguardar"><input type="hidden" name="id" value="${c.id}">
  <label>Nombre<input name="nombre" value="${fn:escapeXml(c.nombre)}" required></label>
  <label>¿A dónde va la comanda?<select name="destino"><option value="cocina" ${c.destino == 'cocina' ? 'selected' : ''}>Cocina</option><option value="bar" ${c.destino == 'bar' ? 'selected' : ''}>Barra</option></select></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/productos">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar categoría</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
