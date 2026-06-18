import { obtenerPedidosPorUsuario, type PedidoResponse } from "../../../services/pedido.service";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";
import { getCartTotalQuantity } from "../../../utils/cart";

const pedidosContainer = document.getElementById("pedidos-container") as HTMLDivElement;
const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const pedidoModal = document.getElementById("pedido-modal") as HTMLDivElement;
const pedidoModalContent = document.getElementById("pedido-modal-content") as HTMLDivElement;
const pedidoModalClose = document.getElementById("pedido-modal-close") as HTMLButtonElement;

let pedidosActuales: PedidoResponse[] = [];

const ESTADO_LABELS: Record<PedidoResponse["estado"], string> = {
  PENDIENTE: "Pendiente",
  CONFIRMADO: "Confirmado",
  CANCELADO: "Cancelado",
  TERMINADO: "Entregado",
};

const ESTADO_MESSAGES: Record<PedidoResponse["estado"], string> = {
  PENDIENTE: "Tu pedido está pendiente de confirmación.",
  CONFIRMADO: "Tu pedido fue confirmado y está siendo preparado.",
  TERMINADO: "Tu pedido fue entregado correctamente.",
  CANCELADO: "Tu pedido fue cancelado.",
};

const getEstadoClass = (estado: PedidoResponse["estado"]): string =>
  `status-badge status-badge--${estado.toLowerCase()}`;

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

const formatDateTime = (value: string): { fecha: string; hora?: string } => {
  const hasTime = /[T\s]\d{2}:\d{2}/.test(value);
  const normalizedValue = value.includes("T")
    ? value
    : value.includes(" ")
      ? value.replace(" ", "T")
      : `${value}T00:00:00`;

  const date = new Date(normalizedValue);

  if (Number.isNaN(date.getTime())) {
    return { fecha: value };
  }

  return {
    fecha: date.toLocaleDateString("es-AR"),
    hora: hasTime
      ? date.toLocaleTimeString("es-AR", {
        hour: "2-digit",
        minute: "2-digit",
      })
      : undefined,
  };
};

const formatDateSummary = (value: string): string => {
  const { fecha, hora } = formatDateTime(value);

  return hora ? `${fecha} · ${hora}` : fecha;
};

const cargarNav = () => {
  const user = getCurrentUser();

  const userSpan = document.getElementById("nav-user");
  if (userSpan && user) {
    userSpan.textContent = user.nombre;
  }

  const cartCount = document.getElementById("cart-count");
  if (cartCount) {
    cartCount.textContent = getCartTotalQuantity().toString();
  }
};

const renderResumenProductos = (pedido: PedidoResponse): string => {
  if (pedido.detallesDto.length === 0) {
    return `<p class="order-card__empty">Sin productos disponibles</p>`;
  }

  const productosVisibles = pedido.detallesDto.slice(0, 3);
  const productosRestantes = pedido.detallesDto.length - productosVisibles.length;

  const productosHtml = productosVisibles
    .map((detalle) => `
      <div class="order-line">
        <span>${escapeHtml(detalle.productoDto?.nombre ?? "Producto no disponible")}</span>
        <strong>${detalle.cantidad} u.</strong>
      </div>
    `)
    .join("");

  const restantesHtml = productosRestantes > 0
    ? `<p class="order-card__more">+${productosRestantes} productos</p>`
    : "";

  return `${productosHtml}${restantesHtml}`;
};

const renderDetalleProductos = (pedido: PedidoResponse): string => {
  if (pedido.detallesDto.length === 0) {
    return `<p class="products__empty">Este pedido no tiene productos asociados.</p>`;
  }

  return pedido.detallesDto
    .map((detalle) => {
      const precioUnitario = detalle.productoDto?.precio;
      const precioTexto = typeof precioUnitario === "number"
        ? formatCurrency(precioUnitario)
        : "No disponible";

      return `
        <div class="order-modal__item">
          <div>
            <strong>${escapeHtml(detalle.productoDto?.nombre ?? "Producto no disponible")}</strong>
            <span>Cantidad: ${detalle.cantidad}</span>
          </div>
          <div>
            <span>Precio unitario: ${precioTexto}</span>
            <strong>Subtotal: ${formatCurrency(detalle.subtotal)}</strong>
          </div>
        </div>
      `;
    })
    .join("");
};

const renderModalDetalle = (pedido: PedidoResponse): void => {
  const { fecha, hora } = formatDateTime(pedido.fecha);
  const subtotal = pedido.detallesDto.reduce(
    (total, detalle) => total + detalle.subtotal,
    0
  );

  pedidoModalContent.innerHTML = `
    <div class="order-modal__header">
      <div>
        <p class="success-eyebrow">Detalle del pedido</p>
        <h2 id="pedido-modal-title">Pedido #${pedido.id}</h2>
      </div>
      <span class="${getEstadoClass(pedido.estado)}">${ESTADO_LABELS[pedido.estado]}</span>
    </div>

    <p class="order-state-message order-state-message--${pedido.estado.toLowerCase()}">
      ${ESTADO_MESSAGES[pedido.estado]}
    </p>

    <div class="order-modal__meta">
      <div>
        <span>Número de pedido</span>
        <strong>#${pedido.id}</strong>
      </div>
      <div>
        <span>Fecha</span>
        <strong>${fecha}</strong>
      </div>
      ${hora ? `
        <div>
          <span>Hora</span>
          <strong>${hora}</strong>
        </div>
      ` : ""}
      <div>
        <span>Forma de pago</span>
        <strong>${pedido.formaPago}</strong>
      </div>
    </div>

    <section class="order-modal__section">
      <h3>Productos</h3>
      <div class="order-modal__items">
        ${renderDetalleProductos(pedido)}
      </div>
    </section>

    <div class="order-modal__totals">
      <div>
        <span>Subtotal</span>
        <strong>${formatCurrency(subtotal)}</strong>
      </div>
      <div class="order-modal__total">
        <span>Total</span>
        <strong>${formatCurrency(pedido.total)}</strong>
      </div>
    </div>
  `;
};

const abrirModal = (pedido: PedidoResponse): void => {
  renderModalDetalle(pedido);
  pedidoModal.hidden = false;
  document.body.classList.add("modal-open");
  pedidoModalClose.focus();
};

const cerrarModal = (): void => {
  pedidoModal.hidden = true;
  document.body.classList.remove("modal-open");
};

const renderPedidos = (pedidos: PedidoResponse[]) => {
  pedidosContainer.innerHTML = "";
  pedidosActuales = pedidos;

  if (pedidos.length === 0) {
    pedidosContainer.innerHTML = `
      <div class="orders-empty">
        <div class="orders-empty__icon" aria-hidden="true">&#128722;</div>
        <h3>Todavía no realizaste pedidos</h3>
        <p>Cuando finalices una compra, vas a poder consultar el estado y el detalle completo desde acá.</p>
        <a class="button button--primary" href="../home/home.html">Volver al catálogo</a>
      </div>
    `;
    return;
  }

  pedidos.forEach((pedido) => {
    const div = document.createElement("div");
    div.classList.add("cart__item", "order-card", "order-card--clickable");
    div.dataset.id = pedido.id.toString();
    div.tabIndex = 0;
    div.setAttribute("role", "button");
    div.setAttribute("aria-label", `Ver detalle del pedido ${pedido.id}`);

    div.innerHTML = `
      <div class="order-card__header">
        <h4>Pedido #${pedido.id}</h4>
        <span class="${getEstadoClass(pedido.estado)}">${ESTADO_LABELS[pedido.estado]}</span>
      </div>
      <div class="order-card__meta">
        <span>Fecha: ${formatDateSummary(pedido.fecha)}</span>
        <strong>${formatCurrency(pedido.total)}</strong>
      </div>
      <div class="order-card__details">
        ${renderResumenProductos(pedido)}
      </div>
      <div class="order-card__total">
        <span>Ver detalle completo</span>
        <strong class="cart__price">Abrir</strong>
      </div>
    `;

    pedidosContainer.appendChild(div);
  });
};

const cargarPedidos = async () => {
  const user = getCurrentUser();

  if (!user || !user.id) {
    pedidosContainer.innerHTML = `
      <p class="products__empty">Debes iniciar sesión para ver tus pedidos</p>
    `;
    return;
  }

  pedidosContainer.innerHTML = `
    <p class="products__empty">Cargando pedidos...</p>
  `;

  try {
    const pedidos = await obtenerPedidosPorUsuario(user.id);
    renderPedidos(pedidos);
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar los pedidos";

    pedidosContainer.innerHTML = `
      <p class="products__empty">${message}</p>
    `;
  }
};

const initPage = () => {
  checkAuthUser(
    "/src/pages/auth/login/login.html",
    "/src/pages/admin/home/home.html",
    "client"
  );

  buttonLogout?.addEventListener("click", () => { logout(); });

  pedidosContainer.addEventListener("click", (event) => {
    const card = (event.target as HTMLElement).closest<HTMLElement>(".order-card[data-id]");
    const id = Number(card?.dataset.id);
    const pedido = pedidosActuales.find((item) => item.id === id);

    if (pedido) {
      abrirModal(pedido);
    }
  });

  pedidosContainer.addEventListener("keydown", (event) => {
    if (event.key !== "Enter" && event.key !== " ") return;

    const card = (event.target as HTMLElement).closest<HTMLElement>(".order-card[data-id]");
    const id = Number(card?.dataset.id);
    const pedido = pedidosActuales.find((item) => item.id === id);

    if (pedido) {
      event.preventDefault();
      abrirModal(pedido);
    }
  });

  pedidoModalClose.addEventListener("click", cerrarModal);

  pedidoModal.addEventListener("click", (event) => {
    const target = event.target as HTMLElement;

    if (target.hasAttribute("data-close-modal")) {
      cerrarModal();
    }
  });

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !pedidoModal.hidden) {
      cerrarModal();
    }
  });

  cargarNav();
  cargarPedidos();
};

initPage();
