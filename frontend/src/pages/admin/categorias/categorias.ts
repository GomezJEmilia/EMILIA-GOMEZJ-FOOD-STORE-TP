import {
  actualizarCategoria,
  crearCategoria,
  eliminarCategoria,
  obtenerCategorias,
} from "../../../services/categoria.service";
import type { ICategory } from "../../../types/ICategory";
import { checkAuthUser, getCurrentUser, logout } from "../../../utils/auth";

const buttonLogout = document.getElementById("logoutButton") as HTMLButtonElement;
const form = document.getElementById("categoria-form") as HTMLFormElement;
const inputId = document.getElementById("categoria-id") as HTMLInputElement;
const inputNombre = document.getElementById("categoria-nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById(
  "categoria-descripcion"
) as HTMLTextAreaElement;
const buttonCancel = document.getElementById("cancel-edit") as HTMLButtonElement;
const formTitle = document.getElementById("form-title") as HTMLHeadingElement;
const statusElement = document.getElementById("categoria-status") as HTMLParagraphElement;
const listaCategorias = document.getElementById("categorias-lista") as HTMLDivElement;

let categorias: ICategory[] = [];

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

const actualizarContador = () => {
  const counter = document.getElementById("categorias-count");

  if (counter) {
    counter.textContent = `${categorias.length} categorías`;
  }
};

const resetForm = () => {
  inputId.value = "";
  form.reset();
  formTitle.textContent = "Nueva categoría";
  buttonCancel.style.display = "none";
};

const cargarUsuarioAdmin = () => {
  const user = getCurrentUser();
  const userElement = document.getElementById("admin-user");

  if (userElement && user) {
    userElement.textContent = user.nombre;
  }
};

const renderCategorias = () => {
  actualizarContador();

  if (categorias.length === 0) {
    listaCategorias.innerHTML = `<p class="admin-empty">No hay categorías registradas</p>`;
    return;
  }

  listaCategorias.innerHTML = `
    <table class="admin-table">
      <thead>
        <tr>
          <th>Nombre</th>
          <th>Descripción</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        ${categorias
          .map((categoria) => `
            <tr>
              <td>${escapeHtml(categoria.nombre)}</td>
              <td>${escapeHtml(categoria.descripcion)}</td>
              <td>
                <div class="admin-row-actions">
                  <button
                    class="button button--secondary btn-editar"
                    type="button"
                    data-id="${categoria.id}"
                  >
                    Editar
                  </button>
                  <button
                    class="button button--secondary btn-eliminar-admin"
                    type="button"
                    data-id="${categoria.id}"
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

const cargarCategorias = async () => {
  setStatus("Cargando categorías...");

  try {
    categorias = await obtenerCategorias();
    renderCategorias();
    setStatus("Categorías actualizadas");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudieron cargar las categorías";

    categorias = [];
    renderCategorias();
    setStatus(message);
  }
};

const iniciarEdicion = (id: number) => {
  const categoria = categorias.find((item) => item.id === id);

  if (!categoria) return;

  inputId.value = categoria.id.toString();
  inputNombre.value = categoria.nombre;
  inputDescripcion.value = categoria.descripcion;
  formTitle.textContent = "Editar categoría";
  buttonCancel.style.display = "inline-block";
  inputNombre.focus();
};

const confirmarEliminacion = async (id: number) => {
  const categoria = categorias.find((item) => item.id === id);
  const nombre = categoria?.nombre ?? "esta categoría";

  if (!confirm(`¿Eliminar la categoría "${nombre}"?`)) {
    return;
  }

  try {
    await eliminarCategoria(id);
    categorias = categorias.filter((item) => item.id !== id);
    renderCategorias();
    resetForm();
    setStatus("Categoría eliminada correctamente");
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo eliminar la categoría";

    setStatus(message);
  }
};

const guardarCategoria = async (event: SubmitEvent) => {
  event.preventDefault();

  const nombre = inputNombre.value.trim();
  const descripcion = inputDescripcion.value.trim();

  if (!nombre || !descripcion) {
    setStatus("Nombre y descripción son obligatorios");
    return;
  }

  try {
    const id = Number(inputId.value);

    if (id) {
      await actualizarCategoria(id, { nombre, descripcion });
      setStatus("Categoría actualizada correctamente");
    } else {
      await crearCategoria({ nombre, descripcion });
      setStatus("Categoría creada correctamente");
    }

    resetForm();
    await cargarCategorias();
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo guardar la categoría";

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

  form.addEventListener("submit", guardarCategoria);
  buttonCancel.addEventListener("click", resetForm);
  buttonCancel.style.display = "none";

  listaCategorias.addEventListener("click", (event) => {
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
  cargarCategorias();
};

initPage();
