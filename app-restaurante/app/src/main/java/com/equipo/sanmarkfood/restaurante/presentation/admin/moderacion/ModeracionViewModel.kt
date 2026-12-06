package com.equipo.sanmarkfood.restaurante.presentation.admin.moderacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.restaurante.domain.model.admin.AccionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ErrorAdmin
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.domain.usecase.admin.ModerarResenaUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.admin.ObservarHistorialModeracionUseCase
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

enum class PestanaModeracion { POR_REVISAR, HISTORIAL }

data class HistorialModeracion(
    val cargando: Boolean = true,
    val acciones: List<AccionModeracion> = emptyList(),
    val error: ErrorAdmin? = null,
)

sealed interface AvisoModeracion {
    data class Hecha(val comensal: String, val decision: DecisionModeracion) : AvisoModeracion
    data class Fallo(val error: ErrorAdmin) : AvisoModeracion
}

data class ModeracionUiState(
    val pestana: PestanaModeracion = PestanaModeracion.POR_REVISAR,
    val cargando: Boolean = true,
    val reportadas: List<ResenaReportada> = emptyList(),
    val error: ErrorAdmin? = null,
    val enProceso: Set<String> = emptySet(),
    val confirmarEliminar: ResenaReportada? = null,
    val aviso: AvisoModeracion? = null,
    val historial: HistorialModeracion = HistorialModeracion(),
) {
    val cantidadPorRevisar: Int?
        get() = reportadas.size.takeUnless { cargando || error != null }
}

@HiltViewModel
class ModeracionViewModel @Inject constructor(
    private val observarResenasReportadas: ObservarResenasReportadasUseCase,
    private val moderarResena: ModerarResenaUseCase,
    private val observarHistorialModeracion: ObservarHistorialModeracionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModeracionUiState())
    val uiState: StateFlow<ModeracionUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null
    private var observacionHistorial: Job? = null

    init {
        observar()
    }

    fun onElegirPestana(pestana: PestanaModeracion) {
        _uiState.update { it.copy(pestana = pestana) }
        if (pestana == PestanaModeracion.HISTORIAL && observacionHistorial == null) observarHistorial()
    }

    fun onReintentar() {
        if (_uiState.value.pestana == PestanaModeracion.HISTORIAL) observarHistorial() else observar()
    }

    fun onMantener(reportada: ResenaReportada) = moderar(reportada, DecisionModeracion.MANTENER)

    fun onEliminar(reportada: ResenaReportada) = _uiState.update { it.copy(confirmarEliminar = reportada) }

    fun onCancelarEliminar() = _uiState.update { it.copy(confirmarEliminar = null) }

    fun onConfirmarEliminar() {
        val reportada = _uiState.value.confirmarEliminar ?: return
        _uiState.update { it.copy(confirmarEliminar = null) }
        moderar(reportada, DecisionModeracion.ELIMINAR)
    }

    fun onAvisoMostrado() = _uiState.update { it.copy(aviso = null) }

    private fun moderar(reportada: ResenaReportada, decision: DecisionModeracion) {
        if (reportada.clave in _uiState.value.enProceso) return
        _uiState.update { it.copy(enProceso = it.enProceso + reportada.clave) }
        viewModelScope.launch {
            val aviso = try {
                moderarResena(reportada, decision)
                AvisoModeracion.Hecha(reportada.comensalNombre, decision)
            } catch (e: ErrorAdmin) {
                AvisoModeracion.Fallo(e)
            }
            _uiState.update { it.copy(enProceso = it.enProceso - reportada.clave, aviso = aviso) }
        }
    }

    private fun observarHistorial() {
        observacionHistorial?.cancel()
        _uiState.update { it.copy(historial = it.historial.copy(cargando = true, error = null)) }
        observacionHistorial = viewModelScope.launch {
            observarHistorialModeracion()
                .catch { e ->
                    if (e is ErrorAdmin) _uiState.update { it.copy(historial = it.historial.copy(cargando = false, error = e)) }
                    else throw e
                }
                .collect { acciones ->
                    _uiState.update { it.copy(historial = HistorialModeracion(cargando = false, acciones = acciones)) }
                }
        }
    }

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
