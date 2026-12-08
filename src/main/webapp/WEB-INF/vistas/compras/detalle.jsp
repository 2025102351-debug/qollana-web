<%--
  Vista: vistas/compras/detalle.jsp
  Controlador: ComprasServlet
  CUS-17: detalle de una compra con sus líneas e incidencia.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Compra #${c.id}"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Compra #${c.id}</h1><a class="btn" href="${ctx}/compras">Volver a compras</a></div>
<p class="sub">${fn:escapeXml(c.proveedorNombre)} · <fmt:formatDate value="${c.fecha}" pattern="dd/MM/yyyy"/> · registrada por ${fn:escapeXml(c.usuarioNombre)} · <q:estado valor="${c.estado}"/></p>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Insumo</th><th class="num">Cantidad</th><th class="num">Costo unit.</th><th class="num">Importe</th></tr></thead><tbody>
<c:forEach items="${lineas}" var="l"><tr><td data-t="Insumo"><strong>${fn:escapeXml(l.insumoNombre)}</strong></td><td data-t="Cantidad" class="num"><fmt:formatNumber value="${l.cantidad}" maxFractionDigits="2"/> ${fn:escapeXml(l.unidad)}</td>
  <td data-t="Costo" class="num"><q:soles valor="${l.costoUnit}"/></td><td data-t="Importe" class="num"><q:soles valor="${l.importe}"/></td></tr></c:forEach>
<tr><td colspan="3" class="num"><strong>Total</strong></td><td class="num"><strong><q:soles valor="${c.total}"/></strong></td></tr></tbody></table></div>
<h2>Incidencia</h2>
<form method="post" action="${ctx}/compras" class="form ancho"><q:csrf/><input type="hidden" name="accion" value="incidencia"><input type="hidden" name="id" value="${c.id}">
  <label>Detalle (déjalo vacío si no hubo incidencia)<input name="texto" value="${fn:escapeXml(c.incidencia)}"></label><div class="acciones-form"><button class="btn btn-fuerte" type="submit">Guardar incidencia</button></div></form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
