package com.equipo.sanmarkfood.comensal.domain.usecase.pedidos

import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Pedido
import com.equipo.sanmarkfood.comensal.domain.repository.AuthRepository
import com.equipo.sanmarkfood.comensal.domain.repository.PedidosRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class ObservarHistorialPedidosUseCase @Inject constructor(
    private val pedidosRepository: PedidosRepository,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<List<Pedido>> {
        val uid = authRepository.currentUser?.uid ?: return flowOf(emptyList())
        return pedidosRepository.observarHistorialPedidos(uid)
    }
}