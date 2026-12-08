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

  // Link público de reservas (Mapa de salón): copiar, WhatsApp y QR
  document.querySelectorAll("[data-copiar-link]").forEach(function (b) {
    b.addEventListener("click", function () {
      var url = b.getAttribute("data-copiar-link"), txt = b.textContent;
      function listo() { b.textContent = "¡Copiado!"; setTimeout(function () { b.textContent = txt; }, 2000); }
      function aMano() { var el = document.getElementById("linkReservas"); if (el) { el.select(); try { document.execCommand("copy"); listo(); return; } catch (e) {} } window.prompt("Copia este link:", url); }
      if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(url).then(listo, aMano); else aMano();
    });
  });
  document.querySelectorAll("[data-wsp-link]").forEach(function (a) {
    var msg = "¡Hola! Mira el ambiente de Qollana Club y reserva tu mesa aquí: " + a.getAttribute("data-wsp-link");
    a.setAttribute("href", "https://wa.me/?text=" + encodeURIComponent(msg));
  });
  var qr = document.querySelector("[data-qr]");
  if (qr && window.qrcode) {
    var q = qrcode(0, "M"); q.addData(qr.getAttribute("data-qr")); q.make();
    qr.innerHTML = q.createSvgTag({ cellSize: 5, margin: 2, scalable: true, alt: "Código QR del link para reservas" });
  }

  // Imprimir comprobante
  document.querySelectorAll("[data-imprimir]").forEach(function (b) { b.addEventListener("click", function () { window.print(); }); });
})();
