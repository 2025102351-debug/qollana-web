# Historial de versiones — Qollana Club

Formato: cada versión indica qué se agregó, qué se cambió y qué se corrigió.
La numeración sigue *versionado semántico*: MAYOR.MENOR.PARCHE.

## [3.2.0] — 7 de diciembre de 2026 (correcciones de la prueba en el local)
### Agregado
- **Tiempo real**: las pantallas en vivo (comandas, mapa, venta, pagos, cierre, reservas e inicio) consultan
  `/cambios` cada 3 segundos y se recargan solas cuando alguien guarda algo, sin perder lo que se está escribiendo
  (`util/Cambios.java`, `CambiosServlet`).
- **Aviso al mozo** con sonido y vibración cuando cocina o bar marcan su pedido como listo, y aviso a cocina y bar
  cuando llega un pedido nuevo.
- **Cliente que llega antes o después de su hora**: botón «El cliente llegó» en el pedido y en el detalle de la mesa
  reservada; «Llegó» funciona a cualquier hora del día y «Cambiar hora» mueve la reserva.
- **Generador de links**: en Reservas, el link para clientes (copiar, WhatsApp y QR); en Perfiles, el link para el
  personal y el botón «Enviar acceso» por WhatsApp a cada trabajador.
- **Stock por área**: cada insumo pertenece a cocina, bar o general y tiene su propio stock. Cocina y bar solo ven,
  crean y mueven insumos de su área (por ejemplo, el bar: licores, hierbabuena, naranjas); el administrador y el
  almacén ven todas las áreas con filtros. Un mismo insumo (limón) puede existir en cocina y en bar por separado.
  Las bases anteriores se actualizan solas al arrancar (`Arranque.stockPorArea`).
- **Productos y carta** solo para el administrador: el almacén ya no ve la carta (maneja insumos, proveedores y compras).
- **Clientes y proveedores separados**: la lista de Clientes indica si es Persona, Persona con RUC o Empresa; no se puede registrar como cliente un RUC de proveedor ni al revés.
- **Solo el mozo toma pedidos de mesa**: el administrador supervisa (comandas, pagos y caja en vivo) y la cajera ve el Mapa de salón y cobra («Cobrar esta mesa»). Reservas: administrador, mozo y cajero; si el admin o la cajera marcan «Llegó», el pedido lo toma el mozo.
- **Tablero de comandas**: al cobrar una mesa, sus productos entregados desaparecen del tablero; lo que aún falta servir se queda hasta que el mozo lo entregue.
- Prueba automática ampliada a **231 verificaciones**.
### Cambiado
- **Comandas**: cocina y bar solo tienen «Empezar a preparar» y «Pedido listo»; solo el mozo marca «Entregado» o
  devuelve un pedido; el administrador ve el tablero en solo lectura. Se quitó «Reportar incidencia» de cocina y bar.
- **Cierre de caja**: solo el cajero cierra; el administrador ve en vivo lo que cobra cada cajero y aprueba u observa.
- **Cobros**: solo el cajero cobra, para que todo lo cobrado entre a su cierre de caja.
- **Permisos por rol**: Registro de venta solo para el mozo; Reservas para administrador, mozo y cajero; Cierre de caja
  solo para administrador y cajero; Productos y carta solo para el administrador (se valida en Perfiles, en el filtro
  de seguridad y al arrancar).
- **Página pública** con fondo negro (antes morado oscuro), conservando los colores lila y verde, y el logo más grande y resaltado.
- **Croquis**: el ingreso se dibuja como puerta doble.
### Corregido
- Las comandas tardaban hasta 30 segundos (o había que recargar) en aparecer en otros equipos.
- El mozo no podía tomar el pedido de un cliente con reserva que llegaba antes de su hora.
- El cierre de caja del cajero no mostraba los cobros registrados con otro usuario (el administrador), por lo que la caja no cuadraba.
- En Reportes y otras tablas, los títulos de las columnas con números quedaban a la izquierda y los montos a la derecha.
- El aviso emergente se perdía cuando la página se recargaba sola.
- `db.properties` con tildes mal codificadas («JunÃ­n» en la página pública).

## [3.1.0] — Noviembre 2026
### Agregado
- Documentación completa del código (Javadoc en todas las clases y métodos, cabeceras en vistas, JS, CSS y SQL)
  y documentación HTML en `docs/javadoc`; plugin `maven-javadoc-plugin` en `pom.xml`.

## [3.0.0] — Noviembre 2026
### Agregado
- Link público de reservas que se arma solo con la IP de la PC (o con `local.url` si la app está publicada),
  con botón **Copiar link**, **Enviar por WhatsApp** y **código QR** en el Mapa de salón (`util/Red.java`).
- Prueba automática ampliada a 179 verificaciones.
### Corregido
- Los archivos CSS y JS se piden con versión (`?v=3`) para que el navegador no use una copia vieja
  (los botones Copiar y QR no respondían en la PC).

## [2.0.0] — Noviembre 2026
### Agregado
- **Croquis del local**: el Mapa de salón y el Registro de venta dibujan el plano real con las 17 mesas:
  1–12 en el salón, B1–B3 en la barra y A1–A2 en el balcón (`util/Plano.java`).
- **Página pública `/ambiente`** para clientes: ver el ambiente, elegir fecha, ver mesas disponibles y reservar
  por WhatsApp con el mensaje ya escrito (`AmbienteServlet`).
- Columnas `etiqueta`, `pos_x`, `pos_y`, `ancho` y `alto` en la tabla `mesas`; las bases de la versión 1 se
  actualizan solas al arrancar (`Arranque.actualizarMesas`).
- 19 verificaciones nuevas en la prueba automática (177 en total).
### Corregido
- Las horas de reservas y asistencia se mostraban con segundos (22:00:00); ahora se ven como 22:00.

## [1.0.0] — Entrega inicial (septiembre–octubre 2026)
### Agregado
- Aplicación web Java 17 (Servlets + JSP + JSTL), JDBC con patrón DAO y MySQL/MariaDB, arquitectura MVC.
- 17 módulos que cubren los 20 casos de uso (CUS-01 a CUS-20).
- Seguridad: contraseñas PBKDF2, token CSRF, permisos por módulo y consultas parametrizadas.
- Diseño adaptable para celular, tablet y PC; base de datos que se crea sola (22 tablas con datos de ejemplo).
- Prueba automática de punta a punta (`tests/prueba_http.py`, 158 verificaciones).
