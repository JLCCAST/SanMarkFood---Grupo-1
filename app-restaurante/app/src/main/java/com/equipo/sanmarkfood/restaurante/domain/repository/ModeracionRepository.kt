package com.equipo.sanmarkfood.restaurante.domain.repository

import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import kotlinx.coroutines.flow.Flow

interface ModeracionRepository {
    fun observarPendientes(): Flow<List<ResenaReportada>>
}
