<%--
  Vista: vistas/productos/form.jsp
  Controlador: ProductosServlet
  CUS-14: formulario de producto (nombre, categoría, precio, disponible y activo).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="${p.id == 0 ? 'Nuevo producto' : 'Editar producto'}"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${titulo}</h1>
<form method="post" action="${ctx}/productos" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${p.id}">
  <label>Nombre del producto<input name="nombre" value="${fn:escapeXml(p.nombre)}" required></label>
  <div class="dos">
    <label>Categoría<select name="categoriaId" required><option value="">Elige una categoría</option>
      <c:forEach items="${categorias}" var="c"><option value="${c.id}" ${c.id == p.categoriaId ? 'selected' : ''}>${c.nombre}</option></c:forEach></select></label>
    <label>Precio (S/, con IGV)<input name="precio" value="${fn:escapeXml(precioTexto)}" inputmode="decimal" placeholder="18.50" required></label>
  </div>
  <div class="dos">
    <label class="check"><input type="checkbox" name="disponible" value="1" ${p.disponible ? 'checked' : ''}><span>Disponible hoy (no agotado)</span></label>
    <label class="check"><input type="checkbox" name="activo" value="1" ${p.activo ? 'checked' : ''}><span>En la carta</span></label>
  </div>
  <div class="acciones-form"><a class="btn" href="${ctx}/productos">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar producto</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
