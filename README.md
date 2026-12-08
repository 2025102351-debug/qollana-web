# Qollana Club – App web en Java (NetBeans)

Aplicación web del Restobar Qollana Club (Tarma). **Java + Servlets + JSP + MySQL**, con carpetas MVC.
Se usa desde el navegador de la PC, tablet o celular. Cubre los 20 casos de uso del informe (CUS-01 a CUS-20).

## 1. Qué necesitas instalado
- JDK 17 o superior
- Apache NetBeans 17 o superior
- **Apache Tomcat 9** (no uses Tomcat 10 ni 11: no es compatible)
- XAMPP con **MySQL encendido** (puerto 3306, usuario `root`, sin contraseña)

## 2. Abrir y ejecutar (5 pasos)
1. Descomprime el ZIP.
2. NetBeans → **File → Open Project** → elige la carpeta `qollana-web` (tiene un ícono de taza).
3. La primera vez NetBeans descarga las librerías (necesitas internet). Espera a que termine abajo a la derecha.
4. Si te pide servidor: **Services → Servers → Add Server → Apache Tomcat** → elige tu carpeta de Tomcat 9.
5. Clic derecho al proyecto → **Run**. Se abre el navegador con el login.
   Si no abre solo, entra a `http://localhost:8080/qollana/`.

**La base de datos se crea sola** la primera vez que arranca la app (con mesas, carta, insumos y usuarios de ejemplo).
Si tu MySQL tiene contraseña u otro puerto, cámbialo en `src/main/resources/db.properties`.
Para volver a empezar desde cero: en phpMyAdmin elimina la base `qollana_db` y reinicia la app.
Si ya tenías la base de la versión anterior **no hace falta borrarla**: al arrancar, la app agrega sola las columnas del croquis y ubica las 17 mesas.

## 3. Croquis del local y página para clientes
- **Mapa de salón** y **Registro de venta** muestran el plano real del local (cocina, baños, escenario, DJ, barra y balcón) con las 17 mesas: 1–12 en el salón, **B1–B3** en la barra y **A1–A2** en el balcón. Cada mesa se pinta según su estado: libre, ocupada o reservada.
- **Página pública** `http://localhost:8080/qollana/ambiente`: se abre sin iniciar sesión. El cliente ve el ambiente, elige el día, mira qué mesas están disponibles y reserva por WhatsApp con el mensaje ya escrito. En **Mapa de salón** aparece el **link listo para enviar**: la app detecta sola la IP de la PC en la red Wi-Fi y muestra el link con botones para copiarlo, enviarlo por WhatsApp y un **código QR** para escanear con el celular.
- El link funciona en celulares conectados a la misma red Wi-Fi que la PC (ver sección 7). Cuando la app se publique en internet, escribe su dirección en `db.properties` → `local.url=` y el link usará esa dirección.
- El **número de WhatsApp** se cambia en `src/main/resources/db.properties` → `local.whatsapp=51XXXXXXXXX`.
- El administrador puede mover una mesa en **Mesas → mesa → Editar mesa** (etiqueta, posición X/Y y tamaño).

## 4. Usuarios de prueba
| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | Administrador (todos los módulos) |
| mquispe | 123456 | Cajero |
| jramirez | 123456 | Mozo |
| ecorimanya | 123456 | Cocina |
| lhuaman | 123456 | Bar |
| rmeza | 123456 | Almacén |

Cada usuario solo ve los módulos que el administrador le habilitó en **Perfiles**.
Desde la versión 3.2 algunas acciones dependen del **rol** (aunque se marque el módulo):

| Acción | Quién puede |
|---|---|
| Tomar pedidos de mesa (Venta) | Solo mozo |
| Reservas | Administrador, mozo y cajero |
| Cobrar cuentas | Solo el cajero |
| Cerrar caja | Solo el cajero (el administrador lo ve en vivo y aprueba u observa) |
| Empezar a preparar / Pedido listo | Cocina y bar |
| Marcar entregado / Pedido incorrecto | Solo el mozo |
| Ver comandas y cobros | Administrador (solo lectura) |
| Stock | Cocina y bar solo su área; administrador y almacén todas las áreas |
| Productos y carta | Solo el administrador |

## 5. Casos de uso y dónde están
| CUS | Caso de uso | Módulo en la app |
|---|---|---|
| 01 | Daily Scrum | Daily Scrum |
| 02 | Análisis de ventas | Reportería (con descarga CSV) |
| 03 | Publicidad y promociones | Promociones (texto para redes + WhatsApp; se aplican en Venta) |
| 04 | Registro de reservas | Reservas + página pública `/ambiente` (croquis y WhatsApp) |
| 05 | Registro de clientes | Clientes |
| 06 | Registro de pedidos | Registro de venta |
| 07 | Entrega de pedidos | Comandas (el mozo recibe el aviso de «listo» y marca Entregado; devuelve si llegó mal) |
| 08 | Envío de pedidos | Registro de venta (botón «Enviar a cocina / barra») |
| 09 | Preparación de alimentos | Comandas (Cocina) |
| 10 | Preparación de bebidas | Comandas (Bar) |
| 11 | Generación de comprobantes | Pagos y comprobantes (boleta, factura, nota de venta, IGV 18 %) |
| 12 | Registro de pagos | Pagos y comprobantes (efectivo, tarjeta, Yape/Plin, vuelto, rechazo) |
| 13 | Cierre de ventas | Cierre de caja (el cajero cierra; el administrador ve en vivo y aprueba) |
| 14 | Registro de productos | Productos y carta (+ categorías) |
| 15 | Control de stock | Gestión de stock por área: cocina, bar y general (alerta de stock mínimo, ingresos/salidas, historial) |
| 16 | Registro de proveedores | Proveedores |
| 17 | Registro de compras | Compras (suma stock automáticamente) |
| 18 | Registro de trabajadores | Perfiles |
| 19 | Control de asistencia | Asistencia |
| 20 | Almacenamiento de información | Respaldo de datos (descarga .sql) + base MySQL |

Todos los módulos con datos tienen CRUD: crear, listar/buscar, editar y eliminar (o desactivar cuando hay historial).

## 6. Estructura MVC
```
src/main/java/qollana/
  model/        Modelo: clases con los datos (Usuario, Producto, Pedido, ...)
  dao/          Modelo: acceso a la base de datos y reglas del negocio
  controller/   Controlador: un Servlet por módulo (VentaServlet, PagosServlet, ...)
  filter/       Filtro: exige login, revisa permisos por módulo y protege formularios (CSRF)
  util/         Conexión JDBC, seguridad (PBKDF2), arranque que crea la base
src/main/webapp/
  WEB-INF/vistas/   Vista: páginas JSP de cada módulo (no se pueden abrir directo)
  WEB-INF/jspf/     Cabecera, pie y recuadro de links (link.jspf)
  css/ js/          Diseño responsivo (celular, tablet, PC)
database/qollana_db.sql   Script de la base (también para phpMyAdmin / Workbench)
tests/prueba_http.py      Prueba automática de todo el flujo (231 verificaciones)
tests/resultado_prueba.txt  Resultado de la última ejecución de la prueba
docs/javadoc/index.html   Documentación del código (Javadoc) — ábrela en el navegador
CHANGELOG.md              Historial de versiones (v1.0, v2.0, v3.0, v3.1, v3.2)
```

## 7. Usarla desde el celular
Con la PC y el celular en la misma red Wi-Fi: `http://IP-DE-LA-PC:8080/qollana/` (la IP se ve con `ipconfig`). Si no carga, crea en el Firewall de Windows una regla de entrada para el puerto 8080.
No hace falta buscar la IP: en **Perfiles** está el **Link para el personal** (con QR y botón de WhatsApp) y un botón **Enviar acceso** por cada trabajador; en **Reservas** y **Mapa de salón** está el link para clientes.

**Tiempo real:** las pantallas de comandas, mapa, venta, pagos, cierre, reservas e inicio se actualizan solas cada 3 segundos cuando alguien guarda un cambio. Al mozo le llega un aviso con sonido y vibración cuando su pedido está listo (el sonido funciona después del primer toque en la pantalla).

## 8. Flujo típico para mostrar
1. Entra como **jramirez** (mozo) → Venta → mesa 7 → agrega productos → «Enviar a cocina / barra».
2. Entra como **ecorimanya** (cocina) → Comandas → Empezar a preparar → Pedido listo.
3. Al mozo le llega el aviso «¡Pedido listo para servir!» → Comandas → Marcar entregado.
4. Entra como **mquispe** (cajero) → Pagos → Cobrar → genera la boleta → Cierre de caja.
5. Entra como **admin** → Reportería, Stock, Perfiles, Respaldo.

## 9. Documentación del código
- **Todas** las clases, campos, constructores y métodos Java tienen comentarios Javadoc (qué hace, parámetros,
  valor de retorno y excepciones), con autores y versión. `javadoc -Xdoclint:all` termina sin advertencias.
- Cada vista JSP, etiqueta, `app.js`, `app.css`, `web.xml`, `pom.xml` y el script SQL tienen un comentario de
  cabecera que explica su propósito y qué controlador la usa.
- La documentación HTML ya generada está en **`docs/javadoc/index.html`**.
- Para volver a generarla: en NetBeans, clic derecho al proyecto → **Generate Javadoc**, o en consola
  `mvn javadoc:javadoc` (queda en `target/site/apidocs`).

## 10. Versiones y construcción
- El historial de cambios por versión está en **`CHANGELOG.md`** (gestión de versiones).
- La construcción del sistema la hace **Maven** (`pom.xml`): compila con Java 17 y genera `target/qollana.war`,
  que es lo que se despliega en Tomcat 9.
- Antes de entregar una versión: **Clean and Build**, ejecutar la app con una base nueva y correr la prueba automática:
  `python tests/prueba_http.py http://localhost:8080/qollana` → debe terminar con `FALLOS: 0`.
