import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";
import { addToCart, decreaseQuantity, getCart, increaseQuantity } from "../../../utils/cart";
import { PRODUCTS, getCategories } from "../../../data/data";


const contenedorProductos = document.getElementById("contenedor-productos") as HTMLDivElement;
const listaCategorias = document.getElementById("lista-categorias") as HTMLUListElement;
const inputBusqueda = document.getElementById("buscador") as HTMLInputElement;
const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const formBusqueda = document.querySelector(".search") as HTMLFormElement;
let textoBusqueda: string = "";
let categoriaSeleccionada: number | null = null;


const cargarNav = () => {
  const user = getCurrentUser();

  const userSpan = document.getElementById("nav-user");
  if (userSpan && user) {
    userSpan.textContent = user.nombre;
  }

  const cartCount = document.getElementById("cart-count");
  if (cartCount) {
    const total = getCart().reduce((acc, item) => acc + item.cantidad, 0);
    cartCount.textContent = total.toString();
  }
};

const getCantidadProducto = (id: number): number => {
  const cart = getCart();
  const item = cart.find(i => i.id === id);
  return item ? item.cantidad : 0;
};


const cargarProductos = () => {
  contenedorProductos.innerHTML = "";

  const productosFiltrados = PRODUCTS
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
    })
  if (productosFiltrados.length === 0) {
    contenedorProductos.innerHTML = `
      <div class="products__empty">
        <p>No se encontraron productos</p>
      </div>
    `;
    return;
  }


    productosFiltrados.forEach((producto) => {

    const cantidad = getCantidadProducto(producto.id);

    const card = document.createElement("div");
    card.classList.add("product-card");

    card.innerHTML = `
  <a href="/src/pages/client/DetalleProducto/detalleProducto.html?id=${producto.id}" class="product-card__link">
    <img src="/src/assets/${producto.imagen}" />
    <span class="product-card__category">${producto.categorias[0].nombre}</span>
    <h3>${producto.nombre}</h3>
    <p class="product-card__desc">${producto.descripcion}</p>
    <p class="product-card__price">$${producto.precio}</p>
  </a>

  <div class="product__actions">
    ${cantidad === 0
        ? `<button class="button button--primary btn-agregar">AGREGAR</button>`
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

const cargarCategorias = () => {
  listaCategorias.innerHTML = "";

  const categorias = getCategories();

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

  categorias.forEach((categoria) => {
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



const initPage = () => {
  console.log("inicio de pagina");

  checkAuthUser(
    "/src/pages/auth/login/login.html",
    "/src/pages/admin/home/home.html",
    "client"
  );

  inputBusqueda.addEventListener("input", () => {
    textoBusqueda = inputBusqueda.value;
    cargarProductos();
  });

  formBusqueda.addEventListener("submit", (e) => {
    e.preventDefault();
    textoBusqueda = inputBusqueda.value;
    cargarProductos();
  });

  buttonLogout?.addEventListener("click", () => { logout(); });

  cargarNav();
  cargarCategorias();
  cargarProductos();
};

initPage();
