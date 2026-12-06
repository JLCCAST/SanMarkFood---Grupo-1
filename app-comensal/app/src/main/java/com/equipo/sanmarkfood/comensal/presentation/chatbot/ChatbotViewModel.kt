
package com.equipo.sanmarkfood.comensal.presentation.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.AutorMensaje
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.ErrorChatbot
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.MensajeChat
import com.equipo.sanmarkfood.comensal.domain.usecase.chatbot.PreguntarAlChatbotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatbotUiState(
    val mensajes: List<MensajeChat> = emptyList(),
    val cargando: Boolean = false,
    val error: ErrorChatbot? = null,
)

@HiltViewModel
class ChatbotViewModel @Inject constructor(
    private val preguntarAlChatbot: PreguntarAlChatbotUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatbotUiState())
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    fun preguntar(restauranteId: String, pregunta: String) {
        val texto = pregunta.trim()
        val estado = _uiState.value

        if (texto.isBlank() || estado.cargando || restauranteId.isBlank()) return

        val historial = estado.mensajes

        _uiState.update {
            it.copy(
                mensajes = it.mensajes + MensajeChat(
                    autor = AutorMensaje.COMENSAL,
                    texto = texto,
                ),
                cargando = true,
                error = null,
            )
        }

        viewModelScope.launch {
            try {
                val respuesta = preguntarAlChatbot(
                    restauranteId = restauranteId,
                    historial = historial,
                    pregunta = texto,
                )

                _uiState.update {
                    it.copy(
                        mensajes = it.mensajes + MensajeChat(
                            autor = AutorMensaje.ASISTENTE,
                            texto = respuesta,
                        ),
                        cargando = false,
                    )
                }
            } catch (e: ErrorChatbot) {
                _uiState.update {
                    it.copy(cargando = false, error = e)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = ErrorChatbot.Desconocido,
                    )
                }
            }
        }
    }

    fun cerrarError() {
        _uiState.update { it.copy(error = null) }
    }
}
