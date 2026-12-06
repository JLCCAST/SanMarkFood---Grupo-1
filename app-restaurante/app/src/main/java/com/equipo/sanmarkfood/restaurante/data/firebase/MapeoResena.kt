package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.Resena
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.SentimientoResena
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.VotoPlato
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.aResena(): Resena = Resena(
    id = id,
    comensalNombre = getString("comensalNombre")?.trim().orEmpty(),
    estrellas = getLong("estrellas")?.toInt()?.takeIf { it in 1..5 } ?: throw ErrorResenas.Desconocido,
    comentario = textoOpcional("comentario"),
    platos = (get("platos") as? Map<*, *>).orEmpty().mapNotNull { (platoId, meGusto) ->
        if (platoId is String && meGusto is Boolean) VotoPlato(platoId, nombre = null, meGusto = meGusto) else null
    },
    sentimiento = SentimientoResena.entries.firstOrNull { it.name.lowercase() == getString("sentimiento") },
    motivo = textoOpcional("motivo"),
    respuesta = textoOpcional("respuesta"),
    respondidoEn = getTimestamp("respondidoEn")?.toDate(),
    creadoEn = getTimestamp("creadoEn")?.toDate() ?: throw ErrorResenas.Desconocido,
)

internal fun DocumentSnapshot.aCalificacionLocal(): CalificacionLocal = CalificacionLocal(
    promedio = getDouble("calificacion.promedio") ?: 0.0,
    total = getLong("calificacion.total")?.toInt() ?: 0,
    resumenIA = textoOpcional("resumenResenas.texto"),
)

private fun DocumentSnapshot.textoOpcional(campo: String): String? =
    getString(campo)?.trim()?.takeIf { it.isNotEmpty() }
