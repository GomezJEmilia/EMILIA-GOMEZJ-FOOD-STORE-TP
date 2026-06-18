import { obtenerProductoPorId } from "../../../services/producto.service";
import type { Product } from "../../../types/Product";
import { getCurrentUser } from "../../../utils/auth";
import { addToCart, getCartTotalQuantity } from "../../../utils/cart";
import { getProductImageSrc } from "../../../utils/productImages";

const params = new URLSearchParams(window.location.search);

const id = Number(params.get("id"));

const imagen =
    document.getElementById("producto-imagen") as HTMLImageElement;

const nombre =
    document.getElementById("producto-nombre") as HTMLHeadingElement;

const precio =
    document.getElementById("producto-precio") as HTMLParagraphElement;

const descripcion =
    document.getElementById("producto-descripcion") as HTMLParagraphElement;

const disponible =
    document.getElementById("producto-disponible") as HTMLSpanElement;

const cantidadSpan =
    document.getElementById("cantidad") as HTMLSpanElement;

const btnSumar =
    document.getElementById("btn-sumar") as HTMLButtonElement;

const btnRestar =
    document.getElementById("btn-restar") as HTMLButtonElement;

const btnAgregar =
    document.getElementById("btn-agregar") as HTMLButtonElement;

const detalleStatus =
    document.getElementById("detalle-status") as HTMLParagraphElement;

let cantidad = 1;
let producto: Product | null = null;

type FeedbackType = "success" | "error" | "warning" | "neutral";

const updateCartBadge = () => {
    const cartCount = document.getElementById("cart-count");

    if (cartCount) {
        cartCount.textContent = getCartTotalQuantity().toString();
    }
};

const renderAdminReturnLink = () => {
    const user = getCurrentUser();
    const navList = document.querySelector(".nav__list");

    if (user?.rol !== "admin" || !navList || document.getElementById("admin-return-link")) {
        return;
    }

    const item = document.createElement("li");
    item.id = "admin-return-link";
    item.innerHTML = `<a class="nav__link" href="../../admin/home/home.html">Volver al panel admin</a>`;
    navList.appendChild(item);
};

const setStatus = (message: string, type: FeedbackType = "neutral") => {
    detalleStatus.textContent = message;
    detalleStatus.className = `admin-status feedback feedback--${type}`;
};

const renderProducto = (producto: Product) => {
    const disponibleParaVenta = producto.disponible && producto.stock > 0;

    imagen.src = getProductImageSrc(producto.imagen);
    imagen.alt = producto.nombre;

    nombre.textContent = producto.nombre;

    precio.textContent = `$${producto.precio}`;

    descripcion.textContent = producto.descripcion;

    disponible.textContent = disponibleParaVenta
        ? `Disponible | Stock: ${producto.stock}`
        : "No disponible";
    disponible.classList.toggle("detalle__stock--unavailable", !disponibleParaVenta);

    btnAgregar.disabled = !disponibleParaVenta;
    btnAgregar.textContent = disponibleParaVenta
        ? "Agregar al carrito"
        : "No disponible";
    btnSumar.disabled = !disponibleParaVenta;
    btnRestar.disabled = !disponibleParaVenta;
};

const cargarProducto = async () => {
    if (!id) {
        setStatus("Producto no encontrado. Redirigiendo al catálogo...", "error");
        window.location.href = "../home/home.html";
        return;
    }

    try {
        producto = await obtenerProductoPorId(id);
        renderProducto(producto);
    } catch {
        setStatus("No pudimos cargar el producto. Redirigiendo al catálogo...", "error");
        window.location.href = "../home/home.html";
    }
};

btnSumar.addEventListener("click", () => {

    if (!producto) return;

    if (cantidad < producto.stock) {
        cantidad++;
        cantidadSpan.textContent = cantidad.toString();
    }

});

btnRestar.addEventListener("click", () => {

    if (cantidad > 1) {
        cantidad--;
        cantidadSpan.textContent = cantidad.toString();
    }

});

btnAgregar.addEventListener("click", () => {

    if (!producto) return;

    if (!producto.disponible || producto.stock <= 0) {
        setStatus("Este producto no está disponible para la venta", "warning");
        return;
    }

    for (let i = 0; i < cantidad; i++) {
        addToCart(producto);
    }

    updateCartBadge();
    setStatus("Producto agregado al carrito", "success");

});

updateCartBadge();
renderAdminReturnLink();
cargarProducto();
