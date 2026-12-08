<%--
  Vista: vistas/venta/elegir.jsp
  Controlador: VentaServlet
  CUS-06: elegir mesa en el croquis o en la lista para tomar o continuar un pedido. Se actualiza en vivo.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Registro de venta"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Registro de venta</h1>
<p class="sub">Elige la mesa en el plano o en la lista para tomar o continuar un pedido.</p>
<div class="plano-grid">
  <div class="plano-caja">${plano}
    <p class="plano-ley"><span class="chip ok">Libre</span><span class="chip rojo">Ocupada</span><span class="chip sol">Reservada</span></p></div>
  <div class="mesas mesas-chicas">
  <c:forEach items="${mesas}" var="m">
    <a class="mesa ${m.estado}" href="${ctx}/venta?mesa=${m.id}"><b>Mesa ${fn:escapeXml(m.nombre)}</b><small>${m.zona}</small><q:estado valor="${m.estado}"/>
      <c:if test="${not empty m.total}"><small><q:soles valor="${m.total}"/></small></c:if></a>
  </c:forEach>
  </div>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
