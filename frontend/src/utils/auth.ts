import type { IUser } from "../types/IUser";
import type { Rol } from "../types/Rol";
import { getUser, removeUser } from "./localStorage";
import { navigate } from "./navigate";

export const checkAuthUser = (
  redireccion1: string,
  redireccion2: string,
  rol: Rol
) => {

  const user = getUser();

  if (!user) {
    navigate(redireccion1);
    return;
  } else {

    const parseUser: IUser = JSON.parse(user);
    if (parseUser.rol !== rol) {
      navigate(redireccion2);
      return;
    }
  }
};

export const getCurrentUser = () => {
    const user = localStorage.getItem("userData");
  return user ? JSON.parse(user) : null;
};

export const logout = () => {
  removeUser();
  navigate("/src/pages/auth/login/login.html");
};
