import type { IUser } from "../types/IUser";

const API_URL = "/api";

type RolBackend = "ADMIN" | "USUARIO";

export interface UsuarioCreate {
  nombre: string;
  apellido: string;
  email: string;
  celular: string;
  contrasenia: string;
  rol: RolBackend;
}

export interface UsuarioAdminResponse {
  id: number;
  nombre: string;
  apellido: string;
  email: string;
  celular: string;
  rol: RolBackend;
}

export interface UsuarioEditRequest {
  nombre: string;
  apellido: string;
  celular: string;
}

interface ErrorApi {
  message?: string;
}

interface UsuarioLogin {
  email: string;
  contrasenia: string;
}

interface UsuarioDtoApi {
  id: number;
  nombre: string;
  apellido: string;
  email: string;
  celular: string;
  rol: RolBackend;
}

const obtenerMensajeError = async (
  response: Response,
  mensajeDefault: string
): Promise<string> => {
  const error: ErrorApi = await response.json().catch(() => ({}));
  return error.message ?? mensajeDefault;
};

const mapUsuario = (usuario: UsuarioDtoApi): IUser => ({
  id: usuario.id,
  nombre: usuario.nombre,
  email: usuario.email,
  password: "",
  rol: usuario.rol === "ADMIN" ? "admin" : "client",
});

const mapUsuarioAdmin = (usuario: UsuarioDtoApi): UsuarioAdminResponse => ({
  id: usuario.id,
  nombre: usuario.nombre,
  apellido: usuario.apellido,
  email: usuario.email,
  celular: usuario.celular,
  rol: usuario.rol,
});

export const registrarUsuario = async (usuario: UsuarioCreate): Promise<void> => {
  const response = await fetch(`${API_URL}/usuarios`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(usuario),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo registrar el usuario")
    );
  }
};

export const loginUsuario = async (usuario: UsuarioLogin): Promise<IUser> => {
  const response = await fetch(`${API_URL}/usuarios/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(usuario),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "Email o contrasena incorrectos")
    );
  }

  const usuarioApi: UsuarioDtoApi = await response.json();

  return mapUsuario(usuarioApi);
};

export const obtenerUsuarios = async (): Promise<IUser[]> => {
  const response = await fetch(`${API_URL}/usuarios`);

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudieron obtener los usuarios")
    );
  }

  const usuarios: UsuarioDtoApi[] = await response.json();

  return usuarios.map(mapUsuario);
};

export const obtenerUsuariosAdmin = async (): Promise<UsuarioAdminResponse[]> => {
  const response = await fetch(`${API_URL}/usuarios`);

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudieron obtener los usuarios")
    );
  }

  const usuarios: UsuarioDtoApi[] = await response.json();

  return usuarios.map(mapUsuarioAdmin);
};

export const crearUsuarioAdmin = async (
  usuario: UsuarioCreate
): Promise<UsuarioAdminResponse> => {
  const response = await fetch(`${API_URL}/usuarios`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(usuario),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo crear el usuario")
    );
  }

  const usuarioApi: UsuarioDtoApi = await response.json();

  return mapUsuarioAdmin(usuarioApi);
};

export const actualizarUsuarioAdmin = async (
  id: number,
  usuario: UsuarioEditRequest
): Promise<UsuarioAdminResponse> => {
  const response = await fetch(`${API_URL}/usuarios/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(usuario),
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo actualizar el usuario")
    );
  }

  const usuarioApi: UsuarioDtoApi = await response.json();

  return mapUsuarioAdmin(usuarioApi);
};

export const eliminarUsuarioAdmin = async (id: number): Promise<void> => {
  const response = await fetch(`${API_URL}/usuarios/${id}`, {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error(
      await obtenerMensajeError(response, "No se pudo eliminar el usuario")
    );
  }
};
