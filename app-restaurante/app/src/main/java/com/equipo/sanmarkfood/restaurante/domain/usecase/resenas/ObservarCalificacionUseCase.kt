package com.equipo.sanmarkfood.restaurante.domain.usecase.resenas

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarCalificacionUseCase @Inject constructor(
    private val resenasRepository: ResenasRepository
) {
    operator fun invoke(): Flow<CalificacionLocal> = resenasRepository.observarCalificacion()
}
