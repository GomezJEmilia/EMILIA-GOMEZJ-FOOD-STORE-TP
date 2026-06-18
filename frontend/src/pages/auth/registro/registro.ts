import { registrarUsuario } from "../../../services/usuario.service";

const form = document.getElementById("form-registro") as HTMLFormElement;

const obtenerNombreYApellido = (nombreCompleto: string) => {
  const partes = nombreCompleto.split(" ").filter(Boolean);
  const nombre = partes[0] ?? "";
  const apellido = partes.slice(1).join(" ") || "Sin apellido";

  return { nombre, apellido };
};

form.addEventListener("submit", async (e) => {
  e.preventDefault();

  const nombre = (document.getElementById("nombre") as HTMLInputElement).value.trim();
  const email = (document.getElementById("email") as HTMLInputElement).value.trim();
  const password = (document.getElementById("password") as HTMLInputElement).value.trim();

  if (!nombre || !email || !password) {
    alert("Todos los campos son obligatorios");
    return;
  }

  if (password.length < 6) {
    alert("La contrasena debe tener minimo 6 caracteres");
    return;
  }

  const nombreUsuario = obtenerNombreYApellido(nombre);

  try {
    await registrarUsuario({
      nombre: nombreUsuario.nombre,
      apellido: nombreUsuario.apellido,
      email,
      celular: "Sin especificar",
      contrasenia: password,
      rol: "USUARIO",
    });

    alert("Usuario registrado con exito");

    window.location.href = "../login/login.html";
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "No se pudo registrar el usuario";

    alert(message);
  }
});
