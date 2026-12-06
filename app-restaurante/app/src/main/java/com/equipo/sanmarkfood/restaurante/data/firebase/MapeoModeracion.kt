package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.admin.MotivoReporte
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.aResenaReportada(): ResenaReportada? {
    val restauranteId = reference.parent.parent?.id ?: return null
    val estrellas = getLong("estrellas")?.toInt()?.takeIf { it in 1..5 } ?: return null
    return ResenaReportada(
        restauranteId = restauranteId,
        restauranteNombre = getString("moderacion.restauranteNombre")?.trim().orEmpty(),
        resenaId = id,
        comensalNombre = getString("comensalNombre")?.trim().orEmpty(),
        estrellas = estrellas,
        comentario = getString("comentario")?.trim()?.takeIf { it.isNotEmpty() },
        reportes = getLong("moderacion.reportes")?.toInt()?.coerceAtLeast(1) ?: 1,
        motivos = MotivoReporte.entries.associateWith { motivo ->
            getLong("moderacion.motivos.${motivo.valor()}")?.toInt() ?: 0
        },
        ultimoReporteEn = getTimestamp("moderacion.ultimoReporteEn")?.toDate()?.time ?: 0L,
    )
}

internal fun MotivoReporte.valor(): String = name.lowercase()
