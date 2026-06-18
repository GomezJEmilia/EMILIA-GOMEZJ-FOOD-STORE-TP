INSERT INTO categorias (eliminado, created_at, nombre, descripcion)
SELECT FALSE, CURRENT_TIMESTAMP, 'Hamburguesas', 'Hamburguesas artesanales con ingredientes frescos'
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Hamburguesas');

INSERT INTO categorias (eliminado, created_at, nombre, descripcion)
SELECT FALSE, CURRENT_TIMESTAMP, 'Pizzas', 'Pizzas artesanales con masa fresca'
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Pizzas');

INSERT INTO categorias (eliminado, created_at, nombre, descripcion)
SELECT FALSE, CURRENT_TIMESTAMP, 'Bebidas', 'Bebidas frias y refrescantes'
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Bebidas');

INSERT INTO categorias (eliminado, created_at, nombre, descripcion)
SELECT FALSE, CURRENT_TIMESTAMP, 'Postres', 'Postres dulces para acompanar el pedido'
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Postres');

INSERT INTO usuarios (eliminado, created_at, nombre, apellido, email, celular, contrasenia, rol)
SELECT FALSE, CURRENT_TIMESTAMP, 'Admin', 'FoodStore', 'admin@foodstore.com', '0000000000', '$2a$10$EAhPM20D5aAYI6YgURRZnOIAh1QI9QjvK6tGWfMexOG6TxWM0TGNm', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'admin@foodstore.com');

INSERT INTO usuarios (eliminado, created_at, nombre, apellido, email, celular, contrasenia, rol)
SELECT FALSE, CURRENT_TIMESTAMP, 'Cliente', 'FoodStore', 'cliente@foodstore.com', '1111111111', '$2a$10$u05uicT2gDv9j7yOJ0sU6eJo56YtWgxVGGfUU7KpRyDJWhKnBmUR.', 'USUARIO'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'cliente@foodstore.com');

UPDATE usuarios
SET contrasenia = '$2a$10$EAhPM20D5aAYI6YgURRZnOIAh1QI9QjvK6tGWfMexOG6TxWM0TGNm',
    rol = 'ADMIN'
WHERE email = 'admin@foodstore.com'
  AND contrasenia = 'Admin123';

UPDATE usuarios
SET contrasenia = '$2a$10$u05uicT2gDv9j7yOJ0sU6eJo56YtWgxVGGfUU7KpRyDJWhKnBmUR.',
    rol = 'USUARIO'
WHERE email = 'cliente@foodstore.com'
  AND contrasenia = 'Cliente123';

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Hamburguesa Clasica', 5000.0, 'Medallon de carne, lechuga, tomate y queso', 30, 'hamburguesa.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Hamburguesas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Hamburguesa Clasica');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Hamburguesa BBQ', 6200.0, 'Hamburguesa con bacon, cheddar y salsa barbacoa', 25, 'hamburguesa.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Hamburguesas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Hamburguesa BBQ');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Pizza Muzzarella', 4800.0, 'Pizza con salsa de tomate y muzzarella', 20, 'pizza.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Pizzas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Pizza Muzzarella');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Pizza Napolitana', 5600.0, 'Pizza con tomate, ajo y albahaca', 18, 'pizza.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Pizzas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Pizza Napolitana');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Jugo de Naranja', 1800.0, 'Jugo natural exprimido', 40, 'jugo-naranja.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Bebidas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Jugo de Naranja');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Agua Mineral', 900.0, 'Agua mineral sin gas', 60, 'jugo-naranja.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Bebidas'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Agua Mineral');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Helado Artesanal', 3000.0, 'Helado artesanal de dos gustos', 22, 'helado.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Postres'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Helado Artesanal');

INSERT INTO productos (eliminado, created_at, nombre, precio, descripcion, stock, imagen, disponible, categoria_id)
SELECT FALSE, CURRENT_TIMESTAMP, 'Brownie con Helado', 3500.0, 'Brownie tibio con bocha de helado', 16, 'helado.jpg', TRUE, id
FROM categorias
WHERE nombre = 'Postres'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Brownie con Helado');

UPDATE categorias
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    version = COALESCE(version, 0)
WHERE updated_at IS NULL
   OR version IS NULL;

UPDATE usuarios
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    version = COALESCE(version, 0)
WHERE updated_at IS NULL
   OR version IS NULL;

UPDATE productos
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    version = COALESCE(version, 0)
WHERE updated_at IS NULL
   OR version IS NULL;

UPDATE pedidos
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    version = COALESCE(version, 0)
WHERE updated_at IS NULL
   OR version IS NULL;

UPDATE detalles_pedido
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP),
    version = COALESCE(version, 0)
WHERE updated_at IS NULL
   OR version IS NULL;
