package com.equipo.sanmarkfood.comensal.domain.usecase.resenas

import com.equipo.sanmarkfood.comensal.domain.model.resenas.DenunciaResena
import com.equipo.sanmarkfood.comensal.domain.repository.ResenasRepository
import javax.inject.Inject

class DenunciarResenaUseCase @Inject constructor(
    private val repository: ResenasRepository,
) {
    suspend operator fun invoke(denuncia: DenunciaResena) {
        repository.denunciar(denuncia)
    }
}