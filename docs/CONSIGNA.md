# Food Store - Consigna Resumida

## Objetivo

Desarrollar una aplicacion web Full Stack para la gestion y venta de productos de un negocio gastronomico.

El sistema debe permitir:

* Gestionar categorias.
* Gestionar productos.
* Gestionar usuarios.
* Gestionar pedidos.
* Realizar compras.
* Administrar stock.
* Mantener historial de pedidos.

---

## Stack Tecnologico Actual

### Backend

* Java 21.
* Spring Boot 3.4.12.
* Spring Data JPA.
* Hibernate.
* Jakarta Validation.
* Springdoc OpenAPI / Swagger.
* H2 Database.

### Frontend

* TypeScript.
* Vite.
* HTML.
* CSS.

El frontend no utiliza React.

---

## Entidades Principales

### Categoria

Campos principales:

* id.
* nombre.
* descripcion.

Operaciones:

* Crear.
* Listar.
* Obtener por ID.
* Actualizar.
* Eliminar mediante baja logica.

### Usuario

Campos principales:

* id.
* nombre.
* apellido.
* email.
* celular.
* contrasenia.
* rol.

Roles:

* ADMIN.
* USUARIO.

Operaciones:

* Registrar.
* Login basico contra backend.
* Listar.
* Obtener por ID.
* Actualizar.
* Eliminar mediante baja logica.

### Producto

Campos principales:

* id.
* nombre.
* precio.
* descripcion.
* stock.
* imagen.
* disponible.
* categoria.

Operaciones:

* Crear.
* Listar.
* Obtener por ID.
* Filtrar por categoria.
* Actualizar.
* Eliminar mediante baja logica.

### Pedido

Campos principales:

* usuario.
* fecha.
* estado.
* formaPago.
* total.

Reglas:

* Calcula subtotales.
* Calcula total.
* Valida stock.
* Descuenta stock al confirmar compra mediante checkout.

### DetallePedido

Campos principales:

* pedido.
* producto.
* cantidad.
* subtotal.

---

## Reglas Globales

### Soft Delete

Las entidades utilizan eliminacion logica.

Los registros eliminados:

* Permanecen en la base de datos.
* No aparecen en listados.
* No deben recuperarse desde endpoints publicos.

### Validaciones

Utilizar Jakarta Validation cuando corresponda.

Ejemplos:

* `@NotBlank`.
* `@Size`.
* `@Email`.
* `@Positive`.
* `@Min`.

### API

Las operaciones CRUD deben exponerse mediante REST y utilizar DTOs.

### Documentacion

Los endpoints deben estar documentados con Swagger/OpenAPI.

---

## Objetivo de Entrega

Sistema Full Stack funcional con frontend conectado al backend, persistencia real de datos y flujo principal de compra operativo.
