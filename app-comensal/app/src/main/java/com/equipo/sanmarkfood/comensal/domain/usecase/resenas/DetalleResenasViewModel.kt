
package com.equipo.sanmarkfood.comensal.presentation.resenas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.comensal.domain.model.resenas.DenunciaResena
import com.equipo.sanmarkfood.comensal.domain.model.resenas.ErrorDenunciarResena
import com.equipo.sanmarkfood.comensal.domain.model.resenas.ErrorListarResenas
import com.equipo.sanmarkfood.comensal.domain.model.resenas.Resena
import com.equipo.sanmarkfood.comensal.domain.usecase.resenas.DenunciarResenaUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.resenas.ListarResenasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetalleResenasUiState(
    val resenas: List<Resena> = emptyList(),
    val estrellasSeleccionadas: Int? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val denunciando: Boolean = false,
    val mensajeDenuncia: String? = null,
)

@HiltViewModel
class DetalleResenasViewModel @Inject constructor(
    private val listarResenas: ListarResenasUseCase,
    private val denunciarResena: DenunciarResenaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalleResenasUiState())
    val uiState = _uiState.asStateFlow()

    private var restauranteId: String? = null

    fun cargar(restauranteId: String) {
        this.restauranteId = restauranteId
        cargarResenas()
    }

    fun filtrarPorEstrellas(estrellas: Int?) {
        _uiState.update { it.copy(estrellasSeleccionadas = estrellas) }
        cargarResenas()
    }

    fun denunciar(resenaId: String, motivo: String) {
        val id = restauranteId ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(denunciando = true, mensajeDenuncia = null)
            }

            try {
                denunciarResena(
                    DenunciaResena(
                        restauranteId = id,
                        resenaId = resenaId,
                        motivo = motivo,
                    )
                )

                _uiState.update {
                    it.copy(
                        denunciando = false,
                        mensajeDenuncia = "La denuncia se registró correctamente.",
                    )
                }
            } catch (error: ErrorDenunciarResena) {
                _uiState.update {
                    it.copy(
                        denunciando = false,
                        mensajeDenuncia = when (error) {
                            ErrorDenunciarResena.SinConexion ->
                                "Sin conexión a internet."
                            ErrorDenunciarResena.YaDenunciada ->
                                "Ya denunciaste esta reseña."
                            ErrorDenunciarResena.NoEncontrada ->
                                "La reseña ya no está disponible."
                            ErrorDenunciarResena.NoAutorizado ->
                                "No tienes permiso para denunciar esta reseña."
                            ErrorDenunciarResena.DatosInvalidos ->
                                "El motivo de la denuncia no es válido."
                            ErrorDenunciarResena.Desconocido ->
                                "No se pudo registrar la denuncia."
                        },
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        denunciando = false,
                        mensajeDenuncia = "Ocurrió un error inesperado al denunciar.",
                    )
                }
            }
        }
    }

    private fun cargarResenas() {
        val id = restauranteId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            try {
                val resultado = listarResenas(
                    restauranteId = id,
                    estrellas = _uiState.value.estrellasSeleccionadas,
                )
                _uiState.update {
                    it.copy(resenas = resultado, cargando = false)
                }
            } catch (error: ErrorListarResenas) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = when (error) {
                            ErrorListarResenas.SinConexion -> "Sin conexión a internet."
                            ErrorListarResenas.SesionInvalida -> "Tu sesión no es válida."
                            ErrorListarResenas.LocalNoDisponible -> "El restaurante no está disponible."
                            ErrorListarResenas.DatosInvalidos -> "No se pudieron validar los datos."
                            ErrorListarResenas.Desconocido -> "Ocurrió un error al cargar las reseñas."
                        }
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "Ocurrió un error inesperado al cargar las reseñas."
                    )
                }
            }
        }
    }
}
