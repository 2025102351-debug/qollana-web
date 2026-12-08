<%--
  Vista: vistas/stock/form.jsp
  Controlador: StockServlet
  CUS-15: formulario de insumo (nombre, categoría, unidad, stock actual y mínimo).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Insumo"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${x.id == 0 ? 'Nuevo insumo' : 'Editar insumo'}</h1>
<form method="post" action="${ctx}/stock" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${x.id}">
  <label>Nombre<input name="nombre" value="${fn:escapeXml(x.nombre)}" required></label>
  <c:choose><c:when test="${not empty areaFija}"><p class="suave">Área: <strong>${areaFija == 'bar' ? 'Bar' : 'Cocina'}</strong> (solo puedes registrar insumos de tu área).</p></c:when>
  <c:otherwise><label>Área (dueña de este stock)<select name="area">
    <c:forEach items="${areas}" var="ar"><option value="${ar}" ${x.area == ar ? 'selected' : ''}>${ar == 'bar' ? 'Bar' : ar == 'general' ? 'General (descartables, limpieza)' : 'Cocina'}</option></c:forEach></select>
    <span class="ayuda">Si un insumo se usa en cocina y en bar (por ejemplo, limón), registra uno por área: cada uno lleva su propio stock.</span></label></c:otherwise></c:choose>
  <div class="dos"><label>Categoría<input name="categoria" value="${fn:escapeXml(x.categoria)}" placeholder="Carnes, Verduras, Bebidas..." required></label>
  <label>Unidad<input name="unidad" value="${fn:escapeXml(x.unidad)}" placeholder="kg, litros, unidades..." required></label></div>
  <div class="dos">
    <c:if test="${x.id == 0}"><label>Stock inicial<input name="stockActual" value="${x.stockActual}" inputmode="decimal"></label></c:if>
    <label>Stock mínimo (alerta)<input name="stockMinimo" value="${x.stockMinimo}" inputmode="decimal"></label>
  </div>
  <c:if test="${x.id != 0}"><p class="suave">Para cambiar el stock actual usa «Ingreso» o «Salida» en la lista: así queda en el historial.</p></c:if>
  <div class="acciones-form"><a class="btn" href="${ctx}/stock">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar insumo</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
