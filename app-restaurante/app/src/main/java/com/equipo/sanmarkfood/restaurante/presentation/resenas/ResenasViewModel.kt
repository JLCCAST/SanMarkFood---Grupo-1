package com.equipo.sanmarkfood.restaurante.presentation.resenas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.FiltroResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.MAX_RESPUESTA
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.Resena
import com.equipo.sanmarkfood.restaurante.domain.usecase.resenas.ObservarCalificacionUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.resenas.ObservarResenasUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.resenas.ResponderResenaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HojaResponder(
    val resena: Resena,
    val texto: String = "",
    val enviando: Boolean = false,
    val error: ErrorResenas? = null,
) {
    val completa: Boolean get() = texto.isNotBlank()
}

sealed interface AvisoResenas {
    data class Publicada(val comensal: String) : AvisoResenas
}

data class ResenasUiState(
    val cargando: Boolean = true,
    val resenas: List<Resena> = emptyList(),
    val calificacion: CalificacionLocal? = null,
    val filtro: FiltroResenas = FiltroResenas.TODAS,
    val sinConexion: Boolean = false,
    val error: ErrorResenas? = null,
    val hojaResponder: HojaResponder? = null,
    val aviso: AvisoResenas? = null,
) {
    val visibles: List<Resena> get() = resenas.filter { it.cumple(filtro) }

    fun cantidad(filtro: FiltroResenas): Int = resenas.count { it.cumple(filtro) }
}

@HiltViewModel
class ResenasViewModel @Inject constructor(
    private val observarResenas: ObservarResenasUseCase,
    private val observarCalificacion: ObservarCalificacionUseCase,
    private val responderResena: ResponderResenaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResenasUiState())
    val uiState: StateFlow<ResenasUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null
    private var observacionCalificacion: Job? = null

    init {
        observar()
    }

    fun onReintentar() = observar()

    fun onElegirFiltro(filtro: FiltroResenas) = _uiState.update { it.copy(filtro = filtro) }

    fun onResponder(resena: Resena) = _uiState.update { it.copy(hojaResponder = HojaResponder(resena)) }

    fun onCambiarRespuesta(texto: String) = _uiState.update { estado ->
        estado.copy(hojaResponder = estado.hojaResponder?.copy(texto = texto.take(MAX_RESPUESTA), error = null))
    }

    fun onCerrarHoja() = _uiState.update { estado ->
        if (estado.hojaResponder?.enviando == true) estado else estado.copy(hojaResponder = null)
    }

    fun onPublicarRespuesta() {
        val hoja = _uiState.value.hojaResponder ?: return
        if (hoja.enviando || !hoja.completa) return

        _uiState.update { it.copy(hojaResponder = hoja.copy(enviando = true, error = null)) }
        viewModelScope.launch {
            try {
                responderResena(hoja.resena.id, hoja.texto)
                _uiState.update {
                    it.copy(hojaResponder = null, aviso = AvisoResenas.Publicada(hoja.resena.comensalNombre))
                }
            } catch (e: ErrorResenas) {
                _uiState.update { it.copy(hojaResponder = it.hojaResponder?.copy(enviando = false, error = e)) }
            }
        }
    }

    fun onAvisoMostrado() = _uiState.update { it.copy(aviso = null) }

    private fun observar() {
        observacion?.cancel()
        observacionCalificacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            observarResenas()
                .catch { e -> if (e is ErrorResenas) _uiState.update { it.copy(cargando = false, error = e) } else throw e }
                .collect { delLocal ->
                    _uiState.update {
                        it.copy(cargando = false, resenas = delLocal.resenas, sinConexion = delLocal.sinConexion, error = null)
                    }
                }
        }
        observacionCalificacion = viewModelScope.launch {
            observarCalificacion()
                .catch { e -> if (e !is ErrorResenas) throw e }
                .collect { calificacion -> _uiState.update { it.copy(calificacion = calificacion) } }
        }
    }
}
