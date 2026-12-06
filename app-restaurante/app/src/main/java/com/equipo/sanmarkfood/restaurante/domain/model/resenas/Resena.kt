package com.equipo.sanmarkfood.restaurante.domain.model.resenas

import java.util.Date

const val MAX_RESPUESTA = 500

enum class SentimientoResena { POSITIVA, NEUTRA, NEGATIVA }

enum class FiltroResenas { TODAS, SIN_RESPONDER, NEGATIVAS }

data class VotoPlato(val platoId: String, val nombre: String?, val meGusto: Boolean)

data class Resena(
    val id: String,
    val comensalNombre: String,
    val estrellas: Int,
    val comentario: String?,
    val platos: List<VotoPlato>,
    val sentimiento: SentimientoResena?,
    val motivo: String?,
    val respuesta: String?,
    val respondidoEn: Date?,
    val creadoEn: Date,
) {
    val respondida: Boolean get() = respuesta != null

    val negativa: Boolean get() = sentimiento == SentimientoResena.NEGATIVA

    fun cumple(filtro: FiltroResenas): Boolean = when (filtro) {
        FiltroResenas.TODAS -> true
        FiltroResenas.SIN_RESPONDER -> !respondida
        FiltroResenas.NEGATIVAS -> negativa
    }
}

data class ResenasDelLocal(val resenas: List<Resena>, val sinConexion: Boolean)

data class CalificacionLocal(val promedio: Double, val total: Int, val resumenIA: String?)
