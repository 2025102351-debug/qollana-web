<%--
  Vista: vistas/respaldo/panel.jsp
  Controlador: RespaldoServlet
  CUS-20: panel de respaldo con número de tablas y registros y botón para descargar el .sql.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Respaldo de datos"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Respaldo de datos</h1>
<p class="sub">La información del restobar se guarda en la base de datos MySQL. Aquí descargas una copia completa para guardarla en un lugar seguro.</p>
<section class="panel form">
  <div>Tablas: <strong>${fn:length(tablas)}</strong> · Registros guardados: <strong>${registros}</strong></div>
  <a class="btn btn-fuerte" href="${ctx}/respaldo?accion=descargar">Descargar respaldo (.sql)</a>
  <p class="suave">Para restaurarlo: abre phpMyAdmin → Importar → elige el archivo .sql.</p>
</section>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
