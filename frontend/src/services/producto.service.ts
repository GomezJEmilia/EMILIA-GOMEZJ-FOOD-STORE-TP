import type { ICategory } from "../types/ICategory";
import type { Product } from "../types/Product";

const API_URL = "/api";

interface CategoriaApi {
  id: number;
  nombre: string;
  descripcion: string;
}

interface ProductoApi {
  id: number;
  nombre: string;
  precio: number;
  descripcion: string | null;
  stock: number;
  imagen: string | null;
  disponible?: boolean;
  categoriaDto: CategoriaApi | null;
}

export interface ProductoRequest {
  nombre: string;
  precio: number;
  descripcion: string;
  stock: number;
  imagen: string;
  disponible: boolean;
  categoriaId: number;
}

interface ErrorApi {
  message?: string;
}

const mapCategoria = (categoria: CategoriaApi): ICategory => ({
  id: categoria.id,
  eliminado: false,
  createdAt: "",
  nombre: categoria.nombre,
  descripcion: categoria.descripcion ?? "",
});

const mapProducto = (producto: ProductoApi): Product => ({
  id: producto.id,
  eliminado: false,
  createdAt: "",
  nombre: producto.nombre,
  precio: producto.precio,
  descripcion: producto.descripcion ?? "",
  stock: producto.stock,
  imagen: producto.imagen ?? "",
  disponible: producto.disponible ?? producto.stock > 0,
  categorias: producto.categoriaDto ? [mapCategoria(producto.categoriaDto)] : [],
});

const obtenerMensajeError = async (
  response: Response,
  mensajeDefault: string
): Promise<string> => {
  const error: ErrorApi = await response.json().catch(() => ({}));
  return error.message ?? mensajeDefault;
};

export const obtenerProductos = async (): Promise<Product[]> => {
  const response = await fetch(`${API_URL}/productos`);

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudieron obtener los productos")
    );
  }

  const productos: ProductoApi[] = await response.json();

  return productos.map(mapProducto);
};

export const obtenerProductoPorId = async (id: number): Promise<Product> => {
  const response = await fetch(`${API_URL}/productos/${id}`);

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo obtener el producto")
    );
  }

  const producto: ProductoApi = await response.json();

  return mapProducto(producto);
};

export const crearProducto = async (
  producto: ProductoRequest
): Promise<Product> => {
  const response = await fetch(`${API_URL}/productos`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(producto),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo crear el producto")
    );
  }

  const productoApi: ProductoApi = await response.json();

  return mapProducto(productoApi);
};

export const actualizarProducto = async (
  id: number,
  producto: ProductoRequest
): Promise<Product> => {
  const response = await fetch(`${API_URL}/productos/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(producto),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo actualizar el producto")
    );
  }

  const productoApi: ProductoApi = await response.json();

  return mapProducto(productoApi);
};

export const eliminarProducto = async (id: number): Promise<void> => {
  const response = await fetch(`${API_URL}/productos/${id}`, {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo eliminar el producto")
    );
  }
};
