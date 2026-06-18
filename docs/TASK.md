# TASK: Tests unitarios e integración del backend

## Objetivo

Agregar una suite de tests backend que cubra los flujos principales del TPI Food Store, incluyendo tests unitarios de services, tests de integración de endpoints y reporte de cobertura.

La task debe ser backend-only.

---

## Contexto

La consigna del TPI incluye como condición de completado:

* tests unitarios;
* tests de integración para endpoints;
* que todos los tests pasen exitosamente;
* cobertura esperada >= 80%.

El backend ya está funcionalmente avanzado y no se deben agregar nuevas funcionalidades. Esta task busca validar lo existente.

---

## Objetivo práctico

Implementar una suite de tests realista y defendible para entrega, priorizando:

1. reglas de negocio críticas;
2. endpoints principales;
3. validaciones;
4. soft delete;
5. login/registro;
6. checkout, stock y disponibilidad.

---

## Alcance permitido

Backend solamente.

Archivos probables:

* `backend/build.gradle`
* `backend/src/test/java/...`
* `backend/src/test/resources/application-test.properties`, si hace falta
* clases de test nuevas para services
* clases de test nuevas para controllers/endpoints

Se permite agregar configuración de JaCoCo en Gradle para reporte de cobertura.

---

## Fuera de alcance

No modificar frontend.

No modificar:

* controllers productivos salvo bug real detectado;
* services productivos salvo bug real detectado;
* entities productivas salvo bug real detectado;
* DTOs productivos salvo bug real detectado;
* endpoints;
* rutas;
* CORS;
* BCrypt salvo ajuste mínimo estrictamente necesario para test;
* data.sql salvo que bloquee tests y se justifique;
* lógica de negocio ya cerrada.

No implementar:

* JWT;
* Spring Security completo;
* Testcontainers;
* Docker;
* base de datos externa;
* refactor grande.

---

## Estrategia de testing

### 1. Configuración de tests

Usar herramientas ya disponibles por Spring Boot Starter Test:

* JUnit 5;
* AssertJ;
* Mockito;
* Spring Boot Test;
* MockMvc;
* H2 para integración.

Agregar JaCoCo con el plugin Gradle si no está configurado.

Objetivo:

```bash
./gradlew clean test jacocoTestReport
```

Si es viable, agregar también:

```bash
./gradlew jacocoTestCoverageVerification
```

con umbral razonable. Si el 80% global no se alcanza por estructura actual del proyecto, reportarlo claramente y dejar el reporte generado.

---

### 2. Tests unitarios de services

Crear tests unitarios con Mockito donde tenga sentido.

Prioridad:

#### CategoriaServiceTest

Cubrir:

* crear categoría válida;
* listar solo categorías no eliminadas si el service lo maneja;
* obtener por ID existente;
* error cuando no existe;
* soft delete.

#### ProductoServiceTest

Cubrir:

* crear producto válido;
* crear producto con stock 0 fuerza disponible false;
* crear producto con stock positivo y disponible false respeta false;
* actualizar producto;
* actualizar stock 0 fuerza disponible false;
* error con categoría inexistente;
* soft delete.

#### UsuarioServiceTest

Cubrir:

* crear usuario hashea password;
* registro público fuerza rol USUARIO;
* login correcto con BCrypt;
* login incorrecto falla;
* no exponer password en DTO si aplica en mapper/service;
* email duplicado/reactivación si existe esa lógica.

#### PedidoServiceTest

Cubrir checkout:

* checkout exitoso crea pedido con detalles;
* calcula total;
* descuenta stock;
* si stock queda 0, producto queda no disponible;
* rechaza producto sin stock suficiente;
* rechaza producto no disponible;
* rechaza carrito vacío;
* operación transaccional/no deja descuentos parciales si falla, si es testeable sin mucho riesgo.

---

### 3. Tests de integración de endpoints

Usar `@SpringBootTest` + `@AutoConfigureMockMvc` o `@WebMvcTest` si encaja mejor.

Preferencia: `@SpringBootTest` + `MockMvc` con H2 en memoria para validar endpoint + service + repository.

Crear un perfil `test` si hace falta:

```properties
spring.datasource.url=jdbc:h2:mem:foodstore_test;DB_CLOSE_DELAY=-1;MODE=LEGACY
spring.jpa.hibernate.ddl-auto=create-drop
spring.sql.init.mode=never
```

Si los tests necesitan datos, crearlos desde el test, no depender de la base persistente local.

Endpoints prioritarios:

#### CategoriaControllerIntegrationTest

Cubrir:

* `POST /categorias` válido retorna 201;
* `POST /categorias` inválido retorna 400;
* `GET /categorias` retorna 200;
* `GET /categorias/{id}` existente retorna 200;
* `GET /categorias/{id}` inexistente retorna 404;
* `DELETE /categorias/{id}` retorna 204 y luego no aparece.

#### ProductoControllerIntegrationTest

Cubrir:

* `POST /productos` válido retorna 201;
* validaciones de precio/stock/nombre si existen;
* `GET /productos` retorna 200;
* `GET /productos/{id}` retorna 200;
* `PUT /productos/{id}` actualiza;
* producto con stock 0 queda no disponible;
* `DELETE /productos/{id}` retorna 204.

#### UsuarioControllerIntegrationTest

Cubrir:

* `POST /usuarios` registra cliente y retorna 201;
* respuesta no contiene password;
* password queda hasheada indirectamente validando login;
* login correcto retorna 200;
* login incorrecto retorna error;
* registro no permite crear ADMIN desde request, si el endpoint recibe rol.

#### PedidoControllerIntegrationTest

Cubrir:

* checkout exitoso retorna 201;
* pedido queda con detalles;
* stock se descuenta;
* checkout con stock insuficiente retorna error;
* checkout con producto no disponible retorna error;
* listar pedidos retorna 200;
* actualizar estado de pedido funciona si existe endpoint.

---

## Reglas de implementación

* Primero analizar estructura real del backend.
* No modificar código productivo salvo bug real y con explicación.
* Mantener tests simples y legibles.
* No testear detalles internos innecesarios.
* No depender de orden de ejecución.
* No depender de la base H2 persistente local.
* No usar datos de `backend/data`.
* No instalar dependencias pesadas.
* No usar Testcontainers.
* No cambiar endpoints para que pasen tests.
* Los tests deben validar el comportamiento real actual.

---

## Verificación requerida

Ejecutar:

```bash
cd backend
./gradlew clean test
```

En Windows:

```bash
cd backend
.\gradlew.bat clean test
```

Si se configura JaCoCo:

```bash
cd backend
./gradlew clean test jacocoTestReport
```

En Windows:

```bash
cd backend
.\gradlew.bat clean test jacocoTestReport
```

Si se configura verificación de cobertura:

```bash
cd backend
./gradlew jacocoTestCoverageVerification
```

---

## Reporte esperado al finalizar

Codex debe informar:

* archivos modificados;
* tests agregados;
* qué cubre cada test;
* si agregó JaCoCo;
* comando ejecutado;
* resultado de los tests;
* ubicación del reporte de cobertura;
* cobertura obtenida si está disponible;
* cualquier pendiente o limitación.

---

## Criterios de aceptación

La task se considera completa cuando:

* existen tests unitarios reales de services;
* existen tests de integración reales de endpoints;
* `clean test` pasa correctamente;
* se genera reporte de cobertura si se agregó JaCoCo;
* no se rompió código productivo;
* no se modificó frontend;
* no se cambiaron endpoints;
* no se hizo refactor grande.
