import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { logger } from "firebase-functions";
import { ErrorFuncion, funcionHttps, leerTexto } from "./https.js";
import { notificar } from "./notificar.js";

const MAX_RESPUESTA = 500;
const MAX_CUERPO_AVISO = 120;
const CANAL_RESENAS = "resenas";

interface ResenaRespondida {
  comensalUid: unknown;
  nombreLocal: unknown;
  primeraRespuesta: boolean;
}

export const responderResena = funcionHttps(async ({ uid, cuerpo }) => {
  const pedidoId = leerTexto(cuerpo, "pedidoId", 128);
  const respuesta = leerTexto(cuerpo, "respuesta", MAX_RESPUESTA);

  const db = getFirestore();
  const localRef = db.collection("restaurantes").doc(uid);
  const resenaRef = localRef.collection("resenas").doc(pedidoId);

  const respondida = await db.runTransaction<ResenaRespondida>(async (transaccion) => {
    const local = await transaccion.get(localRef);
    if (!local.exists) throw new ErrorFuncion("no_autorizado", 403);
    const resena = await transaccion.get(resenaRef);
    if (!resena.exists) throw new ErrorFuncion("resena_no_encontrada", 404);

    transaccion.update(resenaRef, { respuesta, respondidoEn: FieldValue.serverTimestamp() });
    return {
      comensalUid: resena.get("comensalUid"),
      nombreLocal: local.get("nombre"),
      primeraRespuesta: typeof resena.get("respuesta") !== "string",
    };
  });

  if (respondida.primeraRespuesta && typeof respondida.comensalUid === "string") {
    await avisarAlComensal(respondida.comensalUid, uid, pedidoId, respondida.nombreLocal, respuesta);
  }

  return { pedidoId };
});

async function avisarAlComensal(
  comensalUid: string,
  restauranteId: string,
  pedidoId: string,
  nombreLocal: unknown,
  respuesta: string,
): Promise<void> {
  try {
    const comensal = await getFirestore().collection("usuarios").doc(comensalUid).get();
    if (comensal.get("notificarResenas") === false) return;

    const local = typeof nombreLocal === "string" && nombreLocal.trim() !== "" ? nombreLocal.trim() : "El local";
    await notificar(comensalUid, {
      titulo: `${local} respondió tu reseña`,
      cuerpo: recortar(respuesta),
      tipo: "resena_respondida",
      canal: CANAL_RESENAS,
      datos: { restauranteId, pedidoId },
      guardarEnBandeja: true,
    });
  } catch (error) {
    logger.error("No se pudo avisar de la respuesta a la reseña", { comensalUid, restauranteId, pedidoId, error });
  }
}

function recortar(texto: string): string {
  return texto.length <= MAX_CUERPO_AVISO ? texto : `${texto.slice(0, MAX_CUERPO_AVISO - 1).trimEnd()}…`;
}
