import { getCurrentUser } from "../../utils/auth";
import { decreaseQuantity, getCart, increaseQuantity, removeFromCart, clearCart } from "../../utils/cart";
import { getProductImageSrc } from "../../utils/productImages";



const container = document.getElementById("cart-container") as HTMLDivElement;
const totalSpan = document.getElementById("cart-total") as HTMLSpanElement;
const btnFinalizar = document.querySelector(".cart-summary .button--primary") as HTMLButtonElement;
const cartStatus = document.getElementById("cart-status") as HTMLParagraphElement;

const setStatus = (message: string): void => {
  cartStatus.textContent = message;
};

const renderCart = () => {
  const cart = getCart();

  container.innerHTML = "";

  if (cart.length === 0) {
    container.innerHTML = `<p class="products__empty">Tu carrito está vacío. Agregá productos desde la tienda para iniciar una compra.</p>`;

    document.getElementById("cart-subtotal")!.textContent = "$0";
    totalSpan.textContent = "$0";

    return;
  }


  let subtotal = 0;

  cart.forEach((item) => {
    const div = document.createElement("div");
    div.classList.add("cart__item");

    const itemSubtotal = item.precio * item.cantidad;
    const imageSrc = getProductImageSrc(item.imagen);
    subtotal += itemSubtotal;

    div.innerHTML = `
      <div class="cart__info">
        <img src="${imageSrc}" alt="${item.nombre}" />
        <div class="cart__text">
          <h4>${item.nombre}</h4>
          <p>$${item.precio} c/u</p>
        </div>
      </div>

      <div class="cart__controls">
        <button class="btn-restar">-</button>
        <span class="cantidad">${item.cantidad}</span>
        <button class="btn-sumar">+</button>
      </div>

      <div class="cart__right">
        <p class="cart__price">$${itemSubtotal}</p>
        <button class="btn-eliminar">Eliminar</button>
      </div>
    `;

    // eventos
    div.querySelector(".btn-sumar")?.addEventListener("click", () => {
      increaseQuantity(item.id);
      renderCart();
    });

    div.querySelector(".btn-restar")?.addEventListener("click", () => {
      decreaseQuantity(item.id);
      renderCart();
    });

    div.querySelector(".btn-eliminar")?.addEventListener("click", () => {
      removeFromCart(item.id);
      renderCart();
    });

    container.appendChild(div);
  });

  document.getElementById("cart-subtotal")!.textContent = `$${subtotal}`;
  totalSpan.textContent = `$${subtotal}`;
};

const btnVaciar = document.getElementById("btn-vaciar");

btnFinalizar?.addEventListener("click", async () => {
  const user = getCurrentUser();
  const cart = getCart();

  if (!user || !user.id) {
    setStatus("Debes iniciar sesión para finalizar la compra");
    return;
  }

  if (cart.length === 0) {
    setStatus("El carrito está vacío");
    return;
  }

  window.location.href = "../client/confirmarCompra/confirmarCompra.html";
});

btnVaciar?.addEventListener("click", () => {
  clearCart();
  renderCart();
});

renderCart();
