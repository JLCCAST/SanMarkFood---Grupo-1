package com.equipo.sanmarkfood.restaurante.domain.model.resenas

import java.util.Date

const val MAX_RESPUESTA = 500

enum class SentimientoResena { POSITIVA, NEUTRA, NEGATIVA }

data class Resena(
    val id: String,
    val comensalNombre: String,
    val estrellas: Int,
    val comentario: String?,
    val sentimiento: SentimientoResena?,
    val motivo: String?,
    val respuesta: String?,
    val respondidoEn: Date?,
    val creadoEn: Date,
)

data class ResenasDelLocal(val resenas: List<Resena>, val sinConexion: Boolean)
