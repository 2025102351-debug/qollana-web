"""Prueba de punta a punta con la app corriendo.  Uso: python3 prueba_http.py http://127.0.0.1:8085/qollana"""
import re, sys, urllib.request, urllib.parse, http.cookiejar

BASE = sys.argv[1].rstrip("/") if len(sys.argv) > 1 else "http://127.0.0.1:8080/qollana"
fallos = []

class NoRedir(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *a, **k): return None

class Cli:
    def __init__(self):
        self.cj = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cj), NoRedir)
        self.csrf = ""
    def _go(self, req):
        try: r = self.op.open(req)
        except urllib.error.HTTPError as e: r = e
        body = r.read().decode("utf8", "replace")
        loc = r.headers.get("Location")
        m = re.search(r'name="csrf" value="([^"]+)"', body)
        if m: self.csrf = m.group(1)
        return r.status, body, loc
    def get(self, ruta, seguir=True):
        st, body, loc = self._go(urllib.request.Request(BASE + ruta))
        while seguir and st in (301, 302, 303) and loc:
            st, body, loc = self._go(urllib.request.Request(loc if loc.startswith("http") else "http://127.0.0.1:" + BASE.split(":")[2].split("/")[0] + loc))
        return st, body, loc
    def post(self, ruta, datos, seguir=True):
        datos = dict(datos); datos["csrf"] = self.csrf
        data = urllib.parse.urlencode(datos, doseq=True).encode()
        st, body, loc = self._go(urllib.request.Request(BASE + ruta, data=data))
        while seguir and st in (301, 302, 303) and loc:
            st, body, loc = self._go(urllib.request.Request(loc if loc.startswith("http") else "http://127.0.0.1:" + BASE.split(":")[2].split("/")[0] + loc))
        return st, body, loc

def ok(cond, msg):
    print(("OK   " if cond else "FALLA ") + msg)
    if not cond: fallos.append(msg)

def limpia(body, msg):
    ok("Exception" not in body and "${" not in body and "javax.servlet" not in body and "org.apache" not in body, "sin errores en " + msg)

def entrar(u, p):
    c = Cli(); c.get("/login")
    st, body, loc = c.post("/login", {"usuario": u, "clave": p}, seguir=False)
    return c, st, loc

# ---------- login y permisos
c, st, loc = entrar("admin", "mala"); ok(st == 401, "clave incorrecta -> 401")
c, st, loc = entrar("admin", "admin123"); ok(st == 302 and loc.endswith("/inicio"), "login admin")
st, body, _ = c.get("/inicio"); ok(st == 200 and "Hola, Administrador" in body, "inicio admin"); limpia(body, "inicio")
ok(c.post("/perfiles", {"accion": "eliminar", "id": "1"}, seguir=True)[0] == 200, "post con csrf ok")
c0 = Cli(); c0.get("/login"); c0.csrf = "x"; ok(c0.post("/login", {"usuario": "admin", "clave": "admin123"}, seguir=False)[0] == 400, "csrf malo -> 400")
cm, st, _ = entrar("jramirez", "123456")
st, body, loc = cm.get("/perfiles", seguir=False); ok(st == 302, "mozo no entra a Perfiles")
st, body, _ = cm.get("/venta"); ok(st == 200 and "Mesa 7" in body, "mozo ve elegir mesa")

# ---------- todas las pantallas GET del admin
rutas = ["/inicio", "/perfiles", "/perfiles?accion=nuevo", "/perfiles?accion=editar&id=2", "/productos", "/productos?accion=nuevo", "/productos?accion=editar&id=1",
 "/productos?accion=catnueva", "/productos?accion=cateditar&id=1", "/mesas", "/mesas?zona=Balc%C3%B3n", "/mesas?accion=ver&id=7", "/mesas?accion=nueva", "/mesas?accion=editar&id=1",
 "/clientes", "/clientes?accion=nuevo", "/clientes?accion=editar&id=1", "/reservas", "/reservas?accion=nueva", "/comandas", "/comandas?destino=bar",
 "/pagos", "/pagos?accion=historial", "/cierre", "/stock", "/stock?bajos=1", "/stock?accion=nuevo", "/stock?accion=editar&id=1", "/stock?accion=mover&id=1&tipo=salida",
 "/stock?accion=historial", "/proveedores", "/proveedores?accion=nuevo", "/proveedores?accion=editar&id=1", "/compras", "/compras?accion=nueva", "/asistencia", "/reportes",
 "/promociones", "/promociones?accion=nueva", "/promociones?accion=editar&id=1", "/scrum", "/respaldo", "/cuenta"]
for r in rutas:
    st, body, _ = c.get(r); ok(st == 200, "GET " + r + " -> " + str(st)); limpia(body, r)
st, body, _ = c.get("/stock"); ok("4 insumos están por debajo del stock mínimo" in body, "alerta de 4 insumos bajo mínimo (todas las áreas)")

# ---------- CRUD perfiles
st, body, _ = c.post("/perfiles", {"accion": "guardar", "id": "0", "nombres": "Ana Torres", "usuario": "atorres", "clave": "abc123", "dni": "12345678", "telefono": "987654321", "rolId": "3", "activo": "1", "modulos": ["1", "3"]})
ok("Perfil creado" in body and "Ana Torres" in body, "crear perfil")
st, body, _ = c.post("/perfiles", {"accion": "guardar", "id": "0", "nombres": "X", "usuario": "ab", "clave": "1", "rolId": ""}); ok("nombre completo" in body, "validación perfil")
uid = re.search(r"accion=editar&amp;id=(\d+)\"[^>]*>Editar</a>\s*<form[^>]*data-confirmar=\"¿Eliminar el perfil de Ana", body) or re.search(r"id=(\d+)[^<]*</a>\s*<form[^>]*Ana Torres", body)
st, body, _ = c.get("/perfiles?q=atorres"); uid = re.search(r"accion=editar&id=(\d+)", body).group(1)
st, body, _ = c.post("/perfiles", {"accion": "guardar", "id": uid, "nombres": "Ana T. Ríos", "usuario": "atorres", "clave": "", "dni": "", "telefono": "", "rolId": "3", "activo": "0", "modulos": ["1"]})
ok("Perfil actualizado" in body and "Inactivo" in body, "editar perfil")
cin, st, _ = entrar("atorres", "abc123"); ok(st == 401, "usuario inactivo no entra")
st, body, _ = c.post("/perfiles", {"accion": "eliminar", "id": uid}); ok("Perfil eliminado" in body, "eliminar perfil")

# ---------- productos / categorías
st, body, _ = c.post("/productos", {"accion": "guardar", "id": "0", "nombre": "Cuy chactado", "categoriaId": "2", "precio": "45.50", "disponible": "1", "activo": "1"}); ok("Producto guardado" in body and "Cuy chactado" in body, "crear producto")
st, body, _ = c.post("/productos", {"accion": "guardar", "id": "0", "nombre": "Cuy chactado", "categoriaId": "2", "precio": "45"}); ok("Ya existe un producto" in body, "producto repetido")
st, body, _ = c.post("/productos", {"accion": "guardar", "id": "0", "nombre": "Sopa", "categoriaId": "2", "precio": "-3"}); ok("precio" in body, "precio inválido")
st, body, _ = c.post("/productos", {"accion": "catguardar", "id": "0", "nombre": "Postres", "destino": "cocina"}); ok("Categoría guardada" in body, "crear categoría")
pid = re.search(r"accion=editar&id=(\d+)\"[^>]*>Editar</a>\s*<form[^>]*Cuy", body); 
st, body, _ = c.get("/productos?q=Cuy"); pid = re.search(r"accion=editar&id=(\d+)", body).group(1)
st, body, _ = c.post("/productos", {"accion": "alternar", "id": pid}); ok("Agotado" in body, "marcar agotado")
st, body, _ = c.post("/productos", {"accion": "eliminar", "id": pid}); ok("Producto eliminado" in body, "eliminar producto")

# ---------- clientes, reservas, mesas
st, body, _ = c.post("/clientes", {"accion": "guardar", "id": "0", "documento": "70123456", "nombre": "Luz Rojas", "telefono": "999888777", "email": "luz@mail.com"}); ok("Cliente guardado" in body, "crear cliente")
st, body, _ = c.post("/clientes", {"accion": "guardar", "id": "0", "documento": "123", "nombre": "Mal"}); ok("DNI de 8" in body, "validación cliente")
st, body, _ = c.post("/clientes", {"accion": "guardar", "id": "0", "documento": "20123456789", "nombre": "Distribuidora Andina"}); ok("es de un proveedor" in body, "un proveedor no se registra como cliente")
st, body, _ = c.get("/clientes"); ok("tipo-empresa" in body and "tipo-persona" in body and "están en Proveedores" in body, "la lista distingue personas y empresas")
st, body, _ = c.get("/clientes?q=Luz"); cid = re.search(r"accion=editar&id=(\d+)", body).group(1)
import datetime
mañana = (datetime.date.today() + datetime.timedelta(days=1)).isoformat()
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "1", "fecha": mañana, "hora": "20:00", "personas": "5"}); ok("Reserva registrada" in body, "crear reserva")
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "1", "fecha": mañana, "hora": "20:30", "personas": "5"}); ok("ya tiene una reserva" in body, "choque de horario")
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "3", "fecha": mañana, "hora": "21:00", "personas": "5"}); ok("como máximo" in body, "capacidad de mesa")
hoy = datetime.date.today().isoformat()
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "12", "fecha": hoy, "hora": "21:00", "personas": "4"})
st, body, _ = c.get("/mesas"); ok("Reservada" in body, "mesa con reserva de hoy queda reservada")
rid = re.search(r"name=\"id\" value=\"(\d+)\"><input type=\"hidden\" name=\"estado\" value=\"atendida\"", c.get("/reservas")[1]).group(1)
st, body, loc = c.post("/reservas", {"accion": "estado", "id": rid, "estado": "atendida"}, seguir=False); ok(loc and "/reservas" in loc, "el admin marca que llegó; el pedido lo toma el mozo")
st, body, loc = c.get("/venta", seguir=False); ok(st == 302, "el admin no toma pedidos de mesa")
st, body, _ = c.get("/mesas?accion=ver&id=7"); ok("Tomar pedido" not in body and "Reservar esta mesa" in body, "el admin reserva pero no toma pedidos")
ok(c.post("/mesas", {"accion": "guardar", "id": "0", "numero": "30", "zona": "Balcón", "capacidad": "4"})[1].count("Mesa guardada") == 1, "crear mesa")
# v3.2: el cliente llega antes o después de su hora; mover la hora; link para clientes en Reservas
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "11", "fecha": hoy, "hora": "23:30", "personas": "2"})
cm2, st, _ = entrar("jramirez", "123456")
st, body, _ = cm2.get("/venta?mesa=11"); ok("Mesa reservada hoy a las 23:30" in body and "El cliente llegó" in body, "venta avisa la reserva de la mesa y ofrece atender")
st, body, _ = cm2.post("/venta", {"accion": "agregar", "mesa": "11", "productoId": "1", "cantidad": "1"}); ok("El cliente llegó" in body and "reservada" in body, "no se toma pedido en mesa reservada sin confirmar la llegada")
st, body, loc = cm2.post("/venta", {"accion": "llego", "mesa": "11"}, seguir=False); ok(loc and "/venta?mesa=11&cliente=" in loc, "el cliente llegó antes de su hora: se atiende igual")
st, body, _ = cm2.get(loc.split("/qollana")[1]); ok("atendida" in body and "Mesa reservada hoy" not in body, "reserva atendida y mesa lista para el pedido")
st, body, _ = cm2.post("/venta", {"accion": "agregar", "mesa": "11", "productoId": "1", "cantidad": "1"}); ok("Comanda · Mesa 11" in body, "pedido tomado tras la llegada anticipada")
st, body, _ = c.post("/reservas", {"accion": "guardar", "id": "0", "clienteId": cid, "mesaId": "5", "fecha": mañana, "hora": "20:00", "personas": "2"})
st, body, _ = c.get("/reservas"); r5 = re.findall(r'name="accion" value="hora"><input type="hidden" name="id" value="(\d+)"', body)
ok(len(r5) >= 1 and "Cambiar hora" in body, "reservas ofrece cambiar la hora")
st, body, _ = c.post("/reservas", {"accion": "hora", "id": r5[-1], "hora": "21:15"}); ok("Hora de la reserva actualizada" in body and "21:15" in body, "mover la hora de la reserva (llega tarde)")
ok('data-qr=' in body and "/qollana/ambiente" in body and "Link para reservas de clientes" in body, "Reservas tiene el generador de link para clientes")

# ---------- croquis del local y página pública de reservas
st, body, _ = c.get("/mesas"); ok("plano-svg" in body and "COCINA" in body and "BALCÓN" in body, "mapa de salón muestra el croquis")
ok(body.count('class="pm ') == 17, "las 17 mesas del croquis están ubicadas en el plano")
ok("Mesa B1" in body and "Mesa B3" in body and "Mesa A1" in body and "Mesa A2" in body, "mesas de barra (B1-B3) y balcón (A1-A2) con su etiqueta")
ok("sin ubicar en el plano" in body, "la mesa nueva sin posición se avisa como sin ubicar")
id30 = re.search(r'accion=ver&id=(\d+)">\s*<b>Mesa 30<', body).group(1)
base30 = {"accion": "guardar", "id": id30, "numero": "30", "zona": "Balcón", "capacidad": "4"}
st, body, _ = c.post("/mesas", dict(base30, etiqueta="B1")); ok("Ya hay otra mesa con la etiqueta B1" in body, "no repite etiqueta del croquis")
st, body, _ = c.post("/mesas", dict(base30, etiqueta="A3", posX="900", posY="10")); ok("dentro del plano" in body, "posición fuera del plano rechazada")
st, body, _ = c.post("/mesas", dict(base30, etiqueta="A3", posX="150", posY="720")); ok("Mesa guardada" in body, "ubicar mesa nueva en el plano")
st, body, _ = c.get("/mesas"); ok(body.count('class="pm ') == 18 and "sin ubicar en el plano" not in body, "la mesa A3 aparece en el croquis")
ok(c.post("/mesas", {"accion": "eliminar", "id": id30})[1].count("Mesa eliminada") == 1, "eliminar mesa A3")
st, body, _ = c.get("/mesas"); m = re.search(r'id="linkReservas" value="(http[^"]+/qollana/ambiente)"', body)
ok(m is not None and "data-qr=" in body and "qrcode.js" in body, "mapa muestra link de reservas con QR")
ok(m is not None and "localhost" not in m.group(1) and "127.0.0.1" not in m.group(1), "el link usa la IP de la red, no localhost: " + (m.group(1) if m else "-"))
st, body, _ = cm.get("/venta"); ok("plano-svg" in body and "/venta?mesa=" in body, "registro de venta permite elegir la mesa en el croquis")
pub = Cli()
st, body, _ = pub.get("/ambiente", seguir=False); ok(st == 200 and "Reservar por WhatsApp" in body and "plano-svg" in body, "página pública /ambiente sin iniciar sesión")
limpia(body, "ambiente")
ok("Luz Rojas" not in body and "Salir" not in body and "S/ " not in body, "la página pública no muestra datos internos")
ok("wa.me/" in body and "logo.jpg" in body, "página pública con logo y enlace de WhatsApp")
st, body, _ = pub.get("/ambiente?fecha=" + mañana); ok('class="pm nodisp" data-mesa="1"' in body, "mesa 1 reservada mañana figura no disponible")
ok('class="pm libre" data-mesa="2"' in body, "mesa sin reserva figura disponible")
st, body, _ = pub.get("/ambiente?fecha=1999-01-01"); ok(st == 200 and 'value="' + hoy + '"' in body, "fecha pasada se corrige a hoy")
st, body, _ = pub.get("/ambiente?fecha=xyz"); ok(st == 200, "fecha inválida no rompe la página")
st, _, loc = pub.get("/mesas", seguir=False); ok(st == 302 and "/login" in loc, "el mapa interno sigue exigiendo login")

# ---------- flujo de venta completo en mesa 7 (lo toma el mozo)
cm.get("/venta?mesa=7")
for prod in ("1", "5", "9"):   # tequeños (cocina), lomo (cocina), chicha (bar)
    st, body, _ = cm.post("/venta", {"accion": "agregar", "mesa": "7", "productoId": prod, "cantidad": "1", "nota": "sin picante"})
ok("Comanda · Mesa 7" in body and "Lomo saltado" in body, "agregar productos")
ok("Ocupada" in c.get("/mesas")[1], "mesa pasa a ocupada")
st, body, _ = cm.post("/venta", {"accion": "enviar", "mesa": "7", "pedido": re.search(r'name="pedido" value="(\d+)"', body).group(1)}); ok("enviados a cocina/barra" in body, "enviar a cocina/barra")
st, body, _ = cm.post("/venta", {"accion": "promo", "mesa": "7", "pedido": re.search(r'name="pedido" value="(\d+)"', body).group(1), "promocionId": "1"}); ok("Descuento 10" in body, "aplicar promoción 10%")
pedido = re.search(r'name="pedido" value="(\d+)"', body).group(1)
# comandas (v3.2: cocina y bar preparan y marcan listo; solo el mozo entrega; el admin solo mira)
st, body, _ = c.get("/comandas"); ok("Tequeños caseros" in body and "solo lectura" in body and "Empezar a preparar" not in body, "admin ve las comandas en solo lectura")
cc, st, _ = entrar("ecorimanya", "123456")
cb, st, _ = entrar("lhuaman", "123456")
st, body, _ = cc.get("/comandas"); ok("Chicha" not in body and "Tequeños" in body, "cocina solo ve cocina")
ok("Reportar incidencia" not in body and "Marcar entregado" not in body and "Entregado</h2>" not in body, "cocina solo tiene preparar y listo")
idsC = re.findall(r'name="accion" value="preparar"><input type="hidden" name="id" value="(\d+)"', body)
st, body, _ = cb.get("/comandas"); idsB = re.findall(r'name="accion" value="preparar"><input type="hidden" name="id" value="(\d+)"', body)
ok(len(idsC) == 2 and len(idsB) == 1, "cocina tiene 2 productos y bar 1 para preparar")
st, body, _ = c.post("/comandas", {"accion": "preparar", "id": idsC[0], "destino": ""}); ok("Solo cocina o bar" in body, "el admin no puede preparar")
v0 = int(re.search(r'"v":(\d+)', cm.get("/cambios")[1]).group(1))
for i in idsC: cc.post("/comandas", {"accion": "preparar", "id": i}); st, body, _ = cc.post("/comandas", {"accion": "listo", "id": i})
ok("se avisó al mozo" in body, "cocina marca pedido listo")
for i in idsB: cb.post("/comandas", {"accion": "preparar", "id": i}); cb.post("/comandas", {"accion": "listo", "id": i})
v1 = int(re.search(r'"v":(\d+)', cm.get("/cambios")[1]).group(1)); ok(v1 > v0, "cada cambio sube la versión (actualización en tiempo real)")
st, body, _ = cc.post("/comandas", {"accion": "entregar", "id": idsC[0]}); ok("Solo el mozo" in body, "cocina no puede marcar entregado")
st, body, _ = c.post("/comandas", {"accion": "entregar", "id": idsC[0]}); ok("Solo el mozo" in body, "el admin no puede marcar entregado")
st, body, _ = cm.get("/comandas"); idsE = re.findall(r'name="accion" value="entregar"><input type="hidden" name="id" value="(\d+)"', body)
ok(len(idsE) == 3 and "Pedido incorrecto" in body, "el mozo ve 3 productos listos para entregar")
for i in idsE: st, body, _ = cm.post("/comandas", {"accion": "entregar", "id": i})
st, body, _ = c.get("/comandas"); ok(len(re.findall("Entregado", body)) >= 1 and "× " in body, "productos avanzan hasta entregado")
st, body, _ = cc.post("/comandas", {"accion": "listo", "id": idsC[0]}); ok("ya cambió de estado" in body, "no se salta ni repite pasos")
# aviso al mozo: su pedido de la mesa 11 está listo
p11 = re.search(r'name="pedido" value="(\d+)"', cm2.get("/venta?mesa=11")[1]).group(1)
cm2.post("/venta", {"accion": "enviar", "mesa": "11", "pedido": p11})
st, body, _ = cc.get("/cambios"); ok('"nuevos":1' in body, "cocina recibe aviso de pedido nuevo")
st, body, _ = cc.get("/comandas"); i11 = re.findall(r'name="accion" value="preparar"><input type="hidden" name="id" value="(\d+)"', body)
for i in i11: cc.post("/comandas", {"accion": "preparar", "id": i}); cc.post("/comandas", {"accion": "listo", "id": i})
st, body, _ = cm2.get("/cambios"); ok('"listos":[{"id":' in body and "Mesa 11" in body, "el mozo recibe el aviso de pedido listo")
st, body, _ = c.get("/cambios"); ok('"v":' in body and "listos" not in body, "el aviso de listo es solo para el mozo")
for i in i11: cm2.post("/comandas", {"accion": "entregar", "id": i})
st, body, _ = cm2.get("/cambios"); ok('"listos":[]' in body, "el aviso desaparece al entregar")
# pagos
st, body, _ = c.get("/pagos"); ok("Mesa 7" in body and "La cobra el cajero" in body, "admin ve las cuentas por cobrar pero no cobra")
st, body, _ = c.post("/pagos", {"accion": "pagar", "pedido": pedido, "metodo": "efectivo", "recibido": "100", "tipo": "boleta"}); ok("Solo el cajero cobra" in body, "el admin no puede cobrar")
cj, st, _ = entrar("mquispe", "123456")
st, body, _ = cj.get("/pagos"); ok("Mesa 7" in body and "accion=cobrar" in body, "Pagos lista la cuenta de la mesa 7 al cajero")
st, body, _ = cj.get("/mesas?accion=ver&id=7"); ok("Cobrar esta mesa" in body and "Tomar pedido" not in body and "Ver o agregar pedido" not in body, "la cajera ve la mesa ocupada y puede cobrarla, sin tomar pedidos")
st, body, _ = cj.get("/pagos?accion=cobrar&pedido=" + pedido); ok("Generar comprobante" in body, "pantalla de cobro")
st, body, _ = cj.post("/pagos", {"accion": "pagar", "pedido": pedido, "metodo": "efectivo", "recibido": "10", "tipo": "boleta"}); ok("menor al total" in body, "efectivo insuficiente")
st, body, _ = cj.post("/pagos", {"accion": "pagar", "pedido": pedido, "metodo": "efectivo", "recibido": "100", "tipo": "factura", "documento": "123", "cliente": "X"}); ok("RUC válido" in body, "factura exige RUC")
st, body, _ = cj.post("/pagos", {"accion": "rechazar", "pedido": pedido, "metodo": "tarjeta"}); ok("rechazado" in body.lower(), "pago rechazado queda registrado")
st, body, _ = cj.post("/pagos", {"accion": "pagar", "pedido": pedido, "metodo": "efectivo", "recibido": "100", "tipo": "boleta", "documento": "45678912"})
ok("B001-00000001" in body and "Carlos Gutiérrez" in body and "IGV 18%" in body, "comprobante B001-00000001 emitido"); limpia(body, "comprobante")
total = re.search(r"TOTAL S/</strong><strong>([\d.,]+)", body).group(1); print("      total cobrado:", total)
ok("Libre" in c.get("/mesas?accion=ver&id=7")[1], "mesa 7 queda libre tras pagar")
st, body, _ = cm.get("/comandas"); ok("Mesa 7" not in body and "Mesa 11" in body, "al cobrar la mesa 7, sus entregados salen del tablero")
st, body, _ = cj.get("/reservas?accion=nueva"); ok(st == 200 and "clienteId" in body, "la cajera puede registrar reservas")
st, body, _ = cj.post("/pagos", {"accion": "pagar", "pedido": pedido, "metodo": "efectivo", "recibido": "100", "tipo": "boleta"}, seguir=True); ok("ya no está abierto" in body, "no se cobra dos veces")
# cierre de caja
st, body, _ = cj.get("/cierre"); ok(st == 200, "cierre (cajero)")
cm.post("/venta", {"accion": "agregar", "mesa": "8", "productoId": "10", "cantidad": "2"})
p8 = re.search(r'name="pedido" value="(\d+)"', cm.get("/venta?mesa=8")[1]).group(1)
cj.get("/pagos"); cj.post("/pagos", {"accion": "pagar", "pedido": p8, "metodo": "yape_plin", "tipo": "nota_venta"})
st, body, _ = c.post("/cierre", {"accion": "cerrar", "contado": "0", "observacion": ""}); ok("Solo el cajero cierra" in body, "el admin no puede cerrar caja")
st, body, _ = c.get("/cierre"); ok("Cobros de hoy por cajero" in body and "Mariela Quispe" in body and "Administrador del sistema</strong>" not in body and "Cerrar mi caja" not in body, "admin ve en vivo los cobros de cada cajero")
st, body, _ = cj.post("/cierre", {"accion": "cerrar", "contado": "1.00", "observacion": ""}); ok("diferencia" in body.lower(), "cierre con diferencia exige observación")
st, body, _ = cj.post("/cierre", {"accion": "cerrar", "contado": "83.70", "observacion": ""}); ok("Caja cerrada" in body, "cierre de caja (47.70 + 36.00)")
st, body, _ = c.get("/cierre"); cid2 = re.search(r'name="accion" value="revisar"><input type="hidden" name="id" value="(\d+)"', body).group(1)
st, body, _ = c.post("/cierre", {"accion": "revisar", "id": cid2, "decision": "aprobar", "observacion": ""}); ok("Cierre aprobado" in body, "admin aprueba el cierre")
# reportes
st, body, _ = c.get("/reportes"); ok("Ventas del periodo" in body and "Tequeños" in body, "reportes con datos"); limpia(body, "reportes")
st, body, _ = c.get("/reportes?exportar=csv"); ok("fecha;pedidos;total_soles" in body, "exportar CSV")

# ---------- stock / proveedores / compras
st, body, _ = c.post("/stock", {"accion": "guardar", "id": "0", "nombre": "Cebolla roja", "categoria": "Verduras", "area": "cocina", "unidad": "kg", "stockActual": "10", "stockMinimo": "5"}); ok("Insumo guardado" in body, "crear insumo")
# v3.2: cada área tiene su propio stock
cbar, st, _ = entrar("lhuaman", "123456"); ccoc, st, _ = entrar("ecorimanya", "123456")
st, body, _ = cbar.get("/stock"); ok("Hierbabuena" in body and "Ron blanco" in body and "Lomo de res" not in body and "Servilletas" not in body, "el bar solo ve el stock del bar")
ok("1 insumo está por debajo" in body, "el bar ve solo su alerta de stock mínimo")
st, body, _ = ccoc.get("/stock"); ok("Lomo de res" in body and "Ron blanco" not in body and "Hierbabuena" not in body, "cocina solo ve el stock de cocina")
ok(body.count(">Limón<") == 1, "el limón de cocina es distinto del limón del bar")
st, body, _ = cbar.post("/stock", {"accion": "mover", "id": "1", "tipo": "salida", "cantidad": "1", "motivo": "uso"}); ok("es de otra área" in body, "el bar no puede mover stock de cocina")
st, body, _ = cbar.get("/stock?accion=editar&id=1"); ok("es de otra área" in body, "el bar no puede editar insumos de cocina")
st, body, _ = cbar.post("/stock", {"accion": "guardar", "id": "0", "nombre": "Granadina", "categoria": "Jarabes", "area": "cocina", "unidad": "botellas", "stockActual": "3", "stockMinimo": "1"}); ok("Insumo guardado" in body, "el bar crea un insumo")
st, body, _ = c.get("/stock?area=bar&q=Granadina"); ok("Granadina" in body and "area-bar" in body, "el insumo creado por el bar queda en el área bar")
st, body, _ = c.get("/stock?area=bar"); ok("Lomo de res" not in body and "Hierbabuena" in body, "el admin filtra el stock por área")
st, body, _ = c.get("/stock"); ok("Lomo de res" in body and "Hierbabuena" in body and "Servilletas" in body, "el admin ve el stock de todas las áreas")
st, body, _ = c.post("/stock", {"accion": "guardar", "id": "0", "nombre": "Naranja", "categoria": "Frutas", "area": "bar", "unidad": "kg", "stockActual": "1", "stockMinimo": "1"}); ok("Ya existe un insumo con ese nombre en esa área" in body, "no se repite un insumo dentro de la misma área")
st, body, _ = c.post("/stock", {"accion": "mover", "id": "1", "tipo": "salida", "cantidad": "100", "motivo": "uso"}); ok("No hay suficiente stock" in body, "salida mayor al stock")
st, body, _ = c.post("/stock", {"accion": "mover", "id": "1", "tipo": "ingreso", "cantidad": "10", "motivo": "ajuste"}); ok("Movimiento registrado" in body and "18" in body, "ingreso de stock (8 -> 18)")
st, body, _ = c.post("/proveedores", {"accion": "guardar", "id": "0", "ruc": "20999888777", "razonSocial": "Carnes Andinas SAC", "telefono": "064111222", "direccion": "Tarma", "activo": "1"}); ok("Proveedor guardado" in body, "crear proveedor")
st, body, _ = c.post("/proveedores", {"accion": "guardar", "id": "0", "ruc": "123", "razonSocial": "Mal"}); ok("RUC" in body, "validación RUC")
st, body, _ = c.post("/proveedores", {"accion": "guardar", "id": "0", "ruc": "20512345678", "razonSocial": "Turismo Junín", "activo": "1"}); ok("registrado como cliente" in body, "un cliente no se registra como proveedor")
st, body, _ = c.post("/compras", {"accion": "registrar", "proveedorId": "1", "fecha": hoy, "insumoId": ["3", "4"], "cantidad": ["10", "5"], "costo": ["12.5", "8"], "incidencia": ""}); ok("Compra registrada" in body and "165.00" in body, "registrar compra (total 165.00)")
st, body, _ = c.get("/stock?q=Pescado"); ok("14" in body, "la compra sumó stock (4 -> 14)")
st, body, _ = c.post("/compras", {"accion": "registrar", "proveedorId": "1", "fecha": hoy, "insumoId": [""], "cantidad": [""], "costo": [""]}); ok("al menos un insumo" in body, "compra sin líneas")

# ---------- v3.2: permisos por rol, link para el personal, colores y puerta doble
cj2, st, _ = entrar("mquispe", "123456")
st, body, loc = cj2.get("/reservas", seguir=False); ok(st == 200, "la cajera entra a Reservas")
st, body, _ = c.get("/perfiles?accion=editar&id=2")
mods = dict((n.strip(), v) for v, n in re.findall(r'name="modulos" value="(\d+)"[^>]*><span>([^<]+)', body))
sel = re.findall(r'name="modulos" value="(\d+)" checked', body)
datos = {"accion": "guardar", "id": "2", "nombres": "Mariela Quispe", "usuario": "mquispe", "dni": "", "telefono": "", "rolId": "2", "activo": "1", "clave": "", "modulos": sel + [mods["Venta"]]}
st, body, _ = c.post("/perfiles", datos); ok("solo se puede dar a: Mozo" in body, "Registro de venta no se puede dar al cajero")
cc2, st, _ = entrar("ecorimanya", "123456"); st, body, loc = cc2.get("/cierre", seguir=False); ok(st == 302, "cocina no entra a Cierre de caja")
st, body, loc = cj2.get("/venta", seguir=False); ok(st == 302, "la cajera no toma pedidos")
st, body, _ = cj2.get("/mesas"); ok("Mapa de salón" in body and "Link para reservas" in body, "la cajera ve el mapa de mesas y el link de reservas")
st, body, _ = cc2.post("/mesas", {"accion": "estado", "id": "3", "estado": "reservada"}, seguir=False); ok(st == 302, "cocina no cambia el estado de las mesas")
ca, st, _ = entrar("rmeza", "123456"); st, body, loc = ca.get("/productos", seguir=False); ok(st == 302, "el almacén no entra a la carta de productos")
st, body, _ = ca.get("/inicio"); ok("Productos" not in body and "Stock" in body, "el almacén no ve la carta en su menú")
st, body, _ = c.get("/perfiles"); ok("Link para el personal" in body and "/qollana/login" in body and "Enviar acceso" in body, "Perfiles tiene el link para el personal y envío de acceso por WhatsApp")
st, body, _ = pub.get("/ambiente"); ok("#3e8f63" in body and "#0b0b0b" in body, "página pública con fondo negro, colores lila y verde")
st, body, _ = c.get("/mesas"); ok("A35 35 0 0 1 272 580" in body and "A35 35 0 0 0 272 580" in body, "el croquis dibuja la puerta doble del ingreso")
ok('data-vivo="1"' in body and 'data-v="' in body, "el mapa se actualiza en tiempo real")

# ---------- asistencia, scrum, promociones, respaldo
cw, st, _ = entrar("jramirez", "123456")
st, body, _ = cw.post("/asistencia", {"accion": "ingreso"}); ok("Ingreso registrado" in body, "marcar ingreso")
st, body, _ = cw.post("/asistencia", {"accion": "ingreso"}); ok("Ya marcaste" in body, "no marca dos veces")
st, body, _ = cw.post("/asistencia", {"accion": "salida"}); ok("Salida registrada" in body, "marcar salida")
st, body, _ = c.get("/asistencia"); ok("Jhosep" in body, "admin ve asistencia del personal")
st, body, _ = c.post("/scrum", {"ayer": "Hice el login", "hoy": "Haré ventas", "impedimentos": ""}); ok("Daily Scrum de hoy quedó guardado" in body and "Hice el login" in body, "daily scrum")
st, body, _ = c.post("/promociones", {"accion": "guardar", "id": "0", "titulo": "Martes de pisco", "descripcion": "2x1 en pisco sour", "descuentoPct": "50", "desde": hoy, "hasta": mañana, "activo": "1"}); ok("Promoción guardada" in body and "Martes de pisco" in body and "wa.me" in body, "crear promoción con enlace de WhatsApp")
st, body, _ = c.get("/respaldo?accion=descargar"); ok("CREATE TABLE `pedidos`" in body and "INSERT INTO `comprobantes`" in body, "respaldo .sql descargable")
st, body, _ = c.post("/cuenta", {"actual": "admin123", "nueva": "admin1234", "repite": "admin1234"}); ok("Contraseña actualizada" in body, "cambiar contraseña")
c.post("/cuenta", {"actual": "admin1234", "nueva": "admin123", "repite": "admin123"})
st, body, _ = c.post("/logout", {}); ok("Cerraste sesión" in body, "cerrar sesión")

print("\nFALLOS:", len(fallos)); [print(" -", f) for f in fallos]
sys.exit(1 if fallos else 0)
