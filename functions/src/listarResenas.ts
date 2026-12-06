import { getFirestore, type Query, type QueryDocumentSnapshot } from "firebase-admin/firestore";
import { ErrorFuncion, funcionHttps, leerEntero, leerTexto } from "./https.js";

const MAX_RESENAS = 50;

export const listarResenas = funcionHttps(async ({ cuerpo }) => {
  const restauranteId = leerTexto(cuerpo, "restauranteId", 128);
  const estrellas =
    cuerpo.estrellas === undefined || cuerpo.estrellas === null ? undefined : leerEntero(cuerpo, "estrellas", 1, 5);

  const local = getFirestore().collection("restaurantes").doc(restauranteId);
  if ((await local.get()).get("estado") !== "aprobado") throw new ErrorFuncion("local_no_disponible", 404);

  let consulta: Query = local.collection("resenas");
  if (estrellas !== undefined) consulta = consulta.where("estrellas", "==", estrellas);
  const resenas = await consulta.orderBy("creadoEn", "desc").limit(MAX_RESENAS).get();

  return { resenas: resenas.docs.map(aResenaPublica) };
});

function aResenaPublica(resena: QueryDocumentSnapshot) {
  return {
    id: resena.id,
    comensalNombre: textoDe(resena.get("comensalNombre")) ?? "Comensal",
    estrellas: Number(resena.get("estrellas")),
    comentario: textoDe(resena.get("comentario")),
    respuesta: textoDe(resena.get("respuesta")),
    creadoEn: resena.get("creadoEn")?.toMillis?.(),
  };
}

function textoDe(valor: unknown): string | undefined {
  return typeof valor === "string" && valor.trim() !== "" ? valor.trim() : undefined;
}
