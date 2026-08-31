# Food Store - Trabajo Integrador Programación III

Food Store es una aplicación full stack de ecommerce de comidas desarrollada para el Trabajo Integrador de Programación III. El sistema incluye un área cliente para navegar el catálogo, comprar productos y consultar pedidos, y un panel administrador para gestionar los datos principales del negocio.

---

## Funcionalidades principales

### Cliente / Usuario

* Registro de usuarios.
* Login contra backend.
* Catálogo de productos obtenido desde la API.
* Búsqueda de productos.
* Filtro por categorías.
* Ordenamiento de productos.
* Detalle de producto.
* Carrito persistido en LocalStorage.
* Confirmación de compra.
* Checkout real mediante backend.
* Pantalla de compra exitosa.
* Historial "Mis Pedidos".
* Detalle de pedidos realizados.
* Visualización del estado de cada pedido.

### Administrador

* Dashboard administrativo con métricas.
* Gestión de categorías.
* Gestión de productos.
* Control de stock.
* Control de disponibilidad de productos.
* Gestión de usuarios.
* Gestión de pedidos.
* Cambio de estado de pedidos.
* Acceso para ver la tienda pública.

---

## Tecnologías utilizadas

### Backend

* Java 21.
* Spring Boot 3.4.12.
* Spring Web.
* Spring Data JPA.
* Hibernate.
* Bean Validation.
* Springdoc OpenAPI / Swagger.
* H2 Database.
* BCrypt mediante `spring-security-crypto`.
* JUnit 5, Mockito y MockMvc para tests.
* JaCoCo para reporte de cobertura.

### Frontend

* Vite.
* TypeScript.
* HTML.
* CSS.
* LocalStorage para sesión y carrito.
* pnpm como gestor de dependencias.

---

## Requisitos previos

* Java 21.
* Node.js.
* pnpm.
* Gradle Wrapper incluido en el proyecto.

No es necesario instalar Gradle globalmente, ya que el backend incluye Gradle Wrapper.

---

## Ejecución del backend

URL del backend:

```text
http://localhost:8080
```

### Windows

```bash
cd backend
.\gradlew.bat bootRun
```

### Linux / Mac

```bash
cd backend
./gradlew bootRun
```

---

## Ejecución del frontend

URL habitual del frontend:

```text
http://localhost:5173
```

Comandos:

```bash
cd frontend
pnpm install
pnpm dev
```

Build de producción:

```bash
cd frontend
pnpm build
```

---

## Swagger / documentación API

Con el backend en ejecución, la documentación Swagger está disponible en:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## H2 Console

La consola H2 está habilitada en:

```text
http://localhost:8080/h2-console
```

Datos de conexión:

```text
JDBC URL: jdbc:h2:file:./data/foodstore
User Name: sa
Password:
```

La base es persistente en archivo y se crea dentro de:

```text
backend/data
```

Los datos iniciales se cargan desde:

```text
backend/src/main/resources/data.sql
```

---

## Credenciales demo

### Administrador

```text
Email: admin@foodstore.com
Contraseña: Admin123
```

### Cliente

```text
Email: cliente@foodstore.com
Contraseña: Cliente123
```

---

## Tests y cobertura

### Windows

```bash
cd backend
.\gradlew.bat clean test jacocoTestReport jacocoTestCoverageVerification
```

### Linux / Mac

```bash
cd backend
./gradlew clean test jacocoTestReport jacocoTestCoverageVerification
```

Resultados actuales:

```text
Tests: 61
Failures: 0
Errors: 0
Cobertura de líneas JaCoCo: 87,88%
Umbral configurado: líneas >= 80%
```

Reporte HTML de cobertura:

```text
backend/build/reports/jacoco/test/html/index.html
```

La cobertura de branches queda como métrica informativa.

---

## Estructura del proyecto

```text
Entrega TPI/
|-- backend/
|   |-- src/main/java/
|   |-- src/main/resources/
|   |-- src/test/java/
|   |-- build.gradle
|   |-- gradlew
|   `-- gradlew.bat
|-- frontend/
|   |-- src/
|   |-- index.html
|   |-- package.json
|   |-- pnpm-lock.yaml
|   |-- tsconfig.json
|   `-- vite.config.ts
|-- TPI_EmiliaGómezJ_P3.pdf
|-- Link al video.txt
`-- README.md
```

---

## Documento académico / técnico

El documento académico y técnico del proyecto se encuentra en la raíz de la entrega:

```text
TPI_EmiliaGómezJ_P3.pdf
```

---

## Video demostrativo

El link al video demostrativo se encuentra en el archivo:

```text
Link al video.txt
```

El video muestra el sistema levantado y recorre los flujos principales solicitados:

* Flujo cliente: registro, navegación del catálogo, uso del carrito y confirmación de pedido.
* Flujo administrador: gestión del catálogo y actualización de estados de pedidos.


---

## Autoría

Desarrollado por Emilia Gómez Juárez.

Trabajo Integrador - Programación III.

2026.
