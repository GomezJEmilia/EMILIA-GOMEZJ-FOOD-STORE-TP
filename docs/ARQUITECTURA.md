# Arquitectura Actual del Proyecto

Food Store esta dividido en dos proyectos:

* `/backend`
* `/frontend`

El sistema actual ya tiene integracion frontend/backend para catalogo, autenticacion, checkout, historial del cliente y administracion.

---

## Estado de Estabilizacion

Despues de la estabilizacion inicial:

* El backend compila correctamente.
* `./gradlew clean test` finaliza correctamente.
* Actualmente no hay tests reales de backend; la tarea de tests queda en estado `NO-SOURCE`.
* `./gradlew bootRun` inicia la aplicacion.
* El frontend ejecuta `npm install`.
* El frontend compila con `npm run build`.
* Spring Boot quedo alineado a `3.4.12`.
* Java 21 se mantiene.
* Gradle Wrapper quedo alineado a una version compatible.

---

## Backend

### Stack

* Java 21.
* Spring Boot 3.4.12.
* Spring Data JPA.
* Hibernate.
* Jakarta Validation.
* Springdoc OpenAPI / Swagger.
* H2 Database.

### Arquitectura

El backend sigue la estructura:

```text
Controller
  -> Service
  -> Repository
  -> JPA/Hibernate
  -> Base de datos
```

### Paquete Principal

`com.programacion3.tp10`

### Controller

* `CategoriaController`
* `UsuarioController`
* `ProductoController`
* `PedidoController`
* `DetallePedidoController`

### Service

* `CategoriaService`
* `UsuarioService`
* `ProductoService`
* `PedidoService`
* `DetallePedidoService`

### Repository

* `CategoriaRepository`
* `UsuarioRepository`
* `ProductoRepository`
* `PedidoRepository`
* `DetallePedidoRepository`

### DTO

Los DTOs estan separados por entidad y operacion:

* `Create`
* `Edit`
* `Dto`
* DTOs especificos para checkout y login.

### Entities

* `Base`
* `Categoria`
* `Usuario`
* `Producto`
* `Pedido`
* `DetallePedido`

### Enums

* `Rol`
* `Estado`
* `FormaPago`

### Exception

* `GlobalExceptionHandler`
* `ErrorResponse`

---

## Endpoints Backend

### Categorias

* `POST /categorias`
* `GET /categorias`
* `GET /categorias/{id}`
* `PUT /categorias/{id}`
* `DELETE /categorias/{id}`

### Productos

* `POST /productos`
* `GET /productos`
* `GET /productos/{id}`
* `GET /productos/categoria/{categoriaId}`
* `PUT /productos/{id}`
* `DELETE /productos/{id}`

### Usuarios

* `POST /usuarios`
* `POST /usuarios/login`
* `GET /usuarios`
* `GET /usuarios/{id}`
* `GET /usuarios/email/{email}`
* `PUT /usuarios/{id}`
* `DELETE /usuarios/{id}`

### Pedidos

* `POST /pedidos`
* `POST /pedidos/checkout`
* `GET /pedidos`
* `GET /pedidos/usuario/{usuarioId}`
* `GET /pedidos/{id}`
* `PUT /pedidos/{id}`
* `DELETE /pedidos/{id}`

### Detalles de Pedido

* `POST /detalles`
* `GET /detalles`
* `GET /detalles/{id}`
* `DELETE /detalles/{id}`

---

## Persistencia

La base utiliza H2 persistente en archivo:

```text
jdbc:h2:file:./data/foodstore
```

La inicializacion de datos se realiza mediante:

```text
backend/src/main/resources/data.sql
```

Hibernate esta configurado con:

```text
spring.jpa.hibernate.ddl-auto=update
```

---

## Soft Delete

El proyecto utiliza eliminacion logica mediante el campo `eliminado`.

Reglas actuales:

* Los listados excluyen registros eliminados.
* Las busquedas por ID excluyen registros eliminados.
* Las eliminaciones marcan `eliminado = true`.
* Categoria, Usuario y Producto permiten reactivar registros eliminados cuando se recrean con el mismo nombre o email.
* DetallePedido respeta soft delete en listado, busqueda y eliminacion.

---

## Frontend

### Stack

* TypeScript.
* Vite.
* HTML.
* CSS.

El frontend no utiliza React.

### Paginas Existentes

#### Auth

* `login`
* `registro`

#### Cliente

* `home`
* `detalleProducto`
* `cart`
* `confirmarCompra`
* `compraExitosa`
* `misPedidos`

#### Admin

* `home` / Dashboard Admin
* `categorias`
* `productos`
* `usuarios`
* `pedidos`

### Servicios Frontend

Las llamadas HTTP estan centralizadas en:

* `frontend/src/services/categoria.service.ts`
* `frontend/src/services/producto.service.ts`
* `frontend/src/services/usuario.service.ts`
* `frontend/src/services/pedido.service.ts`

El frontend utiliza proxy de Vite para `/api` hacia `http://localhost:8080`.

---

## Estado Actual de Integracion

### Implementado

* Catalogo de productos desde backend.
* Categorias desde backend.
* Detalle de producto desde backend.
* Registro contra backend.
* Login contra backend.
* Sesion persistida en localStorage.
* Carrito persistido en localStorage.
* Checkout real contra `POST /pedidos/checkout`.
* Descuento de stock al finalizar compra.
* Historial "Mis Pedidos" desde backend.
* Dashboard Admin con metricas reales.
* CRUD Admin de categorias.
* CRUD Admin de productos.
* CRUD Admin de usuarios.
* Gestion Admin de pedidos con listado, filtro, detalle y actualizacion de estado.

### Mocks

`frontend/src/data/data.ts` permanece en el proyecto como dato residual o referencia, pero el flujo principal del catalogo ya no depende de ese archivo.

---

## Consideraciones Tecnicas

* La autenticacion actual valida contra backend, pero la autorizacion se controla principalmente desde frontend/localStorage.
* Las contrasenias se guardan en texto plano.
* El carrito continua siendo responsabilidad del frontend y se persiste en localStorage.
* El checkout es el flujo recomendado para crear pedidos completos con detalles.
* `POST /pedidos` y `/detalles` siguen existiendo como endpoints REST separados.
* DetallePedido calcula subtotal a partir del precio actual del producto; no persiste precio historico unitario.

---

## Proximas Mejoras Recomendadas

1. Hashear contrasenias con BCrypt.
2. Forzar rol `USUARIO` en registro publico.
3. Revisar que los DTOs de respuesta nunca expongan contrasenia.
4. Ajustar codigos HTTP esperados: `201 Created` en POST y `204 No Content` en DELETE.
5. Agregar `updatedAt` y `version` en entidad `Base`, si todavia no existen.
6. Configurar CORS global si todavia no existe.
7. Revisar disponibilidad real de productos en checkout.
8. Agregar tests de services.
9. Agregar tests de controllers/integracion.
10. Preparar README final.
11. Preparar PDF academico/tecnico.
12. Preparar video demo.
