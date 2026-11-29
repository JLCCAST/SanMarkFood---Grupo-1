package com.equipo.sanmarkfood.comensal.presentation.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.ErrorPedidos
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MenuDeHoy
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MenuDelCarrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Pedido
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarHistorialPedidosUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.RepetirPedidoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ResultadoRepetirPedido
import com.equipo.sanmarkfood.comensal.presentation.pedidos.ArmadoMenu
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

data class MenusPorElegir(
    val pedido: Pedido,
    val menu: MenuDeHoy,
    val cantidades: List<Int>,
    val reemplazarCarrito: Boolean,
    val armado: ArmadoMenu,
    val elegidos: List<MenuDelCarrito> = emptyList(),
) {
    val menuArmado: MenuDelCarrito?
        get() {
            val entrada = armado.entrada ?: return null
            val segundo = armado.segundo ?: return null
            return menu.armar(entrada, segundo)?.copy(cantidad = cantidades[elegidos.size])
        }
}

data class PedidosActividadUiState(
    val cargando: Boolean = true,
    val sinConexion: Boolean = false,
    val pedidoEnCurso: Pedido? = null,
    val pedidosPasados: List<Pedido> = emptyList(),
    val pedidoSeleccionado: Pedido? = null,
    val pedidoPorConfirmarReemplazo: Pedido? = null,
    val menusPorElegir: MenusPorElegir? = null,
    val repitiendo: Boolean = false,
    val irAlCarritoConAviso: Int? = null,
    val sinItemsDisponibles: Boolean = false,
    val errorAlRepetir: Boolean = false,
)

private data class AccionPedidosActividad(
    val pedidoSeleccionado: Pedido? = null,
    val pedidoPorConfirmarReemplazo: Pedido? = null,
    val menusPorElegir: MenusPorElegir? = null,
    val repitiendo: Boolean = false,
    val irAlCarritoConAviso: Int? = null,
    val sinItemsDisponibles: Boolean = false,
    val errorAlRepetir: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PedidosActividadViewModel @Inject constructor(
    observarHistorialPedidos: ObservarHistorialPedidosUseCase,
    private val repetirPedidoUseCase: RepetirPedidoUseCase,
) : ViewModel() {

    private val reintento = MutableStateFlow(0)
    private val accion = MutableStateFlow(AccionPedidosActividad())

    val uiState: StateFlow<PedidosActividadUiState> = reintento.flatMapLatest {
        combine(
            observarHistorialPedidos().map { Result.success(it) }.catch { emit(Result.failure(it)) },
            accion,
        ) { resultado, estadoAccion ->
            val lista = resultado.getOrNull()
            if (lista == null) {
                PedidosActividadUiState(
                    cargando = false,
                    sinConexion = resultado.exceptionOrNull() == ErrorPedidos.SinConexion,
                )
            } else {
                val ordenados = lista.sortedByDescending { it.creadoEn ?: 0L }
                PedidosActividadUiState(
                    cargando = false,
                    pedidoEnCurso = ordenados.firstOrNull { it.enCurso },
                    pedidosPasados = ordenados.filterNot { it.enCurso },
                    pedidoSeleccionado = estadoAccion.pedidoSeleccionado,
                    pedidoPorConfirmarReemplazo = estadoAccion.pedidoPorConfirmarReemplazo,
                    menusPorElegir = estadoAccion.menusPorElegir,
                    repitiendo = estadoAccion.repitiendo,
                    irAlCarritoConAviso = estadoAccion.irAlCarritoConAviso,
                    sinItemsDisponibles = estadoAccion.sinItemsDisponibles,
                    errorAlRepetir = estadoAccion.errorAlRepetir,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PedidosActividadUiState())

    fun reintentar() = reintento.update { it + 1 }

    fun abrirDetalle(pedido: Pedido) = accion.update { it.copy(pedidoSeleccionado = pedido) }

    fun cerrarDetalle() = accion.update { it.copy(pedidoSeleccionado = null) }

    fun repetirPedido(
        pedido: Pedido,
        reemplazarCarrito: Boolean = false,
        menusElegidos: List<MenuDelCarrito> = emptyList(),
    ) {
        if (accion.value.repitiendo) return
        accion.update { it.copy(repitiendo = true, pedidoPorConfirmarReemplazo = null, errorAlRepetir = false) }
        viewModelScope.launch {
            val resultado = try {
                repetirPedidoUseCase(pedido, reemplazarCarrito, menusElegidos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                accion.update { it.copy(repitiendo = false, errorAlRepetir = true) }
                return@launch
            }
            when (resultado) {
                is ResultadoRepetirPedido.Exito -> accion.update {
                    AccionPedidosActividad(irAlCarritoConAviso = resultado.omitidosPorAgotado)
                }
                is ResultadoRepetirPedido.ElegirMenus -> accion.update {
                    it.copy(
                        repitiendo = false,
                        pedidoSeleccionado = null,
                        menusPorElegir = MenusPorElegir(
                            pedido = pedido,
                            menu = resultado.menu,
                            cantidades = resultado.cantidades,
                            reemplazarCarrito = reemplazarCarrito,
                            armado = primeraOpcion(resultado.menu),
                        )
                    )
                }
                ResultadoRepetirPedido.CarritoOcupado -> accion.update {
                    it.copy(repitiendo = false, pedidoPorConfirmarReemplazo = pedido)
                }
                ResultadoRepetirPedido.SinItemsDisponibles -> accion.update {
                    it.copy(repitiendo = false, sinItemsDisponibles = true)
                }
            }
        }
    }

    fun cancelarReemplazoCarrito() = accion.update { it.copy(pedidoPorConfirmarReemplazo = null) }

    fun elegirEntrada(nombre: String) = accion.update { estado ->
        estado.copy(menusPorElegir = estado.menusPorElegir?.let { it.copy(armado = it.armado.copy(entrada = nombre)) })
    }

    fun elegirSegundo(nombre: String) = accion.update { estado ->
        estado.copy(menusPorElegir = estado.menusPorElegir?.let { it.copy(armado = it.armado.copy(segundo = nombre)) })
    }

    fun confirmarMenu() {
        val actual = accion.value.menusPorElegir ?: return
        val menuElegido = actual.menuArmado ?: return
        val elegidos = actual.elegidos + menuElegido
        if (elegidos.size < actual.cantidades.size) {
            accion.update {
                it.copy(menusPorElegir = actual.copy(elegidos = elegidos, armado = primeraOpcion(actual.menu)))
            }
        } else {
            accion.update { it.copy(menusPorElegir = null) }
            repetirPedido(actual.pedido, actual.reemplazarCarrito, elegidos)
        }
    }

    fun cancelarMenus() = accion.update { it.copy(menusPorElegir = null) }

    fun cerrarAvisoSinItems() = accion.update { it.copy(sinItemsDisponibles = false) }

    fun cerrarErrorAlRepetir() = accion.update { it.copy(errorAlRepetir = false) }

    fun navegacionAlCarritoHecha() = accion.update { it.copy(irAlCarritoConAviso = null) }

    private fun primeraOpcion(menu: MenuDeHoy) = ArmadoMenu(
        entrada = menu.entradas.firstOrNull { !it.agotado }?.nombre,
        segundo = menu.segundos.firstOrNull { !it.agotado }?.nombre,
    )
}