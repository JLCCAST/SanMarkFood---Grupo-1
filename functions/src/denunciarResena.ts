import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { ErrorFuncion, funcionHttps, leerOpcion, leerTexto } from "./https.js";
import { MOTIVOS_DE_REPORTE } from "./moderacion.js";

export const denunciarResena = funcionHttps(async ({ uid, cuerpo }) => {
  const db = getFirestore();
  const restauranteId = leerTexto(cuerpo, "restauranteId", 128);
  const resenaId = leerTexto(cuerpo, "resenaId", 128);
  const motivo = leerOpcion(cuerpo, "motivo", MOTIVOS_DE_REPORTE);

  const usuario = await db.collection("usuarios").doc(uid).get();
  if (usuario.get("rol") !== "comensal") throw new ErrorFuncion("no_autorizado", 403);

  const localRef = db.collection("restaurantes").doc(restauranteId);
  const resenaRef = localRef.collection("resenas").doc(resenaId);
  const reporteRef = resenaRef.collection("reportes").doc(uid);

  await db.runTransaction(async (transaccion) => {
    const [local, resena, reporte] = await transaccion.getAll(localRef, resenaRef, reporteRef);
    if (local.get("estado") !== "aprobado" || !resena.exists) throw new ErrorFuncion("resena_no_encontrada", 404);
    if (resena.get("comensalUid") === uid) throw new ErrorFuncion("no_puede_denunciar_propia", 403);
    if (reporte.exists) throw new ErrorFuncion("ya_denunciada", 409);

    transaccion.set(reporteRef, { motivo, creadoEn: FieldValue.serverTimestamp() });
    transaccion.update(resenaRef, {
      "moderacion.estado": "pendiente",
      "moderacion.reportes": FieldValue.increment(1),
      [`moderacion.motivos.${motivo}`]: FieldValue.increment(1),
      "moderacion.restauranteNombre": local.get("nombre") ?? "",
      "moderacion.ultimoReporteEn": FieldValue.serverTimestamp(),
    });
  });

  return { resenaId, denunciada: true };
});
