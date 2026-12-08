<%--
  Vista: vistas/cierre/caja.jsp
  Controlador: CierreServlet
  CUS-13: el cajero cierra su caja; el administrador ve en vivo los cobros de cada cajero y aprueba u observa los cierres.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Cierre de caja"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Cierre de caja</h1>
<c:if test="${abiertos > 0}"><p class="alerta">Hay ${abiertos} cuentas abiertas sin cobrar en el restobar.</p></c:if>
<c:choose>
<c:when test="${esCajero}">
<p class="sub">Cuadra lo cobrado hoy con el dinero que tienes en caja.</p>
<div class="dos-col">
  <section class="panel"><h2 style="margin-top:0">Mis cobros de hoy</h2>
    <div class="tabla-wrap"><table class="tabla"><thead><tr><th>Método</th><th class="num">Pagos</th><th class="num">Total</th></tr></thead><tbody>
      <c:forEach items="${resumen}" var="r"><tr><td data-t="Método"><q:estado valor="${r.metodo}"/></td><td data-t="Pagos" class="num">${r.pagos}</td><td data-t="Total" class="num"><q:soles valor="${r.total}"/></td></tr></c:forEach>
      <c:if test="${empty resumen}"><tr><td colspan="3" class="vacio">Todavía no registraste cobros hoy.</td></tr></c:if></tbody></table></div>
    <div class="totales"><div class="total"><span>Total según el sistema</span><span><q:soles valor="${totalHoy}"/></span></div></div></section>
  <section class="panel"><h2 style="margin-top:0">Cerrar mi caja</h2>
    <c:choose><c:when test="${not empty cierreHoy and cierreHoy.estado != 'observado'}">
      <p>Ya cerraste tu caja hoy: <q:estado valor="${cierreHoy.estado}"/></p><p class="suave">Contado <q:soles valor="${cierreHoy.totalContado}"/> · Diferencia <q:soles valor="${cierreHoy.diferencia}"/></p>
    </c:when><c:otherwise>
      <c:if test="${not empty cierreHoy}"><p class="aviso aviso-error">Tu cierre anterior fue observado: ${fn:escapeXml(cierreHoy.observacion)}. Vuelve a cerrar.</p></c:if>
      <form method="post" action="${ctx}/cierre" class="form" data-confirmar="¿Cerrar la caja del día?"><q:csrf/><input type="hidden" name="accion" value="cerrar">
        <label>Dinero contado en caja (S/)<input name="contado" inputmode="decimal" required></label>
        <label>Observación<input name="observacion" maxlength="200"><span class="ayuda">Obligatoria si hay diferencia.</span></label>
        <button class="btn btn-fuerte" type="submit">Cerrar caja</button></form>
    </c:otherwise></c:choose></section>
</div>
</c:when>
<c:when test="${revisor}">
<p class="sub">Vista en vivo de lo que cobra cada cajero hoy. Solo el cajero cierra su caja; aquí apruebas u observas los cierres.</p>
<h2>Cobros de hoy por cajero <span class="suave vivo-ind">En vivo</span></h2>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Cajero</th><th class="num">Pagos</th><th class="num">Efectivo</th><th class="num">Tarjeta</th><th class="num">Yape / Plin</th><th class="num">Total</th><th>Último cobro</th><th>Cierre</th></tr></thead><tbody>
<c:forEach items="${enVivo}" var="v"><tr><td data-t="Cajero"><strong>${fn:escapeXml(v.cajero)}</strong></td><td data-t="Pagos" class="num">${v.pagos}</td>
  <td data-t="Efectivo" class="num"><q:soles valor="${v.efectivo}"/></td><td data-t="Tarjeta" class="num"><q:soles valor="${v.tarjeta}"/></td><td data-t="Yape / Plin" class="num"><q:soles valor="${v.yape}"/></td>
  <td data-t="Total" class="num"><strong><q:soles valor="${v.total}"/></strong></td><td data-t="Último cobro">${v.ultimo}</td>
  <td data-t="Cierre"><c:choose><c:when test="${empty v.cierre}"><span class="chip gris">Caja abierta</span></c:when><c:otherwise><q:estado valor="${v.cierre}"/></c:otherwise></c:choose></td></tr></c:forEach>
<c:if test="${empty enVivo}"><tr><td colspan="8" class="vacio">Todavía no hay cobros hoy.</td></tr></c:if></tbody></table></div>
<h2>Últimos cobros</h2>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Hora</th><th>Cajero</th><th>Mesa</th><th>Método</th><th class="num">Monto</th><th>Estado</th></tr></thead><tbody>
<c:forEach items="${ultimos}" var="u"><tr><td data-t="Hora">${u.hora}</td><td data-t="Cajero">${fn:escapeXml(u.cajero)}</td><td data-t="Mesa">Mesa ${u.mesa}</td>
  <td data-t="Método"><q:estado valor="${u.metodo}"/></td><td data-t="Monto" class="num"><q:soles valor="${u.monto}"/></td><td data-t="Estado"><q:estado valor="${u.estado}"/></td></tr></c:forEach>
<c:if test="${empty ultimos}"><tr><td colspan="6" class="vacio">Sin cobros hoy.</td></tr></c:if></tbody></table></div>
</c:when>
</c:choose>
<h2>${revisor ? 'Cierres de los últimos 30 días' : 'Mis cierres recientes'}</h2>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Fecha</th><th>Cajero</th><th class="num">Sistema</th><th class="num">Contado</th><th class="num">Diferencia</th><th>Estado</th><th><span class="sr">Revisar</span></th></tr></thead><tbody>
<c:forEach items="${cierres}" var="c"><tr><td data-t="Fecha"><fmt:formatDate value="${c.fecha}" pattern="dd/MM/yyyy"/></td><td data-t="Cajero">${fn:escapeXml(c.cajeroNombre)}</td>
  <td data-t="Sistema" class="num"><q:soles valor="${c.totalSistema}"/></td><td data-t="Contado" class="num"><q:soles valor="${c.totalContado}"/></td><td data-t="Diferencia" class="num"><q:soles valor="${c.diferencia}"/></td>
  <td data-t="Estado"><q:estado valor="${c.estado}"/><c:if test="${not empty c.observacion}"><br><small class="suave">${fn:escapeXml(c.observacion)}</small></c:if></td>
  <td class="acc"><c:if test="${revisor and c.estado == 'pendiente'}">
    <form method="post" action="${ctx}/cierre" class="form"><q:csrf/><input type="hidden" name="accion" value="revisar"><input type="hidden" name="id" value="${c.id}"><input name="observacion" placeholder="Motivo (solo si observas)">
      <div class="acc"><button class="btn btn-chico btn-valle" name="decision" value="aprobar">Aprobar</button><button class="btn btn-chico btn-peligro" name="decision" value="observar">Observar</button></div></form></c:if></td></tr></c:forEach>
<c:if test="${empty cierres}"><tr><td colspan="7" class="vacio">Aún no hay cierres.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
