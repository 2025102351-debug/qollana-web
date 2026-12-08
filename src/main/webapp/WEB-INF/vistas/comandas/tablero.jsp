<%--
  Vista: vistas/comandas/tablero.jsp
  Controlador: ComandasServlet
  CUS-07/09/10: tablero de comandas en vivo. Cocina y bar: Empezar a preparar y Pedido listo. Mozo: Marcar entregado y Pedido incorrecto. Otros roles: solo lectura.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Comandas"/><c:set var="vivo" value="1"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Comandas</h1><span class="suave vivo-ind">En vivo: se actualiza sola</span></div>
<c:if test="${not destinoFijo and not esMozo}"><p class="sub">Vista de solo lectura: cocina y bar preparan, y el mozo entrega.</p></c:if>
<c:if test="${not destinoFijo}"><div class="fichas">
  <a class="ficha ${empty destino ? 'activa' : ''}" href="${ctx}/comandas">Todo</a>
  <a class="ficha ${destino == 'cocina' ? 'activa' : ''}" href="${ctx}/comandas?destino=cocina">Cocina</a>
  <a class="ficha ${destino == 'bar' ? 'activa' : ''}" href="${ctx}/comandas?destino=bar">Barra</a></div></c:if>
<c:choose>
  <c:when test="${destinoFijo}"><c:set var="columnas" value="nuevos:Nuevo,preparando:En preparación,listos:Listo (esperando al mozo)"/></c:when>
  <c:otherwise><c:set var="columnas" value="nuevos:Nuevo,preparando:En preparación,listos:Listo para servir,entregados:Entregado"/></c:otherwise>
</c:choose>
<div class="tablero">
<c:forEach items="${columnas}" var="cc"><c:set var="clave" value="${fn:split(cc,':')[0]}"/>
  <section class="col col-${clave}"><h2>${fn:split(cc,':')[1]} <span class="chip gris">${fn:length(requestScope[clave])}</span></h2>
  <c:forEach items="${requestScope[clave]}" var="d">
    <article class="cmd ${(clave=='nuevos' or clave=='preparando') and d.minutos >= 15 ? 'lento' : ''}">
      <strong>${d.cantidad} × ${fn:escapeXml(d.productoNombre)}</strong>
      <span class="meta">Mesa ${d.mesaNumero} · ${d.destino == 'bar' ? 'Barra' : 'Cocina'} · ${fn:escapeXml(d.mozoNombre)} · hace ${d.minutos} min</span>
      <c:if test="${not empty d.nota}"><span class="meta">Nota: ${fn:escapeXml(d.nota)}</span></c:if>
      <c:if test="${not empty d.incidencia}"><span class="inc">${fn:escapeXml(d.incidencia)}</span></c:if>
      <c:set var="accionBoton" value="${destinoFijo ? (clave == 'nuevos' ? 'preparar' : clave == 'preparando' ? 'listo' : '') : (esMozo and clave == 'listos' ? 'entregar' : '')}"/>
      <c:if test="${not empty accionBoton}">
        <form method="post" action="${ctx}/comandas"><q:csrf/><input type="hidden" name="accion" value="${accionBoton}"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="destino" value="${destino}">
          <button class="btn btn-fuerte btn-chico" type="submit">${accionBoton == 'preparar' ? 'Empezar a preparar' : accionBoton == 'listo' ? 'Pedido listo' : 'Marcar entregado'}</button></form>
      </c:if>
      <c:if test="${esMozo and (clave == 'listos' or clave == 'entregados')}">
      <details><summary>Pedido incorrecto</summary>
        <form method="post" action="${ctx}/comandas"><q:csrf/><input type="hidden" name="accion" value="devolver"><input type="hidden" name="id" value="${d.id}"><input type="hidden" name="destino" value="${destino}">
          <input name="motivo" placeholder="Motivo (ej. llegó frío, no es lo pedido)" required><button class="btn btn-chico btn-peligro" type="submit">Devolver a cocina/barra</button></form></details>
      </c:if>
    </article></c:forEach>
  <c:if test="${empty requestScope[clave]}"><p class="vacio">Sin productos</p></c:if></section>
</c:forEach></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
