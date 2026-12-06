package com.equipo.sanmarkfood.restaurante.domain.usecase.resenas

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import com.equipo.sanmarkfood.restaurante.domain.repository.MenuRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

class ObservarResenasUseCase @Inject constructor(
    private val resenasRepository: ResenasRepository,
    private val menuRepository: MenuRepository,
) {
    operator fun invoke(): Flow<ResenasDelLocal> {
        val nombresDePlatos = menuRepository.observarPlatos()
            .map { platos -> platos.associate { it.id to it.datos.nombre } }
            .onStart { emit(emptyMap()) }
            .catch { emit(emptyMap()) }
        return combine(resenasRepository.observarResenas(), nombresDePlatos) { delLocal, nombres ->
            delLocal.copy(
                resenas = delLocal.resenas.map { resena ->
                    resena.copy(
                        platos = resena.platos.mapNotNull { voto -> nombres[voto.platoId]?.let { voto.copy(nombre = it) } }
                    )
                }
            )
        }
    }
}
