import { defineConfig } from "vite";
import { resolve } from "path";

export default defineConfig({
  server: {
    proxy: {
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ""),
      },
    },
  },
  build: {
    rollupOptions: {
      input: {
        //d:aplicaion/dist/
        index: resolve(__dirname, "index.html"),
        login: resolve(__dirname, "src/pages/auth/login/login.html"),
        registro: resolve(__dirname, "src/pages/auth/registro/registro.html"),
        adminHome: resolve(__dirname, "src/pages/admin/home/home.html"),
        adminPedidos: resolve(__dirname, "src/pages/admin/pedidos/pedidos.html"),
        adminProductos: resolve(__dirname, "src/pages/admin/productos/productos.html"),
        adminCategorias: resolve(__dirname, "src/pages/admin/categorias/categorias.html"),
        adminUsuarios: resolve(__dirname, "src/pages/admin/usuarios/usuarios.html"),
        clientHome: resolve(__dirname, "src/pages/client/home/home.html"),
        clientDetalleProducto: resolve(__dirname, "src/pages/client/DetalleProducto/detalleProducto.html"),
        clientMisPedidos: resolve(__dirname, "src/pages/client/misPedidos/misPedidos.html"),
        clientConfirmarCompra: resolve(__dirname, "src/pages/client/confirmarCompra/confirmarCompra.html"),
        clientCompraExitosa: resolve(__dirname, "src/pages/client/compraExitosa/compraExitosa.html"),
        clientCart: resolve(__dirname, "src/pages/cart/cart.html")
      },
    },
  },
  base: "./",
});
