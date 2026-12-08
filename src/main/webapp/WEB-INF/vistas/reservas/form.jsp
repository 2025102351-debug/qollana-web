<%--
  Vista: vistas/reservas/form.jsp
  Controlador: ReservasServlet
  CUS-04: formulario de nueva reserva o edición (cliente, mesa, fecha, hora y personas).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Reserva"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${r.id == 0 ? 'Nueva reserva' : 'Editar reserva'}</h1>
<form method="post" action="${ctx}/reservas" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${r.id}">
  <label>Cliente<select name="clienteId" required><option value="">Elige un cliente</option>
    <c:forEach items="${clientes}" var="c"><option value="${c.id}" ${c.id == r.clienteId ? 'selected' : ''}>${fn:escapeXml(c.nombre)} · ${c.documento}</option></c:forEach></select>
    <span class="ayuda">¿Cliente nuevo? <a href="${ctx}/clientes?accion=nuevo&volver=/reservas%3Faccion%3Dnueva">Regístralo aquí</a> y vuelves a esta pantalla.</span></label>
  <label>Mesa<select name="mesaId" required><option value="">Elige una mesa</option>
    <c:forEach items="${mesas}" var="m"><option value="${m.id}" ${m.id == r.mesaId ? 'selected' : ''}>Mesa ${fn:escapeXml(m.nombre)} · ${m.zona} · ${m.capacidad} personas</option></c:forEach></select></label>
  <div class="tres">
    <label>Fecha<input type="date" name="fecha" value="${r.fecha}" required></label>
    <label>Hora<input type="time" name="hora" value="${r.hora}" required></label>
    <label>Personas<input name="personas" value="${r.personas}" inputmode="numeric" required></label>
  </div>
  <div class="acciones-form"><a class="btn" href="${ctx}/reservas">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar reserva</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
