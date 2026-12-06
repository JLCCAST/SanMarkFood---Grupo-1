package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class ModeracionDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observarPendientes(): Flow<List<ResenaReportada>> = callbackFlow {
        val registro = firestore.collectionGroup("resenas")
            .whereEqualTo("moderacion.estado", ESTADO_PENDIENTE)
            .orderBy("moderacion.ultimoReporteEn", Query.Direction.DESCENDING)
            .addSnapshotListener { fotos, error ->
                if (error != null) {
                    close(error.aErrorAdmin())
                    return@addSnapshotListener
                }
                trySend(fotos?.documents.orEmpty().mapNotNull { it.aResenaReportada() })
            }
        awaitClose { registro.remove() }
    }

    fun observarHistorial(): Flow<List<AccionModeracion>> = callbackFlow {
        val registro = firestore.collection("moderaciones")
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .limit(MAX_HISTORIAL)
            .addSnapshotListener { fotos, error ->
                if (error != null) {
                    close(error.aErrorAdmin())
                    return@addSnapshotListener
                }
                trySend(fotos?.documents.orEmpty().mapNotNull { it.aAccionModeracion() })
            }
        awaitClose { registro.remove() }
    }

    private companion object {
        const val ESTADO_PENDIENTE = "pendiente"
        const val MAX_HISTORIAL = 50L
    }
}
