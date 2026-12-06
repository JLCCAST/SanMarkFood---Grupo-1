
package com.equipo.sanmarkfood.comensal.domain.usecase.resenas

import com.equipo.sanmarkfood.comensal.domain.model.resenas.Resena
import com.equipo.sanmarkfood.comensal.domain.repository.ResenasRepository
import javax.inject.Inject

class ListarResenasUseCase @Inject constructor(
    private val repository: ResenasRepository,
) {
    suspend operator fun invoke(
        restauranteId: String,
        estrellas: Int? = null,
    ): List<Resena> {
        return repository.listar(restauranteId, estrellas)
    }
}
