package com.equipo.sanmarkfood.restaurante.domain.repository

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import kotlinx.coroutines.flow.Flow

interface ResenasRepository {
    fun observarResenas(): Flow<ResenasDelLocal>

    fun observarCalificacion(): Flow<CalificacionLocal>

    suspend fun responder(pedidoId: String, respuesta: String)
}
