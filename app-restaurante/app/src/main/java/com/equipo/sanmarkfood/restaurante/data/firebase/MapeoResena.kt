package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.Resena
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.SentimientoResena
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.aResena(): Resena = Resena(
    id = id,
    comensalNombre = getString("comensalNombre")?.trim().orEmpty(),
    estrellas = getLong("estrellas")?.toInt()?.takeIf { it in 1..5 } ?: throw ErrorResenas.Desconocido,
    comentario = textoOpcional("comentario"),
    sentimiento = SentimientoResena.entries.firstOrNull { it.name.lowercase() == getString("sentimiento") },
    motivo = textoOpcional("motivo"),
    respuesta = textoOpcional("respuesta"),
    respondidoEn = getTimestamp("respondidoEn")?.toDate(),
    creadoEn = getTimestamp("creadoEn")?.toDate() ?: throw ErrorResenas.Desconocido,
)

private fun DocumentSnapshot.textoOpcional(campo: String): String? =
    getString(campo)?.trim()?.takeIf { it.isNotEmpty() }
