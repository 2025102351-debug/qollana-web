<%--
  Vista: vistas/productos/lista.jsp
  Controlador: ProductosServlet
  CUS-14: carta de productos con filtros por categoría, búsqueda y acciones (editar, agotar, eliminar).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Productos y carta"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Productos y carta</h1>
  <div class="acciones"><a class="btn" href="${ctx}/productos?accion=catnueva">Nueva categoría</a><a class="btn btn-fuerte" href="${ctx}/productos?accion=nuevo&categoria=${categoriaSel}">Nuevo producto</a></div></div>
<div class="fichas">
  <a class="ficha ${categoriaSel == 0 ? 'activa' : ''}" href="${ctx}/productos">Todos</a>
  <c:forEach items="${categorias}" var="c"><a class="ficha ${categoriaSel == c.id ? 'activa' : ''}" href="${ctx}/productos?categoria=${c.id}">${c.nombre} (${c.productos})</a></c:forEach>
</div>
<form class="buscar" method="get" action="${ctx}/productos" role="search"><input type="hidden" name="categoria" value="${categoriaSel}">
  <input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar producto" aria-label="Buscar producto"><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla">
  <thead><tr><th>Producto</th><th>Categoría</th><th>Destino</th><th class="num">Precio</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
  <c:forEach items="${productos}" var="p"><tr>
    <td data-t="Producto"><strong>${fn:escapeXml(p.nombre)}</strong></td><td data-t="Categoría">${p.categoriaNombre}</td>
    <td data-t="Destino">${p.destino == 'bar' ? 'Barra' : 'Cocina'}</td><td data-t="Precio" class="num"><q:soles valor="${p.precio}"/></td>
    <td data-t="Estado"><c:choose><c:when test="${not p.activo}"><span class="chip gris">Fuera de carta</span></c:when><c:when test="${p.disponible}"><span class="chip ok">Disponible</span></c:when><c:otherwise><span class="chip rojo">Agotado</span></c:otherwise></c:choose></td>
    <td class="acc">
      <form method="post" action="${ctx}/productos"><q:csrf/><input type="hidden" name="accion" value="alternar"><input type="hidden" name="id" value="${p.id}"><button class="btn btn-chico" type="submit">${p.disponible ? 'Marcar agotado' : 'Marcar disponible'}</button></form>
      <a class="btn btn-chico" href="${ctx}/productos?accion=editar&id=${p.id}">Editar</a>
      <form method="post" action="${ctx}/productos" data-confirmar="¿Eliminar ${fn:escapeXml(p.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${p.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form>
    </td></tr></c:forEach>
  <c:if test="${empty productos}"><tr><td colspan="6" class="vacio">No hay productos con ese filtro.</td></tr></c:if></tbody></table></div>
<h2>Categorías</h2>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Categoría</th><th>Destino de la comanda</th><th class="num">Productos</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
  <c:forEach items="${categorias}" var="c"><tr>
    <td data-t="Categoría"><strong>${fn:escapeXml(c.nombre)}</strong></td><td data-t="Destino">${c.destino == 'bar' ? 'Barra' : 'Cocina'}</td><td data-t="Productos" class="num">${c.productos}</td>
    <td class="acc"><a class="btn btn-chico" href="${ctx}/productos?accion=cateditar&id=${c.id}">Editar</a>
      <form method="post" action="${ctx}/productos" data-confirmar="¿Eliminar la categoría ${fn:escapeXml(c.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="cateliminar"><input type="hidden" name="id" value="${c.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></td></tr></c:forEach>
</tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
