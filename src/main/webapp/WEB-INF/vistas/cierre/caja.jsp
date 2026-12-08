<c:set var="titulo" value="Cierre de caja"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Cierre de caja</h1>
<p class="sub">Cuadra lo cobrado hoy con el dinero que tienes en caja.</p>
<c:if test="${abiertos > 0}"><p class="alerta">Hay ${abiertos} cuentas abiertas sin cobrar en el restobar.</p></c:if>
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
<h2>${revisor ? 'Cierres de los últimos 30 días' : 'Mis cierres recientes'}</h2>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Fecha</th><th>Cajero</th><th class="num">Sistema</th><th class="num">Contado</th><th class="num">Diferencia</th><th>Estado</th><th><span class="sr">Revisar</span></th></tr></thead><tbody>
<c:forEach items="${cierres}" var="c"><tr><td data-t="Fecha"><fmt:formatDate value="${c.fecha}" pattern="dd/MM/yyyy"/></td><td data-t="Cajero">${fn:escapeXml(c.cajeroNombre)}</td>
  <td data-t="Sistema" class="num"><q:soles valor="${c.totalSistema}"/></td><td data-t="Contado" class="num"><q:soles valor="${c.totalContado}"/></td><td data-t="Diferencia" class="num"><q:soles valor="${c.diferencia}"/></td>
  <td data-t="Estado"><q:estado valor="${c.estado}"/><c:if test="${not empty c.observacion}"><br><small class="suave">${fn:escapeXml(c.observacion)}</small></c:if></td>
  <td class="acc"><c:if test="${revisor and c.estado == 'pendiente'}">
    <form method="post" action="${ctx}/cierre" class="form"><q:csrf/><input type="hidden" name="accion" value="revisar"><input type="hidden" name="id" value="${c.id}"><input name="observacion" placeholder="Observación (si observas)">
      <div class="acc"><button class="btn btn-chico btn-valle" name="decision" value="aprobar">Aprobar</button><button class="btn btn-chico btn-peligro" name="decision" value="observar">Observar</button></div></form></c:if></td></tr></c:forEach>
<c:if test="${empty cierres}"><tr><td colspan="7" class="vacio">Aún no hay cierres.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
