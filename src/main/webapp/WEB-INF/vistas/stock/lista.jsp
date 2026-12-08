<c:set var="titulo" value="Gestión de stock"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Gestión de stock</h1><div class="acciones"><a class="btn" href="${ctx}/stock?accion=historial">Historial</a><a class="btn btn-fuerte" href="${ctx}/stock?accion=nuevo">Nuevo insumo</a></div></div>
<c:if test="${cuentaBajos > 0}"><div class="alerta"><span><strong>${cuentaBajos} ${cuentaBajos == 1 ? 'insumo está' : 'insumos están'} por debajo del stock mínimo.</strong></span>
  <a class="btn btn-chico" href="${ctx}/stock?${soloBajos ? '' : 'bajos=1'}">${soloBajos ? 'Ver todos' : 'Ver solo esos'}</a></div></c:if>
<form class="buscar" method="get" action="${ctx}/stock" role="search"><input type="hidden" name="bajos" value="${soloBajos ? 1 : 0}"><input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar insumo"><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Insumo</th><th>Categoría</th><th class="num">Stock actual</th><th class="num">Stock mínimo</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
<c:forEach items="${insumos}" var="i"><tr class="${i.bajoMinimo ? 'bajo' : ''}">
  <td data-t="Insumo"><strong>${fn:escapeXml(i.nombre)}</strong></td><td data-t="Categoría">${fn:escapeXml(i.categoria)}</td>
  <td data-t="Stock actual" class="num"><fmt:formatNumber value="${i.stockActual}" maxFractionDigits="2"/> ${fn:escapeXml(i.unidad)}</td>
  <td data-t="Stock mínimo" class="num"><fmt:formatNumber value="${i.stockMinimo}" maxFractionDigits="2"/></td>
  <td data-t="Estado"><c:choose><c:when test="${i.bajoMinimo}"><span class="chip rojo">Reponer</span></c:when><c:otherwise><span class="chip ok">Normal</span></c:otherwise></c:choose></td>
  <td class="acc"><a class="btn btn-chico btn-valle" href="${ctx}/stock?accion=mover&id=${i.id}&tipo=ingreso">Ingreso</a><a class="btn btn-chico" href="${ctx}/stock?accion=mover&id=${i.id}&tipo=salida">Salida</a>
    <a class="btn btn-chico" href="${ctx}/stock?accion=historial&id=${i.id}">Historial</a><a class="btn btn-chico" href="${ctx}/stock?accion=editar&id=${i.id}">Editar</a>
    <form method="post" action="${ctx}/stock" data-confirmar="¿Eliminar ${fn:escapeXml(i.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${i.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></td></tr></c:forEach>
<c:if test="${empty insumos}"><tr><td colspan="6" class="vacio">No hay insumos con ese filtro.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
