<%--
  Vista: vistas/stock/mover.jsp
  Controlador: StockServlet
  CUS-15: formulario de ingreso o salida de stock.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Movimiento de stock"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${tipo == 'ingreso' ? 'Ingreso' : 'Salida'} de ${fn:escapeXml(x.nombre)}</h1>
<p class="sub">Área: ${x.area == 'bar' ? 'Bar' : x.area == 'general' ? 'General' : 'Cocina'} · Stock actual: <fmt:formatNumber value="${x.stockActual}" maxFractionDigits="2"/> ${fn:escapeXml(x.unidad)}</p>
<form method="post" action="${ctx}/stock" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="mover"><input type="hidden" name="id" value="${x.id}">
  <label>Tipo<select name="tipo"><option value="ingreso" ${tipo == 'ingreso' ? 'selected' : ''}>Ingreso (entra al almacén)</option><option value="salida" ${tipo == 'salida' ? 'selected' : ''}>Salida (se usa o se pierde)</option></select></label>
  <label>Cantidad (${fn:escapeXml(x.unidad)})<input name="cantidad" inputmode="decimal" required autofocus></label>
  <label>Motivo<input name="motivo" placeholder="Compra, uso en cocina, merma..." required></label>
  <div class="acciones-form"><a class="btn" href="${ctx}/stock">Cancelar</a><button class="btn btn-fuerte" type="submit">Registrar movimiento</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
