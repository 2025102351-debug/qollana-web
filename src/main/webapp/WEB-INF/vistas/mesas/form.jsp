<%--
  Vista: vistas/mesas/form.jsp
  Controlador: MesasServlet
  Formulario de mesa (número, zona, capacidad) y su ubicación en el plano (etiqueta, X, Y, ancho, alto).
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<c:set var="titulo" value="Mesa"/><c:set var="ancho" value="angosto"/>
<%@ include file="/WEB-INF/jspf/cabecera.jspf" %>
<h1>${m.id == 0 ? 'Nueva mesa' : 'Editar mesa'}</h1>
<form method="post" action="${ctx}/mesas" class="form" novalidate>
  <q:csrf/><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${m.id}">
  <div class="tres">
    <label>Número<input name="numero" value="${m.numero == 0 ? '' : m.numero}" inputmode="numeric" required></label>
    <label>Zona<select name="zona"><c:forEach items="Salón principal,Balcón,Barra" var="z"><option ${m.zona == z ? 'selected' : ''}>${z}</option></c:forEach></select></label>
    <label>Capacidad<input name="capacidad" value="${m.capacidad}" inputmode="numeric" required></label>
  </div>
  <fieldset class="plano-campos"><legend>Ubicación en el plano (opcional)</legend>
    <p class="suave">Etiqueta: cómo aparece en el croquis (7, B1, A2…). X va de 0 a 500 (izquierda a derecha) e Y de 0 a 780 (de la cocina al balcón).</p>
    <div class="tres">
      <label>Etiqueta<input name="etiqueta" value="${fn:escapeXml(m.etiqueta)}" maxlength="4"></label>
      <label>Posición X<input name="posX" value="${m.posX}" inputmode="numeric"></label>
      <label>Posición Y<input name="posY" value="${m.posY}" inputmode="numeric"></label>
      <label>Ancho<input name="ancho" value="${m.ancho}" inputmode="numeric" placeholder="66"></label>
      <label>Alto<input name="alto" value="${m.alto}" inputmode="numeric" placeholder="30"></label>
    </div>
  </fieldset>
  <div class="acciones-form"><a class="btn" href="${ctx}/mesas">Cancelar</a><button class="btn btn-fuerte" type="submit">Guardar mesa</button></div>
</form>
<%@ include file="/WEB-INF/jspf/pie.jspf" %>
