<%--
  Vista: vistas/mesas/detalle.jsp
  Controlador: MesasServlet
  Detalle de una mesa: estado, pedido abierto o reserva, botón «El cliente llegó» si está reservada, y accesos a Venta y Reservas.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Mesa ${fn:escapeXml(m.nombre)}"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Mesa ${fn:escapeXml(m.nombre)}</h1><q:estado valor="${m.estado}"/></div>
<p class="sub">${m.zona} · ${m.capacidad} personas<c:if test="${not empty m.total}"> · Cuenta actual: <q:soles valor="${m.total}"/></c:if></p>
<div class="panel form">
  <c:choose><c:when test="${permisos.contains('VENTA') and m.estado == 'reservada' and not empty m.reservaHora}">
    <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="llego"><input type="hidden" name="mesa" value="${m.id}">
      <button class="btn btn-fuerte" type="submit">El cliente llegó: tomar pedido</button></form></c:when>
  <c:when test="${permisos.contains('VENTA')}"><a class="btn btn-fuerte" href="${ctx}/venta?mesa=${m.id}">${m.estado == 'ocupada' ? 'Ver o agregar pedido' : 'Tomar pedido'}</a></c:when></c:choose>
  <c:if test="${permisos.contains('RESERVAS') and m.estado != 'ocupada'}"><a class="btn" href="${ctx}/reservas?accion=nueva&mesa=${m.id}">Reservar esta mesa</a></c:if>
  <c:if test="${esCajero and not empty pedido}"><a class="btn btn-fuerte" href="${ctx}/pagos?accion=cobrar&pedido=${pedido.id}">Cobrar esta mesa</a></c:if>
  <c:if test="${esCajero and empty pedido}"><p class="suave">Esta mesa no tiene una cuenta por cobrar.</p></c:if>
  <c:if test="${m.estado != 'ocupada' and (permisos.contains('VENTA') or permisos.contains('RESERVAS'))}">
    <form method="post" action="${ctx}/mesas" class="en-linea"><q:csrf/><input type="hidden" name="accion" value="estado"><input type="hidden" name="id" value="${m.id}">
      <c:if test="${m.estado == 'reservada'}"><input type="hidden" name="estado" value="libre"><button class="btn" type="submit">Liberar mesa</button></c:if>
      <c:if test="${m.estado == 'libre'}"><input type="hidden" name="estado" value="reservada"><button class="btn" type="submit">Marcar como reservada</button></c:if></form>
  </c:if>
  <c:if test="${m.estado == 'reservada' and not empty m.reservaHora}"><p class="suave">Reserva de hoy a las ${fn:substring(m.reservaHora,0,5)} a nombre de ${fn:escapeXml(m.reservaCliente)}.</p></c:if>
  <c:if test="${permisos.contains('PERFILES')}">
    <div class="acciones-form" style="justify-content:flex-start"><a class="btn btn-chico" href="${ctx}/mesas?accion=editar&id=${m.id}">Editar mesa</a>
      <form method="post" action="${ctx}/mesas" data-confirmar="¿Eliminar la mesa ${fn:escapeXml(m.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${m.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar mesa</button></form></div>
  </c:if>
  <a class="btn" href="${ctx}/mesas">Volver al mapa</a>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
