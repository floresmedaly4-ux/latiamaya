CREATE DATABASE IF NOT EXISTS bd_latiamaya_spring
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bd_latiamaya_spring;

DROP TABLE IF EXISTS detalle_pedido;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS menu_opcion;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS usuario;

CREATE TABLE usuario (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(120) NULL UNIQUE,
  telefono VARCHAR(20) NULL,
  direccion VARCHAR(180) NULL,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(30) NOT NULL DEFAULT 'CLIENTE',
  estado TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE categoria (
  id_categoria INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  estado TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE producto (
  id_producto INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255) NULL,
  precio DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  imagen VARCHAR(255) NULL,
  id_categoria INT NOT NULL,
  estado TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_producto_categoria
    FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
) ENGINE=InnoDB;

CREATE TABLE pedido (
  id_pedido INT AUTO_INCREMENT PRIMARY KEY,
  fecha DATETIME NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  estado VARCHAR(30) NOT NULL,
  detalle TEXT NULL,
  metodo_pago VARCHAR(30) NOT NULL DEFAULT 'EFECTIVO',
  comprobante_yape VARCHAR(255) NULL,
  codigo_ticket VARCHAR(20) NOT NULL,
  id_usuario INT NOT NULL,
  CONSTRAINT fk_pedido_usuario
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE menu_opcion (
  id_opcion INT AUTO_INCREMENT PRIMARY KEY,
  tipo VARCHAR(20) NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  estado TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
  id_detalle INT AUTO_INCREMENT PRIMARY KEY,
  cantidad INT NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  id_pedido INT NOT NULL,
  id_producto INT NOT NULL,
  CONSTRAINT fk_detalle_pedido
    FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido),
  CONSTRAINT fk_detalle_producto
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
) ENGINE=InnoDB;

INSERT INTO usuario(nombre, correo, telefono, direccion, password, rol, estado) VALUES
('Administrador La Tia Maya', 'admin@latiamaya.com', '999999999', 'Imperial - Canete', '123456', 'ADMINISTRADOR', 1),
('Vendedor Demo', 'vendedor@latiamaya.com', '988888888', 'Imperial - Canete', '123456', 'VENDEDOR', 1),
('Almacenero Demo', 'almacen@latiamaya.com', '977777777', 'Imperial - Canete', '123456', 'ALMACEN', 1),
('Cliente Demo', 'cliente@latiamaya.com', '966666666', 'Imperial - Canete', '123456', 'CLIENTE', 1),
('Cliente Maria', 'maria@correo.com', '955555555', 'Av. Principal 123', '123456', 'CLIENTE', 1);

INSERT INTO categoria(nombre, estado) VALUES
('Menu del dia', 1),
('Entradas', 1),
('Segundos', 1),
('Bebidas', 1),
('Carta criolla', 1);

INSERT INTO producto(nombre, descripcion, precio, stock, imagen, id_categoria, estado) VALUES
('Menu del dia', 'Solo segundo S/ 10.00 o completo S/ 12.00.', 12.00, 40, 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=700&q=80', 1, 1),
('Papa a la huancaina', 'Entrada cremosa con papa sancochada.', 6.00, 18, 'https://images.unsplash.com/photo-1604909052743-94e838986d24?auto=format&fit=crop&w=700&q=80', 2, 1),
('Sopa criolla', 'Entrada caliente del dia.', 7.00, 12, 'https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=700&q=80', 2, 1),
('Arroz con pollo', 'Segundo con papa a la huancaina.', 15.00, 20, 'https://images.unsplash.com/photo-1596797038530-2c107229654b?auto=format&fit=crop&w=700&q=80', 3, 1),
('Aji de gallina', 'Segundo tradicional con arroz y papa.', 16.00, 18, 'https://images.unsplash.com/photo-1563379091339-03246963d96c?auto=format&fit=crop&w=700&q=80', 3, 1),
('Chicha morada', 'Bebida natural.', 5.00, 35, 'https://images.unsplash.com/photo-1544145945-f90425340c7e?auto=format&fit=crop&w=700&q=80', 4, 1),
('Mazamorra morada', 'Postre tradicional.', 6.00, 12, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=700&q=80', 5, 1);

INSERT INTO menu_opcion(tipo, nombre, estado) VALUES
('ENTRADA', 'Papa a la huancaina', 1),
('ENTRADA', 'Sopa criolla', 1),
('ENTRADA', 'Ensalada fresca', 1),
('SEGUNDO', 'Arroz con pollo', 1),
('SEGUNDO', 'Aji de gallina', 1),
('SEGUNDO', 'Estofado de pollo', 1),
('BEBIDA', 'Chicha morada', 1),
('BEBIDA', 'Refresco de maracuya', 1),
('BEBIDA', 'Limonada', 1);

INSERT INTO pedido(fecha, total, estado, detalle, metodo_pago, comprobante_yape, codigo_ticket, id_usuario) VALUES
(NOW(), 30.00, 'Pendiente', 'Pedido de prueba', 'EFECTIVO', '', 'TM-100001', 4),
(NOW(), 16.00, 'Entregado', 'Pedido de prueba', 'YAPE', 'captura-yape-demo.jpg', 'TM-100002', 5);

INSERT INTO detalle_pedido(cantidad, precio, subtotal, id_pedido, id_producto) VALUES
(2, 15.00, 30.00, 1, 4),
(1, 16.00, 16.00, 2, 5);
