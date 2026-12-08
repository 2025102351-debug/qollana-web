<%--
  Vista: vistas/compras/lista.jsp
  Controlador: ComprasServlet
  CUS-17: lista de compras registradas.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Compras"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Compras</h1><a class="btn btn-fuerte" href="${ctx}/compras?accion=nueva">Registrar compra</a></div>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>N.°</th><th>Fecha</th><th>Proveedor</th><th class="num">Líneas</th><th class="num">Total</th><th>Estado</th><th><span class="sr">Ver</span></th></tr></thead><tbody>
<c:forEach items="${compras}" var="c"><tr><td data-t="N.°">#${c.id}</td><td data-t="Fecha"><fmt:formatDate value="${c.fecha}" pattern="dd/MM/yyyy"/></td><td data-t="Proveedor"><strong>${fn:escapeXml(c.proveedorNombre)}</strong></td>
  <td data-t="Líneas" class="num">${c.lineas}</td><td data-t="Total" class="num"><q:soles valor="${c.total}"/></td><td data-t="Estado"><q:estado valor="${c.estado}"/></td>
  <td class="acc"><a class="btn btn-chico" href="${ctx}/compras?accion=ver&id=${c.id}">Ver detalle</a></td></tr></c:forEach>
<c:if test="${empty compras}"><tr><td colspan="7" class="vacio">Aún no hay compras registradas.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
