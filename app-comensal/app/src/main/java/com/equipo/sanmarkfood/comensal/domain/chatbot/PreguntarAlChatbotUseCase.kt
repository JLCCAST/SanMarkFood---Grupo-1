
package com.equipo.sanmarkfood.comensal.domain.usecase.chatbot

import com.equipo.sanmarkfood.comensal.domain.model.chatbot.ErrorChatbot
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.MensajeChat
import com.equipo.sanmarkfood.comensal.domain.repository.AsistenteRepository
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class PreguntarAlChatbotUseCase @Inject constructor(
    private val armarContextoChatbot: ArmarContextoChatbotUseCase,
    private val asistenteRepository: AsistenteRepository,
) {
    suspend operator fun invoke(
        restauranteId: String,
        historial: List<MensajeChat>,
        pregunta: String,
    ): String {
        return try {
            val contexto = armarContextoChatbot(restauranteId)

            val respuesta = asistenteRepository.responder(
                contexto = contexto,
                historial = historial,
                pregunta = pregunta,
            ).trim()

            if (respuesta.isBlank()) {
                throw ErrorChatbot.SinRespuesta
            }

            respuesta
               } catch (e: CancellationException) {
            throw e
        } catch (e: ErrorChatbot) {
            throw e
        } catch (e: IOException) {
            throw ErrorChatbot.SinConexion
        } catch (e: Exception) {
            throw ErrorChatbot.Desconocido
        }
    }
}
