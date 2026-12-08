<c:set var="titulo" value="Perfiles"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Perfiles</h1><a class="btn btn-fuerte" href="${ctx}/perfiles?accion=nuevo">Nuevo perfil</a></div>
<form class="buscar" method="get" action="${ctx}/perfiles" role="search">
  <input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar por nombre o usuario" aria-label="Buscar perfil"><button class="btn" type="submit">Buscar</button>
</form>
<div class="tabla-wrap"><table class="tabla">
  <thead><tr><th>Nombre</th><th>Usuario</th><th>Rol</th><th>Módulos habilitados</th><th>Estado</th><th><span class="sr">Acciones</span></th></tr></thead>
  <tbody>
  <c:forEach items="${usuarios}" var="x">
  <tr>
    <td data-t="Nombre"><strong>${fn:escapeXml(x.nombres)}</strong></td>
    <td data-t="Usuario">${x.usuario}</td>
    <td data-t="Rol">${x.rolNombre}</td>
    <td data-t="Módulos">${fn:length(x.listaModulos)} de ${totalModulos}</td>
    <td data-t="Estado"><span class="chip ${x.activo ? 'on' : 'off'}">${x.activo ? 'Activo' : 'Inactivo'}</span></td>
    <td class="acc">
      <a class="btn btn-chico" href="${ctx}/perfiles?accion=editar&id=${x.id}">Editar</a>
      <form method="post" action="${ctx}/perfiles" data-confirmar="¿Eliminar el perfil de ${fn:escapeXml(x.nombres)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${x.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form>
    </td>
  </tr>
  </c:forEach>
  <c:if test="${empty usuarios}"><tr><td colspan="6" class="vacio">No hay perfiles que coincidan con la búsqueda.</td></tr></c:if>
  </tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
