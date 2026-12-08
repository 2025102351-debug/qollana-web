-- =====================================================================
--  Restobar Qollana Club - Tarma
--  Base de datos: qollana_db   (compatible con MySQL 8 y MariaDB/XAMPP)
--  Cubre los 20 casos de uso del informe (CUS-01 a CUS-20).
--  ATENCIÓN: este script BORRA y vuelve a crear la base qollana_db.
-- =====================================================================
SET NAMES utf8mb4;   -- importante: asegura que tildes y ñ se guarden bien
DROP DATABASE IF EXISTS qollana_db;
CREATE DATABASE qollana_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE qollana_db;

-- ---------------------------------------------------------------------
-- USUARIOS Y PERMISOS  (CUS-18 Registro de trabajadores, RNF01, RNF02)
-- ---------------------------------------------------------------------
CREATE TABLE roles (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  nombre  VARCHAR(40) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE modulos (            -- pantallas de la app que se pueden habilitar
  id      INT AUTO_INCREMENT PRIMARY KEY,
  clave   VARCHAR(20) NOT NULL UNIQUE,
  nombre  VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE usuarios (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  nombres   VARCHAR(100) NOT NULL,
  usuario   VARCHAR(30)  NOT NULL UNIQUE,
  clave     VARCHAR(255) NOT NULL,           -- hash seguro (lo genera init_db.py)
  dni       CHAR(8)      NULL,
  telefono  VARCHAR(15)  NULL,
  rol_id    INT NOT NULL,
  activo    TINYINT(1)   NOT NULL DEFAULT 1,
  creado_en TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
) ENGINE=InnoDB;

CREATE TABLE usuario_modulo (
  usuario_id INT NOT NULL,
  modulo_id  INT NOT NULL,
  PRIMARY KEY (usuario_id, modulo_id),
  CONSTRAINT fk_um_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
  CONSTRAINT fk_um_modulo  FOREIGN KEY (modulo_id)  REFERENCES modulos(id)  ON DELETE CASCADE
) ENGINE=InnoDB;

-- CUS-19 Control de asistencia
CREATE TABLE asistencia (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id   INT  NOT NULL,
  fecha        DATE NOT NULL,
  hora_ingreso TIME NULL,
  hora_salida  TIME NULL,
  fuera_horario TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_asis_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  UNIQUE KEY uq_asis_dia (usuario_id, fecha)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLIENTES Y RESERVAS  (CUS-05, CUS-04)
-- ---------------------------------------------------------------------
CREATE TABLE clientes (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  documento  VARCHAR(11) NOT NULL UNIQUE,      -- DNI (8) o RUC (11)
  nombre     VARCHAR(120) NOT NULL,
  telefono   VARCHAR(15)  NULL,
  email      VARCHAR(100) NULL,
  creado_en  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE mesas (                           -- Mapa de salón
  id        INT AUTO_INCREMENT PRIMARY KEY,
  numero    INT NOT NULL UNIQUE,
  zona      ENUM('Salón principal','Balcón','Barra') NOT NULL,
  capacidad INT NOT NULL DEFAULT 4,
  estado    ENUM('libre','ocupada','reservada') NOT NULL DEFAULT 'libre',
  etiqueta  VARCHAR(4) NULL UNIQUE,              -- nombre en el croquis: 1..12, B1..B3, A1..A2
  pos_x     INT NULL,                            -- posición en el plano (unidades del croquis)
  pos_y     INT NULL,
  ancho     INT NULL,
  alto      INT NULL
) ENGINE=InnoDB;

CREATE TABLE reservas (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id  INT NOT NULL,
  mesa_id     INT NOT NULL,
  fecha       DATE NOT NULL,
  hora        TIME NOT NULL,
  personas    INT  NOT NULL,
  estado      ENUM('pendiente','confirmada','cancelada','atendida') NOT NULL DEFAULT 'confirmada',
  usuario_id  INT NOT NULL,                    -- mozo que registró
  CONSTRAINT fk_res_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  CONSTRAINT fk_res_mesa    FOREIGN KEY (mesa_id)    REFERENCES mesas(id),
  CONSTRAINT fk_res_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CARTA DE PRODUCTOS  (CUS-14)
-- ---------------------------------------------------------------------
CREATE TABLE categorias (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  nombre  VARCHAR(40) NOT NULL UNIQUE,
  destino ENUM('cocina','bar') NOT NULL DEFAULT 'cocina'   -- a dónde va la comanda
) ENGINE=InnoDB;

CREATE TABLE productos (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  categoria_id INT NOT NULL,
  nombre       VARCHAR(80) NOT NULL UNIQUE,
  precio       DECIMAL(10,2) NOT NULL,
  disponible   TINYINT(1) NOT NULL DEFAULT 1,
  activo       TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_prod_cat FOREIGN KEY (categoria_id) REFERENCES categorias(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PUBLICIDAD Y PROMOCIONES  (CUS-03)
-- ---------------------------------------------------------------------
CREATE TABLE promociones (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  titulo        VARCHAR(80)  NOT NULL,
  descripcion   VARCHAR(250) NULL,
  descuento_pct DECIMAL(5,2) NOT NULL DEFAULT 0,
  desde         DATE NOT NULL,
  hasta         DATE NOT NULL,
  activo        TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- DAILY SCRUM  (CUS-01)
-- ---------------------------------------------------------------------
CREATE TABLE daily_scrum (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id   INT  NOT NULL,
  fecha        DATE NOT NULL,
  ayer         VARCHAR(300) NULL,
  hoy          VARCHAR(300) NULL,
  impedimentos VARCHAR(300) NULL,
  CONSTRAINT fk_scrum_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
  UNIQUE KEY uq_scrum_dia (usuario_id, fecha)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PEDIDOS / COMANDAS  (CUS-06 a CUS-10)
-- ---------------------------------------------------------------------
CREATE TABLE pedidos (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  mesa_id     INT NOT NULL,
  mozo_id     INT NOT NULL,
  cliente_id  INT NULL,
  estado      ENUM('abierto','pagado','anulado') NOT NULL DEFAULT 'abierto',
  creado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  descuento_pct DECIMAL(5,2) NOT NULL DEFAULT 0,
  promocion_id  INT NULL,
  CONSTRAINT fk_ped_promo   FOREIGN KEY (promocion_id) REFERENCES promociones(id),
  CONSTRAINT fk_ped_mesa    FOREIGN KEY (mesa_id)    REFERENCES mesas(id),
  CONSTRAINT fk_ped_mozo    FOREIGN KEY (mozo_id)    REFERENCES usuarios(id),
  CONSTRAINT fk_ped_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
) ENGINE=InnoDB;

CREATE TABLE pedido_detalle (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id     INT NOT NULL,
  producto_id   INT NOT NULL,
  cantidad      INT NOT NULL,
  precio_unit   DECIMAL(10,2) NOT NULL,
  nota          VARCHAR(120) NULL,
  estado        ENUM('nuevo','en_preparacion','listo','entregado') NOT NULL DEFAULT 'nuevo',
  enviado_en    TIMESTAMP NULL,                -- CUS-08 Envío de pedidos
  incidencia    VARCHAR(160) NULL,             -- CUS-07 pedido incorrecto / CUS-09,10 falta de insumo
  CONSTRAINT fk_det_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedidos(id) ON DELETE CASCADE,
  CONSTRAINT fk_det_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PAGOS, COMPROBANTES Y CAJA  (CUS-11, CUS-12, CUS-13)
-- ---------------------------------------------------------------------
CREATE TABLE pagos (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id   INT NOT NULL,
  metodo      ENUM('efectivo','tarjeta','yape_plin') NOT NULL,
  monto       DECIMAL(10,2) NOT NULL,
  recibido    DECIMAL(10,2) NOT NULL,
  vuelto      DECIMAL(10,2) NOT NULL DEFAULT 0,
  estado      ENUM('aprobado','rechazado') NOT NULL DEFAULT 'aprobado',
  cajero_id   INT NOT NULL,
  pagado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pago_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
  CONSTRAINT fk_pago_cajero FOREIGN KEY (cajero_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE comprobantes (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id   INT NOT NULL,
  tipo        ENUM('boleta','factura','nota_venta') NOT NULL,
  serie       CHAR(4) NOT NULL,
  numero      INT NOT NULL,
  documento   VARCHAR(11) NULL,               -- DNI o RUC del cliente
  cliente     VARCHAR(120) NULL,
  subtotal    DECIMAL(10,2) NOT NULL,
  igv         DECIMAL(10,2) NOT NULL,
  total       DECIMAL(10,2) NOT NULL,
  emitido_en  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_comp (tipo, serie, numero),
  CONSTRAINT fk_comp_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
) ENGINE=InnoDB;

CREATE TABLE cierres_caja (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  cajero_id        INT NOT NULL,
  fecha            DATE NOT NULL,
  total_sistema    DECIMAL(10,2) NOT NULL,
  total_contado    DECIMAL(10,2) NOT NULL,
  diferencia       DECIMAL(10,2) NOT NULL,
  observacion      VARCHAR(200) NULL,
  estado           ENUM('pendiente','aprobado','observado') NOT NULL DEFAULT 'pendiente',
  aprobado_por     INT NULL,
  CONSTRAINT fk_cierre_cajero  FOREIGN KEY (cajero_id)    REFERENCES usuarios(id),
  CONSTRAINT fk_cierre_admin   FOREIGN KEY (aprobado_por) REFERENCES usuarios(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ALMACÉN: INSUMOS, PROVEEDORES, COMPRAS  (CUS-15, CUS-16, CUS-17)
-- ---------------------------------------------------------------------
CREATE TABLE insumos (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(80) NOT NULL,
  categoria     VARCHAR(40) NOT NULL,
  area          ENUM('cocina','bar','general') NOT NULL DEFAULT 'cocina',   -- cada área tiene su propio stock (v3.2)
  unidad        VARCHAR(20) NOT NULL,
  stock_actual  DECIMAL(10,2) NOT NULL DEFAULT 0,
  stock_minimo  DECIMAL(10,2) NOT NULL DEFAULT 0,
  UNIQUE KEY uk_insumo_area (nombre, area)
) ENGINE=InnoDB;

CREATE TABLE movimientos_stock (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  insumo_id   INT NOT NULL,
  tipo        ENUM('ingreso','salida') NOT NULL,
  cantidad    DECIMAL(10,2) NOT NULL,
  motivo      VARCHAR(120) NULL,
  usuario_id  INT NOT NULL,
  fecha       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_mov_insumo  FOREIGN KEY (insumo_id)  REFERENCES insumos(id),
  CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE proveedores (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  ruc           CHAR(11) NOT NULL UNIQUE,
  razon_social  VARCHAR(120) NOT NULL,
  telefono      VARCHAR(15) NULL,
  direccion     VARCHAR(150) NULL,
  activo        TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE compras (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  proveedor_id  INT NOT NULL,
  usuario_id    INT NOT NULL,
  fecha         DATE NOT NULL,
  total         DECIMAL(10,2) NOT NULL DEFAULT 0,
  estado        ENUM('registrada','con_incidencia') NOT NULL DEFAULT 'registrada',
  incidencia    VARCHAR(200) NULL,
  CONSTRAINT fk_compra_prov    FOREIGN KEY (proveedor_id) REFERENCES proveedores(id),
  CONSTRAINT fk_compra_usuario FOREIGN KEY (usuario_id)   REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE compra_detalle (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  compra_id   INT NOT NULL,
  insumo_id   INT NOT NULL,
  cantidad    DECIMAL(10,2) NOT NULL,
  costo_unit  DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_cd_compra FOREIGN KEY (compra_id) REFERENCES compras(id) ON DELETE CASCADE,
  CONSTRAINT fk_cd_insumo FOREIGN KEY (insumo_id) REFERENCES insumos(id)
) ENGINE=InnoDB;

-- =====================================================================
--  DATOS DE EJEMPLO  (tomados del boceto; los precios que no aparecen
--  en el boceto son de prueba y se pueden editar desde la app)
-- =====================================================================
INSERT INTO roles (nombre) VALUES ('Administrador'),('Cajero'),('Mozo'),('Cocina'),('Bar'),('Almacén');

INSERT INTO modulos (clave, nombre) VALUES
 ('VENTA','Venta'),('PAGOS','Pagos'),('MAPA','Mapa de salón'),('COMANDAS','Comandas'),
 ('STOCK','Stock'),('REPORTES','Reportería'),('PERFILES','Perfiles'),
 ('RESERVAS','Reservas'),('CLIENTES','Clientes'),('PRODUCTOS','Productos'),
 ('PROVEEDORES','Proveedores'),('COMPRAS','Compras'),('ASISTENCIA','Asistencia'),('CIERRE','Cierre de caja'),
 ('PROMOCIONES','Promociones'),('SCRUM','Daily Scrum'),('RESPALDO','Respaldo');

-- Contraseñas de prueba (las asigna la propia app al iniciar): admin -> admin123 ; demás -> 123456
INSERT INTO usuarios (nombres, usuario, clave, dni, rol_id) VALUES
 ('Administrador del sistema','admin',      'PENDIENTE', NULL,       (SELECT id FROM roles WHERE nombre='Administrador')),
 ('Mariela Quispe',           'mquispe',    'PENDIENTE', '45123456', (SELECT id FROM roles WHERE nombre='Cajero')),
 ('Jhosep Ramírez',           'jramirez',   'PENDIENTE', '47234567', (SELECT id FROM roles WHERE nombre='Mozo')),
 ('Elena Corimanya',          'ecorimanya', 'PENDIENTE', '42345678', (SELECT id FROM roles WHERE nombre='Cocina')),
 ('Luis Huamán',              'lhuaman',    'PENDIENTE', '43456789', (SELECT id FROM roles WHERE nombre='Bar')),
 ('Rosa Meza',                'rmeza',      'PENDIENTE', '44567890', (SELECT id FROM roles WHERE nombre='Almacén'));

-- Módulos que ve cada usuario (el administrador entra a todos)
INSERT INTO usuario_modulo (usuario_id, modulo_id)
 SELECT u.id, m.id FROM usuarios u CROSS JOIN modulos m WHERE u.usuario='admin' AND m.clave<>'VENTA';
INSERT INTO usuario_modulo (usuario_id, modulo_id)
 SELECT u.id, m.id FROM usuarios u JOIN modulos m ON m.clave IN ('PAGOS','MAPA','RESERVAS','CIERRE','CLIENTES','ASISTENCIA') WHERE u.usuario='mquispe';
INSERT INTO usuario_modulo (usuario_id, modulo_id)
 SELECT u.id, m.id FROM usuarios u JOIN modulos m ON m.clave IN ('VENTA','MAPA','COMANDAS','RESERVAS','CLIENTES','ASISTENCIA') WHERE u.usuario='jramirez';
INSERT INTO usuario_modulo (usuario_id, modulo_id)
 SELECT u.id, m.id FROM usuarios u JOIN modulos m ON m.clave IN ('COMANDAS','STOCK','ASISTENCIA') WHERE u.usuario IN ('ecorimanya','lhuaman');
INSERT INTO usuario_modulo (usuario_id, modulo_id)
 SELECT u.id, m.id FROM usuarios u JOIN modulos m ON m.clave IN ('STOCK','PROVEEDORES','COMPRAS','ASISTENCIA') WHERE u.usuario='rmeza';

INSERT INTO categorias (nombre, destino) VALUES ('Entradas','cocina'),('Fondos','cocina'),('Bebidas','bar');

INSERT INTO productos (categoria_id, nombre, precio) VALUES
 ((SELECT id FROM categorias WHERE nombre='Entradas'),'Tequeños caseros',13.00),
 ((SELECT id FROM categorias WHERE nombre='Entradas'),'Tequeños premium',20.00),
 ((SELECT id FROM categorias WHERE nombre='Entradas'),'Tequeños especiales',18.00),
 ((SELECT id FROM categorias WHERE nombre='Entradas'),'Alitas BBQ',22.00),
 ((SELECT id FROM categorias WHERE nombre='Fondos'),'Lomo saltado',28.00),
 ((SELECT id FROM categorias WHERE nombre='Fondos'),'Pollo saltado',24.00),
 ((SELECT id FROM categorias WHERE nombre='Fondos'),'Ceviche mixto',32.00),
 ((SELECT id FROM categorias WHERE nombre='Fondos'),'Trucha frita',26.00),
 ((SELECT id FROM categorias WHERE nombre='Bebidas'),'Chicha morada 1L',12.00),
 ((SELECT id FROM categorias WHERE nombre='Bebidas'),'Pisco sour',18.00),
 ((SELECT id FROM categorias WHERE nombre='Bebidas'),'Limonada frozen',10.00),
 ((SELECT id FROM categorias WHERE nombre='Bebidas'),'Gaseosa 1.5L',9.00);

INSERT INTO mesas (numero, zona, capacidad, etiqueta, pos_x, pos_y, ancho, alto) VALUES
 (1,'Salón principal',6,'1',20,567,78,32),(2,'Salón principal',4,'2',25,500,66,30),(3,'Salón principal',4,'3',25,430,66,30),
 (4,'Salón principal',4,'4',25,345,66,28),(5,'Salón principal',4,'5',25,270,66,30),(6,'Salón principal',4,'6',196,495,70,30),
 (7,'Salón principal',4,'7',192,400,72,32),(8,'Salón principal',4,'8',192,323,68,30),(9,'Salón principal',2,'9',296,330,70,30),
 (10,'Salón principal',4,'10',298,267,70,24),(11,'Salón principal',4,'11',435,273,66,28),(12,'Salón principal',4,'12',435,185,66,30),
 (13,'Barra',1,'B1',248,206,30,30),(14,'Barra',1,'B2',294,206,30,30),(15,'Barra',1,'B3',341,206,30,30),
 (16,'Balcón',2,'A1',53,685,56,34),(17,'Balcón',2,'A2',248,683,58,34);

INSERT INTO insumos (nombre, categoria, area, unidad, stock_actual, stock_minimo) VALUES
 ('Lomo de res','Carnes','cocina','kg',8,15),
 ('Papa amarilla','Verduras','cocina','kg',22,20),
 ('Pescado (trucha)','Pescados','cocina','kg',4,12),
 ('Ají amarillo','Condimentos','cocina','kg',3,8),
 ('Choclo','Verduras','cocina','kg',18,10),
 ('Leche evaporada','Lácteos','cocina','tarros',30,12),
 ('Pisco quebranta','Licores','bar','botellas',9,6),
 ('Ron blanco','Licores','bar','botellas',7,4),
 ('Hierbabuena','Hierbas','bar','atados',2,5),
 ('Naranja','Frutas','bar','kg',6,3),
 ('Limón','Frutas','bar','kg',4,2),
 ('Limón','Frutas','cocina','kg',5,3),
 ('Servilletas','Descartables','general','paquetes',20,10);

INSERT INTO clientes (documento, nombre, telefono) VALUES
 ('45678912','Carlos Gutiérrez','987654321'),
 ('20512345678','Turismo Junín S.A.C.','064321456'),
 ('41234567','Ana Paredes','954123789');

INSERT INTO proveedores (ruc, razon_social, telefono, direccion) VALUES
 ('20123456789','Distribuidora Andina S.A.C.','064345678','Jr. Lima 120, Tarma'),
 ('10456789012','Granja San José','987123456','Carretera Central km 5, Tarma');

INSERT INTO promociones (titulo, descripcion, descuento_pct, desde, hasta) VALUES
 ('Noche de tequeños','10% de descuento en toda la cuenta los jueves',10,CURDATE(),DATE_ADD(CURDATE(),INTERVAL 30 DAY));
