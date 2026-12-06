package com.equipo.sanmarkfood.restaurante.domain.usecase.resenas

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarResenasUseCase @Inject constructor(
    private val resenasRepository: ResenasRepository
) {
    operator fun invoke(): Flow<ResenasDelLocal> = resenasRepository.observarResenas()
}
