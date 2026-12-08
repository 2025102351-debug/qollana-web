<%--
  Vista: vistas/stock/lista.jsp
  Controlador: StockServlet
  CUS-15: insumos por área (cocina, bar y general) con stock actual y mínimo, alerta de los que están bajo el mínimo y accesos a ingreso/salida. Cocina y bar solo ven su área.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Gestión de stock"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<c:set var="nomArea" value="${areaFija == 'bar' ? 'del bar' : areaFija == 'cocina' ? 'de cocina' : ''}"/>
<div class="barra"><h1>Gestión de stock ${nomArea}</h1><div class="acciones"><a class="btn" href="${ctx}/stock?accion=historial">Historial</a><a class="btn btn-fuerte" href="${ctx}/stock?accion=nuevo">Nuevo insumo</a></div></div>
<c:if test="${cuentaBajos > 0}"><div class="alerta"><span><strong>${cuentaBajos} ${cuentaBajos == 1 ? 'insumo está' : 'insumos están'} por debajo del stock mínimo.</strong></span>
  <a class="btn btn-chico" href="${ctx}/stock?area=${area}${soloBajos ? '' : '&bajos=1'}">${soloBajos ? 'Ver todos' : 'Ver solo esos'}</a></div></c:if>
<c:choose><c:when test="${not empty areaFija}"><p class="sub">Solo ves y mueves el stock ${nomArea}. Cada área tiene su propio stock para evitar equivocaciones.</p></c:when>
<c:otherwise><p class="sub">Cada área tiene su propio stock: cocina y bar solo ven el suyo.</p><div class="fichas">
  <a class="ficha ${empty area ? 'activa' : ''}" href="${ctx}/stock">Todas</a>
  <a class="ficha ${area == 'cocina' ? 'activa' : ''}" href="${ctx}/stock?area=cocina">Cocina</a>
  <a class="ficha ${area == 'bar' ? 'activa' : ''}" href="${ctx}/stock?area=bar">Bar</a>
  <a class="ficha ${area == 'general' ? 'activa' : ''}" href="${ctx}/stock?area=general">General</a></div></c:otherwise></c:choose>
<form class="buscar" method="get" action="${ctx}/stock" role="search"><input type="hidden" name="bajos" value="${soloBajos ? 1 : 0}"><input type="hidden" name="area" value="${area}"><input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar insumo"><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Insumo</th><th>Área</th><th>Categoría</th><th class="num">Stock actual</th><th class="num">Stock mínimo</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
<c:forEach items="${insumos}" var="i"><tr class="${i.bajoMinimo ? 'bajo' : ''}">
  <td data-t="Insumo"><strong>${fn:escapeXml(i.nombre)}</strong></td>
  <td data-t="Área"><span class="chip area-${i.area}">${i.area == 'bar' ? 'Bar' : i.area == 'general' ? 'General' : 'Cocina'}</span></td><td data-t="Categoría">${fn:escapeXml(i.categoria)}</td>
  <td data-t="Stock actual" class="num"><fmt:formatNumber value="${i.stockActual}" maxFractionDigits="2"/> ${fn:escapeXml(i.unidad)}</td>
  <td data-t="Stock mínimo" class="num"><fmt:formatNumber value="${i.stockMinimo}" maxFractionDigits="2"/></td>
  <td data-t="Estado"><c:choose><c:when test="${i.bajoMinimo}"><span class="chip rojo">Reponer</span></c:when><c:otherwise><span class="chip ok">Normal</span></c:otherwise></c:choose></td>
  <td class="acc"><a class="btn btn-chico btn-valle" href="${ctx}/stock?accion=mover&id=${i.id}&tipo=ingreso">Ingreso</a><a class="btn btn-chico" href="${ctx}/stock?accion=mover&id=${i.id}&tipo=salida">Salida</a>
    <a class="btn btn-chico" href="${ctx}/stock?accion=historial&id=${i.id}">Historial</a><a class="btn btn-chico" href="${ctx}/stock?accion=editar&id=${i.id}">Editar</a>
    <form method="post" action="${ctx}/stock" data-confirmar="¿Eliminar ${fn:escapeXml(i.nombre)} (${i.area})?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${i.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></td></tr></c:forEach>
<c:if test="${empty insumos}"><tr><td colspan="7" class="vacio">No hay insumos con ese filtro.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
