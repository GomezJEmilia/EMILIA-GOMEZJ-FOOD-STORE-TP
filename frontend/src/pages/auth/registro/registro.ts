import type { IUser } from "../../../types/IUser";

const form = document.getElementById("form-registro") as HTMLFormElement;

form.addEventListener("submit", (e) => {
  e.preventDefault();

  const nombre = (document.getElementById("nombre") as HTMLInputElement).value.trim();
  const email = (document.getElementById("email") as HTMLInputElement).value.trim();
  const password = (document.getElementById("password") as HTMLInputElement).value.trim();

  if (!email || !password) {
    alert("Todos los campos son obligatorios");
    return;
  }

  const users: IUser[] = JSON.parse(localStorage.getItem("users") ?? "[]");

  const userExists = users.some(u => u.email === email);

  if (userExists) {
    alert("El usuario ya existe");
    return;
  }

  const newUser: IUser = {
  id: Date.now(),
  nombre,
  email,
  password,
  rol: email.includes("admin") ? "admin" : "client"
};

  users.push(newUser);

  localStorage.setItem("users", JSON.stringify(users));

  alert("Usuario registrado con éxito");

  window.location.href = "../login/login.html";
});