import type { CheckoutResponse } from "../../../services/pedido.service";

const COMPRA_EXITOSA_KEY = "foodstore_compra_exitosa";

const detalleContainer = document.getElementById("compra-detalle") as HTMLDivElement;

const formatCurrency = (value: number): string => `$${value}`;

const formatDate = (fecha: string): string => {
  if (!fecha) {
    return "";
  }

  const date = new Date(`${fecha}T00:00:00`);
  return Number.isNaN(date.getTime())
    ? fecha
    : date.toLocaleDateString("es-AR");
};

const getPedido = (): CheckoutResponse | null => {
  const rawPedido = sessionStorage.getItem(COMPRA_EXITOSA_KEY);

  if (!rawPedido) {
    return null;
  }

  try {
    return JSON.parse(rawPedido) as CheckoutResponse;
  } catch {
    return null;
  }
};

const renderDetalle = (): void => {
  const pedido = getPedido();

  if (!pedido) {
    detalleContainer.innerHTML = `
      <div class="success-detail__empty">
        <h4>No hay una compra reciente para mostrar</h4>
        <p>Podés revisar tus pedidos o volver a la tienda.</p>
      </div>
    `;
    return;
  }

  detalleContainer.innerHTML = `
    ${pedido.id ? `
      <div class="success-detail__item success-detail__item--featured">
        <span>Número de pedido</span>
        <strong>#${pedido.id}</strong>
      </div>
    ` : ""}
    <div class="success-detail__item">
      <span>Total</span>
      <strong>${formatCurrency(pedido.total)}</strong>
    </div>
    <div class="success-detail__item">
      <span>Fecha</span>
      <strong>${formatDate(pedido.fecha)}</strong>
    </div>
    <div class="success-detail__item">
      <span>Forma de pago</span>
      <strong>${pedido.formaPago}</strong>
    </div>
  `;
};

renderDetalle();
