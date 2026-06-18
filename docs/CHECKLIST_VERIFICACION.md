# Checklist de Verificacion Manual

Este checklist sirve para confirmar rapidamente que el proyecto sigue compilando y que los flujos principales continuan operativos.

---

## Backend

Desde la carpeta `backend`:

```bash
./gradlew clean test
```

Resultado esperado:

* Build exitoso.
* Actualmente puede indicar `NO-SOURCE` porque todavia no hay tests reales.

```bash
./gradlew bootRun
```

Resultado esperado:

* La aplicacion inicia en `http://localhost:8080`.
* Swagger queda disponible en `http://localhost:8080/swagger-ui/index.html`.
* Consola H2 disponible en `http://localhost:8080/h2-console`.

---

## Frontend

Desde la carpeta `frontend`:

```bash
npm install
npm run build
npm run dev
```

Resultado esperado:

* Las dependencias se instalan.
* El build de TypeScript + Vite finaliza sin errores.
* El servidor de desarrollo queda disponible en la URL que informe Vite.

---

## Flujos Manuales Minimos

1. Login admin.
2. Login usuario.
3. Registro usuario.
4. Ver catalogo.
5. Agregar producto al carrito.
6. Confirmar pedido.
7. Ver pedido en Mis Pedidos.
8. Admin crea o edita producto.
9. Admin cambia estado de pedido.

---

## Recordatorios

* El backend actual usa Spring Boot 3.4.12 y Java 21.
* El frontend usa Vite + TypeScript + HTML + CSS.
* El frontend no utiliza React.
* No cambiar endpoints existentes sin justificacion clara.
