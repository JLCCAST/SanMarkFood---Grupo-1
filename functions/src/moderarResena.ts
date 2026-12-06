import { FieldValue, getFirestore, type DocumentSnapshot } from "firebase-admin/firestore";
import { ErrorFuncion, funcionHttps, leerOpcion, leerTexto } from "./https.js";
import { motivoPrincipal } from "./moderacion.js";

const DECISIONES = ["mantener", "eliminar"] as const;

export const moderarResena = funcionHttps(async ({ uid, cuerpo }) => {
  const db = getFirestore();
  const administrador = await db.collection("usuarios").doc(uid).get();
  if (administrador.get("rol") !== "administrador") throw new ErrorFuncion("no_autorizado", 403);

  const restauranteId = leerTexto(cuerpo, "restauranteId", 128);
  const resenaId = leerTexto(cuerpo, "resenaId", 128);
  const decision = leerOpcion(cuerpo, "decision", DECISIONES);

  const localRef = db.collection("restaurantes").doc(restauranteId);
  const resenaRef = localRef.collection("resenas").doc(resenaId);
  const pedidoRef = db.collection("pedidos").doc(resenaId);

  await db.runTransaction(async (transaccion) => {
    const [local, resena, pedido] = await transaccion.getAll(localRef, resenaRef, pedidoRef);
    if (!resena.exists) throw new ErrorFuncion("resena_no_encontrada", 404);
    if (resena.get("moderacion.estado") !== "pendiente") throw new ErrorFuncion("ya_moderada", 409);

    const comentario = resena.get("comentario");
    transaccion.create(db.collection("moderaciones").doc(), {
      accion: decision === "mantener" ? "mantenida" : "eliminada",
      restauranteId,
      restauranteNombre: resena.get("moderacion.restauranteNombre") ?? local.get("nombre") ?? "",
      resenaId,
      comensalNombre: resena.get("comensalNombre") ?? "",
      estrellas: Number(resena.get("estrellas") ?? 0),
      ...(typeof comentario === "string" ? { comentario } : {}),
      motivo: motivoPrincipal(resena.get("moderacion.motivos")),
      reportes: Number(resena.get("moderacion.reportes") ?? 0),
      administradorUid: uid,
      administrador: administrador.get("nombre") ?? administrador.get("correo") ?? "",
      creadoEn: FieldValue.serverTimestamp(),
    });

    if (decision === "mantener") {
      transaccion.update(resenaRef, {
        "moderacion.estado": "mantenida",
        "moderacion.revisadaEn": FieldValue.serverTimestamp(),
      });
      return;
    }

    transaccion.delete(resenaRef);
    if (local.exists) {
      transaccion.update(localRef, { calificacion: calificacionSin(local, Number(resena.get("estrellas"))) });
    }
    if (pedido.exists) transaccion.update(pedidoRef, { resenaEliminada: true });
  });

  if (decision === "eliminar") await db.recursiveDelete(resenaRef.collection("reportes"));
  return { resenaId, decision };
});

function calificacionSin(local: DocumentSnapshot, estrellas: number): { promedio: number; total: number } {
  const total = Number(local.get("calificacion.total") ?? 0);
  const promedio = Number(local.get("calificacion.promedio") ?? 0);
  if (total <= 1) return { promedio: 0, total: 0 };
  return { promedio: (promedio * total - estrellas) / (total - 1), total: total - 1 };
}
