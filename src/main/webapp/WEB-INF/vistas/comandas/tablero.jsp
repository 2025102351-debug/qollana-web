<c:set var="titulo" value="Comandas"/><c:set var="refrescar" value="30"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Comandas</h1><span class="suave">Se actualiza solo cada 30 segundos</span></div>
<c:if test="${not destinoFijo}"><div class="fichas">
  <a class="ficha ${empty destino ? 'activa' : ''}" href="${ctx}/comandas">Todo</a>
  <a class="ficha ${destino == 'cocina' ? 'activa' : ''}" href="${ctx}/comandas?destino=cocina">Cocina</a>
  <a class="ficha ${destino == 'bar' ? 'activa' : ''}" href="${ctx}/comandas?destino=bar">Barra</a></div></c:if>
<c:set var="columnas" value="nuevos:Nuevo,preparando:En preparación,listos:Listo para servir,entregados:Entregado"/>
<div class="tablero">
<c:forEach items="${columnas}" var="cc"><c:set var="clave" value="${fn:split(cc,':')[0]}"/>
  <section class="col"><h2>${fn:split(cc,':')[1]} <span class="chip gris">${fn:length(requestScope[clave])}</span></h2>
  <c:forEach items="${requestScope[clave]}" var="d">
    <article class="cmd ${(clave=='nuevos' or clave=='preparando') and d.minutos >= 15 ? 'lento' : ''}">
      <strong>${d.cantidad} × ${fn:escapeXml(d.productoNombre)}</strong>
      <span class="meta">Mesa ${d.mesaNumero} · ${d.destino == 'bar' ? 'Barra' : 'Cocina'} · ${fn:escapeXml(d.mozoNombre)} · hace ${d.minutos} min</span>
      <c:if test="${not empty d.nota}"><span class="meta">Nota: ${fn:escapeXml(d.nota)}</span></c:if>
      <c:if test="${not empty d.incidencia}"><span class="inc">${fn:escapeXml(d.incidencia)}</span></c:if>
      <c:if test="${clave != 'entregados'}">
        <form method="post" action="${ctx}/comandas"><q:csrf/><input type="hidden" name="accion" value="avanzar"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="destino" value="${destino}">
          <button class="btn btn-fuerte btn-chico" type="submit">${clave == 'nuevos' ? 'Empezar a preparar' : clave == 'preparando' ? 'Marcar listo' : 'Marcar entregado'}</button></form>
      </c:if>
      <details><summary>${clave == 'listos' or clave == 'entregados' ? 'Pedido incorrecto' : 'Reportar incidencia'}</summary>
        <c:choose><c:when test="${clave == 'listos' or clave == 'entregados'}">
          <form method="post" action="${ctx}/comandas"><q:csrf/><input type="hidden" name="accion" value="devolver"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="destino" value="${destino}">
            <input name="motivo" placeholder="Motivo (ej. llegó frío, no es lo pedido)" required><button class="btn btn-chico btn-peligro" type="submit">Devolver a cocina/barra</button></form>
        </c:when><c:otherwise>
          <form method="post" action="${ctx}/comandas"><q:csrf/><input type="hidden" name="accion" value="incidencia"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="destino" value="${destino}">
            <input name="texto" placeholder="Ej. falta de insumo" required><label class="check"><input type="checkbox" name="agotar" value="1"><span>Marcar producto como agotado</span></label><button class="btn btn-chico" type="submit">Guardar incidencia</button></form>
        </c:otherwise></c:choose></details>
    </article></c:forEach>
  <c:if test="${empty requestScope[clave]}"><p class="vacio">Sin productos</p></c:if></section>
</c:forEach></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
