<%--
  Vista: vistas/error.jsp
  Controlador: web.xml (404 y 500)
  Página de error amigable para rutas inexistentes o fallas inesperadas.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<%@ page isErrorPage="true" %>
<c:set var="titulo" value="Error"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${pageContext.errorData.statusCode==404 ? 'No encontramos esa página' : 'No se pudo completar la acción'}</h1>
<p class="sub">${pageContext.errorData.statusCode==404 ? 'Revisa la dirección o vuelve al inicio.' : 'Ocurrió un problema. Vuelve al inicio e inténtalo de nuevo.'}</p>
<a class="btn btn-fuerte" href="${ctx}/inicio">Volver al inicio</a>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
