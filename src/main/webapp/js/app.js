/**
 * Qollana Club - comportamiento del lado del navegador (versión 3.2).
 *
 * Mejora las vistas JSP sin reemplazarlas: si el JavaScript falla o está desactivado,
 * los formularios siguen funcionando con el servidor. Funciones:
 *  - Confirmar antes de eliminar (atributo data-confirmar en el formulario).
 *  - Filtrar la carta por categoría en Registro de venta y pasar la nota al producto que se toca.
 *  - Calcular el vuelto y mostrar los campos según método de pago y comprobante.
 *  - Agregar y quitar líneas en Registrar compra y calcular el total.
 *  - Copiar links, enviarlos por WhatsApp (clientes y acceso del personal) y dibujar los códigos QR.
 *  - Imprimir el comprobante.
 *  - Tiempo real (v3.2): cada 3 s consulta /cambios; las pantallas "en vivo" se recargan solas si hubo
 *    cambios (salvo que la persona esté escribiendo); avisos con sonido y vibración al mozo cuando su
 *    pedido está listo y a cocina o bar cuando llega un pedido nuevo.
 *
 * Proyecto Qollana Club - Procesos de Software (UCSS).
 */
(function () {
  // Confirmar antes de borrar
  document.addEventListener("submit", function (e) {
    var msg = e.target.getAttribute("data-confirmar");
    if (msg && !window.confirm(msg)) e.preventDefault();
  });

  // Fichas que filtran productos por categoría (Venta)
  var fichas = document.querySelectorAll("[data-filtro]");
  fichas.forEach(function (f) {
    f.addEventListener("click", function () {
      var cat = f.getAttribute("data-filtro");
      fichas.forEach(function (x) { x.setAttribute("aria-pressed", x === f ? "true" : "false"); });
      document.querySelectorAll("[data-cat]").forEach(function (p) {
        p.hidden = !(cat === "todos" || p.getAttribute("data-cat") === cat);
      });
    });
  });
  // La nota "para el próximo producto" viaja con el producto que se toque
  document.querySelectorAll(".form-prod").forEach(function (f) {
    f.addEventListener("submit", function () {
      var n = document.getElementById("nota-prox");
      if (n) f.querySelector("[name=nota]").value = n.value;
    });
  });

  // Pagos: vuelto y campos según método / comprobante
  var cobro = document.getElementById("form-cobro");
  if (cobro) {
    var total = parseFloat(cobro.getAttribute("data-total"));
    var rec = document.getElementById("recibido"), vue = document.getElementById("vuelto");
    var bloqueEfectivo = document.getElementById("bloque-efectivo");
    function actualizar() {
      var metodo = cobro.querySelector("[name=metodo]:checked").value;
      bloqueEfectivo.hidden = metodo !== "efectivo";
      var v = parseFloat((rec.value || "0").replace(",", ".")) - total;
      vue.textContent = "S/ " + (isNaN(v) || v < 0 ? "0.00" : v.toFixed(2));
      var tipo = cobro.querySelector("[name=tipo]:checked").value;
      document.getElementById("etiqueta-doc").textContent = tipo === "factura" ? "RUC (11 dígitos)" : "DNI (opcional)";
      document.getElementById("etiqueta-nombre").textContent = tipo === "factura" ? "Razón social" : "Nombre del cliente (opcional)";
    }
    cobro.addEventListener("input", actualizar);
    cobro.addEventListener("change", actualizar);
    document.querySelectorAll("[data-exacto]").forEach(function (b) {
      b.addEventListener("click", function () { rec.value = b.getAttribute("data-exacto"); actualizar(); });
    });
    actualizar();
  }

  // Compras: agregar / quitar líneas y calcular total
  var lista = document.getElementById("lineas-compra");
  if (lista) {
    var plantilla = document.getElementById("fila-compra");
    function total() {
      var t = 0;
      lista.querySelectorAll(".fila-c").forEach(function (f) {
        var c = parseFloat((f.querySelector("[name=cantidad]").value || "0").replace(",", "."));
        var p = parseFloat((f.querySelector("[name=costo]").value || "0").replace(",", "."));
        if (!isNaN(c) && !isNaN(p)) t += c * p;
      });
      document.getElementById("total-compra").textContent = "S/ " + t.toFixed(2);
    }
    document.getElementById("agregar-linea").addEventListener("click", function () {
      lista.appendChild(plantilla.content.cloneNode(true));
      total();
    });
    lista.addEventListener("click", function (e) {
      if (e.target.matches("[data-quitar]")) {
        var filas = lista.querySelectorAll(".fila-c");
        if (filas.length > 1) e.target.closest(".fila-c").remove(); else filas[0].querySelectorAll("input,select").forEach(function (i) { i.value = ""; });
        total();
      }
    });
    lista.addEventListener("input", total);
    total();
  }

  // Copiar texto (promociones)
  document.querySelectorAll("[data-copiar]").forEach(function (b) {
    b.addEventListener("click", function () {
      var t = document.getElementById(b.getAttribute("data-copiar")).value;
      (navigator.clipboard ? navigator.clipboard.writeText(t) : Promise.reject()).then(function () { b.textContent = "Copiado"; }, function () {
        var el = document.getElementById(b.getAttribute("data-copiar")); el.select(); document.execCommand("copy"); b.textContent = "Copiado";
      });
    });
  });

  // Links para repartir (reservas de clientes y acceso del personal): copiar, WhatsApp y QR
  document.querySelectorAll("[data-copiar-link]").forEach(function (b) {
    b.addEventListener("click", function () {
      var url = b.getAttribute("data-copiar-link"), txt = b.textContent;
      function listo() { b.textContent = "¡Copiado!"; setTimeout(function () { b.textContent = txt; }, 2000); }
      function aMano() { var el = document.getElementById(b.getAttribute("data-campo")); if (el) { el.select(); try { document.execCommand("copy"); listo(); return; } catch (e) {} } window.prompt("Copia este link:", url); }
      if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(url).then(listo, aMano); else aMano();
    });
  });
  document.querySelectorAll("[data-wsp-link]").forEach(function (a) {
    var msg = (a.getAttribute("data-wsp-msg") || "¡Hola! Mira el ambiente de Qollana Club y reserva tu mesa aquí:") + " " + a.getAttribute("data-wsp-link");
    a.setAttribute("href", "https://wa.me/?text=" + encodeURIComponent(msg));
  });
  // Enviar el acceso a un trabajador por WhatsApp (Perfiles)
  document.querySelectorAll("[data-wsp-texto]").forEach(function (a) {
    a.setAttribute("href", "https://wa.me/" + (a.getAttribute("data-wsp-a") || "") + "?text=" + encodeURIComponent(a.getAttribute("data-wsp-texto")));
  });
  document.querySelectorAll("[data-qr]").forEach(function (qr) {
    if (!window.qrcode) return;
    var q = qrcode(0, "M"); q.addData(qr.getAttribute("data-qr")); q.make();
    qr.innerHTML = q.createSvgTag({ cellSize: 5, margin: 2, scalable: true, alt: "Código QR del link" });
  });

  // Imprimir comprobante
  document.querySelectorAll("[data-imprimir]").forEach(function (b) { b.addEventListener("click", function () { window.print(); }); });

  // ---------------------------------------------------------------- tiempo real
  // Cada 3 segundos se pregunta al servidor si hubo cambios. Las pantallas marcadas como "en vivo"
  // se recargan solas (si la persona no está escribiendo). Al mozo le llega un aviso cuando cocina
  // o bar marcan su pedido como listo; a cocina y bar, cuando entra un pedido nuevo.
  var cuerpo = document.body;
  if (!cuerpo.getAttribute("data-sesion")) return;
  var ctx = cuerpo.getAttribute("data-ctx") || "", vivo = cuerpo.hasAttribute("data-vivo");
  var version = parseInt(cuerpo.getAttribute("data-v"), 10), pendiente = false, nuevosAntes = null;

  function ocupado() {
    var a = document.activeElement;
    if (a && /^(INPUT|TEXTAREA|SELECT)$/.test(a.tagName) && a.type !== "submit" && a.type !== "button") return true;
    if (document.querySelector("details[open]")) return true;
    var escrito = false;
    document.querySelectorAll("main input[type=text], main input:not([type]), main input[type=number], main textarea").forEach(function (i) {
      if (i.value !== i.defaultValue) escrito = true;
    });
    return escrito;
  }
  function recargar() {
    if (ocupado()) { pendiente = true; return; }
    try { sessionStorage.setItem("q_scroll", location.pathname + location.search + "|" + window.scrollY); } catch (e) {}
    location.reload();
  }
  try {   // al recargar, volver a la misma altura de la página
    var sc = (sessionStorage.getItem("q_scroll") || "").split("|");
    if (sc[0] === location.pathname + location.search) window.scrollTo(0, parseInt(sc[1], 10) || 0);
    sessionStorage.removeItem("q_scroll");
  } catch (e) {}

  // Sonido corto y vibración (el navegador lo permite después del primer toque en la pantalla)
  var audio = null;
  document.addEventListener("pointerdown", function () {
    if (!audio && (window.AudioContext || window.webkitAudioContext)) audio = new (window.AudioContext || window.webkitAudioContext)();
  }, { once: true });
  function sonar() {
    try {
      if (audio) [0, 0.22].forEach(function (t) {
        var o = audio.createOscillator(), g = audio.createGain();
        o.frequency.value = 880; o.connect(g); g.connect(audio.destination);
        g.gain.setValueAtTime(0.25, audio.currentTime + t); g.gain.exponentialRampToValueAtTime(0.001, audio.currentTime + t + 0.18);
        o.start(audio.currentTime + t); o.stop(audio.currentTime + t + 0.2);
      });
      if (navigator.vibrate) navigator.vibrate([200, 100, 200]);
    } catch (e) {}
  }
  // Avisos flotantes. Se guardan 20 segundos en la pestaña para que no se pierdan si la página se recarga sola.
  var caja = null;
  function guardados() { try { return JSON.parse(sessionStorage.getItem("q_toasts") || "[]"); } catch (e) { return []; } }
  function guardar(l) { try { sessionStorage.setItem("q_toasts", JSON.stringify(l)); } catch (e) {} }
  function pintar(a) {
    if (!caja) { caja = document.createElement("div"); caja.className = "toasts"; caja.setAttribute("role", "status"); caja.setAttribute("aria-live", "assertive"); document.body.appendChild(caja); }
    var t = document.createElement("a"); t.className = "toast"; t.href = a.enlace;
    var b = document.createElement("b"); b.textContent = a.titulo; t.appendChild(b);
    a.lineas.forEach(function (l) { var s = document.createElement("span"); s.textContent = l; t.appendChild(s); });
    var x = document.createElement("button"); x.type = "button"; x.className = "toast-x"; x.setAttribute("aria-label", "Cerrar aviso"); x.textContent = "×";
    function quitar() { t.remove(); guardar(guardados().filter(function (g) { return g.id !== a.id; })); }
    x.addEventListener("click", function (e) { e.preventDefault(); quitar(); });
    t.appendChild(x); caja.appendChild(t);
    setTimeout(quitar, Math.max(1000, a.hasta - Date.now()));
  }
  function avisar(titulo, lineas, enlace) {
    var a = { id: Date.now() + Math.random(), titulo: titulo, lineas: lineas, enlace: enlace, hasta: Date.now() + 20000 };
    guardar(guardados().concat([a])); pintar(a); sonar();
  }
  guardados().filter(function (a) { return a.hasta > Date.now(); }).forEach(pintar);
  function vistos() { try { return JSON.parse(localStorage.getItem("q_listos") || "[]"); } catch (e) { return []; } }

  function consultar() {
    if (document.hidden) return;
    fetch(ctx + "/cambios", { cache: "no-store", credentials: "same-origin" }).then(function (r) {
      if (!r.ok || (r.headers.get("content-type") || "").indexOf("json") < 0) throw 0;
      return r.json();
    }).then(function (d) {
      if (d.listos) {                       // mozo: productos listos para servir
        var antes = vistos(), nuevos = d.listos.filter(function (x) { return antes.indexOf(x.id) < 0; });
        if (nuevos.length) avisar(nuevos.length === 1 ? "¡Pedido listo para servir!" : "¡" + nuevos.length + " productos listos para servir!",
          nuevos.map(function (x) { return x.t; }), ctx + "/comandas");
        try { localStorage.setItem("q_listos", JSON.stringify(d.listos.map(function (x) { return x.id; }))); } catch (e) {}
      }
      if (typeof d.nuevos === "number") {   // cocina o bar: llegó un pedido nuevo
        if (nuevosAntes !== null && d.nuevos > nuevosAntes) avisar("Nuevo pedido", ["Revisa la columna «Nuevo»."], ctx + "/comandas");
        nuevosAntes = d.nuevos;
      }
      if (!isNaN(version) && d.v !== version && vivo) pendiente = true;
      version = d.v;
      if (pendiente) { pendiente = false; recargar(); }
    }).catch(function () {});
  }
  consultar();
  setInterval(consultar, 3000);
  document.addEventListener("visibilitychange", consultar);
})();
