const API_URL = "/api";

export type FormaPago = "EFECTIVO" | "TRANSFERENCIA" | "TARJETA";

export type EstadoPedido = "PENDIENTE" | "CONFIRMADO" | "CANCELADO" | "TERMINADO";

export interface CheckoutItem {
  productoId: number;
  cantidad: number;
}

export interface CheckoutRequest {
  usuarioId: number;
  formaPago: FormaPago;
  items: CheckoutItem[];
}

interface ErrorApi {
  message?: string;
}

export interface CheckoutResponse {
  id: number;
  fecha: string;
  total: number;
  estado: string;
  formaPago: FormaPago;
}

interface ProductoPedidoResponse {
  id: number;
  nombre: string;
  precio: number;
}

interface UsuarioPedidoResponse {
  id: number;
  nombre: string;
  apellido: string;
  email: string;
  celular: string;
  rol: string;
}

export interface DetallePedidoResponse {
  id: number;
  cantidad: number;
  productoDto: ProductoPedidoResponse | null;
  subtotal: number;
}

export interface PedidoResponse {
  id: number;
  fecha: string;
  total: number;
  estado: EstadoPedido;
  formaPago: FormaPago;
  usuarioDto?: UsuarioPedidoResponse | null;
  detallesDto: DetallePedidoResponse[];
}

export const crearCheckout = async (
  checkout: CheckoutRequest
): Promise<CheckoutResponse> => {
  const response = await fetch(`${API_URL}/pedidos/checkout`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(checkout),
  });

  if (!response.ok) {
    const error: ErrorApi = await response.json().catch(() => ({}));
    throw new Error(error.message ?? "No se pudo finalizar la compra");
  }

  return response.json();
};

export const obtenerPedidosPorUsuario = async (
  usuarioId: number
): Promise<PedidoResponse[]> => {
  const response = await fetch(`${API_URL}/pedidos/usuario/${usuarioId}`);

  if (!response.ok) {
    const error: ErrorApi = await response.json().catch(() => ({}));
    throw new Error(error.message ?? "No se pudieron obtener los pedidos");
  }

  return response.json();
};

export const obtenerPedidos = async (): Promise<PedidoResponse[]> => {
  const response = await fetch(`${API_URL}/pedidos`);

  if (!response.ok) {
    const error: ErrorApi = await response.json().catch(() => ({}));
    throw new Error(error.message ?? "No se pudieron obtener los pedidos");
  }

  return response.json();
};

export const actualizarEstadoPedido = async (
  id: number,
  estado: EstadoPedido
): Promise<PedidoResponse> => {
  const response = await fetch(`${API_URL}/pedidos/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ estado }),
  });

  if (!response.ok) {
    const error: ErrorApi = await response.json().catch(() => ({}));
    throw new Error(error.message ?? "No se pudo actualizar el estado");
  }

  return response.json();
};
