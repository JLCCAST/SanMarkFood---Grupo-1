package com.equipo.sanmarkfood.restaurante.domain.model.admin

enum class MotivoReporte { OFENSIVO, FALSO, SPAM, OTRO }

enum class DecisionModeracion { MANTENER, ELIMINAR }

data class ResenaReportada(
    val restauranteId: String,
    val restauranteNombre: String,
    val resenaId: String,
    val comensalNombre: String,
    val estrellas: Int,
    val comentario: String?,
    val reportes: Int,
    val motivos: Map<MotivoReporte, Int>,
    val ultimoReporteEn: Long,
) {
    val clave: String get() = "$restauranteId/$resenaId"

    val motivoPrincipal: MotivoReporte?
        get() = motivos.entries
            .filter { it.value > 0 }
            .sortedBy { it.key.ordinal }
            .maxByOrNull { it.value }
            ?.key
}
