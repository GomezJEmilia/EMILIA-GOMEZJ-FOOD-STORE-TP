import { obtenerCategorias } from "../../../services/categoria.service";
import {
  actualizarProducto,
  crearProducto,
  eliminarProducto,
  obtenerProductos,
  type ProductoRequest,
} from "../../../services/producto.service";
import type { ICategory } from "../../../types/ICategory";
import type { Product } from "../../../types/Product";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";
import { getProductImageSrc } from "../../../utils/productImages";

const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const form = document.getElementById("producto-form") as HTMLFormElement;
const inputId = document.getElementById("producto-id") as HTMLInputElement;
const inputNombre = document.getElementById("producto-nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById(
  "producto-descripcion"
) as HTMLTextAreaElement;
const inputPrecio = document.getElementById("producto-precio") as HTMLInputElement;
const inputStock = document.getElementById("producto-stock") as HTMLInputElement;
const inputDisponible = document.getElementById("producto-disponible") as HTMLInputElement;
const inputImagen = document.getElementById("producto-imagen") as HTMLInputElement;
const selectCategoria = document.getElementById(
  "producto-categoria"
) as HTMLSelectElement;
const buttonCancel = document.getElementById("cancel-edit") as HTMLButtonElement;
const formTitle = document.getElementById("form-title") as HTMLHeadingElement;
const statusElement = document.getElementById("producto-status") as HTMLParagraphElement;
const listaProductos = document.getElementById("productos-lista") as HTMLDivElement;

let productos: Product[] = [];
let categorias: ICategory[] = [];

const setStatus = (message: string) => {
  statusElement.textContent = message;
};

const escapeHtml = (value: string): string =>
  value
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");

const formatCurrency = (value: number): string =>
  value.toLocaleString("es-AR", {
    style: "currency",
    currency: "ARS",
    maximumFractionDigits: 0,
  });

const getImageSrc = (imagen: string): string => {
  if (!imagen) {
    return "";
  }

  if (imagen.startsWith("http") || imagen.startsWith("/")) {
    return imagen;
  }

  return getProductImageSrc(imagen);
};

const getStockClass = (stock: number): string => {
  if (stock === 0) {
    return "stock-badge stock-badge--empty";
  }

  if (stock <= 5) {
    return "stock-badge stock-badge--low";
  }

  return "stock-badge stock-badge--ok";
};

const sincronizarDisponibilidadConStock = () => {
  const stock = Number(inputStock.value);
  const estabaDeshabilitado = inputDisponible.disabled;

  if (Number.isFinite(stock) && stock <= 0) {
    inputDisponible.checked = false;
    inputDisponible.disabled = true;
    return;
  }

  inputDisponible.disabled = false;

  if (estabaDeshabilitado) {
    inputDisponible.checked = true;
  }
};

const actualizarResumen = () => {
  const conStock = productos.filter((producto) => producto.stock > 0).length;
  const sinStock = productos.filter((producto) => producto.stock === 0).length;

  const count = document.getElementById("productos-count");
  const stockCount = document.getElementById("productos-stock-count");
  const sinStockCount = document.getElementById("productos-sin-stock-count");

  if (count) {
    count.textContent = `${productos.length} productos`;
  }

  if (stockCount) {
    stockCount.textContent = conStock.toString();
  }

  if (sinStockCount) {
    sinStockCount.textContent = sinStock.toString();
  }
};

const resetForm = () => {
  inputId.value = "";
  form.reset();
  inputDisponible.checked = true;
  inputDisponible.disabled = false;
  formTitle.textContent = "Nuevo producto";
  buttonCancel.style.display = "none";
};

const cargarUsuarioAdmin = () => {
  const user = getCurrentUser();
  const userElement = document.getElementById("admin-user");

  if (userElement && user) {
    userElement.textContent = user.nombre;
  }
};

const renderCategorias = () => {
  selectCategoria.innerHTML = `
    <option value="">Seleccioná una categoría</option>
    ${categorias
      .map((categoria) => `
        <option value="${categoria.id}">${escapeHtml(categoria.nombre)}</option>
      `)
      .join("")}
  `;
};

const renderProductos = () => {
  actualizarResumen();

  if (productos.length === 0) {
    listaProductos.innerHTML = `<p class="admin-empty">No hay productos registrados</p>`;
    return;
  }

  listaProductos.innerHTML = `
    <table class="admin-table">
      <thead>
        <tr>
          <th>Imagen</th>
          <th>Producto</th>
          <th>Categoría</th>
          <th>Precio</th>
          <th>Stock</th>
          <th>Disponible</th>
          <th>Descripción</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        ${productos
          .map((producto) => {
            const categoria = producto.categorias[0];
            const imageSrc = getImageSrc(producto.imagen);
            const descripcion = producto.descripcion.length > 85
              ? `${producto.descripcion.slice(0, 85)}...`
              : producto.descripcion;

            return `
              <tr>
                <td>
                  ${imageSrc
                    ? `<img class="admin-product-image" src="${escapeHtml(imageSrc)}" alt="${escapeHtml(producto.nombre)}">`
                    : `<span class="admin-empty">Sin imagen</span>`}
                </td>
                <td>${escapeHtml(producto.nombre)}</td>
                <td>${escapeHtml(categoria?.nombre ?? "Sin categoría")}</td>
                <td>${formatCurrency(producto.precio)}</td>
                <td><span class="${getStockClass(producto.stock)}">${producto.stock}</span></td>
                <td>
                  <span class="${producto.disponible ? "stock-badge stock-badge--ok" : "stock-badge stock-badge--empty"}">
                    ${producto.disponible ? "Disponible" : "No disponible"}
                  </span>
                </td>
                <td>${escapeHtml(descripcion)}</td>
                <td>
                  <div class="admin-row-actions">
                    <button
                      class="button button--secondary btn-editar"
                      type="button"
                      data-id="${producto.id}"
                    >
                      Editar
                    </button>
                    <button
                      class="button button--secondary btn-eliminar-admin"
                      type="button"
                      data-id="${producto.id}"
                    >
                      Eliminar
                    </button>
                  </div>
                </td>
              </tr>
            `;
          })
          .join("")}
      </tbody>
    </table>
  `;
};

const cargarDatos = async () => {
  setStatus("Cargando productos...");

  try {
    const [productosApi, categoriasApi] = await Promise.all([
      obtenerProductos(),
      obtenerCategorias(),
    ]);

    productos = productosApi;
    categorias = categoriasApi;

    renderCategorias();
    renderProductos();
    setStatus("Productos actualizados");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar los productos";

    productos = [];
    categorias = [];
    renderCategorias();
    renderProductos();
    setStatus(message);
  }
};

const iniciarEdicion = (id: number) => {
  const producto = productos.find((item) => item.id === id);

  if (!producto) return;

  inputId.value = producto.id.toString();
  inputNombre.value = producto.nombre;
  inputDescripcion.value = producto.descripcion;
  inputPrecio.value = producto.precio.toString();
  inputStock.value = producto.stock.toString();
  inputDisponible.checked = producto.disponible;
  sincronizarDisponibilidadConStock();
  inputImagen.value = producto.imagen;
  selectCategoria.value = producto.categorias[0]?.id.toString() ?? "";
  formTitle.textContent = "Editar producto";
  buttonCancel.style.display = "inline-block";
  inputNombre.focus();
};

const confirmarEliminacion = async (id: number) => {
  const producto = productos.find((item) => item.id === id);
  const nombre = producto?.nombre ?? "este producto";

  if (!confirm(`¿Eliminar el producto "${nombre}"?`)) {
    return;
  }

  try {
    await eliminarProducto(id);
    productos = productos.filter((item) => item.id !== id);
    renderProductos();
    resetForm();
    setStatus("Producto eliminado correctamente");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo eliminar el producto";

    setStatus(message);
  }
};

const obtenerPayload = (): ProductoRequest | null => {
  const nombre = inputNombre.value.trim();
  const descripcion = inputDescripcion.value.trim();
  const precio = Number(inputPrecio.value);
  const stock = Number(inputStock.value);
  const disponible = stock <= 0 ? false : inputDisponible.checked;
  const imagen = inputImagen.value.trim();
  const categoriaId = Number(selectCategoria.value);

  if (!nombre || !descripcion || !imagen || !categoriaId) {
    setStatus("Nombre, descripción, imagen y categoría son obligatorios");
    return null;
  }

  if (!Number.isFinite(precio) || precio <= 0) {
    setStatus("El precio debe ser mayor a cero");
    return null;
  }

  if (!Number.isInteger(stock) || stock < 0) {
    setStatus("El stock no puede ser negativo");
    return null;
  }

  return {
    nombre,
    descripcion,
    precio,
    stock,
    imagen,
    disponible,
    categoriaId,
  };
};

const guardarProducto = async (event: SubmitEvent) => {
  event.preventDefault();

  const payload = obtenerPayload();

  if (!payload) return;

  try {
    const id = Number(inputId.value);

    if (id) {
      await actualizarProducto(id, payload);
      setStatus("Producto actualizado correctamente");
    } else {
      await crearProducto(payload);
      setStatus("Producto creado correctamente");
    }

    resetForm();
    await cargarDatos();
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo guardar el producto";

    setStatus(message);
  }
};

const initPage = () => {
  checkAuthUser(
    "/src/pages/auth/login/login.html",
    "/src/pages/client/home/home.html",
    "admin"
  );

  const user = getCurrentUser();

  if (!user || user.rol !== "admin") {
    return;
  }

  buttonLogout?.addEventListener("click", () => {
    logout();
  });

  form.addEventListener("submit", guardarProducto);
  inputStock.addEventListener("input", sincronizarDisponibilidadConStock);
  buttonCancel.addEventListener("click", resetForm);
  buttonCancel.style.display = "none";

  listaProductos.addEventListener("click", (event) => {
    const target = event.target as HTMLElement;
    const button = target.closest("button");

    if (!button) return;

    const id = Number(button.dataset.id);

    if (!id) return;

    if (button.classList.contains("btn-editar")) {
      iniciarEdicion(id);
    }

    if (button.classList.contains("btn-eliminar-admin")) {
      void confirmarEliminacion(id);
    }
  });

  cargarUsuarioAdmin();
  cargarDatos();
};

initPage();
