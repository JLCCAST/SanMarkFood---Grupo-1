import { initializeApp } from "firebase-admin/app";

initializeApp();

export { revisarLocal } from "./revisarLocal.js";
export { crearPedido } from "./crearPedido.js";
export { actualizarPedido } from "./actualizarPedido.js";
export { reservas } from "./reservas.js";
export { resenas } from "./resenas.js";
export { vencimientos } from "./vencimientos.js";
export { analizarResena } from "./analizarResena.js";
export { resumenResenas } from "./resumenResenas.js";
export { datosIniciales } from "./datosIniciales.js";
export { eliminarCuenta } from "./eliminarCuenta.js";
export { rankingPlatos } from "./rankingPlatos.js";
export { listarResenas } from "./listarResenas.js";
export { responderResena } from "./responderResena.js";
export { denunciarResena } from "./denunciarResena.js";
export { moderarResena } from "./moderarResena.js";
