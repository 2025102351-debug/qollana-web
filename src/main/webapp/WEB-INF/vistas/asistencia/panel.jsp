<%--
  Vista: vistas/asistencia/panel.jsp
  Controlador: AsistenciaServlet
  CUS-19: botones para marcar ingreso y salida, y tabla de asistencia del personal.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Asistencia"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Asistencia</h1>
<p class="sub">Marca tu ingreso al llegar y tu salida al terminar. El horario normal de ingreso es de ${horaDesde}:00 a ${horaHasta}:00.</p>
<section class="panel" style="max-width:560px">
  <c:choose><c:when test="${empty hoy}"><p>Hoy aún no marcaste tu ingreso.</p>
    <form method="post" action="${ctx}/asistencia" class="marcar"><q:csrf/><input type="hidden" name="accion" value="ingreso"><button class="btn btn-valle" type="submit">Marcar ingreso</button></form></c:when>
  <c:otherwise><p>Ingreso: <strong>${fn:substring(hoy.horaIngreso,0,5)}</strong><c:if test="${hoy.fueraHorario}"> <span class="chip sol">Fuera de horario</span></c:if><c:if test="${not empty hoy.horaSalida}"> · Salida: <strong>${fn:substring(hoy.horaSalida,0,5)}</strong></c:if></p>
    <c:if test="${empty hoy.horaSalida}"><form method="post" action="${ctx}/asistencia" class="marcar"><q:csrf/><input type="hidden" name="accion" value="salida"><button class="btn btn-fuerte" type="submit">Marcar salida</button></form></c:if>
    <c:if test="${not empty hoy.horaSalida}"><p class="chip ok">Jornada completa</p></c:if></c:otherwise></c:choose>
</section>
<h2>${admin ? 'Asistencia del personal' : 'Mi asistencia'}</h2>
<form class="filtros" method="get" action="${ctx}/asistencia">
  <label>Desde<input type="date" name="desde" value="${desde}"></label><label>Hasta<input type="date" name="hasta" value="${hasta}"></label>
  <c:if test="${admin}"><label>Trabajador<select name="usuarioId"><option value="0">Todos</option><c:forEach items="${trabajadores}" var="t"><option value="${t.id}" ${quien == t.id ? 'selected' : ''}>${fn:escapeXml(t.nombres)}</option></c:forEach></select></label></c:if>
  <button class="btn" type="submit">Filtrar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Fecha</th><th>Trabajador</th><th>Rol</th><th>Ingreso</th><th>Salida</th><th>Observación</th></tr></thead><tbody>
<c:forEach items="${registros}" var="r"><tr><td data-t="Fecha"><fmt:formatDate value="${r.fecha}" pattern="dd/MM/yyyy"/></td><td data-t="Trabajador"><strong>${fn:escapeXml(r.nombres)}</strong></td><td data-t="Rol">${r.rolNombre}</td>
  <td data-t="Ingreso">${fn:substring(r.horaIngreso,0,5)}</td><td data-t="Salida"><c:choose><c:when test="${empty r.horaSalida}">—</c:when><c:otherwise>${fn:substring(r.horaSalida,0,5)}</c:otherwise></c:choose></td>
  <td data-t="Observación"><c:if test="${r.fueraHorario}"><span class="chip sol">Fuera de horario</span></c:if></td></tr></c:forEach>
<c:if test="${empty registros}"><tr><td colspan="6" class="vacio">No hay registros en ese rango.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
