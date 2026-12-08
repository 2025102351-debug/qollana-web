<%--
  Vista: vistas/pagos/comprobante.jsp
  Controlador: PagosServlet
  CUS-11: comprobante emitido listo para imprimir (serie, número, detalle, subtotal, IGV 18 % y total).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="${c.codigo}"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra no-imprimir"><h1>Comprobante emitido</h1><div class="acciones"><button class="btn btn-fuerte" type="button" data-imprimir>Imprimir</button><a class="btn" href="${ctx}/pagos">Seguir cobrando</a></div></div>
<div class="ticket">
  <h2>Qollana Club</h2><div class="centro">Restobar · Tarma<br>${c.tipoTexto}<br><strong>${c.codigo}</strong></div><hr>
  <div>Fecha: <fmt:formatDate value="${c.emitidoEn}" pattern="dd/MM/yyyy HH:mm"/></div><div>Mesa: ${c.mesaNumero}</div>
  <div>Cliente: ${fn:escapeXml(c.cliente)}</div><c:if test="${not empty c.documento}"><div>${fn:length(c.documento) == 11 ? 'RUC' : 'DNI'}: ${c.documento}</div></c:if><hr>
  <c:forEach items="${detalles}" var="d"><div class="fila"><span>${d.cantidad} ${fn:escapeXml(d.productoNombre)}</span><span><fmt:formatNumber value="${d.importe}" minFractionDigits="2" maxFractionDigits="2"/></span></div></c:forEach><hr>
  <div class="fila"><span>Op. gravada</span><span><fmt:formatNumber value="${c.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></span></div>
  <div class="fila"><span>IGV 18%</span><span><fmt:formatNumber value="${c.igv}" minFractionDigits="2" maxFractionDigits="2"/></span></div>
  <div class="fila"><strong>TOTAL S/</strong><strong><fmt:formatNumber value="${c.total}" minFractionDigits="2" maxFractionDigits="2"/></strong></div><hr>
  <div class="centro">¡Gracias por su visita!</div>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
