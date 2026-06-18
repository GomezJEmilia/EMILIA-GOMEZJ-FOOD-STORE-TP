import type { Product } from "../types/Product";
import type { CartItem } from "../types/cart";
import { getCurrentUser } from "./auth";

const getCartKey = (): string => {
  const user = getCurrentUser();

 if (!user || !user.id) {
    return "cart_guest";
  }

  return `cart_${user.id}`;
};

export const getCart = (): CartItem[] => {
  const key = getCartKey();
  const cart = localStorage.getItem(key);
  return cart ? JSON.parse(cart) : [];
}; 

export const getCartTotalQuantity = (): number =>
  getCart().reduce((total, item) => total + item.cantidad, 0);

export const saveCart = (cart: CartItem[]): void => {
  const key = getCartKey();
  localStorage.setItem(key, JSON.stringify(cart));
};

export const addToCart = (producto: Product): void => {
  const cart = getCart();

  const existing = cart.find((item) => item.id === producto.id);

  if (existing) {
    existing.cantidad += 1;
  } else {
    cart.push({
      id: producto.id,
      nombre: producto.nombre,
      imagen: producto.imagen,
      precio: producto.precio,
      cantidad: 1,
    });
  }

  saveCart(cart);
};

export const increaseQuantity = (id: number): void => {
  const cart = getCart();

  const item = cart.find(i => i.id === id);
  if (item) item.cantidad += 1;

  saveCart(cart);
};

export const decreaseQuantity = (id: number): void => {
  const cart = getCart();

  const item = cart.find(i => i.id === id);

  if (item) {
    item.cantidad -= 1;

    if (item.cantidad <= 0) {
      const updated = cart.filter(i => i.id !== id);
      saveCart(updated);
      return;
    }
  }

  saveCart(cart);
};

export const removeFromCart = (id: number): void => {
  const cart = getCart().filter(item => item.id !== id);
  saveCart(cart);
};

export const clearCart = (): void => {
  saveCart([]);
};
