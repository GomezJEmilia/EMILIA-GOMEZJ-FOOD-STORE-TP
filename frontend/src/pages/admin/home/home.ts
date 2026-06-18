import { obtenerCategorias } from "../../../services/categoria.service";
import { obtenerPedidos, type PedidoResponse } from "../../../services/pedido.service";
import { obtenerProductos } from "../../../services/producto.service";
import { obtenerUsuarios } from "../../../services/usuario.service";
import type { Product } from "../../../types/Product";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";

const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const adminStatus = document.getElementById("admin-status") as HTMLParagraphElement;

const setText = (id: string, value: string) => {
  const element = document.getElementById(id);

  if (element) {
    element.textContent = value;
  }
};

const formatCurrency = (value: number): string =>
  value.toLocaleString("es-AR", {
    style: "currency",
    currency: "ARS",
    maximumFractionDigits: 0,
  });

const getEstadoClass = (estado: PedidoResponse["estado"]): string =>
  `status-badge status-badge--${estado.toLowerCase()}`;

const renderPedidosRecientes = (pedidos: PedidoResponse[]) => {
  const container = document.getElementById("pedidos-recientes-lista");

  if (!container) return;

  if (pedidos.length === 0) {
    container.innerHTML = `<p class="admin-empty">No hay pedidos registrados</p>`;
    return;
  }

  container.innerHTML = pedidos
    .slice(0, 5)
    .map((pedido) => {
      const cliente = pedido.usuarioDto
        ? `${pedido.usuarioDto.nombre} ${pedido.usuarioDto.apellido}`
        : "Cliente no disponible";

      return `
        <div class="admin-list__item">
          <div>
            <strong>Pedido #${pedido.id}</strong>
            <span>${cliente}</span>
          </div>
          <div class="admin-list__meta">
            <span class="${getEstadoClass(pedido.estado)}">${pedido.estado}</span>
            <strong>${formatCurrency(pedido.total)}</strong>
          </div>
        </div>
      `;
    })
    .join("");
};

const renderStockBajo = (productos: Product[]) => {
  const container = document.getElementById("stock-bajo-lista");

  if (!container) return;

  const productosCriticos = productos
    .filter((producto) => producto.stock <= 5)
    .sort((a, b) => a.stock - b.stock);

  if (productosCriticos.length === 0) {
    container.innerHTML = `<p class="admin-empty">No hay productos con stock bajo</p>`;
    return;
  }

  container.innerHTML = productosCriticos
    .slice(0, 5)
    .map((producto) => `
      <div class="admin-list__item">
        <div>
          <strong>${producto.nombre}</strong>
          <span>${producto.categorias[0]?.nombre ?? "Sin categoría"}</span>
        </div>
        <div class="admin-list__meta">
          <span>Stock</span>
          <strong>${producto.stock}</strong>
        </div>
      </div>
    `)
    .join("");
};

const cargarDashboard = async () => {
  adminStatus.textContent = "Cargando métricas...";

  try {
    const [productos, categorias, pedidos, usuarios] = await Promise.all([
      obtenerProductos(),
      obtenerCategorias(),
      obtenerPedidos(),
      obtenerUsuarios(),
    ]);

    const pedidosPendientes = pedidos.filter(
      (pedido) => pedido.estado === "PENDIENTE"
    ).length;
    const pedidosConfirmados = pedidos.filter(
      (pedido) => pedido.estado === "CONFIRMADO"
    ).length;
    const ventasTotales = pedidos.reduce(
      (total, pedido) => total + pedido.total,
      0
    );
    const ticketPromedio = pedidos.length > 0
      ? ventasTotales / pedidos.length
      : 0;
    const clientes = usuarios.filter((usuario) => usuario.rol === "client").length;
    const productosConStock = productos.filter((producto) => producto.stock > 0).length;
    const productosStockCritico = productos.filter(
      (producto) => producto.stock <= 5
    ).length;
    const pedidosRecientes = [...pedidos].sort((a, b) => b.id - a.id);

    setText("metric-productos", productos.length.toString());
    setText(
      "metric-productos-detalle",
      `${productosConStock} con stock disponible`
    );
    setText("metric-categorias", categorias.length.toString());
    setText("metric-pedidos", pedidos.length.toString());
    setText("metric-pedidos-detalle", `${pedidosPendientes} pendientes`);
    setText("metric-ventas", formatCurrency(ventasTotales));
    setText("metric-ticket", `Ticket promedio ${formatCurrency(ticketPromedio)}`);
    setText("metric-clientes", clientes.toString());
    setText("metric-usuarios-detalle", `${usuarios.length} usuarios totales`);
    setText("metric-stock", productosStockCritico.toString());
    setText("metric-confirmados", `${pedidosConfirmados} confirmados`);
    setText("quick-pedidos", `${pedidosPendientes} pendientes`);
    setText("quick-stock", `${productosStockCritico} productos críticos`);

    renderPedidosRecientes(pedidosRecientes);
    renderStockBajo(productos);

    adminStatus.textContent = "Métricas actualizadas";
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar las métricas";

    adminStatus.textContent = message;
    setText("pedidos-recientes-lista", "");
    setText("stock-bajo-lista", "");
  }
};

const cargarUsuarioAdmin = (user: { nombre: string }) => {
  const userElement = document.getElementById("admin-user");

  if (userElement) {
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

  cargarUsuarioAdmin(user);
  cargarDashboard();
};

initPage();
