import {
  actualizarEstadoPedido,
  obtenerPedidos,
  type EstadoPedido,
  type PedidoResponse,
} from "../../../services/pedido.service";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";

type FiltroEstado = EstadoPedido | "TODOS";

const ESTADOS: EstadoPedido[] = [
  "PENDIENTE",
  "CONFIRMADO",
  "CANCELADO",
  "TERMINADO",
];

const ESTADO_LABELS: Record<FiltroEstado, string> = {
  TODOS: "Todos",
  PENDIENTE: "Pendiente",
  CONFIRMADO: "Confirmado",
  CANCELADO: "Cancelado",
  TERMINADO: "Entregado",
};

const getEstadoClass = (estado: EstadoPedido): string =>
  `status-badge status-badge--${estado.toLowerCase()}`;

const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const statusElement = document.getElementById("pedido-status") as HTMLParagraphElement;
const listaPedidos = document.getElementById("pedidos-lista") as HTMLDivElement;
const detallePanel = document.getElementById("pedido-detalle") as HTMLElement;
const detalleContenido = document.getElementById("detalle-contenido") as HTMLDivElement;
const detalleEstado = document.getElementById("detalle-estado") as HTMLSpanElement;

let pedidos: PedidoResponse[] = [];
let filtroEstado: FiltroEstado = "TODOS";
let pedidoSeleccionadoId: number | null = null;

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

const getCliente = (pedido: PedidoResponse): string => {
  if (!pedido.usuarioDto) {
    return "Cliente no disponible";
  }

  return `${pedido.usuarioDto.nombre} ${pedido.usuarioDto.apellido}`;
};

const getCantidadTotal = (pedido: PedidoResponse): number =>
  pedido.detallesDto.reduce((total, detalle) => total + detalle.cantidad, 0);

const ordenarPedidos = (pedidosBase: PedidoResponse[]): PedidoResponse[] =>
  [...pedidosBase].sort((a, b) => {
    const fechaA = new Date(a.fecha).getTime();
    const fechaB = new Date(b.fecha).getTime();

    if (fechaA === fechaB) {
      return b.id - a.id;
    }

    return fechaB - fechaA;
  });

const getPedidosFiltrados = (): PedidoResponse[] => {
  const pedidosOrdenados = ordenarPedidos(pedidos);

  if (filtroEstado === "TODOS") {
    return pedidosOrdenados;
  }

  return pedidosOrdenados.filter((pedido) => pedido.estado === filtroEstado);
};

const actualizarContador = (cantidad: number) => {
  const counter = document.getElementById("pedidos-count");

  if (counter) {
    counter.textContent = `${cantidad} pedidos`;
  }
};

const actualizarFiltroActivo = () => {
  document.querySelectorAll(".filtro-estado").forEach((button) => {
    const estado = (button as HTMLButtonElement).dataset.estado as FiltroEstado;
    button.classList.toggle("button--primary", estado === filtroEstado);
    button.classList.toggle("button--secondary", estado !== filtroEstado);
  });
};

const renderPedidos = () => {
  const pedidosFiltrados = getPedidosFiltrados();

  actualizarContador(pedidosFiltrados.length);
  actualizarFiltroActivo();

  if (pedidosFiltrados.length === 0) {
    listaPedidos.innerHTML = `<p class="admin-empty">No hay pedidos para este estado</p>`;
    return;
  }

  listaPedidos.innerHTML = `
    <table class="admin-table">
      <thead>
        <tr>
          <th>Pedido</th>
          <th>Cliente</th>
          <th>Fecha</th>
          <th>Estado</th>
          <th>Productos</th>
          <th>Total</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        ${pedidosFiltrados
          .map((pedido) => `
            <tr>
              <td>#${pedido.id}</td>
              <td>${escapeHtml(getCliente(pedido))}</td>
              <td>${pedido.fecha}</td>
              <td><span class="${getEstadoClass(pedido.estado)}">${ESTADO_LABELS[pedido.estado]}</span></td>
              <td>${getCantidadTotal(pedido)}</td>
              <td>${formatCurrency(pedido.total)}</td>
              <td>
                <button
                  class="button button--secondary btn-detalle"
                  type="button"
                  data-id="${pedido.id}"
                >
                  Ver detalle
                </button>
              </td>
            </tr>
          `)
          .join("")}
      </tbody>
    </table>
  `;
};

const renderDetalle = (pedido: PedidoResponse | null) => {
  if (!pedido) {
    detalleEstado.textContent = "Sin selección";
    detalleEstado.className = "admin-pill";
    detalleContenido.innerHTML = `
      <p class="admin-empty">Seleccioná un pedido para ver su detalle completo</p>
    `;
    return;
  }

  const usuario = pedido.usuarioDto;
  const detalleProductos = pedido.detallesDto
    .map((detalle) => `
      <tr>
        <td>${escapeHtml(detalle.productoDto?.nombre ?? "Producto no disponible")}</td>
        <td>${detalle.cantidad}</td>
        <td>${formatCurrency(detalle.subtotal)}</td>
      </tr>
    `)
    .join("");

  detalleEstado.textContent = ESTADO_LABELS[pedido.estado];
  detalleEstado.className = getEstadoClass(pedido.estado);

  detalleContenido.innerHTML = `
    <div class="admin-detail-grid">
      <div>
        <span class="admin-detail-label">Pedido</span>
        <strong>#${pedido.id}</strong>
      </div>
      <div>
        <span class="admin-detail-label">Cliente</span>
        <strong>${escapeHtml(getCliente(pedido))}</strong>
      </div>
      <div>
        <span class="admin-detail-label">Email</span>
        <strong>${escapeHtml(usuario?.email ?? "No disponible")}</strong>
      </div>
      <div>
        <span class="admin-detail-label">Celular</span>
        <strong>${escapeHtml(usuario?.celular ?? "No disponible")}</strong>
      </div>
      <div>
        <span class="admin-detail-label">Fecha</span>
        <strong>${pedido.fecha}</strong>
      </div>
      <div>
        <span class="admin-detail-label">Forma de pago</span>
        <strong>${pedido.formaPago}</strong>
      </div>
    </div>

    <div class="admin-status-editor">
      <label class="formulario__grupo" for="pedido-estado-select">
        <span class="formulario__label">Estado</span>
        <select id="pedido-estado-select" class="formulario__input">
          ${ESTADOS.map((estado) => `
            <option value="${estado}" ${estado === pedido.estado ? "selected" : ""}>
              ${ESTADO_LABELS[estado]}
            </option>
          `).join("")}
        </select>
      </label>
      <button id="guardar-estado" class="button button--primary" type="button">
        Guardar estado
      </button>
      <p id="estado-feedback" class="admin-status">Seleccioná el estado y guardá los cambios</p>
    </div>

    <div class="admin-table-wrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th>Producto</th>
            <th>Cantidad</th>
            <th>Subtotal</th>
          </tr>
        </thead>
        <tbody>
          ${detalleProductos || `
            <tr>
              <td colspan="3">Sin productos</td>
            </tr>
          `}
        </tbody>
      </table>
    </div>

    <div class="admin-total-row">
      <span>Total</span>
      <strong>${formatCurrency(pedido.total)}</strong>
    </div>
  `;

  const guardarEstado = document.getElementById("guardar-estado");
  guardarEstado?.addEventListener("click", () => {
    void guardarEstadoPedido(pedido.id);
  });
};

const cargarPedidos = async () => {
  setStatus("Cargando pedidos...");

  try {
    pedidos = await obtenerPedidos();
    renderPedidos();
    renderDetalle(
      pedidoSeleccionadoId
        ? pedidos.find((pedido) => pedido.id === pedidoSeleccionadoId) ?? null
        : null
    );
    setStatus("Pedidos actualizados");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar los pedidos";

    pedidos = [];
    renderPedidos();
    renderDetalle(null);
    setStatus(message);
  }
};

const seleccionarPedido = (id: number) => {
  pedidoSeleccionadoId = id;
  const pedido = pedidos.find((item) => item.id === id) ?? null;
  renderDetalle(pedido);

  if (pedido) {
    setStatus(`Detalle del pedido #${pedido.id} abierto`);
    detallePanel.scrollIntoView({ behavior: "smooth", block: "start" });
  }
};

const guardarEstadoPedido = async (id: number) => {
  const select = document.getElementById("pedido-estado-select") as HTMLSelectElement;
  const feedback = document.getElementById("estado-feedback") as HTMLParagraphElement;

  if (!select) return;

  const estado = select.value as EstadoPedido;

  try {
    if (feedback) {
      feedback.textContent = "Guardando estado...";
    }

    const pedidoActualizado = await actualizarEstadoPedido(id, estado);

    pedidos = pedidos.map((pedido) =>
      pedido.id === id ? pedidoActualizado : pedido
    );

    renderPedidos();
    renderDetalle(pedidoActualizado);
    setStatus("Estado actualizado correctamente");

    const feedbackActualizado = document.getElementById(
      "estado-feedback"
    ) as HTMLParagraphElement;

    if (feedbackActualizado) {
      feedbackActualizado.textContent = `Estado actualizado a ${ESTADO_LABELS[pedidoActualizado.estado]}`;
    }
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo actualizar el estado";

    setStatus(message);

    if (feedback) {
      feedback.textContent = message;
    }
  }
};

const cargarUsuarioAdmin = () => {
  const user = getCurrentUser();
  const userElement = document.getElementById("admin-user");

  if (userElement && user) {
    userElement.textContent = user.nombre;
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

  document.querySelectorAll(".filtro-estado").forEach((button) => {
    button.addEventListener("click", () => {
      filtroEstado = (button as HTMLButtonElement).dataset.estado as FiltroEstado;
      renderPedidos();
    });
  });

  listaPedidos.addEventListener("click", (event) => {
    const target = event.target as HTMLElement;
    const button = target.closest("button");

    if (!button || !button.classList.contains("btn-detalle")) return;

    const id = Number(button.dataset.id);

    if (id) {
      seleccionarPedido(id);
    }
  });

  cargarUsuarioAdmin();
  cargarPedidos();
};

initPage();
