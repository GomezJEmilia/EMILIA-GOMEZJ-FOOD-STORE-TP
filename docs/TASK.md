# TASK: README final de entrega

## Objetivo

Crear el README final del proyecto Food Store para la entrega del TPI, dejando una única documentación principal en la raíz del repositorio.

La task debe ser de documentación solamente.

---

## Decisión de documentación

Mantener un único README principal:

```text
README.md
```

Eliminar README desactualizados de subcarpetas si existen:

```text
frontend/README.md
backend/README.md
```

Motivo:

* evitar instrucciones contradictorias;
* evitar referencias desactualizadas;
* facilitar la revisión del docente;
* centralizar instalación, ejecución, credenciales, tests, Swagger, video y PDF.

---

## Contexto del proyecto

Food Store es una aplicación full stack de ecommerce de comidas desarrollada para el Trabajo Integrador de Programación III.

Stack actual:

### Backend

* Java 21
* Spring Boot 3.4.12
* Spring Web
* Spring Data JPA / Hibernate
* H2 Database
* Bean Validation
* Springdoc OpenAPI / Swagger
* BCrypt para contraseñas
* JaCoCo para cobertura
* JUnit 5, Mockito, MockMvc para tests

### Frontend

* Vite
* TypeScript
* HTML
* CSS
* LocalStorage para sesión/carrito
* Sin React

---

## Contenido requerido del README raíz

Actualizar `README.md` para que incluya, como mínimo:

### 1. Título

```text
Food Store - Trabajo Integrador Programación III
```

### 2. Descripción breve

Explicar que es una app full stack de ecommerce de comidas con área cliente y panel administrador.

### 3. Funcionalidades principales

Separar por rol.

#### Cliente / Usuario

* registro;
* login;
* catálogo;
* búsqueda;
* filtro por categorías;
* ordenamiento;
* detalle de producto;
* carrito persistente en localStorage;
* checkout;
* confirmación de compra;
* historial de pedidos;
* detalle de pedido;
* visualización de estado de pedido.

#### Administrador

* dashboard;
* gestión de productos;
* gestión de categorías;
* gestión de usuarios;
* gestión de pedidos;
* cambio de estado de pedidos;
* control de stock;
* control de disponibilidad de productos;
* acceso para ver la tienda.

### 4. Tecnologías utilizadas

Separar backend, frontend, base de datos, documentación y testing.

### 5. Requisitos previos

Indicar:

* Java 21;
* Node.js;
* npm;
* Gradle Wrapper incluido.

No exigir Gradle instalado globalmente.

### 6. Cómo ejecutar el backend

Comandos Windows:

```bash
cd backend
.\gradlew.bat bootRun
```

Comandos Linux/Mac:

```bash
cd backend
./gradlew bootRun
```

Indicar URL:

```text
http://localhost:8080
```

### 7. Cómo ejecutar el frontend

Comandos:

```bash
cd frontend
npm install
npm run dev
```

Indicar URL habitual:

```text
http://localhost:5173
```

### 8. Swagger / documentación API

Indicar:

```text
http://localhost:8080/swagger-ui/index.html
```

### 9. H2 Console

Indicar si está habilitada:

```text
http://localhost:8080/h2-console
```

Agregar datos de conexión según `application.properties`.

No inventar credenciales. Leerlas del archivo real.

### 10. Credenciales demo

Agregar credenciales demo reales del proyecto:

```text
Administrador:
Email: admin@foodstore.com
Contraseña: Admin123

Cliente:
Email: cliente@foodstore.com
Contraseña: Cliente123
```

Verificar que coincidan con `data.sql`.

### 11. Tests y cobertura

Incluir:

* cómo correr tests;
* cómo generar reporte JaCoCo;
* cobertura obtenida.

Comandos Windows:

```bash
cd backend
.\gradlew.bat clean test jacocoTestReport jacocoTestCoverageVerification
```

Comandos Linux/Mac:

```bash
cd backend
./gradlew clean test jacocoTestReport jacocoTestCoverageVerification
```

Mencionar:

* 61 tests;
* 0 failures;
* 0 errors;
* cobertura de líneas 87,88%;
* umbral JaCoCo de líneas >= 80%;
* reporte HTML en:

```text
backend/build/reports/jacoco/test/html/index.html
```

También aclarar que branch coverage quedó como métrica informativa.

### 12. Estructura del proyecto

Mostrar una estructura breve:

```text
FoodStore/
├── backend/
├── frontend/
├── docs/
├── README.md
└── ...
```

No listar `node_modules`, `build`, `dist`, `.gradle` ni carpetas generadas como parte del proyecto.

### 13. Documento PDF

Agregar sección:

```text
Documento académico/técnico
```

Con placeholder si todavía no existe:

```text
El documento PDF de entrega se encuentra en: docs/FoodStore_TPI_Documentacion.pdf
```

Si todavía no está creado, dejar marcado como pendiente claro:

```text
Pendiente de incorporar antes de la entrega final.
```

### 14. Video demo

Agregar sección:

```text
Video demostrativo
```

Con placeholder:

```text
Link al video demo: [pendiente de agregar]
```

### 15. Notas de entrega

Agregar aclaración:

* no incluir `node_modules`;
* no incluir `frontend/dist`;
* no incluir `backend/build`;
* no incluir `backend/.gradle`;
* no incluir base local persistente `backend/data`;
* el proyecto debe levantarse instalando dependencias y ejecutando backend/frontend.

### 16. Autoría

Agregar:

```text
Desarrollado por Emilia Gómez Juárez
Trabajo Parcial / Trabajo Integrador - Programación III
Año 2026
```

Ajustar nombre/año si en el proyecto figura distinto.

---

## Reglas de implementación

* Documentación solamente.
* No tocar código backend.
* No tocar código frontend.
* No tocar tests.
* No tocar configuración de Gradle salvo que no sea documentación.
* No tocar package.json.
* No tocar data.sql.
* No modificar lógica de negocio.
* No instalar dependencias.
* No generar PDF todavía.
* No crear ZIP todavía.

---

## Verificación

Después de modificar, revisar:

```bash
git status --short
```

Confirmar que solo se modificó:

```text
README.md
```

Y, si se eliminan por estar desactualizados:

```text
backend/README.md
frontend/README.md
```

No debe haber cambios de código.

---

## Criterios de aceptación

La task se considera completa cuando:

* existe un README raíz final y claro;
* no quedan README secundarios desactualizados;
* las instrucciones de backend y frontend son correctas;
* las credenciales demo están documentadas;
* Swagger y H2 están documentados;
* tests y cobertura están documentados;
* queda lugar para link del video;
* queda lugar para ubicación del PDF;
* no se tocó código productivo.
