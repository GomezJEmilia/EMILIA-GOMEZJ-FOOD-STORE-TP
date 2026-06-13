import { decreaseQuantity, getCart, increaseQuantity, removeFromCart, clearCart } from "../../utils/cart";



const container = document.getElementById("cart-container") as HTMLDivElement;
const totalSpan = document.getElementById("cart-total") as HTMLSpanElement;

console.log(getCart())

const renderCart = () => {
  const cart = getCart();

  container.innerHTML = "";

  if (cart.length === 0) {
    container.innerHTML = `<p class="products__empty" >Tu carrito está vacío 🛒</p>`;

    document.getElementById("cart-subtotal")!.textContent = "$0";
    totalSpan.textContent = "$0";

    return;
  }


  let subtotal = 0;

  cart.forEach((item) => {
    const div = document.createElement("div");
    div.classList.add("cart__item");

    const itemSubtotal = item.precio * item.cantidad;
    subtotal += itemSubtotal;

    div.innerHTML = `
      <div class="cart__info">
        <img src="/src/assets/${item.imagen}" />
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
        <button class="btn-eliminar">🗑</button>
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

  const envio = 500;
  const total = subtotal + envio;

  document.getElementById("cart-subtotal")!.textContent = `$${subtotal}`;
  totalSpan.textContent = `$${total}`;
};

const btnVaciar = document.getElementById("btn-vaciar");

btnVaciar?.addEventListener("click", () => {
  clearCart();
  renderCart();
});

renderCart();