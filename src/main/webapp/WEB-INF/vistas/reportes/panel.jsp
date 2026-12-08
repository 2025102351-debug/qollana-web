<%--
  Vista: vistas/reportes/panel.jsp
  Controlador: ReportesServlet
  CUS-02: reportería por rango de fechas (resumen, ventas por día, método de pago, top productos, mozos) y descarga CSV.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Reportería"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Reportería</h1><a class="btn" href="${ctx}/reportes?desde=${desde}&hasta=${hasta}&exportar=csv">Descargar CSV</a></div>
<form class="filtros" method="get" action="${ctx}/reportes"><label>Desde<input type="date" name="desde" value="${desde}"></label><label>Hasta<input type="date" name="hasta" value="${hasta}"></label><button class="btn" type="submit">Ver reporte</button></form>
<div class="kpis">
  <div class="kpi"><b><q:soles valor="${resumen.ventas}"/></b><span>Ventas del periodo</span></div>
  <div class="kpi"><b>${resumen.pedidos}</b><span>Cuentas cobradas</span></div>
  <div class="kpi"><b><q:soles valor="${resumen.ticket}"/></b><span>Ticket promedio</span></div>
</div>
<section class="panel"><h2 style="margin-top:0">Ventas por día</h2>
  <div class="barras"><c:forEach items="${dias}" var="d"><div class="barra-fila"><span><fmt:formatDate value="${d.dia}" pattern="dd/MM"/></span><i style="width:${maxDia.signum() > 0 ? d.total * 100 / maxDia : 0}%"></i><span class="num"><q:soles valor="${d.total}"/></span></div></c:forEach></div>
  <c:if test="${empty dias}"><p class="vacio">No hay ventas en este periodo.</p></c:if></section>
<div class="dos-col" style="margin-top:1.2rem">
  <section class="panel"><h2 style="margin-top:0">Platos más pedidos</h2>
    <div class="tabla-wrap"><table class="tabla"><thead><tr><th>Producto</th><th class="num">Cant.</th><th class="num">Importe</th></tr></thead><tbody>
    <c:forEach items="${top}" var="t"><tr><td data-t="Producto"><strong>${fn:escapeXml(t.producto)}</strong><br><small class="suave">${t.categoria}</small></td><td data-t="Cant." class="num">${t.cantidad}</td><td data-t="Importe" class="num"><q:soles valor="${t.importe}"/></td></tr></c:forEach>
    <c:if test="${empty top}"><tr><td colspan="3" class="vacio">Sin datos.</td></tr></c:if></tbody></table></div></section>
  <section class="panel"><h2 style="margin-top:0">Por método de pago</h2>
    <div class="tabla-wrap"><table class="tabla"><thead><tr><th>Método</th><th class="num">Pagos</th><th class="num">Total</th></tr></thead><tbody>
    <c:forEach items="${metodos}" var="m"><tr><td data-t="Método"><q:estado valor="${m.metodo}"/></td><td data-t="Pagos" class="num">${m.pagos}</td><td data-t="Total" class="num"><q:soles valor="${m.total}"/></td></tr></c:forEach>
    <c:if test="${empty metodos}"><tr><td colspan="3" class="vacio">Sin datos.</td></tr></c:if></tbody></table></div>
    <h2>Por mozo</h2>
    <div class="tabla-wrap"><table class="tabla"><thead><tr><th>Mozo</th><th class="num">Cuentas</th><th class="num">Total</th></tr></thead><tbody>
    <c:forEach items="${mozos}" var="m"><tr><td data-t="Mozo">${fn:escapeXml(m.mozo)}</td><td data-t="Cuentas" class="num">${m.pedidos}</td><td data-t="Total" class="num"><q:soles valor="${m.total}"/></td></tr></c:forEach>
    <c:if test="${empty mozos}"><tr><td colspan="3" class="vacio">Sin datos.</td></tr></c:if></tbody></table></div></section>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
