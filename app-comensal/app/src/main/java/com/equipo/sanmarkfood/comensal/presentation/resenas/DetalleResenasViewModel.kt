
package com.equipo.sanmarkfood.comensal.presentation.resenas

import androidx.annotation.StringRes
import com.equipo.sanmarkfood.comensal.R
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
    @StringRes val error: Int? = null,
    val denunciando: Boolean = false,
    @StringRes val mensajeDenuncia: Int? = null,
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
                        mensajeDenuncia = R.string.resenas_denuncia_ok,
                    )
                }
            } catch (error: ErrorDenunciarResena) {
                _uiState.update {
                    it.copy(
                        denunciando = false,
                        mensajeDenuncia = when (error) {
                            ErrorDenunciarResena.SinConexion ->
                                R.string.resenas_error_sin_conexion
                            ErrorDenunciarResena.YaDenunciada ->
                                R.string.resenas_ya_denunciada
                            ErrorDenunciarResena.NoEncontrada ->
                                R.string.resenas_no_encontrada
                            ErrorDenunciarResena.NoAutorizado ->
                                R.string.resenas_no_autorizado
                            ErrorDenunciarResena.DatosInvalidos ->
                                R.string.resenas_motivo_invalido
                            ErrorDenunciarResena.Desconocido ->
                                R.string.resenas_denuncia_error
                        },
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        denunciando = false,
                        mensajeDenuncia = R.string.resenas_denuncia_error,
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
                            ErrorListarResenas.SinConexion -> R.string.resenas_error_sin_conexion
                            ErrorListarResenas.SesionInvalida -> R.string.resenas_sesion_invalida
                            ErrorListarResenas.LocalNoDisponible -> R.string.resenas_local_no_disponible
                            ErrorListarResenas.DatosInvalidos -> R.string.resenas_datos_invalidos
                            ErrorListarResenas.Desconocido -> R.string.resenas_error_cargar
                        }
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = R.string.resenas_error_cargar
                    )
                }
            }
        }
    }
}
