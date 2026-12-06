
package com.equipo.sanmarkfood.comensal.domain.repository

import com.equipo.sanmarkfood.comensal.domain.model.resenas.Calificacion
import com.equipo.sanmarkfood.comensal.domain.model.resenas.Resena
import com.equipo.sanmarkfood.comensal.domain.model.resenas.DenunciaResena

interface ResenasRepository {
    suspend fun calificar(calificacion: Calificacion)

    suspend fun listar(
        restauranteId: String,
        estrellas: Int? = null,
    ): List<Resena>

    suspend fun denunciar(denuncia: DenunciaResena)
}
