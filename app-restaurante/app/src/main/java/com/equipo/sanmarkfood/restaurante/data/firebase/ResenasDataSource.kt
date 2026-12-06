package com.equipo.sanmarkfood.restaurante.data.firebase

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
    fun observar(uid: String): Flow<ResenasDelLocal> = callbackFlow {
        val registro = firestore.collection("restaurantes").document(uid).collection("resenas")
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
}
