<%--
  Vista: tags/csrf.tag
  Controlador: formularios POST
  Etiqueta <q:csrf/>: campo oculto con el token CSRF de la sesión. Todo formulario POST debe incluirla.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<input type="hidden" name="csrf" value="${csrf}">
