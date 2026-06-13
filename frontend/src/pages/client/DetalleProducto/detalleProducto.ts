import { PRODUCTS } from "../../../data/data";
import { addToCart } from "../../../utils/cart";

const params = new URLSearchParams(window.location.search);

const id = Number(params.get("id"));

const producto = PRODUCTS.find(p => p.id === id);

if (!producto) {
    alert("Producto no encontrado");
    window.location.href = "../home/home.html";
}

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

let cantidad = 1;

if (producto) {

    imagen.src = `/src/assets/${producto.imagen}`;
    imagen.alt = producto.nombre;

    nombre.textContent = producto.nombre;

    precio.textContent = `$${producto.precio}`;

    descripcion.textContent = producto.descripcion;

    disponible.textContent = producto.disponible
        ? `Disponible | Stock: ${producto.stock}`
        : "No disponible";
}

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

    for (let i = 0; i < cantidad; i++) {
        addToCart(producto);
    }

    alert("Producto agregado al carrito");

});