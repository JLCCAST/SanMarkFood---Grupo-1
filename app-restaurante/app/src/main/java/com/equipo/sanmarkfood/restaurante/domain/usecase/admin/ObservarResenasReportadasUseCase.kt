package com.equipo.sanmarkfood.restaurante.domain.usecase.admin

import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarResenasReportadasUseCase @Inject constructor(
    private val moderacionRepository: ModeracionRepository
) {
    operator fun invoke(): Flow<List<ResenaReportada>> = moderacionRepository.observarPendientes()
}
