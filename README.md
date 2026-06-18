# Food Store

Trabajo Practico Integrador de Programacion III.

Food Store es una aplicacion web Full Stack para gestion y venta de productos gastronomicos.

---

## Estado Actual

El proyecto cuenta con frontend conectado al backend y persistencia real de datos.

Funcionalidades principales implementadas:

* Catalogo de productos desde backend.
* Categorias desde backend.
* Detalle de producto desde backend.
* Registro y login contra backend.
* Carrito persistido en localStorage.
* Checkout real mediante `POST /pedidos/checkout`.
* Descuento de stock al comprar.
* Historial "Mis Pedidos".
* Dashboard Admin con metricas reales.
* Gestion Admin de categorias.
* Gestion Admin de productos.
* Gestion Admin de usuarios.
* Gestion Admin de pedidos.

---

## Stack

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

## Estructura

* `backend/`: API REST con arquitectura Controller, Service, Repository.
* `frontend/`: aplicacion web con paginas HTML/TypeScript y servicios HTTP.
* `docs/`: documentacion de arquitectura, consigna, tareas y estado del proyecto.

---

## Ejecucion Rapida

### Backend

```bash
cd backend
./gradlew clean test
./gradlew bootRun
```

### Frontend

```bash
cd frontend
npm install
npm run build
npm run dev
```

---

## Persistencia

La base de datos usa H2 persistente en archivo:

```text
jdbc:h2:file:./data/foodstore
```

Los datos iniciales se cargan desde:

```text
backend/src/main/resources/data.sql
```

---

## Documentacion

Para mas detalle revisar:

* `docs/ARQUITECTURA.md`
* `docs/TODO.md`
* `docs/CONSIGNA.md`
* `docs/CHECKLIST_VERIFICACION.md`
