import { crearCheckout, type FormaPago } from "../../../services/pedido.service";
import { getCurrentUser } from "../../../utils/auth";
import { clearCart, getCart } from "../../../utils/cart";
import { getProductImageSrc } from "../../../utils/productImages";

const COMPRA_EXITOSA_KEY = "foodstore_compra_exitosa";

const itemsContainer = document.getElementById("confirm-items") as HTMLDivElement;
const subtotalSpan = document.getElementById("confirm-subtotal") as HTMLSpanElement;
const totalSpan = document.getElementById("confirm-total") as HTMLSpanElement;
const statusText = document.getElementById("confirm-status") as HTMLParagraphElement;
const formaPagoSelect = document.getElementById("forma-pago") as HTMLSelectElement;
const confirmarButton = document.getElementById("btn-confirmar-compra") as HTMLButtonElement;

const formatCurrency = (value: number): string => `$${value}`;

const showStatus = (message: string): void => {
  statusText.textContent = message;
};

const renderResumen = (): void => {
  const cart = getCart();

  itemsContainer.innerHTML = "";

  if (cart.length === 0) {
    itemsContainer.innerHTML = `<p class="products__empty">Tu carrito está vacío. Volvé a la tienda para elegir productos.</p>`;
    subtotalSpan.textContent = "$0";
    totalSpan.textContent = "$0";
    confirmarButton.disabled = true;
    return;
  }

  let total = 0;

  cart.forEach((item) => {
    const subtotal = item.precio * item.cantidad;
    const imageSrc = getProductImageSrc(item.imagen);
    total += subtotal;

    const div = document.createElement("div");
    div.classList.add("cart__item");
    div.innerHTML = `
      <div class="cart__info">
        <img src="${imageSrc}" alt="${item.nombre}" />
        <div class="cart__text">
          <h4>${item.nombre}</h4>
          <p>${item.cantidad} x ${formatCurrency(item.precio)} c/u</p>
        </div>
      </div>
      <div class="cart__right">
        <p class="cart__price">${formatCurrency(subtotal)}</p>
      </div>
    `;

    itemsContainer.appendChild(div);
  });

  subtotalSpan.textContent = formatCurrency(total);
  totalSpan.textContent = formatCurrency(total);
};

confirmarButton?.addEventListener("click", async () => {
  const user = getCurrentUser();
  const cart = getCart();

  if (!user || !user.id) {
    showStatus("Debes iniciar sesión para confirmar la compra");
    return;
  }

  if (cart.length === 0) {
    showStatus("El carrito está vacío");
    confirmarButton.disabled = true;
    return;
  }

  confirmarButton.disabled = true;
  confirmarButton.textContent = "Confirmando...";
  showStatus("");

  try {
    const pedido = await crearCheckout({
      usuarioId: user.id,
      formaPago: formaPagoSelect.value as FormaPago,
      items: cart.map((item) => ({
        productoId: item.id,
        cantidad: item.cantidad,
      })),
    });

    sessionStorage.setItem(COMPRA_EXITOSA_KEY, JSON.stringify(pedido));
    clearCart();
    window.location.href = "../compraExitosa/compraExitosa.html";
  } catch (error) {
    const detalle = error instanceof Error ? error.message : "";
    const message = detalle
      ? `No pudimos finalizar la compra. Revisá la disponibilidad de los productos del carrito. ${detalle}`
      : "No pudimos finalizar la compra. Revisá la disponibilidad de los productos del carrito.";

    showStatus(message);
    confirmarButton.disabled = false;
    confirmarButton.textContent = "Confirmar compra";
  }
});

renderResumen();
