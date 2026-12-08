<c:set var="titulo" value="Pagos y comprobantes"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Pagos y comprobantes</h1><a class="btn" href="${ctx}/pagos?accion=historial">Comprobantes emitidos</a></div>
<p class="sub">Elige la cuenta que vas a cobrar.</p>
<div class="pendientes">
<c:forEach items="${pedidos}" var="p"><div class="pend"><strong>Mesa ${p.mesaNumero} · ${p.zona}</strong><b><q:soles valor="${p.total}"/></b>
  <span class="suave">${p.items} productos · Atendió ${fn:escapeXml(p.mozoNombre)}<c:if test="${p.pendientes > 0}"> · ${p.pendientes} sin enviar</c:if></span>
  <a class="btn btn-fuerte" href="${ctx}/pagos?accion=cobrar&pedido=${p.id}">Cobrar</a></div></c:forEach>
</div>
<c:if test="${empty pedidos}"><div class="vacio-caja">No hay cuentas abiertas por cobrar.</div></c:if>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
