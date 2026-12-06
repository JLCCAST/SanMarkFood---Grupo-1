package com.equipo.sanmarkfood.restaurante.domain.model.admin

data class AccionModeracion(
    val id: String,
    val decision: DecisionModeracion,
    val restauranteNombre: String,
    val comensalNombre: String,
    val motivo: MotivoReporte?,
    val administrador: String,
    val fecha: Long,
)
