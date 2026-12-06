
package com.equipo.sanmarkfood.comensal.data.repository

import com.equipo.sanmarkfood.comensal.data.remote.CalificacionDto
import com.equipo.sanmarkfood.comensal.data.remote.DenunciarResenaDto
import com.equipo.sanmarkfood.comensal.data.remote.FuncionesApi
import com.equipo.sanmarkfood.comensal.data.remote.ListarResenasDto
import com.equipo.sanmarkfood.comensal.data.remote.llamarFuncion
import com.equipo.sanmarkfood.comensal.domain.model.resenas.Calificacion
import com.equipo.sanmarkfood.comensal.domain.model.resenas.DenunciaResena
import com.equipo.sanmarkfood.comensal.domain.model.resenas.ErrorCalificar
import com.equipo.sanmarkfood.comensal.domain.model.resenas.ErrorDenunciarResena
import com.equipo.sanmarkfood.comensal.domain.model.resenas.ErrorListarResenas
import com.equipo.sanmarkfood.comensal.domain.model.resenas.Resena
import com.equipo.sanmarkfood.comensal.domain.repository.ResenasRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ResenasRepositoryImpl @Inject constructor(
    private val api: FuncionesApi,
    private val json: Json,
) : ResenasRepository {

    override suspend fun calificar(calificacion: Calificacion) {
        llamarFuncion(json, ErrorCalificar.SinConexion, ::errorDeCalificar) {
            api.calificarPedido(
                CalificacionDto(
                    pedidoId = calificacion.pedidoId,
                    estrellas = calificacion.estrellas,
                    comentario = calificacion.comentario,
                    platos = calificacion.platos.takeIf { it.isNotEmpty() },
                )
            )
        }
    }

    override suspend fun listar(
        restauranteId: String,
        estrellas: Int?,
    ): List<Resena> {
        val resultado = llamarFuncion(
            json,
            ErrorListarResenas.SinConexion,
            ::errorDeListarResenas
        ) {
            api.listarResenas(
                ListarResenasDto(
                    restauranteId = restauranteId,
                    estrellas = estrellas,
                )
            )
        }

        return resultado.resenas.map { dto ->
            Resena(
                id = dto.id,
                comensalNombre = dto.comensalNombre,
                estrellas = dto.estrellas,
                comentario = dto.comentario,
                respuestaRestaurante = dto.respuesta,
                creadoEn = dto.creadoEn,
            )
        }
    }

    override suspend fun denunciar(denuncia: DenunciaResena) {
        llamarFuncion(
            json,
            ErrorDenunciarResena.SinConexion,
            ::errorDeDenunciarResena
        ) {
            api.denunciarResena(
                DenunciarResenaDto(
                    restauranteId = denuncia.restauranteId,
                    resenaId = denuncia.resenaId,
                    motivo = denuncia.motivo,
                )
            )
        }
    }
}

private fun errorDeCalificar(codigo: String?): Exception = when (codigo) {
    "ya_calificado" -> ErrorCalificar.YaCalificado
    "estado_invalido" -> ErrorCalificar.NoEntregado
    "datos_invalidos" -> ErrorCalificar.DatosInvalidos
    else -> ErrorCalificar.Desconocido
}

private fun errorDeListarResenas(codigo: String?): Exception = when (codigo) {
    "no_autenticado", "no_autorizado", "correo_sin_verificar" ->
        ErrorListarResenas.SesionInvalida
    "local_no_disponible" -> ErrorListarResenas.LocalNoDisponible
    "datos_invalidos" -> ErrorListarResenas.DatosInvalidos
    else -> ErrorListarResenas.Desconocido
}

private fun errorDeDenunciarResena(codigo: String?): Exception = when (codigo) {
    "ya_denunciada" -> ErrorDenunciarResena.YaDenunciada
    "resena_no_encontrada" -> ErrorDenunciarResena.NoEncontrada
    "no_autorizado", "no_puede_denunciar_propia",
    "no_autenticado", "correo_sin_verificar" ->
        ErrorDenunciarResena.NoAutorizado
    "datos_invalidos" -> ErrorDenunciarResena.DatosInvalidos
    else -> ErrorDenunciarResena.Desconocido
}
