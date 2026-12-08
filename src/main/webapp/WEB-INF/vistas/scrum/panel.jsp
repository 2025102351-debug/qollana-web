<%--
  Vista: vistas/scrum/panel.jsp
  Controlador: ScrumServlet
  CUS-01: formulario del Daily Scrum del día y resumen del equipo.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Daily Scrum"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>Daily Scrum</h1>
<p class="sub">Reunión diaria del equipo: qué hiciste ayer, qué harás hoy y qué te frena.</p>
<section class="panel" style="max-width:760px"><h2 style="margin-top:0">Mi registro de hoy</h2>
<form method="post" action="${ctx}/scrum" class="form"><q:csrf/>
  <label>¿Qué hice ayer?<textarea name="ayer" maxlength="300">${fn:escapeXml(mio.ayer)}</textarea></label>
  <label>¿Qué haré hoy?<textarea name="hoy" maxlength="300">${fn:escapeXml(mio.hoy)}</textarea></label>
  <label>¿Qué me impide avanzar?<textarea name="impedimentos" maxlength="300">${fn:escapeXml(mio.impedimentos)}</textarea></label>
  <div class="acciones-form"><button class="btn btn-fuerte" type="submit">Guardar Daily Scrum</button></div></form></section>
<h2>Equipo · <fmt:formatDate value="${dia}" pattern="dd/MM/yyyy"/></h2>
<form class="filtros" method="get" action="${ctx}/scrum"><label>Fecha<input type="date" name="fecha" value="${dia}"></label><button class="btn" type="submit">Ver</button></form>
<div class="tarjetas">
<c:forEach items="${registros}" var="r"><article class="tarjeta"><h3>${fn:escapeXml(r.nombres)} <small class="suave">· ${r.rolNombre}</small></h3>
  <div><strong>Ayer:</strong> ${fn:escapeXml(r.ayer)}</div><div><strong>Hoy:</strong> ${fn:escapeXml(r.hoy)}</div>
  <c:if test="${not empty r.impedimentos}"><div class="inc" style="background:#FFF3D6;padding:.4rem .6rem;border-radius:6px"><strong>Impedimentos:</strong> ${fn:escapeXml(r.impedimentos)}</div></c:if></article></c:forEach></div>
<c:if test="${empty registros}"><div class="vacio-caja">Nadie registró su Daily Scrum este día.</div></c:if>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
