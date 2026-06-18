# CODEX.md

## Contexto del Proyecto

Este repositorio corresponde al Trabajo Practico Integrador de Programacion 3.

El proyecto se llama **Food Store** y consiste en una aplicacion web Full Stack para la gestion y venta de productos gastronomicos.

Antes de realizar cualquier modificacion debes leer:

* `/docs/CONSIGNA.md`
* `/docs/ARQUITECTURA.md`
* `/docs/TODO.md`

Si existe alguna contradiccion entre estos documentos y el codigo fuente, prevalece el codigo fuente.

---

## Objetivo Principal

Completar y mejorar el sistema existente.

No reconstruir el proyecto desde cero.

No reemplazar la arquitectura actual.

No generar nuevas estructuras innecesarias.

Siempre priorizar extender lo que ya existe.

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

No cambiar Spring Boot 3.4.12 por Spring Boot 4.

### Frontend

* TypeScript.
* Vite.
* HTML.
* CSS.

IMPORTANTE:

El frontend NO utiliza React.

No crear componentes React.

No instalar React.

No convertir paginas existentes a React.

---

## Arquitectura Backend

Seguir estrictamente:

```text
Controller
  -> Service
  -> Repository
  -> Base de Datos
```

### Controllers

Responsabilidades:

* Exponer endpoints REST.
* Validar requests.
* Delegar al Service.

NO deben contener:

* Logica de negocio.
* Consultas a repositorios.
* Calculos.

### Services

Toda la logica de negocio debe implementarse aqui.

Ejemplos:

* Validaciones complejas.
* Reglas de negocio.
* Calculos.
* Transformaciones.

### Repositories

Responsables unicamente del acceso a datos.

Evitar logica de negocio en repositorios.

---

## DTOs

Siempre utilizar DTOs.

Nunca exponer entidades directamente desde los controllers.

Tipos habituales:

* `Create`
* `Edit`
* `Dto`

Si existe un DTO apropiado, reutilizarlo.

No crear DTOs duplicados.

Revisar en futuras tareas que los DTOs de respuesta no expongan contrasenia.

---

## Entidades

Actualmente existen:

* Categoria.
* Usuario.
* Producto.
* Pedido.
* DetallePedido.

Antes de crear una nueva entidad verificar que realmente sea necesaria.

---

## Soft Delete

El proyecto utiliza eliminacion logica.

Reglas:

* Nunca eliminar fisicamente registros.
* Respetar el campo `eliminado`.
* Los listados no deben incluir registros eliminados.
* Los metodos nuevos deben respetar esta logica.

No reemplazar Soft Delete por delete fisico.

---

## Frontend

### Estado Actual

El frontend ya consume la API real del backend para los flujos principales:

* Catalogo de productos.
* Categorias.
* Detalle de producto.
* Registro.
* Login.
* Checkout.
* Mis Pedidos.
* Dashboard Admin.
* CRUD Admin de categorias.
* CRUD Admin de productos.
* CRUD Admin de usuarios.
* Gestion Admin de pedidos.

El archivo `src/data/data.ts` permanece en el proyecto como referencia residual, pero no alimenta el flujo principal del catalogo.

### Consumo de API

Cuando implementes funcionalidades frontend:

1. Reutilizar servicios existentes.
2. Si no existen, crear servicios dedicados.
3. Centralizar llamadas HTTP.
4. Evitar `fetch` dispersos por toda la aplicacion.

Estructura implementada:

```text
services/
  categoria.service.ts
  producto.service.ts
  usuario.service.ts
  pedido.service.ts
```

---

## Reglas de Trabajo

Antes de modificar codigo productivo, explicar:

* Archivos a tocar.
* Motivo del cambio.
* Impacto esperado.
* Riesgo.

Preferir cambios pequenos, seguros y verificables.

No modificar frontend y backend en la misma task salvo necesidad clara.

No cambiar endpoints existentes sin justificacion tecnica concreta.

No cambiar arquitectura general.

No mover carpetas masivamente.

No renombrar paquetes completos.

No reemplazar tecnologias.

No migrar a React, Angular, Next.js ni frameworks no existentes.

---

## Manejo de Errores

Preferir:

* Excepciones especificas.
* Respuestas HTTP correctas.
* Mensajes claros.

Evitar:

* Capturas genericas de `Exception`.
* Silenciamiento de errores.

---

## Validaciones

Usar Jakarta Validation cuando corresponda.

Ejemplos:

* `@NotBlank`
* `@Size`
* `@Email`
* `@Positive`
* `@Min`

No duplicar validaciones innecesariamente.

---

## Swagger

Si se crea un endpoint nuevo:

* Documentarlo.
* Mantener consistencia con los endpoints existentes.

---

## Testing

Estado actual:

* `./gradlew clean test` finaliza correctamente.
* Todavia no hay tests reales de backend.
* La tarea de tests queda `NO-SOURCE`.

Cuando se agregue logica importante:

1. Priorizar tests de service.
2. Luego tests de controller o integracion.
3. Mantener cobertura razonable.

---

## Forma de Trabajo Obligatoria

Para cada tarea seguir este proceso:

1. Analizar el requerimiento.
2. Indicar archivos a modificar y archivos a crear.
3. Explicar brevemente la estrategia.
4. Implementar solo lo necesario.
5. Verificar que no se rompa funcionalidad existente.

---

## Regla Mas Importante

Modificar la menor cantidad posible de archivos para resolver cada tarea.

Siempre preferir cambios pequenos, seguros y consistentes con la arquitectura existente.
