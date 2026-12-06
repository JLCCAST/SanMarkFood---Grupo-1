package com.equipo.sanmarkfood.restaurante.domain.usecase.admin

import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarHistorialModeracionUseCase @Inject constructor(
    private val moderacionRepository: ModeracionRepository
) {
    operator fun invoke(): Flow<List<AccionModeracion>> = moderacionRepository.observarHistorial()
}
