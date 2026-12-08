<%--
  Vista: vistas/compras/form.jsp
  Controlador: ComprasServlet
  CUS-17: formulario para registrar una compra con varias líneas (insumo, cantidad, costo).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Registrar compra"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Registrar compra</h1>
<p class="sub">Al guardar, el stock de cada insumo aumenta automáticamente.</p>
<form method="post" action="${ctx}/compras" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="registrar">
  <div class="dos"><label>Proveedor<select name="proveedorId" required><option value="">Elige un proveedor</option>
    <c:forEach items="${proveedores}" var="p"><option value="${p.id}" ${p.id == proveedorSel ? 'selected' : ''}>${fn:escapeXml(p.razonSocial)}</option></c:forEach></select></label>
  <label>Fecha<input type="date" name="fecha" value="${fecha}" required></label></div>
  <fieldset><legend>Insumos comprados</legend><div id="lineas-compra" class="form">
    <c:forEach items="${lineas}" var="l"><div class="tres fila-c">
      <label>Insumo<select name="insumoId"><option value="">Elige</option><c:forEach items="${insumos}" var="i"><option value="${i.id}" ${l.insumoId == i.id ? 'selected' : ''}>${fn:escapeXml(i.nombre)} · ${i.area == 'bar' ? 'Bar' : i.area == 'general' ? 'General' : 'Cocina'} (${fn:escapeXml(i.unidad)})</option></c:forEach></select></label>
      <label>Cantidad<input name="cantidad" inputmode="decimal" value="${fn:escapeXml(l.cantidad)}"></label>
      <label>Costo unitario (S/)<input name="costo" inputmode="decimal" value="${fn:escapeXml(l.costo)}"></label>
      <button class="btn btn-chico btn-peligro" type="button" data-quitar>Quitar línea</button></div></c:forEach>
    <c:if test="${empty lineas}"><div class="tres fila-c">
      <label>Insumo<select name="insumoId"><option value="">Elige</option><c:forEach items="${insumos}" var="i"><option value="${i.id}">${fn:escapeXml(i.nombre)} · ${i.area == 'bar' ? 'Bar' : i.area == 'general' ? 'General' : 'Cocina'} (${fn:escapeXml(i.unidad)})</option></c:forEach></select></label>
      <label>Cantidad<input name="cantidad" inputmode="decimal"></label><label>Costo unitario (S/)<input name="costo" inputmode="decimal"></label>
      <button class="btn btn-chico btn-peligro" type="button" data-quitar>Quitar línea</button></div></c:if>
  </div>
  <template id="fila-compra"><div class="tres fila-c">
      <label>Insumo<select name="insumoId"><option value="">Elige</option><c:forEach items="${insumos}" var="i"><option value="${i.id}">${fn:escapeXml(i.nombre)} · ${i.area == 'bar' ? 'Bar' : i.area == 'general' ? 'General' : 'Cocina'} (${fn:escapeXml(i.unidad)})</option></c:forEach></select></label>
      <label>Cantidad<input name="cantidad" inputmode="decimal"></label><label>Costo unitario (S/)<input name="costo" inputmode="decimal"></label>
      <button class="btn btn-chico btn-peligro" type="button" data-quitar>Quitar línea</button></div></template>
  <p style="margin:.8rem 0 0"><button class="btn btn-chico" type="button" id="agregar-linea">+ Agregar otro insumo</button> &nbsp; Total: <strong id="total-compra">S/ 0.00</strong></p></fieldset>
  <label>Incidencia (opcional)<input name="incidencia" value="${fn:escapeXml(incidencia)}" placeholder="Entrega incompleta, producto en mal estado..."></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/compras">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar compra</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
