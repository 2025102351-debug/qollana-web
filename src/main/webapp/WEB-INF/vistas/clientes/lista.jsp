<%--
  Vista: vistas/clientes/lista.jsp
  Controlador: ClientesServlet
  CUS-05: lista de clientes con buscador.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Clientes"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Clientes</h1><a class="btn btn-fuerte" href="${ctx}/clientes?accion=nuevo">Nuevo cliente</a></div>
<p class="sub">Personas y empresas que consumen en el local. Las empresas que nos venden insumos están en Proveedores.</p>
<form class="buscar" method="get" action="${ctx}/clientes" role="search"><input name="q" value="${fn:escapeXml(q)}" placeholder="Buscar por nombre, documento o teléfono" aria-label="Buscar cliente"><button class="btn" type="submit">Buscar</button></form>
<div class="tabla-wrap"><table class="tabla"><thead><tr><th>Documento</th><th>Tipo</th><th>Nombre</th><th>Teléfono</th><th>Correo</th><th><span class="sr">Acciones</span></th></tr></thead><tbody>
<c:forEach items="${clientes}" var="c"><tr>
  <td data-t="Documento">${c.documento}</td><td data-t="Tipo"><span class="chip ${c.tipo == 'Empresa' ? 'tipo-empresa' : (c.tipo == 'Persona' ? 'tipo-persona' : 'tipo-ruc')}">${c.tipo}</span></td><td data-t="Nombre"><strong>${fn:escapeXml(c.nombre)}</strong></td><td data-t="Teléfono">${fn:escapeXml(c.telefono)}</td><td data-t="Correo">${fn:escapeXml(c.email)}</td>
  <td class="acc"><a class="btn btn-chico" href="${ctx}/clientes?accion=editar&id=${c.id}">Editar</a>
    <form method="post" action="${ctx}/clientes" data-confirmar="¿Eliminar a ${fn:escapeXml(c.nombre)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${c.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></td></tr></c:forEach>
<c:if test="${empty clientes}"><tr><td colspan="6" class="vacio">No hay clientes que coincidan.</td></tr></c:if></tbody></table></div>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
