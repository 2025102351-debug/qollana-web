<%--
  Vista: tags/estado.tag
  Controlador: vistas
  Etiqueta <q:estado valor="..."/>: muestra un estado (libre, ocupada, pagado, etc.) como chip de color.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="valor" required="true" type="java.lang.String" %>
<c:choose>
  <c:when test="${valor=='libre'}"><span class="chip ok">Libre</span></c:when>
  <c:when test="${valor=='ocupada'}"><span class="chip rojo">Ocupada</span></c:when>
  <c:when test="${valor=='reservada'}"><span class="chip sol">Reservada</span></c:when>
  <c:when test="${valor=='nuevo'}"><span class="chip info">Nuevo</span></c:when>
  <c:when test="${valor=='en_preparacion'}"><span class="chip sol">En preparación</span></c:when>
  <c:when test="${valor=='listo'}"><span class="chip ok">Listo para servir</span></c:when>
  <c:when test="${valor=='entregado'}"><span class="chip gris">Entregado</span></c:when>
  <c:when test="${valor=='abierto'}"><span class="chip info">Abierto</span></c:when>
  <c:when test="${valor=='pagado'}"><span class="chip ok">Pagado</span></c:when>
  <c:when test="${valor=='anulado'}"><span class="chip gris">Anulado</span></c:when>
  <c:when test="${valor=='pendiente'}"><span class="chip sol">Pendiente</span></c:when>
  <c:when test="${valor=='confirmada'}"><span class="chip info">Confirmada</span></c:when>
  <c:when test="${valor=='cancelada'}"><span class="chip gris">Cancelada</span></c:when>
  <c:when test="${valor=='atendida'}"><span class="chip ok">Atendida</span></c:when>
  <c:when test="${valor=='aprobado'}"><span class="chip ok">Aprobado</span></c:when>
  <c:when test="${valor=='observado'}"><span class="chip rojo">Observado</span></c:when>
  <c:when test="${valor=='rechazado'}"><span class="chip rojo">Rechazado</span></c:when>
  <c:when test="${valor=='registrada'}"><span class="chip ok">Registrada</span></c:when>
  <c:when test="${valor=='con_incidencia'}"><span class="chip rojo">Con incidencia</span></c:when>
  <c:when test="${valor=='efectivo'}">Efectivo</c:when>
  <c:when test="${valor=='tarjeta'}">Tarjeta</c:when>
  <c:when test="${valor=='yape_plin'}">Yape / Plin</c:when>
  <c:when test="${valor=='ingreso'}"><span class="chip ok">Ingreso</span></c:when>
  <c:when test="${valor=='salida'}"><span class="chip rojo">Salida</span></c:when>
  <c:otherwise>${fn:escapeXml(valor)}</c:otherwise>
</c:choose>
