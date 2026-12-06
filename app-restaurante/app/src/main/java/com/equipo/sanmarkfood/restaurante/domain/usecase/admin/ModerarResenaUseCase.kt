package com.equipo.sanmarkfood.restaurante.domain.usecase.admin

import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import javax.inject.Inject

class ModerarResenaUseCase @Inject constructor(
    private val moderacionRepository: ModeracionRepository
) {
    suspend operator fun invoke(reportada: ResenaReportada, decision: DecisionModeracion) =
        moderacionRepository.moderar(reportada.restauranteId, reportada.resenaId, decision)
}
