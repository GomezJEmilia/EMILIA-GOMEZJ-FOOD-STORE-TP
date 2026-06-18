# TASK: Agregar control de disponibilidad en Admin Productos

## Objetivo

Permitir que el administrador pueda crear y editar productos indicando explícitamente si están disponibles o no para la venta.

La task debe conectar el campo `disponible` del producto con el formulario del panel admin, usando cambios mínimos y sin alterar endpoints existentes.

---

## Contexto

El proyecto FoodStore ya tiene:

* Backend Java 21 + Spring Boot 3.4.12.
* Frontend Vite + TypeScript + HTML + CSS.
* CRUD admin de productos.
* Campo `disponible` en la entidad Producto.
* `ProductoDto` ya expone `disponible`.
* El checkout ya rechaza productos con `disponible = false`.
* El detalle de producto ya bloquea agregar al carrito si `disponible = false`.
* El frontend principal ya puede leer la disponibilidad real desde backend.

---

## Problema a resolver

Actualmente el backend respeta `producto.disponible`, pero el panel admin no parece exponer un control visible para editar ese campo.

Eso obliga a probar `disponible = false` desde Swagger/Postman, lo cual no es ideal para una entrega navegable.

La consigna espera que la gestión de productos permita marcar un producto como disponible/no disponible.

---

## Alcance principal

Revisar y ajustar la pantalla admin de productos.

Archivos probables:

* `frontend/src/pages/admin/productos/productos.ts`
* `frontend/src/pages/admin/productos/productos.html`, si existe
* `frontend/src/services/producto.service.ts`
* Tipos/interfaces de producto si están separados

Codex debe analizar la estructura real antes de modificar.

---

## Comportamiento esperado

### Crear producto

El formulario admin debe permitir indicar:

* producto disponible: sí/no

Si el admin no toca el campo, usar un valor seguro y predecible:

* preferencia: `disponible = true` para productos nuevos con stock mayor a 0;
* si stock es 0, debe quedar `disponible = false`.

---

### Editar producto

Al editar un producto existente:

* el formulario debe cargar el valor actual de `disponible`;
* si el producto está no disponible, el checkbox debe aparecer desmarcado;
* si el producto está disponible, el checkbox debe aparecer marcado;
* al guardar, debe enviarse el valor actualizado al backend.

---

### Regla con stock 0

Mantener la regla ya definida:

* si `stock <= 0`, el producto debe quedar como `disponible = false`.

No permitir que el frontend fuerce visualmente `disponible = true` con stock 0 si el backend lo va a corregir.

---

## Backend

Prioridad: no tocar backend.

Solo revisar si:

* `ProductoCreate` acepta `disponible`;
* `ProductoEdit` acepta `disponible`;
* `ProductoService` ya lo respeta.

Si el backend ya está preparado, no modificarlo.

Si falta soporte real para recibir `disponible` en create/edit, Codex debe informarlo primero y esperar confirmación antes de tocar backend.

---

## Fuera de alcance

No implementar en esta task:

* Cambios de endpoints.
* Cambios de rutas.
* Cambios de checkout.
* Cambios de carrito.
* Cambios de login.
* Cambios de roles.
* Cambios de CORS.
* Cambios de BCrypt.
* Cambios de auditoría Base.
* Cambios en códigos HTTP.
* Nuevas pantallas.
* Refactor grande de frontend.
* Cambios de diseño profundos.
* Tests nuevos grandes.

---

## Reglas de implementación

* Hacer cambios mínimos.
* Mantener el estilo actual de la pantalla admin.
* No migrar a React.
* No instalar dependencias.
* Reutilizar `producto.service.ts`.
* No dispersar llamadas `fetch`.
* No cambiar contratos existentes salvo agregar/enviar `disponible` si falta.
* Mantener la pantalla navegable.

---

## Verificación requerida

Si se modifica frontend, ejecutar:

```bash
cd frontend
npm run build
```

Si se modifica backend, ejecutar también:

```bash
cd backend
./gradlew clean test
```

Si se modifica backend, validar bootRun.

Pruebas manuales recomendadas:

1. Entrar como admin.
2. Crear producto con stock > 0 y marcarlo como no disponible.
3. Guardar.
4. Verificar en la tabla admin que aparece como no disponible.
5. Abrir el producto como cliente.
6. Confirmar que no permite agregarlo al carrito.
7. Editar el producto desde admin y marcarlo como disponible.
8. Confirmar que como cliente ahora sí permite comprarlo.
9. Editar stock a 0 y confirmar que queda no disponible.

---

## Criterios de aceptación

La task se considera completa cuando:

* El formulario admin de producto permite editar `disponible`.
* Al crear producto, se envía `disponible` al backend.
* Al editar producto, se conserva y envía `disponible`.
* La tabla o vista admin muestra correctamente si el producto está disponible o no, si ya existía esa columna.
* El frontend compila.
* No se cambiaron endpoints.
* No se rompió catálogo, detalle ni checkout.
* No se hizo refactor grande.
