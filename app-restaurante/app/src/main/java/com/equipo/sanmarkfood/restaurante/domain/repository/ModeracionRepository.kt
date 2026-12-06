package com.equipo.sanmarkfood.restaurante.domain.repository

import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import kotlinx.coroutines.flow.Flow

interface ModeracionRepository {
    fun observarPendientes(): Flow<List<ResenaReportada>>

    fun observarHistorial(): Flow<List<AccionModeracion>>

    suspend fun moderar(restauranteId: String, resenaId: String, decision: DecisionModeracion)
}
