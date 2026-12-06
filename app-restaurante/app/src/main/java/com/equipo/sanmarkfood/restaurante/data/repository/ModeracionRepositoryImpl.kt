package com.equipo.sanmarkfood.restaurante.data.repository

import com.equipo.sanmarkfood.restaurante.data.firebase.ModeracionDataSource
import com.equipo.sanmarkfood.restaurante.data.remote.DecisionModeracionDto
import com.equipo.sanmarkfood.restaurante.data.remote.FuncionesApi
import com.equipo.sanmarkfood.restaurante.data.remote.llamarFuncion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ErrorAdmin
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.repository.ModeracionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ModeracionRepositoryImpl @Inject constructor(
    private val moderacionDataSource: ModeracionDataSource,
    private val funcionesApi: FuncionesApi,
    private val json: Json,
) : ModeracionRepository {

    override fun observarPendientes(): Flow<List<ResenaReportada>> = moderacionDataSource.observarPendientes()

    override fun observarHistorial(): Flow<List<AccionModeracion>> = moderacionDataSource.observarHistorial()

    override suspend fun moderar(restauranteId: String, resenaId: String, decision: DecisionModeracion) {
        llamarFuncion(json, ErrorAdmin.SinConexion, ::errorDeModeracion) {
            funcionesApi.moderarResena(
                DecisionModeracionDto(
                    restauranteId = restauranteId,
                    resenaId = resenaId,
                    decision = decision.name.lowercase(),
                )
            )
        }
    }

    private fun errorDeModeracion(codigo: String?): Exception = when (codigo) {
        "ya_moderada", "resena_no_encontrada" -> ErrorAdmin.YaModerada
        else -> ErrorAdmin.Desconocido
    }
}
