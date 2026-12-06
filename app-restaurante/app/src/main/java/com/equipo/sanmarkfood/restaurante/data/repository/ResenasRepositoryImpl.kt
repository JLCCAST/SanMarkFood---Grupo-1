package com.equipo.sanmarkfood.restaurante.data.repository

import com.equipo.sanmarkfood.restaurante.data.firebase.AuthDataSource
import com.equipo.sanmarkfood.restaurante.data.firebase.ResenasDataSource
import com.equipo.sanmarkfood.restaurante.data.remote.FuncionesApi
import com.equipo.sanmarkfood.restaurante.data.remote.RespuestaResenaDto
import com.equipo.sanmarkfood.restaurante.data.remote.llamarFuncion
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import com.equipo.sanmarkfood.restaurante.domain.repository.ResenasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ResenasRepositoryImpl @Inject constructor(
    private val authDataSource: AuthDataSource,
    private val resenasDataSource: ResenasDataSource,
    private val funcionesApi: FuncionesApi,
    private val json: Json,
) : ResenasRepository {

    override fun observarResenas(): Flow<ResenasDelLocal> = flow {
        val uid = authDataSource.usuarioActual()?.uid ?: throw ErrorResenas.Desconocido
        emitAll(resenasDataSource.observar(uid))
    }

    override fun observarCalificacion(): Flow<CalificacionLocal> = flow {
        val uid = authDataSource.usuarioActual()?.uid ?: throw ErrorResenas.Desconocido
        emitAll(resenasDataSource.observarCalificacion(uid))
    }

    override suspend fun responder(pedidoId: String, respuesta: String) {
        llamarFuncion(json, ErrorResenas.SinConexion, ::errorDeResena) {
            funcionesApi.responderResena(RespuestaResenaDto(pedidoId = pedidoId, respuesta = respuesta))
        }
    }

    private fun errorDeResena(codigo: String?): Exception = when (codigo) {
        "datos_invalidos" -> ErrorResenas.RespuestaInvalida
        "resena_no_encontrada" -> ErrorResenas.NoEncontrada
        else -> ErrorResenas.Desconocido
    }
}
