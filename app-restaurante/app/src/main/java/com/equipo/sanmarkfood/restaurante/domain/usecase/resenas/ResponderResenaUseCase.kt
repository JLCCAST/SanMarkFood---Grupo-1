package com.equipo.sanmarkfood.restaurante.domain.usecase.resenas

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.MAX_RESPUESTA
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import javax.inject.Inject

class ResponderResenaUseCase @Inject constructor(
    private val resenasRepository: ResenasRepository
) {
    suspend operator fun invoke(pedidoId: String, respuesta: String) {
        val texto = respuesta.trim()
        if (texto.isEmpty() || texto.length > MAX_RESPUESTA) throw ErrorResenas.RespuestaInvalida
        resenasRepository.responder(pedidoId, texto)
    }
}
