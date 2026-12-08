<%--
  Vista: vistas/pagos/cobrar.jsp
  Controlador: PagosServlet
  CUS-12: cobro de un pedido (solo cajero): método de pago, monto recibido y vuelto, tipo de comprobante y documento.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Cobrar mesa ${pedido.mesaNumero}"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Mesa ${pedido.mesaNumero} · <q:soles valor="${pedido.total}"/></h1><a class="btn" href="${ctx}/pagos">Volver a pagos</a></div>
<div class="cobro">
  <section class="panel"><h2 style="margin-top:0">Detalle de la cuenta</h2>
    <ul class="lineas"><c:forEach items="${detalles}" var="d"><li class="linea"><span>${d.cantidad} × ${fn:escapeXml(d.productoNombre)}</span><span><q:soles valor="${d.importe}"/></span></li></c:forEach></ul>
    <div class="totales"><div><span>Subtotal</span><span><q:soles valor="${pedido.subtotal}"/></span></div>
      <c:if test="${pedido.descuentoPct.signum() > 0}"><div><span>Descuento ${pedido.descuentoPct}%</span><span>− <q:soles valor="${pedido.descuento}"/></span></div></c:if>
      <div class="total"><span>Total a cobrar</span><span><q:soles valor="${pedido.total}"/></span></div></div>
    <c:if test="${pedido.pendientes > 0}"><p class="aviso aviso-error">Hay ${pedido.pendientes} productos que aún no se enviaron a cocina/barra.</p></c:if>
  </section>
  <section class="panel">
    <form method="post" action="${ctx}/pagos" class="form" id="form-cobro" data-total="${pedido.total}" novalidate>
      <q:csrf/><input type="hidden" name="accion" value="pagar"><input type="hidden" name="pedido" value="${pedido.id}">
      <fieldset><legend>Método de pago</legend><div class="opciones">
        <label><input type="radio" name="metodo" value="efectivo" ${metodo == 'efectivo' ? 'checked' : ''}>Efectivo</label>
        <label><input type="radio" name="metodo" value="tarjeta" ${metodo == 'tarjeta' ? 'checked' : ''}>Tarjeta</label>
        <label><input type="radio" name="metodo" value="yape_plin" ${metodo == 'yape_plin' ? 'checked' : ''}>Yape / Plin</label></div></fieldset>
      <div id="bloque-efectivo" class="form">
        <label>Monto recibido (S/)<input id="recibido" name="recibido" value="${fn:escapeXml(recibido)}" inputmode="decimal" placeholder="0.00"></label>
        <div><button type="button" class="btn btn-chico" data-exacto="${pedido.total}">Monto exacto</button> <button type="button" class="btn btn-chico" data-exacto="50">50</button> <button type="button" class="btn btn-chico" data-exacto="100">100</button> <button type="button" class="btn btn-chico" data-exacto="200">200</button></div>
        <div>Vuelto: <span class="vuelto" id="vuelto">S/ 0.00</span></div>
      </div>
      <fieldset><legend>Comprobante</legend><div class="opciones">
        <label><input type="radio" name="tipo" value="boleta" ${tipo == 'boleta' ? 'checked' : ''}>Boleta</label>
        <label><input type="radio" name="tipo" value="factura" ${tipo == 'factura' ? 'checked' : ''}>Factura</label>
        <label><input type="radio" name="tipo" value="nota_venta" ${tipo == 'nota_venta' ? 'checked' : ''}>Nota de venta</label></div></fieldset>
      <label><span id="etiqueta-doc">DNI (opcional)</span><input name="documento" value="${fn:escapeXml(documento)}" inputmode="numeric" maxlength="11"></label>
      <label><span id="etiqueta-nombre">Nombre del cliente (opcional)</span><input name="cliente" value="${fn:escapeXml(clienteTxt)}"></label>
      <button class="btn btn-fuerte" type="submit">Generar comprobante</button>
    </form>
    <form method="post" action="${ctx}/pagos" class="form" style="margin-top:.8rem" data-confirmar="¿Registrar que el pago fue rechazado?"><q:csrf/><input type="hidden" name="accion" value="rechazar"><input type="hidden" name="pedido" value="${pedido.id}">
      <input type="hidden" name="metodo" value="tarjeta"><button class="btn btn-peligro" type="submit">El pago con tarjeta fue rechazado</button></form>
  </section>
</div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
