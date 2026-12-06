package com.equipo.sanmarkfood.restaurante.presentation.admin.moderacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ErrorAdmin
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.usecase.admin.ObservarResenasReportadasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ModeracionUiState(
    val cargando: Boolean = true,
    val reportadas: List<ResenaReportada> = emptyList(),
    val error: ErrorAdmin? = null,
) {
    val cantidadPorRevisar: Int?
        get() = reportadas.size.takeUnless { cargando || error != null }
}

@HiltViewModel
class ModeracionViewModel @Inject constructor(
    private val observarResenasReportadas: ObservarResenasReportadasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModeracionUiState())
    val uiState: StateFlow<ModeracionUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        observar()
    }

    fun onReintentar() = observar()

    private fun observar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            observarResenasReportadas()
                .catch { e -> if (e is ErrorAdmin) _uiState.update { it.copy(cargando = false, error = e) } else throw e }
                .collect { reportadas ->
                    _uiState.update { it.copy(cargando = false, reportadas = reportadas, error = null) }
                }
        }
    }
}
