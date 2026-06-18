import type { ICategory } from "../types/ICategory";

const API_URL = "/api";

interface CategoriaApi {
  id: number;
  nombre: string;
  descripcion: string;
}

export interface CategoriaRequest {
  nombre: string;
  descripcion: string;
}

interface ErrorApi {
  message?: string;
}

const mapCategoria = (categoria: CategoriaApi): ICategory => ({
  id: categoria.id,
  eliminado: false,
  createdAt: "",
  nombre: categoria.nombre,
  descripcion: categoria.descripcion,
});

const obtenerMensajeError = async (
  response: Response,
  mensajeDefault: string
): Promise<string> => {
  const error: ErrorApi = await response.json().catch(() => ({}));
  return error.message ?? mensajeDefault;
};

export const obtenerCategorias = async (): Promise<ICategory[]> => {
  const response = await fetch(`${API_URL}/categorias`);

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudieron obtener las categorias")
    );
  }

  const categorias: CategoriaApi[] = await response.json();

  return categorias.map(mapCategoria);
};

export const crearCategoria = async (
  categoria: CategoriaRequest
): Promise<ICategory> => {
  const response = await fetch(`${API_URL}/categorias`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(categoria),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo crear la categoria")
    );
  }

  const categoriaApi: CategoriaApi = await response.json();

  return mapCategoria(categoriaApi);
};

export const actualizarCategoria = async (
  id: number,
  categoria: CategoriaRequest
): Promise<ICategory> => {
  const response = await fetch(`${API_URL}/categorias/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(categoria),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo actualizar la categoria")
    );
  }

  const categoriaApi: CategoriaApi = await response.json();

  return mapCategoria(categoriaApi);
};

export const eliminarCategoria = async (id: number): Promise<void> => {
  const response = await fetch(`${API_URL}/categorias/${id}`, {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo eliminar la categoria")
    );
  }
};
