package com.equipo.sanmarkfood.comensal.domain.usecase.chatbot

import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.estaAbiertoAhora
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.fechaDeHoy
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.horaActualLima
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.DisponibilidadMenu
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.EstadoPedido
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Modalidad
import com.equipo.sanmarkfood.comensal.domain.model.reservas.EstadoReserva
import com.equipo.sanmarkfood.comensal.domain.model.reservas.sigueEnCurso
import com.equipo.sanmarkfood.comensal.domain.repository.CartaRepository
import com.equipo.sanmarkfood.comensal.domain.usecase.descubrimiento.ObservarRestauranteUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarDisponibilidadMenuUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarPedidoEnCursoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.reservas.ObservarReservasUseCase
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

private val DIAS = listOf(
    "lun" to "Lunes",
    "mar" to "Martes",
    "mie" to "Miércoles",
    "jue" to "Jueves",
    "vie" to "Viernes",
    "sab" to "Sábado",
    "dom" to "Domingo",
)

private const val MAX_PLATOS = 60
private const val MAX_RESERVAS = 3

class ArmarContextoChatbotUseCase @Inject constructor(
    private val observarRestaurante: ObservarRestauranteUseCase,
    private val cartaRepository: CartaRepository,
    private val observarDisponibilidadMenu: ObservarDisponibilidadMenuUseCase,
    private val observarPedidoEnCurso: ObservarPedidoEnCursoUseCase,
    private val observarReservas: ObservarReservasUseCase,
) {
    suspend operator fun invoke(restauranteId: String): String {
        val ahora = System.currentTimeMillis()
        return listOfNotNull(
            "Fecha de hoy: ${fechaDeHoy()}. Hora actual en Lima: ${horaActualLima()}.",
            leer { datosDelLocal(restauranteId) },
            leer { carta(restauranteId) },
            leer { menuDelDia(restauranteId) },
            leer { pedidoEnCurso() },
            leer { reservasProximas(ahora) },
        ).joinToString("\n\n")
    }

    // Si una lectura falla, esa parte se omite y el chatbot responde con el resto
    private suspend fun leer(bloque: suspend () -> String?): String? =
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private suspend fun datosDelLocal(restauranteId: String): String? {
        val local = observarRestaurante(restauranteId).first() ?: return null
        val estado = when {
            local.pausado -> "En pausa: por ahora no recibe pedidos"
            local.estaAbiertoAhora() -> "Abierto ahora"
            else -> "Cerrado ahora"
        }
        val horario = DIAS.joinToString("\n") { (clave, nombre) ->
            val dia = local.horario[clave]
            if (dia == null || !dia.abierto) "- $nombre: cerrado" else "- $nombre: de ${dia.abre} a ${dia.cierra}"
        }
        val lineas = listOfNotNull(
            "Local: ${local.nombre}",
            "Dirección: ${local.direccion}",
            local.telefono.takeIf { it.isNotBlank() }?.let { "Teléfono: $it" },
            "Estado: $estado",
            if (local.aceptaReservas) "Acepta reservas de mesa" else "No acepta reservas de mesa por ahora",
            local.calificacionPromedio?.takeIf { local.totalResenas > 0 }
                ?.let { "Calificación: ${"%.1f".format(Locale.US, it)} de 5 (${local.totalResenas} reseñas)" },
            local.rangoCarta?.let { "Precios de la carta: de S/ ${soles(it.min)} a S/ ${soles(it.max)}" },
        )
        return lineas.joinToString("\n") + "\nHorario:\n" + horario
    }

    private suspend fun carta(restauranteId: String): String? {
        val platos = cartaRepository.observarPlatos(restauranteId).first()
        if (platos.isEmpty()) return null
        val lineas = platos.sortedBy { it.nombre.lowercase() }.take(MAX_PLATOS).joinToString("\n") {
            val agotado = if (it.agotadoHoy) " (agotado hoy)" else ""
            "- ${it.nombre}: S/ ${soles(it.precio)}$agotado"
        }
        return "Carta:\n$lineas"
    }

    private suspend fun menuDelDia(restauranteId: String): String =
        when (val disponibilidad = observarDisponibilidadMenu(restauranteId).first()) {
            is DisponibilidadMenu.Disponible -> {
                val menu = disponibilidad.menu
                val entradas = menu.entradas.joinToString { if (it.agotado) "${it.nombre} (agotada)" else it.nombre }
                val segundos = menu.segundos.joinToString { if (it.agotado) "${it.nombre} (agotado)" else it.nombre }
                val incluye = listOfNotNull(menu.refresco, menu.postre).joinToString()
                listOfNotNull(
                    "Menú del día: S/ ${soles(menu.precio)}, disponible hasta las ${menu.horaFin}",
                    "Entradas: $entradas",
                    "Segundos: $segundos",
                    incluye.takeIf { it.isNotBlank() }?.let { "Incluye: $it" },
                ).joinToString("\n")
            }
            DisponibilidadMenu.Agotado -> "El menú del día de hoy está agotado."
            is DisponibilidadMenu.Terminado -> "El menú del día ya terminó: se servía hasta las ${disponibilidad.horaFin}."
            DisponibilidadMenu.SinPublicar -> "Hoy el local no ha publicado menú del día."
        }

    private suspend fun pedidoEnCurso(): String {
        val pedido = observarPedidoEnCurso().first() ?: return "El comensal no tiene pedidos en curso."
        val estado = when (pedido.estado) {
            EstadoPedido.RECIBIDO -> "recibido, esperando que el local lo acepte"
            EstadoPedido.PREPARANDO -> "en preparación"
            EstadoPedido.LISTO -> "listo"
            EstadoPedido.EN_CAMINO -> "en camino"
            else -> pedido.estado.name.lowercase()
        }
        return listOfNotNull(
            "Pedido en curso N° ${pedido.numero} en ${pedido.restauranteNombre}",
            "Estado: $estado",
            "Modalidad: ${if (pedido.modalidad == Modalidad.DELIVERY) "delivery" else "recojo en el local"}",
            "Productos: " + pedido.items.joinToString { "${it.cantidad} x ${it.nombre}" },
            "Total: S/ ${soles(pedido.total)}",
            pedido.listoAprox?.let { "Hora aproximada en que estará listo: ${horaLima(it)}" },
        ).joinToString("\n")
    }

    private suspend fun reservasProximas(ahora: Long): String {
        val proximas = observarReservas().first()
            .filter { it.sigueEnCurso(ahora) }
            .sortedBy { it.momento }
            .take(MAX_RESERVAS)
        if (proximas.isEmpty()) return "El comensal no tiene reservas próximas."
        val lineas = proximas.joinToString("\n") {
            val estado = if (it.estado == EstadoReserva.CONFIRMADA) "confirmada" else "pendiente de respuesta del local"
            "- Reserva en ${it.restauranteNombre} el ${it.fecha} a las ${it.hora} para ${it.personas} personas: $estado"
        }
        return "Reservas próximas del comensal:\n$lineas"
    }

    private fun soles(centimos: Int): String = String.format(Locale.US, "%.2f", centimos / 100.0)

    private fun horaLima(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.ROOT)
            .apply { timeZone = TimeZone.getTimeZone("America/Lima") }
            .format(Date(millis))
}