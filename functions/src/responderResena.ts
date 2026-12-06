import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { ErrorFuncion, funcionHttps, leerTexto } from "./https.js";

const MAX_RESPUESTA = 500;

export const responderResena = funcionHttps(async ({ uid, cuerpo }) => {
  const pedidoId = leerTexto(cuerpo, "pedidoId", 128);
  const respuesta = leerTexto(cuerpo, "respuesta", MAX_RESPUESTA);

  const db = getFirestore();
  const localRef = db.collection("restaurantes").doc(uid);
  const resenaRef = localRef.collection("resenas").doc(pedidoId);

  await db.runTransaction(async (transaccion) => {
    const local = await transaccion.get(localRef);
    if (!local.exists) throw new ErrorFuncion("no_autorizado", 403);
    const resena = await transaccion.get(resenaRef);
    if (!resena.exists) throw new ErrorFuncion("resena_no_encontrada", 404);

    transaccion.update(resenaRef, { respuesta, respondidoEn: FieldValue.serverTimestamp() });
  });

  return { pedidoId };
});
