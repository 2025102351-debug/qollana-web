<%--
  Vista: vistas/inicio.jsp
  Controlador: InicioServlet
  Pantalla de inicio: saludo, indicadores del día y accesos a los módulos habilitados. Se actualiza en vivo.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="vivo" value="1"/><c:set var="titulo" value="Inicio"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Hola, ${fn:escapeXml(usuario.primerNombre)}</h1>
<p class="sub">Estos son los módulos que tienes habilitados.</p>
<c:if test="${not empty datos}">
<div class="kpis">
  <c:forEach items="${datos}" var="d"><a class="kpi" href="${ctx}${d[2]}"><b>${fn:escapeXml(d[1])}</b><span>${d[0]}</span></a></c:forEach>
</div>
</c:if>
<ul class="modulos">
<c:forEach items="${menu}" var="mi">
  <li><a href="${ctx}${mi.ruta}"><strong>${mi.titulo}</strong><span>${mi.texto}</span></a></li>
</c:forEach>
<c:if test="${empty menu}"><li class="vacio">Aún no tienes módulos. Pide al administrador que te habilite alguno.</li></c:if>
</ul>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
