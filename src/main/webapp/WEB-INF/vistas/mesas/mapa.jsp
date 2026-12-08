<%--
  Vista: vistas/mesas/mapa.jsp
  Controlador: MesasServlet
  Mapa de salón en vivo: link para reservas con QR y WhatsApp, plano SVG del croquis y tarjetas de mesas por zona.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Mapa de salón"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Mapa de salón</h1>
  <c:if test="${permisos.contains('PERFILES')}"><div class="acciones"><a class="btn" href="${ctx}/mesas?accion=nueva">Nueva mesa</a></div></c:if></div>
<c:if test="${permisos.contains('RESERVAS')}"><c:set var="lbTitulo" value="Link para reservas de clientes"/><c:set var="lbTexto" value="Envíalo a quien quiera reservar: verá el ambiente y las mesas libres."/>
<c:set var="lbLink" value="${linkReservas}"/><c:set var="lbId" value="linkReservas"/><c:set var="lbMensaje" value="¡Hola! Mira el ambiente de Qollana Club y reserva tu mesa aquí:"/>
<%@ include file="/WEB-INF/jspf/link.jspf" %></c:if>
<p class="sub">Plano real del local según el croquis. Toca una mesa para ver su pedido o reservarla.</p>
<div class="plano-grid">
  <div class="plano-caja">${plano}
    <p class="plano-ley"><span class="chip ok">Libre</span><span class="chip rojo">Ocupada</span><span class="chip sol">Reservada</span></p>
    <c:if test="${sinUbicar > 0 and permisos.contains('PERFILES')}"><p class="suave">${sinUbicar} mesa(s) sin ubicar en el plano: edítalas e indica su posición X e Y.</p></c:if>
  </div>
  <div>
    <div class="fichas">
      <a class="ficha ${empty zonaSel ? 'activa' : ''}" href="${ctx}/mesas">Todas</a>
      <c:forEach items="Salón principal,Barra,Balcón" var="z"><a class="ficha ${zonaSel == z ? 'activa' : ''}" href="${ctx}/mesas?zona=${fn:replace(z,' ','+')}">${z}</a></c:forEach>
    </div>
    <c:forEach items="Salón principal,Barra,Balcón" var="z">
    <c:if test="${empty zonaSel or zonaSel == z}">
    <section class="zona"><h2>${z}</h2><div class="mesas mesas-chicas">
      <c:forEach items="${mesas}" var="m"><c:if test="${m.zona == z}">
        <a class="mesa ${m.estado}" href="${ctx}/mesas?accion=ver&id=${m.id}">
          <b>Mesa ${fn:escapeXml(m.nombre)}</b><small>${m.capacidad} ${m.capacidad == 1 ? 'persona' : 'personas'}</small><q:estado valor="${m.estado}"/>
          <c:if test="${m.estado == 'ocupada' and not empty m.total}"><small><q:soles valor="${m.total}"/></small></c:if>
          <c:if test="${m.estado == 'reservada' and not empty m.reservaHora}"><small>${fn:substring(m.reservaHora,0,5)} · ${fn:escapeXml(m.reservaCliente)}</small></c:if>
        </a></c:if></c:forEach>
    </div></section></c:if></c:forEach>
  </div>
</div>
<script src="${ctx}/js/qrcode.js?v=4"></script>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
