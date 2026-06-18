# Food Store Backend

API REST del proyecto Food Store para la gestion de usuarios, categorias, productos, pedidos y detalles de pedido.

La aplicacion utiliza Spring Boot 3.4.12, Spring Data JPA y base de datos H2, aplicando una arquitectura en capas Controller, Service y Repository, validaciones de datos, manejo global de excepciones y documentacion automatica mediante Swagger OpenAPI.

---

## Tecnologias utilizadas

* Java 21.
* Spring Boot 3.4.12.
* Spring Data JPA.
* Hibernate.
* Jakarta Validation.
* H2 Database.
* Springdoc OpenAPI / Swagger.
* Lombok.
* Gradle Wrapper.

---

## Arquitectura del proyecto

La aplicacion esta organizada siguiendo una arquitectura en capas:

```text
src/main/java
  controller
  dto
  exception
  model
    entities
    enums
  repository
  service
  Tp10Application
```

### Capas implementadas

#### Controller

Responsable de exponer los endpoints REST y recibir las solicitudes HTTP.

#### Service

Contiene la logica de negocio de la aplicacion.

#### Repository

Encapsula el acceso a datos utilizando Spring Data JPA.

#### DTO

Permite desacoplar las entidades de la API y validar los datos de entrada.

#### Exception

Contiene el manejo global de errores mediante `@RestControllerAdvice`.

---

## Funcionalidades implementadas

### Categorias

* Crear categoria.
* Buscar categoria por ID.
* Listar categorias.
* Modificar categoria.
* Baja logica de categoria.

### Productos

* Crear producto.
* Buscar producto por ID.
* Listar productos.
* Buscar productos por categoria.
* Modificar producto.
* Baja logica de producto.

### Usuarios

* Crear usuario.
* Login basico contra backend.
* Buscar usuario por ID.
* Buscar usuario por email.
* Listar usuarios.
* Modificar usuario.
* Baja logica de usuario.

### Pedidos

* Crear pedido.
* Checkout real mediante `POST /pedidos/checkout`.
* Buscar pedido por ID.
* Listar pedidos.
* Listar pedidos por usuario.
* Modificar pedido.
* Baja logica de pedido.

### Detalles de Pedido

* Crear detalle de pedido.
* Buscar detalle por ID.
* Listar detalles.
* Baja logica de detalle.

---

## Persistencia

La aplicacion utiliza Spring Data JPA para la persistencia de datos.

Se implementaron relaciones entre entidades:

* Usuario -> Pedido (OneToMany).
* Pedido -> DetallePedido (OneToMany).
* Producto -> Categoria (ManyToOne).
* DetallePedido -> Producto (ManyToOne).

La base utiliza H2 persistente en archivo:

```text
jdbc:h2:file:./data/foodstore
```

Consola H2:

```text
http://localhost:8080/h2-console
```

Configuracion:

```text
JDBC URL: jdbc:h2:file:./data/foodstore
User: sa
Password:
```

Los datos iniciales se cargan desde:

```text
src/main/resources/data.sql
```

---

## Validaciones implementadas

Se incorporaron validaciones utilizando Jakarta Validation.

Ejemplos:

* Nombre obligatorio.
* Email valido.
* Precio mayor a cero.
* Stock no negativo.
* Nombres unicos de categorias y productos.
* Email unico para usuarios.

---

## Manejo de errores

Se implemento un manejador global de excepciones mediante:

```java
@RestControllerAdvice
```

Permitiendo devolver respuestas consistentes ante:

* Recursos inexistentes.
* Errores de validacion.
* Duplicados.
* Errores generales del servidor.

---

## Documentacion Swagger

La API cuenta con documentacion interactiva generada automaticamente mediante Swagger OpenAPI.

Una vez iniciada la aplicacion, acceder a:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## Ejecucion del proyecto

Desde la carpeta `backend`:

```bash
./gradlew clean test
./gradlew bootRun
```

En Windows tambien puede usarse:

```powershell
.\gradlew.bat clean test
.\gradlew.bat bootRun
```

Estado actual de tests:

* `clean test` finaliza correctamente.
* Todavia no hay tests reales de backend.
* La tarea de tests queda en estado `NO-SOURCE`.

---

## Autor

Emilia Gomez Juarez

Trabajo practico realizado para la materia Programacion III.
