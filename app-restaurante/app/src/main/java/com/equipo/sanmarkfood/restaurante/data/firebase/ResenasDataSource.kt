package com.equipo.sanmarkfood.restaurante.data.firebase

import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ResenasDelLocal
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class ResenasDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private fun local(uid: String) = firestore.collection("restaurantes").document(uid)

    fun observar(uid: String): Flow<ResenasDelLocal> = callbackFlow {
        val registro = local(uid).collection("resenas")
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { foto, error ->
                if (error != null) {
                    close(error.aErrorResenas())
                    return@addSnapshotListener
                }
                if (foto == null) return@addSnapshotListener
                try {
                    trySend(ResenasDelLocal(foto.documents.map { it.aResena() }, sinConexion = foto.metadata.isFromCache))
                } catch (e: ErrorResenas) {
                    close(e)
                }
            }
        awaitClose { registro.remove() }
    }

    fun observarCalificacion(uid: String): Flow<CalificacionLocal> = callbackFlow {
        val registro = local(uid).addSnapshotListener { foto, error ->
            if (error != null) {
                close(error.aErrorResenas())
                return@addSnapshotListener
            }
            if (foto != null) trySend(foto.aCalificacionLocal())
        }
        awaitClose { registro.remove() }
    }
}
