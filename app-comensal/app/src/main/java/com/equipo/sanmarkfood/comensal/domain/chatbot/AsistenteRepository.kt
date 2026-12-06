package com.equipo.sanmarkfood.comensal.domain.repository

import com.equipo.sanmarkfood.comensal.domain.model.chatbot.MensajeChat

interface AsistenteRepository {
    suspend fun responder(contexto: String, historial: List<MensajeChat>, pregunta: String): String
}