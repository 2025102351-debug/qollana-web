<%--
  Vista: vistas/stock/historial.jsp
  Controlador: StockServlet
  CUS-15: historial de movimientos de stock.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Historial de stock"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Historial de movimientos<c:if test="${not empty x}"> · ${fn:escapeXml(x.nombre)}</c:if></h1><a class="btn" href="${ctx}/stock">Volver a stock</a></div>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Fecha</th><th>Insumo</th><th>Área</th><th>Tipo</th><th class="num">Cantidad</th><th>Motivo</th><th>Usuario</th></tr></thead><tbody>
<c:forEach items="${movimientos}" var="m"><tr><td data-t="Fecha"><fmt:formatDate value="${m.fecha}" pattern="dd/MM/yyyy HH:mm"/></td><td data-t="Insumo">${fn:escapeXml(m.insumoNombre)}</td><td data-t="Área">${m.area == 'bar' ? 'Bar' : m.area == 'general' ? 'General' : 'Cocina'}</td><td data-t="Tipo"><q:estado valor="${m.tipo}"/></td>
  <td data-t="Cantidad" class="num"><fmt:formatNumber value="${m.cantidad}" maxFractionDigits="2"/> ${fn:escapeXml(m.unidad)}</td><td data-t="Motivo">${fn:escapeXml(m.motivo)}</td><td data-t="Usuario">${fn:escapeXml(m.usuarioNombre)}</td></tr></c:forEach>
<c:if test="${empty movimientos}"><tr><td colspan="7" class="vacio">Aún no hay movimientos.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
