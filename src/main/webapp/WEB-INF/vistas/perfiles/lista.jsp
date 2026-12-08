<%--
  Vista: vistas/perfiles/lista.jsp
  Controlador: PerfilesServlet
  CUS-18: usuarios con rol, estado y acciones; link para el personal y botón Enviar acceso por WhatsApp a cada trabajador.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Perfiles"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Perfiles</h1><a class="btn btn-fuerte" href="${ctx}/perfiles?accion=nuevo">Nuevo perfil</a></div>
<c:set var="lbTitulo" value="Link para el personal"/><c:set var="lbTexto" value="Compártelo con tus trabajadores para que entren a la app desde su celular con su usuario."/>
<c:set var="lbLink" value="${linkPersonal}"/><c:set var="lbId" value="linkPersonal"/><c:set var="lbMensaje" value="Hola, este es el link de la app de Qollana Club. Conéctate al Wi-Fi del local y entra con tu usuario:"/>
<%@ include file="/WEB-INF/jspf/link.jspf" %>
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
      <c:if test="${x.activo}"><a class="btn btn-chico btn-wsp" target="_blank" rel="noopener" href="https://wa.me/"
        data-wsp-a="${empty x.telefono ? '' : (fn:length(x.telefono) == 9 ? '51' : '')}${x.telefono}"
        data-wsp-texto="Hola ${fn:escapeXml(x.nombres)}, este es tu acceso a la app de Qollana Club: ${fn:escapeXml(linkPersonal)} · Usuario: ${x.usuario} · La contraseña te la da el administrador. Conéctate al Wi-Fi del local.">Enviar acceso</a></c:if>
      <a class="btn btn-chico" href="${ctx}/perfiles?accion=editar&id=${x.id}">Editar</a>
      <form method="post" action="${ctx}/perfiles" data-confirmar="¿Eliminar el perfil de ${fn:escapeXml(x.nombres)}?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${x.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form>
    </td>
  </tr>
  </c:forEach>
  <c:if test="${empty usuarios}"><tr><td colspan="6" class="vacio">No hay perfiles que coincidan con la búsqueda.</td></tr></c:if>
  </tbody></table></div>
<script src="${ctx}/js/qrcode.js?v=4"></script>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
