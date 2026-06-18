# TODO Food Store

Este documento refleja el estado actual del proyecto segun el codigo fuente y la estabilizacion inicial.

---

## Estabilizacion Inicial

* [x] Backend alineado a Spring Boot 3.4.12.
* [x] Java 21 mantenido.
* [x] Gradle Wrapper alineado a una version compatible.
* [x] Backend compila correctamente.
* [x] `./gradlew clean test` finaliza correctamente.
* [x] `./gradlew bootRun` inicia la aplicacion.
* [x] Frontend ejecuta `npm install`.
* [x] Frontend compila con `npm run build`.
* [x] El frontend se mantiene en Vite + TypeScript + HTML + CSS.
* [x] El frontend no utiliza React.
* [x] Se elimino el test placeholder roto.
* [ ] Agregar tests reales de backend. Actualmente la tarea de tests queda `NO-SOURCE`.

---

## Funcionalidades Implementadas

### Integracion Frontend + Backend

* [x] Consumir categorias desde API.
* [x] Consumir productos desde API.
* [x] Consumir detalle de producto desde API.
* [x] Registrar usuarios contra backend.
* [x] Login real contra backend.
* [x] Centralizar llamadas HTTP en servicios frontend.
* [x] Mantener `data.ts` en el proyecto sin usarlo como fuente principal del catalogo.

### Cliente

* [x] Home con catalogo real desde backend.
* [x] Filtro por categoria.
* [x] Busqueda de productos.
* [x] Pantalla de detalle de producto conectada al backend.
* [x] Carrito persistido en localStorage.
* [x] Checkout real mediante `POST /pedidos/checkout`.
* [x] Descuento automatico de stock al comprar.
* [x] Pantalla intermedia de confirmar compra.
* [x] Pantalla de compra exitosa.
* [x] Pantalla "Mis Pedidos" consumiendo `GET /pedidos/usuario/{usuarioId}`.

### Usuarios

* [x] Registro contra backend.
* [x] Login contra backend.
* [x] Persistencia de sesion en localStorage.
* [x] Control de navegacion por rol en frontend.
* [x] Gestion admin de usuarios: listado, alta, edicion y baja logica.
* [x] Reactivacion de usuarios eliminados al recrear el mismo email.

### Administracion

* [x] Dashboard Admin con metricas reales.
* [x] Accesos rapidos desde Dashboard Admin.
* [x] Gestion de categorias: listado, alta, edicion y baja logica.
* [x] Reactivacion de categorias eliminadas al recrear el mismo nombre.
* [x] Gestion de productos: listado, alta, edicion y baja logica.
* [x] Reactivacion de productos eliminados al recrear el mismo nombre.
* [x] Gestion de usuarios: listado, alta, edicion y baja logica.
* [x] Gestion de pedidos: listado, filtro por estado, detalle y actualizacion de estado.

### Backend

* [x] CRUD REST para categorias.
* [x] CRUD REST para productos.
* [x] CRUD REST para usuarios.
* [x] Endpoints REST para pedidos.
* [x] Endpoints REST para detalles de pedido.
* [x] Endpoint especifico de checkout: `POST /pedidos/checkout`.
* [x] Endpoint de pedidos por usuario: `GET /pedidos/usuario/{usuarioId}`.
* [x] DTOs para requests y responses.
* [x] Manejo global basico de errores.
* [x] Validaciones con Jakarta Validation.
* [x] Swagger/OpenAPI configurado.
* [x] Soft delete respetado en entidades principales.
* [x] Soft delete respetado en DetallePedido.
* [x] H2 persistente en archivo.
* [x] Datos iniciales mediante `data.sql`.

---

## Pendiente / Mejoras Futuras

1. [ ] Hashear contrasenias con BCrypt.
2. [ ] Forzar rol `USUARIO` en registro publico.
3. [ ] Revisar que los DTOs de respuesta nunca expongan contrasenia.
4. [ ] Ajustar codigos HTTP esperados: `201 Created` en POST y `204 No Content` en DELETE.
5. [ ] Agregar `updatedAt` y `version` en entidad `Base`, si todavia no existen.
6. [ ] Configurar CORS global si todavia no existe.
7. [ ] Revisar disponibilidad real de productos en checkout.
8. [ ] Agregar tests de services.
9. [ ] Agregar tests de controllers/integracion.
10. [ ] Preparar README final.
11. [ ] Preparar PDF academico/tecnico.
12. [ ] Preparar video demo.

---

## Estado de Entrega

* [x] Frontend conectado al backend.
* [x] Base de datos persistente.
* [x] Swagger funcionando.
* [x] CRUD administrativo principal operativo.
* [x] Flujo de compra completo operativo.
* [x] Historial de pedidos del cliente operativo.
* [x] Proyecto compilable desde cero despues de instalar dependencias.
