<%--
  Vista: vistas/pagos/historial.jsp
  Controlador: PagosServlet
  CUS-11: historial de comprobantes con buscador.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Comprobantes emitidos"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Comprobantes emitidos</h1><a class="btn" href="${ctx}/pagos">Volver a pagos</a></div>
<form class="buscar" method="get" action="${ctx}/pagos"><input type="hidden" name="accion" value="historial"><input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar por número, cliente o documento"><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Comprobante</th><th>Fecha</th><th>Cliente</th><th>Mesa</th><th class="num">Total</th><th><span class="sr">Ver</span></th></tr></thead><tbody>
<c:forEach items="${comprobantes}" var="c"><tr><td data-t="Comprobante"><strong>${c.codigo}</strong><br><small class="suave">${c.tipoTexto}</small></td>
  <td data-t="Fecha"><fmt:formatDate value="${c.emitidoEn}" pattern="dd/MM/yyyy HH:mm"/></td><td data-t="Cliente">${fn:escapeXml(c.cliente)}</td><td data-t="Mesa">${c.mesaNumero}</td>
  <td data-t="Total" class="num"><q:soles valor="${c.total}"/></td><td class="acc"><a class="btn btn-chico" href="${ctx}/pagos?accion=comprobante&id=${c.id}">Ver / imprimir</a></td></tr></c:forEach>
<c:if test="${empty comprobantes}"><tr><td colspan="6" class="vacio">Aún no hay comprobantes.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
