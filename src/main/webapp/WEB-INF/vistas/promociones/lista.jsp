<%--
  Vista: vistas/promociones/lista.jsp
  Controlador: PromocionesServlet
  CUS-03: promociones con vigencia y botones para compartir en WhatsApp y Facebook.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Promociones"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<div class="barra"><h1>Promociones</h1><a class="btn btn-fuerte" href="${ctx}/promociones?accion=nueva">Nueva promoción</a></div>
<p class="sub">Las promociones vigentes aparecen en Registro de venta para aplicarlas a una cuenta. Copia el texto para publicarlo en redes sociales.</p>
<div class="tarjetas">
<c:forEach items="${promos}" var="p"><article class="tarjeta">
  <h3>${fn:escapeXml(p.titulo)}</h3>
  <div><span class="chip ${p.vigente ? 'ok' : 'gris'}">${p.vigente ? 'Vigente' : (p.activo ? 'Fuera de fechas' : 'Inactiva')}</span> <span class="chip sol">${p.descuentoPct}% de descuento</span></div>
  <span class="suave"><fmt:formatDate value="${p.desde}" pattern="dd/MM/yyyy"/> al <fmt:formatDate value="${p.hasta}" pattern="dd/MM/yyyy"/></span>
  <c:set var="texto">¡${p.titulo}! ${p.descripcion} ${p.descuentoPct}% de descuento del <fmt:formatDate value="${p.desde}" pattern="dd/MM"/> al <fmt:formatDate value="${p.hasta}" pattern="dd/MM"/> en Restobar Qollana Club, Tarma. ¡Te esperamos!</c:set>
  <textarea id="txt${p.id}" readonly rows="3">${fn:escapeXml(texto)}</textarea>
  <div class="acc" style="justify-content:flex-start"><button class="btn btn-chico" type="button" data-copiar="txt${p.id}">Copiar texto</button>
    <c:url var="wa" value="https://wa.me/"><c:param name="text" value="${texto}"/></c:url><a class="btn btn-chico btn-valle" href="${wa}" target="_blank" rel="noopener">Compartir por WhatsApp</a>
    <a class="btn btn-chico" href="${ctx}/promociones?accion=editar&id=${p.id}">Editar</a>
    <form method="post" action="${ctx}/promociones" data-confirmar="¿Eliminar la promoción?"><q:csrf/><input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${p.id}"><button class="btn btn-chico btn-peligro" type="submit">Eliminar</button></form></div>
</article></c:forEach></div>
<c:if test="${empty promos}"><div class="vacio-caja">Aún no hay promociones.</div></c:if>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
