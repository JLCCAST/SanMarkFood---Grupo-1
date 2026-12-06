package com.equipo.sanmarkfood.restaurante.presentation.resenas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.FiltroResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.Resena
import com.equipo.sanmarkfood.restaurante.domain.usecase.resenas.ObservarCalificacionUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.resenas.ObservarResenasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResenasUiState(
    val cargando: Boolean = true,
    val resenas: List<Resena> = emptyList(),
    val calificacion: CalificacionLocal? = null,
    val filtro: FiltroResenas = FiltroResenas.TODAS,
    val sinConexion: Boolean = false,
    val error: ErrorResenas? = null,
) {
    val visibles: List<Resena> get() = resenas.filter { it.cumple(filtro) }

    fun cantidad(filtro: FiltroResenas): Int = resenas.count { it.cumple(filtro) }
}

@HiltViewModel
class ResenasViewModel @Inject constructor(
    private val observarResenas: ObservarResenasUseCase,
    private val observarCalificacion: ObservarCalificacionUseCase,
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
