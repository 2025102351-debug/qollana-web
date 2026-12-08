<%--
  Vista: vistas/reservas/lista.jsp
  Controlador: ReservasServlet
  CUS-04: reservas con filtros, botones Llegó (a cualquier hora del día), Cambiar hora, Editar, Cancelar y Eliminar, y el generador del link para clientes.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Reservas"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Reservas</h1><a class="btn btn-fuerte" href="${ctx}/reservas?accion=nueva">Nueva reserva</a></div>
<p class="sub">Si el cliente llega antes o después de su hora, pulsa <b>Llegó</b> igual, o usa <b>Cambiar hora</b> si avisó que vendrá a otra hora.</p>
<c:set var="lbTitulo" value="Link para reservas de clientes"/><c:set var="lbTexto" value="Envíalo por WhatsApp a quien quiera reservar: verá el ambiente y las mesas libres."/>
<c:set var="lbLink" value="${linkReservas}"/><c:set var="lbId" value="linkReservasR"/><c:set var="lbMensaje" value="¡Hola! Mira el ambiente de Qollana Club y reserva tu mesa aquí:"/>
<%@ include file="/WEB-INF/jspf/link.jspf" %>
<form class="filtros" method="get" action="${ctx}/reservas">
  <label>Desde<input type="date" name="desde" value="${desde}"></label>
  <label>Estado<select name="estado"><option value="">Todos</option><c:forEach items="confirmada,atendida,cancelada" var="e"><option value="${e}" ${estadoSel == e ? 'selected' : ''}>${e}</option></c:forEach></select></label>
  <button class="btn" type="submit">Filtrar</button>
</form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Fecha</th><th>Hora</th><th>Cliente</th><th>Mesa</th><th class="num">Personas</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
<c:forEach items="${reservas}" var="r"><tr>
  <td data-t="Fecha"><fmt:formatDate value="${r.fecha}" pattern="dd/MM/yyyy"/></td><td data-t="Hora">${fn:substring(r.hora,0,5)}</td>
  <td data-t="Cliente"><strong>${fn:escapeXml(r.clienteNombre)}</strong><br><small class="suave">${fn:escapeXml(r.clienteTelefono)}</small></td>
  <td data-t="Mesa">Mesa ${r.mesaNumero} · ${r.zona}</td><td data-t="Personas" class="num">${r.personas}</td><td data-t="Estado"><q:estado valor="${r.estado}"/></td>
  <td class="acc">
    <c:if test="${r.estado == 'confirmada'}">
      <form method="post" action="${ctx}/reservas"><q:csrf/><input type="hidden" name="accion" value="estado"><input type="hidden" name="id" value="${r.id}"><input type="hidden" name="estado" value="atendida"><button class="btn btn-chico btn-valle" type="submit">Llegó</button></form>
      <details class="mover-hora"><summary class="btn btn-chico">Cambiar hora</summary>
        <form method="post" action="${ctx}/reservas" class="en-linea"><q:csrf/><input type="hidden" name="accion" value="hora"><input type="hidden" name="id" value="${r.id}">
          <input type="time" name="hora" value="${fn:substring(r.hora,0,5)}" required aria-label="Nueva hora"><button class="btn btn-chico btn-fuerte" type="submit">Guardar</button></form></details>
      <a class="btn btn-chico" href="${ctx}/reservas?accion=editar&id=${r.id}">Editar</a>
      <form method="post" action="${ctx}/reservas" data-confirmar="¿Cancelar esta reserva?"><q:csrf/><input type="hidden" name="accion" value="estado"><input type="hidden" name="id" value="${r.id}"><input type="hidden" name="estado" value="cancelada"><button class="btn btn-chico" type="submit">Cancelar</button></form>
    </c:if>
    <form method="post" action="${ctx}/reservas" data-confirmar="¿Eliminar esta reserva?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${r.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form>
  </td></tr></c:forEach>
<c:if test="${empty reservas}"><tr><td colspan="7" class="vacio">No hay reservas desde esa fecha.</td></tr></c:if></tbody></table></div>
<script src="${ctx}/js/qrcode.js?v=4"></script>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
