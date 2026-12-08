<%--
  Vista: vistas/ambiente.jsp
  Controlador: AmbienteServlet
  Página pública para clientes (sin login): croquis del local con fondo negro y bordes dorados, disponibilidad de mesas por fecha y botón para reservar por WhatsApp.
  Proyecto Qollana Club (UCSS, Procesos de Software) - versión 3.2
--%>
<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="theme-color" content="#0b0b0b">
<title>Qollana Club · Nuestro ambiente y reservas</title>
<meta name="description" content="Conoce el ambiente de Qollana Club (Tarma), mira las mesas disponibles y reserva por WhatsApp.">
<meta property="og:title" content="Qollana Club · Reserva tu mesa">
<meta property="og:description" content="Mira nuestro ambiente y elige tu mesa.">
<meta property="og:image" content="${ctx}/img/logo.jpg">
<link rel="stylesheet" href="${ctx}/css/app.css?v=4">
</head>
<body class="pub">
<main class="pub-cont">
  <header class="pub-hero">
    <img src="${ctx}/img/logo.jpg" alt="Logo de Qollana Club" width="78" height="105">
    <div>
      <h1>QOLLANA CLUB</h1>
      <p>Restobar · ${fn:escapeXml(direccion)}<c:if test="${not empty horario}"><br>${fn:escapeXml(horario)}</c:if></p>
      <p class="pub-lema">Conoce nuestro ambiente y elige tu mesa</p>
    </div>
  </header>

  <div class="pub-grid">
    <section>
      <div class="pub-zonas">
        <div><b>${nSalon}</b>mesas en salón</div><div><b>${nBarra}</b>en barra</div><div><b>${nBalcon}</b>en balcón</div>
      </div>
      <form class="pub-fecha" method="get" action="${ctx}/ambiente">
        <label>¿Qué día vienes?<input type="date" name="fecha" value="${fecha}" min="${hoy}" max="${max}" onchange="this.form.submit()"></label>
        <noscript><button class="btn" type="submit">Ver</button></noscript>
      </form>
      <p class="pub-disp"><b>${disponibles}</b> mesas disponibles ${esHoy ? 'hoy' : 'ese día'}</p>
      <div class="pub-plano" id="plano">${plano}</div>
      <p class="pub-ley"><span class="l1">Disponible</span><span class="l2">No disponible</span><span class="l3">Escenario / DJ</span></p>
    </section>

    <aside class="pub-panel">
      <h2>Reserva tu mesa</h2>
      <p id="elegida" class="pub-elegida">Toca una mesa verde en el plano para elegirla (opcional).</p>
      <label>Personas
        <select id="personas"><c:forEach begin="1" end="12" var="n"><option ${n == 4 ? 'selected' : ''}>${n}</option></c:forEach></select></label>
      <label>Hora aproximada<input id="hora" type="time" value="21:00"></label>
      <c:choose>
        <c:when test="${not empty whatsapp}">
          <a id="wsp" class="pub-wsp" href="https://wa.me/${whatsapp}" target="_blank" rel="noopener">Reservar por WhatsApp</a>
          <p class="pub-nota">Se abrirá WhatsApp con tu pedido de reserva ya escrito. El local te confirma por ese medio.</p>
        </c:when>
        <c:otherwise><p class="pub-nota">Para reservar, comunícate con el local.</p></c:otherwise>
      </c:choose>
      <button type="button" class="pub-compartir" id="compartir" data-link="${fn:escapeXml(linkReservas)}">Compartir este enlace</button>
    </aside>
  </div>
  <p class="pub-pie">Qollana Club · Tarma — la disponibilidad se actualiza con las reservas del local.</p>
</main>
<script>
(function () {
  var mesa = null, fecha = '${fecha}';
  var wsp = document.getElementById('wsp'), base = wsp ? wsp.getAttribute('href') : '';
  function fechaBonita(f) { var p = f.split('-'); return p[2] + '/' + p[1] + '/' + p[0]; }
  function actualizar() {
    if (!wsp) return;
    var t = 'Hola Qollana, quiero reservar para el ' + fechaBonita(fecha) + ' a las ' + document.getElementById('hora').value +
            ', ' + document.getElementById('personas').value + ' personas' + (mesa ? ', mesa ' + mesa : '') + '. ¿Hay disponibilidad?';
    wsp.setAttribute('href', base + '?text=' + encodeURIComponent(t));
  }
  document.querySelectorAll('#plano .pm.libre').forEach(function (g) {
    g.setAttribute('tabindex', '0');
    g.setAttribute('role', 'button');
    function elegir() {
      document.querySelectorAll('#plano .pm.sel').forEach(function (x) { x.classList.remove('sel'); });
      g.classList.add('sel');
      mesa = g.getAttribute('data-mesa');
      document.getElementById('elegida').innerHTML = 'Elegiste la <b>mesa ' + mesa + '</b> (' + g.getAttribute('data-cap') + ' personas).';
      actualizar();
    }
    g.addEventListener('click', elegir);
    g.addEventListener('keydown', function (e) { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); elegir(); } });
  });
  document.getElementById('personas').addEventListener('change', actualizar);
  document.getElementById('hora').addEventListener('change', actualizar);
  document.getElementById('compartir').addEventListener('click', function () {
    var url = this.getAttribute('data-link') || location.href.split('?')[0];
    if (navigator.share) navigator.share({ title: 'Qollana Club', text: 'Mira el ambiente y reserva tu mesa', url: url }).catch(function () {});
    else if (navigator.clipboard) navigator.clipboard.writeText(url).then(function () { alertaCopiado(); });
  });
  function alertaCopiado() { var b = document.getElementById('compartir'); b.textContent = 'Enlace copiado'; setTimeout(function () { b.textContent = 'Compartir este enlace'; }, 2000); }
  actualizar();
})();
</script>
</body>
</html>
