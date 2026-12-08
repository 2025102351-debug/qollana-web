<%--
  Vista: tags/soles.tag
  Controlador: vistas
  Etiqueta <q:soles valor="..."/>: muestra un monto con formato S/ 0.00.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ attribute name="valor" required="false" type="java.lang.Object" %>
<fmt:setLocale value="en_US"/>S/&nbsp;<fmt:formatNumber value="${empty valor ? 0 : valor}" minFractionDigits="2" maxFractionDigits="2"/>
