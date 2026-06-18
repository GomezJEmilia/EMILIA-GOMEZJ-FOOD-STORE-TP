import { loginUsuario } from "../../../services/usuario.service";
import { navigate } from "../../../utils/navigate";
import { saveUser } from "../../../utils/localStorage";

const form = document.getElementById("form-login") as HTMLFormElement;
const inputEmail = document.getElementById("email") as HTMLInputElement;
const inputPassword = document.getElementById("password") as HTMLInputElement;

form.addEventListener("submit", async (e) => {
  e.preventDefault();

  const email = inputEmail.value.trim();
  const password = inputPassword.value.trim();

  if (!email || !password) {
    alert("Completa todos los campos");
    return;
  }

  try {
    const user = await loginUsuario({
      email,
      contrasenia: password,
    });

    saveUser(user);

    if (user.rol === "admin") {
      navigate("/src/pages/admin/home/home.html");
    } else {
      navigate("/src/pages/client/home/home.html");
    }
  } catch (error) {
    const message = error instanceof Error
      ? error.message
      : "Email o contrasena incorrectos";

    alert(message);
  }
});
