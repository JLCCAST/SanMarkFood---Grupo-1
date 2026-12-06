package com.equipo.sanmarkfood.restaurante.data.repository

import com.equipo.sanmarkfood.restaurante.data.firebase.ModeracionDataSource
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ModeracionRepositoryImpl @Inject constructor(
    private val moderacionDataSource: ModeracionDataSource
) : ModeracionRepository {

    override fun observarPendientes(): Flow<List<ResenaReportada>> = moderacionDataSource.observarPendientes()
}
