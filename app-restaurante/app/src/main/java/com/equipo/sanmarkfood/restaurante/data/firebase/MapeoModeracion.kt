package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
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

internal fun DocumentSnapshot.aAccionModeracion(): AccionModeracion? {
    val decision = when (getString("accion")) {
        "mantenida" -> DecisionModeracion.MANTENER
        "eliminada" -> DecisionModeracion.ELIMINAR
        else -> return null
    }
    return AccionModeracion(
        id = id,
        decision = decision,
        restauranteNombre = getString("restauranteNombre")?.trim().orEmpty(),
        comensalNombre = getString("comensalNombre")?.trim().orEmpty(),
        motivo = MotivoReporte.entries.firstOrNull { it.valor() == getString("motivo") },
        administrador = getString("administrador")?.trim().orEmpty(),
        fecha = getTimestamp("creadoEn")?.toDate()?.time ?: System.currentTimeMillis(),
    )
}

internal fun MotivoReporte.valor(): String = name.lowercase()

internal const val MODERACION_PENDIENTE = "pendiente"
