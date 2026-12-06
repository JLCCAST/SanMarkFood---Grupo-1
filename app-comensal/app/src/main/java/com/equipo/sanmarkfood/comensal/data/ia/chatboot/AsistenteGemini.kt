
package com.equipo.sanmarkfood.comensal.data.ia.chatbot

import com.equipo.sanmarkfood.comensal.domain.model.chatbot.AutorMensaje
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.MensajeChat
import com.equipo.sanmarkfood.comensal.domain.repository.AsistenteRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import javax.inject.Inject

class AsistenteGemini @Inject constructor() : AsistenteRepository {

    private val modelo = Firebase.ai(
        backend = GenerativeBackend.agentPlatform()
    ).generativeModel(
        modelName = "gemini-3.5-flash",
        generationConfig = generationConfig {
            temperature = 0.4f
        },
    )

    override suspend fun responder(
        contexto: String,
        historial: List<MensajeChat>,
        pregunta: String,
    ): String {
        val conversacion = buildString {
            appendLine(INSTRUCCIONES)
            appendLine()
            appendLine("INFORMACIÓN ACTUAL DEL RESTAURANTE:")
            appendLine(contexto)
            appendLine()
            appendLine("HISTORIAL DE LA CONVERSACIÓN:")

            historial.takeLast(MAX_MENSAJES).forEach { mensaje ->
                val autor = when (mensaje.autor) {
                    AutorMensaje.COMENSAL -> "Comensal"
                    AutorMensaje.ASISTENTE -> "Asistente"
                }
                appendLine("$autor: ${mensaje.texto}")
            }

            appendLine()
            appendLine("PREGUNTA ACTUAL DEL COMENSAL:")
            appendLine(pregunta)
        }

        val respuesta = modelo.generateContent(
            content {
                text(conversacion)
            }
        )

        return respuesta.text.orEmpty()
    }

    private companion object {
        const val MAX_MENSAJES = 12

        const val INSTRUCCIONES = """
            Eres el asistente virtual de un restaurante dentro de la aplicación SanMarkFood.

            Responde en español, de manera amable, clara y breve.

            Utiliza la información actual del restaurante proporcionada en el contexto.
            Puedes responder preguntas sobre horarios, dirección, teléfono, carta,
            precios, menú del día, disponibilidad de platos, pedidos y reservas.

            No inventes precios, horarios, disponibilidad ni estados de pedidos o reservas.
            Si un dato no aparece en el contexto, indica que no tienes esa información
            disponible y recomienda consultar directamente al restaurante.

            No afirmes que has realizado pedidos, cancelaciones o reservas.
            Tu función es informar y orientar al comensal.

            Si preguntan por información ajena al restaurante, responde brevemente
            que estás especializado en brindar asistencia sobre el restaurante.
        """
    }
}
