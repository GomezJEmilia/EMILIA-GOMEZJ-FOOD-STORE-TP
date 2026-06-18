import {
  actualizarUsuarioAdmin,
  crearUsuarioAdmin,
  eliminarUsuarioAdmin,
  obtenerUsuariosAdmin,
  type UsuarioAdminResponse,
  type UsuarioCreate,
  type UsuarioEditRequest,
} from "../../../services/usuario.service";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";

const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const form = document.getElementById("usuario-form") as HTMLFormElement;
const inputId = document.getElementById("usuario-id") as HTMLInputElement;
const inputNombre = document.getElementById("usuario-nombre") as HTMLInputElement;
const inputApellido = document.getElementById("usuario-apellido") as HTMLInputElement;
const inputEmail = document.getElementById("usuario-email") as HTMLInputElement;
const inputCelular = document.getElementById("usuario-celular") as HTMLInputElement;
const inputContrasenia = document.getElementById(
  "usuario-contrasenia"
) as HTMLInputElement;
const selectRol = document.getElementById("usuario-rol") as HTMLSelectElement;
const altaFields = document.getElementById("alta-fields") as HTMLDivElement;
const buttonCancel = document.getElementById("cancel-edit") as HTMLButtonElement;
const formTitle = document.getElementById("form-title") as HTMLHeadingElement;
const statusElement = document.getElementById("usuario-status") as HTMLParagraphElement;
const listaUsuarios = document.getElementById("usuarios-lista") as HTMLDivElement;

let usuarios: UsuarioAdminResponse[] = [];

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

const getRolLabel = (rol: UsuarioAdminResponse["rol"]): string =>
  rol === "ADMIN" ? "Admin" : "Usuario";

const getRolClass = (rol: UsuarioAdminResponse["rol"]): string =>
  rol === "ADMIN"
    ? "role-badge role-badge--admin"
    : "role-badge role-badge--usuario";

const actualizarResumen = () => {
  const admins = usuarios.filter((usuario) => usuario.rol === "ADMIN").length;
  const clientes = usuarios.filter((usuario) => usuario.rol === "USUARIO").length;

  const count = document.getElementById("usuarios-count");
  const clientesCount = document.getElementById("usuarios-clientes-count");
  const adminsCount = document.getElementById("usuarios-admins-count");

  if (count) {
    count.textContent = `${usuarios.length} usuarios`;
  }

  if (clientesCount) {
    clientesCount.textContent = clientes.toString();
  }

  if (adminsCount) {
    adminsCount.textContent = admins.toString();
  }
};

const resetForm = () => {
  inputId.value = "";
  form.reset();
  inputEmail.disabled = false;
  inputContrasenia.disabled = false;
  selectRol.disabled = false;
  altaFields.style.display = "block";
  formTitle.textContent = "Nuevo usuario";
  buttonCancel.style.display = "none";
};

const cargarUsuarioAdmin = () => {
  const user = getCurrentUser();
  const userElement = document.getElementById("admin-user");

  if (userElement && user) {
    userElement.textContent = user.nombre;
  }
};

const renderUsuarios = () => {
  actualizarResumen();

  if (usuarios.length === 0) {
    listaUsuarios.innerHTML = `<p class="admin-empty">No hay usuarios registrados</p>`;
    return;
  }

  listaUsuarios.innerHTML = `
    <table class="admin-table">
      <thead>
        <tr>
          <th>Nombre</th>
          <th>Email</th>
          <th>Celular</th>
          <th>Rol</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        ${usuarios
          .map((usuario) => `
            <tr>
              <td>${escapeHtml(`${usuario.nombre} ${usuario.apellido}`)}</td>
              <td>${escapeHtml(usuario.email)}</td>
              <td>${escapeHtml(usuario.celular)}</td>
              <td><span class="${getRolClass(usuario.rol)}">${getRolLabel(usuario.rol)}</span></td>
              <td>
                <div class="admin-row-actions">
                  <button
                    class="button button--secondary btn-editar"
                    type="button"
                    data-id="${usuario.id}"
                  >
                    Editar
                  </button>
                  <button
                    class="button button--secondary btn-eliminar-admin"
                    type="button"
                    data-id="${usuario.id}"
                  >
                    Eliminar
                  </button>
                </div>
              </td>
            </tr>
          `)
          .join("")}
      </tbody>
    </table>
  `;
};

const cargarUsuarios = async () => {
  setStatus("Cargando usuarios...");

  try {
    usuarios = await obtenerUsuariosAdmin();
    renderUsuarios();
    setStatus("Usuarios actualizados");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar los usuarios";

    usuarios = [];
    renderUsuarios();
    setStatus(message);
  }
};

const iniciarEdicion = (id: number) => {
  const usuario = usuarios.find((item) => item.id === id);

  if (!usuario) return;

  inputId.value = usuario.id.toString();
  inputNombre.value = usuario.nombre;
  inputApellido.value = usuario.apellido;
  inputEmail.value = usuario.email;
  inputCelular.value = usuario.celular;
  inputContrasenia.value = "";
  selectRol.value = usuario.rol;

  inputEmail.disabled = true;
  inputContrasenia.disabled = true;
  selectRol.disabled = true;
  altaFields.style.display = "none";
  formTitle.textContent = "Editar usuario";
  buttonCancel.style.display = "inline-block";
  inputNombre.focus();
};

const confirmarEliminacion = async (id: number) => {
  const usuario = usuarios.find((item) => item.id === id);
  const nombre = usuario
    ? `${usuario.nombre} ${usuario.apellido}`
    : "este usuario";

  if (!confirm(`¿Eliminar el usuario "${nombre}"?`)) {
    return;
  }

  try {
    await eliminarUsuarioAdmin(id);
    usuarios = usuarios.filter((item) => item.id !== id);
    renderUsuarios();
    resetForm();
    setStatus("Usuario eliminado correctamente");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo eliminar el usuario";

    setStatus(message);
  }
};

const obtenerDatosEdicion = (): UsuarioEditRequest | null => {
  const nombre = inputNombre.value.trim();
  const apellido = inputApellido.value.trim();
  const celular = inputCelular.value.trim();

  if (!nombre || !apellido || !celular) {
    setStatus("Nombre, apellido y celular son obligatorios");
    return null;
  }

  return { nombre, apellido, celular };
};

const obtenerDatosAlta = (): UsuarioCreate | null => {
  const datosBasicos = obtenerDatosEdicion();
  const email = inputEmail.value.trim();
  const contrasenia = inputContrasenia.value.trim();
  const rol = selectRol.value as UsuarioCreate["rol"];

  if (!datosBasicos) {
    return null;
  }

  if (!email || !contrasenia || !rol) {
    setStatus("Email, contraseña y rol son obligatorios");
    return null;
  }

  if (contrasenia.length < 6) {
    setStatus("La contraseña debe tener al menos 6 caracteres");
    return null;
  }

  return {
    ...datosBasicos,
    email,
    contrasenia,
    rol,
  };
};

const guardarUsuario = async (event: SubmitEvent) => {
  event.preventDefault();

  const id = Number(inputId.value);

  try {
    if (id) {
      const payload = obtenerDatosEdicion();

      if (!payload) return;

      await actualizarUsuarioAdmin(id, payload);
      setStatus("Usuario actualizado correctamente");
    } else {
      const payload = obtenerDatosAlta();

      if (!payload) return;

      await crearUsuarioAdmin(payload);
      setStatus("Usuario creado correctamente");
    }

    resetForm();
    await cargarUsuarios();
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo guardar el usuario";

    setStatus(message);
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

  form.addEventListener("submit", guardarUsuario);
  buttonCancel.addEventListener("click", resetForm);
  buttonCancel.style.display = "none";

  listaUsuarios.addEventListener("click", (event) => {
    const target = event.target as HTMLElement;
    const button = target.closest("button");

    if (!button) return;

    const id = Number(button.dataset.id);

    if (!id) return;

    if (button.classList.contains("btn-editar")) {
      iniciarEdicion(id);
    }

    if (button.classList.contains("btn-eliminar-admin")) {
      void confirmarEliminacion(id);
    }
  });

  cargarUsuarioAdmin();
  cargarUsuarios();
};

initPage();
