import type { IUser } from "../../../types/IUser";
import { navigate } from "../../../utils/navigate";
import { saveUser } from "../../../utils/localStorage";

const form = document.getElementById("form-login") as HTMLFormElement;
const inputEmail = document.getElementById("email") as HTMLInputElement;
const inputPassword = document.getElementById("password") as HTMLInputElement;

form.addEventListener("submit", (e) => {
  e.preventDefault();

  const email = inputEmail.value.trim();
  const password = inputPassword.value.trim();

  if (!email || !password) {
    alert("Completa todos los campos");
    return;
  }

  const users: IUser[] = JSON.parse(localStorage.getItem("users") ?? "[]");

  const user = users.find(
    u => u.email === email && u.password === password
  );

  if (!user) {
    alert("Email o contraseña incorrectos");
    return;
  }

  saveUser(user); 

  if (user.rol === "admin") {
    navigate("/src/pages/admin/home/home.html");
  } else {
    navigate("/src/pages/client/home/home.html");
  }
});