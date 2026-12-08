<%--
  Vista: vistas/venta/pedido.jsp
  Controlador: VentaServlet
  CUS-06/08: pedido de una mesa: carta, comanda, cliente, promoción, envío a cocina/bar y aviso de reserva con el botón «El cliente llegó».
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Mesa ${fn:escapeXml(m.nombre)}"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Mesa ${fn:escapeXml(m.nombre)} <small class="suave">· ${m.zona}</small></h1><a class="btn" href="${ctx}/venta">Cambiar de mesa</a></div>
<c:if test="${not empty reservaHoy}"><div class="reserva-aviso">
  <p><b>Mesa reservada hoy a las ${fn:substring(reservaHoy.hora,0,5)}</b> para ${fn:escapeXml(reservaHoy.clienteNombre)} (${reservaHoy.personas} personas).
  Si el cliente ya llegó, aunque sea antes o después de su hora, atiéndelo aquí.</p>
  <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="llego"><input type="hidden" name="mesa" value="${m.id}">
    <button class="btn btn-valle" type="submit">El cliente llegó: tomar pedido</button></form></div></c:if>
<div class="venta">
  <section>
    <div class="fichas">
      <button type="button" class="ficha" data-filtro="todos" aria-pressed="true">Todos</button>
      <c:forEach items="${categorias}" var="c"><button type="button" class="ficha" data-filtro="${c.id}" aria-pressed="false">${c.nombre}</button></c:forEach>
    </div>
    <label class="campo" style="margin-bottom:.8rem">Nota para el próximo producto (opcional)<input id="nota-prox" maxlength="120" placeholder="Sin ají, bien cocido, para llevar..."></label>
    <div class="productos">
      <c:forEach items="${productos}" var="p">
        <form method="post" action="${ctx}/venta" class="prod form-prod" data-cat="${p.categoriaId}">
          <q:csrf/><input type="hidden" name="accion" value="agregar"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="productoId" value="${p.id}"><input type="hidden" name="cantidad" value="1"><input type="hidden" name="nota" value=""><input type="hidden" name="cliente" value="${clienteSel}">
          <button type="submit" ${p.disponible ? '' : 'disabled'}><strong>${fn:escapeXml(p.nombre)}</strong><span>${p.disponible ? '' : 'Agotado · '}<q:soles valor="${p.precio}"/></span></button>
        </form>
      </c:forEach>
    </div>
  </section>
  <aside class="comanda" id="comanda">
    <h2>Comanda · Mesa ${fn:escapeXml(m.nombre)}</h2>
    <c:choose><c:when test="${empty pedido}">
      <p class="suave">Aún no hay productos. Toca un producto para empezar el pedido.</p>
      <c:if test="${clienteSel != 0}"><p class="chip info">Cliente seleccionado</p></c:if>
    </c:when><c:otherwise>
      <p class="suave">Atendido por ${fn:escapeXml(pedido.mozoNombre)}</p>
      <ul class="lineas">
      <c:forEach items="${detalles}" var="d"><li class="linea">
        <div><strong>${d.cantidad} × ${fn:escapeXml(d.productoNombre)}</strong><br><small class="suave"><q:soles valor="${d.importe}"/><c:if test="${not empty d.nota}"> · ${fn:escapeXml(d.nota)}</c:if></small>
          <c:if test="${not empty d.enviadoEn}"><br><q:estado valor="${d.estado}"/></c:if>
          <c:if test="${not empty d.incidencia}"><br><small class="chip sol">${fn:escapeXml(d.incidencia)}</small></c:if></div>
        <c:if test="${empty d.enviadoEn}"><div class="ctl">
          <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="delta"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="detalle" value="${d.id}"><input type="hidden" name="delta" value="-1"><button class="btn" aria-label="Quitar uno">−</button></form>
          <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="delta"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="detalle" value="${d.id}"><input type="hidden" name="delta" value="1"><button class="btn" aria-label="Agregar uno">+</button></form>
          <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="quitar"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="detalle" value="${d.id}"><button class="btn btn-peligro" aria-label="Eliminar">✕</button></form>
        </div></c:if>
      </li></c:forEach></ul>
      <div class="totales">
        <div><span>Subtotal</span><span><q:soles valor="${pedido.subtotal}"/></span></div>
        <c:if test="${pedido.descuentoPct.signum() > 0}"><div><span>Descuento ${pedido.descuentoPct}%</span><span>− <q:soles valor="${pedido.descuento}"/></span></div></c:if>
        <div class="total"><span>Total</span><span><q:soles valor="${pedido.total}"/></span></div>
      </div>
      <form method="post" action="${ctx}/venta" class="form" style="margin-bottom:.6rem"><q:csrf/><input type="hidden" name="accion" value="promo"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="pedido" value="${pedido.id}">
        <label>Promoción<select name="promocionId" onchange="this.form.submit()"><option value="0">Sin promoción</option>
          <c:forEach items="${promos}" var="pr"><option value="${pr.id}" ${pr.id == pedido.promocionId ? 'selected' : ''}>${fn:escapeXml(pr.titulo)} (${pr.descuentoPct}%)</option></c:forEach></select></label><noscript><button class="btn">Aplicar</button></noscript></form>
      <form method="post" action="${ctx}/venta" class="form"><q:csrf/><input type="hidden" name="accion" value="cliente"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="pedido" value="${pedido.id}">
        <label>Cliente<select name="clienteId" onchange="this.form.submit()"><option value="0">Sin cliente</option>
          <c:forEach items="${clientes}" var="c"><option value="${c.id}" ${c.id == clienteSel ? 'selected' : ''}>${fn:escapeXml(c.nombre)}</option></c:forEach></select>
          <span class="ayuda"><a href="${ctx}/clientes?accion=nuevo&volver=/venta%3Fmesa%3D${m.id}">Registrar cliente nuevo</a></span></label><noscript><button class="btn">Guardar cliente</button></noscript></form>
      <c:if test="${pedido.pendientes > 0}">
        <form method="post" action="${ctx}/venta"><q:csrf/><input type="hidden" name="accion" value="enviar"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="pedido" value="${pedido.id}"><button class="btn btn-fuerte" type="submit">Enviar a cocina / barra (${pedido.pendientes})</button></form></c:if>
      <c:if test="${usuario.rolNombre == 'Cajero' and pedido.items > 0}"><a class="btn btn-valle" href="${ctx}/pagos?accion=cobrar&pedido=${pedido.id}">Cobrar · <q:soles valor="${pedido.total}"/></a></c:if>
      <form method="post" action="${ctx}/venta" data-confirmar="¿Anular todo el pedido de la mesa ${fn:escapeXml(m.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="anular"><input type="hidden" name="mesa" value="${m.id}"><input type="hidden" name="pedido" value="${pedido.id}"><button class="btn btn-peligro" type="submit">Anular pedido</button></form>
    </c:otherwise></c:choose>
  </aside>
</div>
<a class="btn btn-fuerte fab" href="#comanda">Ver comanda<c:if test="${not empty pedido}"> · <q:soles valor="${pedido.total}"/></c:if></a>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
