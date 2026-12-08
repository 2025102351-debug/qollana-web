<%--
  Vista: vistas/proveedores/lista.jsp
  Controlador: ProveedoresServlet
  CUS-16: lista de proveedores con buscador.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Proveedores"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Proveedores</h1><a class="btn btn-fuerte" href="${ctx}/proveedores?accion=nuevo">Nuevo proveedor</a></div>
<form class="buscar" method="get" action="${ctx}/proveedores" role="search"><input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar por razón social o RUC"><select name="activos"><option value="0">Todos</option><option value="1" ${soloActivos ? 'selected' : ''}>Solo activos</option></select><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>RUC</th><th>Razón social</th><th>Teléfono</th><th>Dirección</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
<c:forEach items="${proveedores}" var="p"><tr><td data-t="RUC">${p.ruc}</td><td data-t="Razón social"><strong>${fn:escapeXml(p.razonSocial)}</strong></td><td data-t="Teléfono">${fn:escapeXml(p.telefono)}</td><td data-t="Dirección">${fn:escapeXml(p.direccion)}</td>
  <td data-t="Estado"><span class="chip ${p.activo ? 'on' : 'off'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td>
  <td class="acc"><a class="btn btn-chico" href="${ctx}/proveedores?accion=editar&id=${p.id}">Editar</a>
    <form method="post" action="${ctx}/proveedores" data-confirmar="¿Eliminar a ${fn:escapeXml(p.razonSocial)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${p.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></td></tr></c:forEach>
<c:if test="${empty proveedores}"><tr><td colspan="6" class="vacio">No hay proveedores.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
