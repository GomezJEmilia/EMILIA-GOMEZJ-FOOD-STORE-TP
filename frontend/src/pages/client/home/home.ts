import { getCurrentUser, logout } from "../../../utils/auth";
import { addToCart, decreaseQuantity, getCartTotalQuantity, getCart, increaseQuantity } from "../../../utils/cart";
import { obtenerCategorias } from "../../../services/categoria.service";
import { obtenerProductos } from "../../../services/producto.service";
import type { ICategory } from "../../../types/ICategory";
import type { Product } from "../../../types/Product";
import { navigate } from "../../../utils/navigate";
import { getProductImageSrc } from "../../../utils/productImages";


const contenedorProductos = document.getElementById("contenedor-productos") as HTMLDivElement;
const listaCategorias = document.getElementById("lista-categorias") as HTMLUListElement;
const sidebar = document.querySelector(".sidebar") as HTMLElement;
const toggleCategorias = document.getElementById("toggle-categorias") as HTMLButtonElement;
const inputBusqueda = document.getElementById("buscador") as HTMLInputElement;
const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const formBusqueda = document.querySelector(".search") as HTMLFormElement;
const selectOrden = document.getElementById("orden-productos") as HTMLSelectElement;
const productosCount = document.getElementById("productos-count") as HTMLParagraphElement;

type OrdenCatalogo = "default" | "nombre-asc" | "nombre-desc" | "precio-asc" | "precio-desc";

let textoBusqueda: string = "";
let categoriaSeleccionada: number | null = null;
let ordenSeleccionado: OrdenCatalogo = "default";
let productos: Product[] = [];
let categorias: ICategory[] = [];


const cargarNav = () => {
  const user = getCurrentUser();
  const navList = document.querySelector(".nav__list");

  const userSpan = document.getElementById("nav-user");
  if (userSpan && user) {
    userSpan.textContent = user.nombre;
  }

  if (user?.rol === "admin" && navList && !document.getElementById("admin-return-link")) {
    const item = document.createElement("li");
    item.className = "nav__item";
    item.id = "admin-return-link";
    item.innerHTML = `<a class="nav__link" href="../../admin/home/home.html">Volver al panel admin</a>`;
    navList.appendChild(item);
  }

  const cartCount = document.getElementById("cart-count");
  if (cartCount) {
    cartCount.textContent = getCartTotalQuantity().toString();
  }
};

const getCantidadProducto = (id: number): number => {
  const cart = getCart();
  const item = cart.find(i => i.id === id);
  return item ? item.cantidad : 0;
};


const cargarProductos = () => {
  contenedorProductos.innerHTML = "";

  const productosFiltrados = productos
    .filter((p) => {
      const texto = textoBusqueda.toLowerCase();

      const coincideNombre = p.nombre.toLowerCase().includes(texto);

      const coincideCategoriaTexto = p.categorias.some(cat =>
        cat.nombre.toLowerCase().includes(texto)
      );

      const coincideCategoriaSeleccionada =
        categoriaSeleccionada === null ||
        p.categorias.some(cat => cat.id === categoriaSeleccionada);

      return (
        p.disponible &&
        (coincideNombre || coincideCategoriaTexto) &&
        coincideCategoriaSeleccionada
      );
    });

  const productosOrdenados = [...productosFiltrados].sort((a, b) => {
    if (ordenSeleccionado === "nombre-asc") {
      return a.nombre.localeCompare(b.nombre, "es");
    }

    if (ordenSeleccionado === "nombre-desc") {
      return b.nombre.localeCompare(a.nombre, "es");
    }

    if (ordenSeleccionado === "precio-asc") {
      return a.precio - b.precio;
    }

    if (ordenSeleccionado === "precio-desc") {
      return b.precio - a.precio;
    }

    return 0;
  });

  productosCount.textContent = `${productosOrdenados.length} productos encontrados`;

  if (productosFiltrados.length === 0) {
    contenedorProductos.innerHTML = `
      <div class="products__empty">
        <p>No se encontraron productos con los filtros actuales.</p>
        <p>Probá cambiar la búsqueda o limpiar los filtros.</p>
        <button id="btn-limpiar-filtros" class="button button--secondary" type="button">
          Limpiar filtros
        </button>
      </div>
    `;

    document
      .getElementById("btn-limpiar-filtros")
      ?.addEventListener("click", limpiarFiltros);

    return;
  }


    productosOrdenados.forEach((producto) => {

    const cantidad = getCantidadProducto(producto.id);
    const imageSrc = getProductImageSrc(producto.imagen);

    const card = document.createElement("div");
    card.classList.add("product-card");

    card.innerHTML = `
  <a href="/src/pages/client/DetalleProducto/detalleProducto.html?id=${producto.id}" class="product-card__link">
    <img src="${imageSrc}" alt="${producto.nombre}" />
    <span class="product-card__category">${producto.categorias[0]?.nombre ?? "Sin categoría"}</span>
    <h3>${producto.nombre}</h3>
    <p class="product-card__desc">${producto.descripcion}</p>
    <p class="product-card__price">$${producto.precio}</p>
  </a>

  <div class="product__actions">
    ${cantidad === 0
        ? `<button class="button button--primary btn-agregar">Agregar</button>`
        : `
          <button class="btn-restar">-</button>
          <span class="cantidad">${cantidad}</span>
          <button class="btn-sumar">+</button>
        `
      }
  </div>
`;
    const btnAgregar = card.querySelector(".btn-agregar") as HTMLButtonElement;
    const btnSumar = card.querySelector(".btn-sumar") as HTMLButtonElement;
    const btnRestar = card.querySelector(".btn-restar") as HTMLButtonElement;

    if (btnAgregar) {
      btnAgregar.addEventListener("click", () => {
        addToCart(producto);
        cargarNav();
        cargarProductos();
      });
    }

    if (btnSumar) {
      btnSumar.addEventListener("click", () => {
        increaseQuantity(producto.id);
        cargarNav();
        cargarProductos();
      });
    }

    if (btnRestar) {
      btnRestar.addEventListener("click", () => {
        decreaseQuantity(producto.id);
        cargarNav();
        cargarProductos();
      });
    }

    contenedorProductos.appendChild(card);
  });
};

const obtenerCategoriasDesdeProductos = (): ICategory[] => {
  return productos
    .flatMap(producto => producto.categorias)
    .filter((categoria, index, categorias) =>
      categorias.findIndex(c => c.id === categoria.id) === index
    );
};

const obtenerCategoriasUnicas = (categorias: ICategory[]): ICategory[] => {
  return categorias.filter((categoria, index, categorias) =>
    categorias.findIndex(c => c.id === categoria.id) === index
  );
};

const cargarCategorias = () => {
  listaCategorias.innerHTML = "";

  const categoriasFiltro = categorias.length > 0
    ? obtenerCategoriasUnicas(categorias)
    : obtenerCategoriasDesdeProductos();

  const liTodos = document.createElement("li");
  liTodos.textContent = "Todas";
  liTodos.classList.add("sidebar__item");
  liTodos.classList.toggle(
    "sidebar__item--active",
    categoriaSeleccionada === null
  );



  liTodos.addEventListener("click", () => {
    categoriaSeleccionada = null;
    cargarCategorias();
    cargarProductos();
  });

  listaCategorias.appendChild(liTodos);

  categoriasFiltro.forEach((categoria) => {
    const li = document.createElement("li");

    li.textContent = categoria.nombre;
    li.classList.add("sidebar__item");

    li.classList.toggle(
      "sidebar__item--active",
      categoria.id === categoriaSeleccionada
    );

    li.addEventListener("click", () => {
      categoriaSeleccionada = categoria.id;
      cargarCategorias();
      cargarProductos();
    });

    listaCategorias.appendChild(li);
  });
};

const limpiarFiltros = () => {
  textoBusqueda = "";
  categoriaSeleccionada = null;
  ordenSeleccionado = "default";
  inputBusqueda.value = "";
  selectOrden.value = "default";
  cargarCategorias();
  cargarProductos();
};

const configurarToggleCategorias = () => {
  if (!sidebar || !toggleCategorias) return;

  toggleCategorias.addEventListener("click", () => {
    const isOpen = sidebar.classList.toggle("sidebar--open");
    toggleCategorias.textContent = isOpen
      ? "Ocultar categorías"
      : "Mostrar categorías";
    toggleCategorias.setAttribute("aria-expanded", String(isOpen));
  });
};



const cargarCatalogo = async () => {
  contenedorProductos.innerHTML = `
    <div class="products__empty">
      <p>Cargando productos...</p>
    </div>
  `;

  try {
    const [productosApi, categoriasApi] = await Promise.all([
      obtenerProductos(),
      obtenerCategorias(),
    ]);

    productos = productosApi;
    categorias = obtenerCategoriasUnicas(categoriasApi);
    cargarCategorias();
    cargarProductos();
  } catch {
    try {
      productos = await obtenerProductos();
      categorias = [];
      cargarCategorias();
      cargarProductos();
    } catch {
      productos = [];
      categorias = [];
      cargarCategorias();
      contenedorProductos.innerHTML = `
        <div class="products__empty">
          <p>No pudimos cargar los productos. Intentá nuevamente más tarde.</p>
        </div>
      `;
    }
  }
};

const initPage = () => {
  const user = getCurrentUser();

  if (!user) {
    navigate("/src/pages/auth/login/login.html");
    return;
  }

  if (user.rol !== "client" && user.rol !== "admin") {
    navigate("/src/pages/auth/login/login.html");
    return;
  }

  inputBusqueda.addEventListener("input", () => {
    textoBusqueda = inputBusqueda.value;
    cargarProductos();
  });

  formBusqueda.addEventListener("submit", (e) => {
    e.preventDefault();
    textoBusqueda = inputBusqueda.value;
    cargarProductos();
  });

  selectOrden.addEventListener("change", () => {
    ordenSeleccionado = selectOrden.value as OrdenCatalogo;
    cargarProductos();
  });

  buttonLogout?.addEventListener("click", () => { logout(); });
  configurarToggleCategorias();

  cargarNav();
  cargarCatalogo();
};

initPage();
