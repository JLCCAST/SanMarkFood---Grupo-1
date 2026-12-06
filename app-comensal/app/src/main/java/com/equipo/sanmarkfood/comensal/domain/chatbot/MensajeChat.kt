package com.equipo.sanmarkfood.comensal.domain.model.chatbot

enum class AutorMensaje { COMENSAL, ASISTENTE }

data class MensajeChat(
    val autor: AutorMensaje,
    val texto: String,
)

sealed class ErrorChatbot : Exception() {
    data object SinConexion : ErrorChatbot()
    data object SinRespuesta : ErrorChatbot()
    data object Desconocido : ErrorChatbot()
}