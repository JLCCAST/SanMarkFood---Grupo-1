package com.equipo.sanmarkfood.restaurante.data.repository

import com.equipo.sanmarkfood.restaurante.data.firebase.AuthDataSource
import com.equipo.sanmarkfood.restaurante.data.firebase.ResenasDataSource
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ResenasRepositoryImpl @Inject constructor(
    private val authDataSource: AuthDataSource,
    private val resenasDataSource: ResenasDataSource,
) : ResenasRepository {

    override fun observarResenas(): Flow<ResenasDelLocal> = flow {
        val uid = authDataSource.usuarioActual()?.uid ?: throw ErrorResenas.Desconocido
        emitAll(resenasDataSource.observar(uid))
    }
}
