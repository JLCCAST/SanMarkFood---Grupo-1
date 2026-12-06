package com.equipo.sanmarkfood.comensal.domain.usecase.pedidos

import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.fechaDeHoy
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.horaActualLima
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.DisponibilidadMenu
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.ItemCarrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MenuDeHoy
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MenuDelCarrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Pedido
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.PlatoDelCarrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.disponibilidadDelMenu
import com.equipo.sanmarkfood.comensal.domain.repository.CarritoRepository
import com.equipo.sanmarkfood.comensal.domain.repository.CartaRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

sealed interface ResultadoRepetirPedido {
    data class Exito(val omitidosPorAgotado: Int) : ResultadoRepetirPedido
    data class ElegirMenus(val menu: MenuDeHoy, val cantidades: List<Int>) : ResultadoRepetirPedido
    data object CarritoOcupado : ResultadoRepetirPedido
    data object SinItemsDisponibles : ResultadoRepetirPedido
}

class RepetirPedidoUseCase @Inject constructor(
    private val carritoRepository: CarritoRepository,
    private val cartaRepository: CartaRepository,
) {
    suspend operator fun invoke(
        pedido: Pedido,
        reemplazarCarrito: Boolean = false,
        menusElegidos: List<MenuDelCarrito> = emptyList(),
    ): ResultadoRepetirPedido {
        val actual = carritoRepository.leerCarrito()
        if (actual != null && actual.items.isNotEmpty() && !reemplazarCarrito) {
            return ResultadoRepetirPedido.CarritoOcupado
        }

        // Los platos se vuelven a leer de la carta de hoy: precio actual y sin los agotados o eliminados
        val platosHoy = cartaRepository.observarPlatos(pedido.restauranteId).first().associateBy { it.id }
        val platos = pedido.items.mapNotNull { item ->
            val id = item.platoId ?: return@mapNotNull null
            val plato = platosHoy[id]?.takeUnless { it.agotadoHoy } ?: return@mapNotNull null
            PlatoDelCarrito(
                platoId = plato.id,
                nombre = plato.nombre,
                precio = plato.precio,
                cantidad = item.cantidad,
                fotoUrl = plato.fotoUrl,
            )
        }

        // Los menús no se copian: se eligen entrada y segundo del menú de hoy
        val cantidadesMenu = pedido.items
            .filter { it.platoId == null && it.entrada != null && it.segundo != null }
            .map { it.cantidad }
        var menus = menusElegidos
        if (cantidadesMenu.isNotEmpty() && menusElegidos.size != cantidadesMenu.size) {
            val menuHoy = cartaRepository.observarMenu(pedido.restauranteId, fechaDeHoy()).first()
            val disponibilidad = disponibilidadDelMenu(menuHoy, horaActualLima())
            if (disponibilidad is DisponibilidadMenu.Disponible) {
                return ResultadoRepetirPedido.ElegirMenus(disponibilidad.menu, cantidadesMenu)
            }
            menus = emptyList()
        }

        val items: List<ItemCarrito> = platos + menus
        if (items.isEmpty()) return ResultadoRepetirPedido.SinItemsDisponibles

        if (reemplazarCarrito) carritoRepository.vaciar()
        items.forEach { carritoRepository.agregar(pedido.restauranteId, pedido.restauranteNombre, it) }
        return ResultadoRepetirPedido.Exito(omitidosPorAgotado = pedido.items.size - items.size)
    }
}