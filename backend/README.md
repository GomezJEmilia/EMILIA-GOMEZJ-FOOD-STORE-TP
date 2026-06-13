# TP10 - API REST con Spring Boot

## Descripción

Este proyecto consiste en el desarrollo de una API REST para la gestión de usuarios, categorías, productos, pedidos y detalles de pedido.

La aplicación fue desarrollada utilizando Spring Boot, Spring Data JPA y base de datos H2, aplicando una arquitectura en capas (Controller, Service y Repository), validaciones de datos, manejo global de excepciones y documentación automática mediante Swagger OpenAPI.

---

## Tecnologías utilizadas

* Java 21
* Spring Boot 4
* Spring Data JPA
* Hibernate
* H2 Database
* Swagger OpenAPI (SpringDoc)
* Lombok
* Gradle

---

## Arquitectura del proyecto

La aplicación está organizada siguiendo una arquitectura en capas:

```text
src/main/java
│
├── controller
├── dto
├── exception
├── model
│   ├── entities
│   └── enums
├── repository
├── service
└── Tp10Application
```

### Capas implementadas

#### Controller

Responsable de exponer los endpoints REST y recibir las solicitudes HTTP.

#### Service

Contiene la lógica de negocio de la aplicación.

#### Repository

Encapsula el acceso a datos utilizando Spring Data JPA.

#### DTO

Permite desacoplar las entidades de la API y validar los datos de entrada.

#### Exception

Contiene el manejo global de errores mediante `@RestControllerAdvice`.

---

## Funcionalidades implementadas

### Categorías

* Crear categoría
* Buscar categoría por ID
* Listar categorías
* Modificar categoría
* Baja lógica de categoría

### Productos

* Crear producto
* Buscar producto por ID
* Listar productos
* Buscar productos por categoría
* Modificar producto
* Baja lógica de producto

### Usuarios

* Crear usuario
* Buscar usuario por ID
* Buscar usuario por email
* Listar usuarios
* Modificar usuario
* Baja lógica de usuario

### Pedidos

* Crear pedido
* Buscar pedido por ID
* Listar pedidos
* Modificar pedido
* Baja lógica de pedido

### Detalles de Pedido

* Crear detalle de pedido
* Buscar detalle por ID
* Listar detalles
* Eliminar detalle

---

## Persistencia

La aplicación utiliza Spring Data JPA para la persistencia de datos.

Se implementaron relaciones entre entidades:

* Usuario → Pedido (OneToMany)
* Pedido → DetallePedido (OneToMany)
* Producto → Categoria (ManyToOne)
* DetallePedido → Producto (ManyToOne)

---

## Validaciones implementadas

Se incorporaron validaciones utilizando Jakarta Validation.

Ejemplos:

* Nombre obligatorio
* Email válido
* Precio mayor a cero
* Stock no negativo
* Nombres únicos de categorías y productos
* Email único para usuarios

---

## Manejo de errores

Se implementó un manejador global de excepciones mediante:

```java
@RestControllerAdvice
```

Permitiendo devolver respuestas consistentes ante:

* Recursos inexistentes
* Errores de validación
* Duplicados
* Errores generales del servidor

---

## Documentación Swagger

La API cuenta con documentación interactiva generada automáticamente mediante Swagger OpenAPI.

Una vez iniciada la aplicación, acceder a:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## Base de datos H2

La aplicación utiliza una base de datos H2 en memoria.

Consola H2:

```text
http://localhost:8080/h2-console
```

Configuración:

```text
JDBC URL: jdbc:h2:mem:testdb
User: sa
Password:
```

---

## Ejecución del proyecto

### Ejecutar aplicación

Desde IntelliJ:

Ejecutar la clase:

```text
Tp10Application
```

o mediante Gradle:

```bash
./gradlew bootRun
```

---

## Pruebas realizadas

Se verificó el correcto funcionamiento de la API mediante Swagger UI y Postman.

Pruebas realizadas:

* Alta de categorías
* Modificación de categorías
* Baja lógica de categorías
* Alta de productos
* Modificación de productos
* Baja lógica de productos
* Alta de usuarios
* Búsqueda de usuarios por ID
* Búsqueda de usuarios por email
* Creación de pedidos
* Creación de detalles de pedido
* Persistencia de datos con JPA
* Validaciones de entrada
* Manejo global de excepciones
* Documentación Swagger

---

## Autor

Emilia Gómez Juárez

Trabajo práctico realizado para la materia Programación III.
