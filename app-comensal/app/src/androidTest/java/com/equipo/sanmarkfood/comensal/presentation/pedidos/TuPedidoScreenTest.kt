package com.equipo.sanmarkfood.comensal.presentation.pedidos

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.equipo.sanmarkfood.comensal.R
import com.equipo.sanmarkfood.comensal.domain.model.auth.SesionUsuario
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.Coordenadas
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Carrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.CategoriaCarta
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.DireccionEntrega
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.ItemCarrito
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MenuDeHoy
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MetodoPago
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Modalidad
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Pedido
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.PedidoCreado
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Plato
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.PlatoDelCarrito
import com.equipo.sanmarkfood.comensal.domain.model.perfil.Comensal
import com.equipo.sanmarkfood.comensal.domain.model.perfil.Direccion
import com.equipo.sanmarkfood.comensal.domain.repository.AuthRepository
import com.equipo.sanmarkfood.comensal.domain.repository.CarritoRepository
import com.equipo.sanmarkfood.comensal.domain.repository.CartaRepository
import com.equipo.sanmarkfood.comensal.domain.repository.ComensalRepository
import com.equipo.sanmarkfood.comensal.domain.repository.GeocodificacionRepository
import com.equipo.sanmarkfood.comensal.domain.repository.PedidosRepository
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.CambiarCantidadCarritoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.CrearPedidoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarCarritoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarDisponibilidadMenuUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.ObservarMenuDeHoyUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.QuitarDelCarritoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.RetirarMenuVencidoUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.pedidos.UbicarDireccionEntregaUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.perfil.AgregarDireccionUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.perfil.ObservarPerfilUseCase
import com.equipo.sanmarkfood.comensal.ui.theme.AppcomensalTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TuPedidoScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private val carritoInicial = Carrito(
        restauranteId = "rincon",
        restauranteNombre = "Rincón de prueba",
        items = listOf(
            PlatoDelCarrito(platoId = "lomo", nombre = "Lomo saltado", precio = 2400, cantidad = 2),
            PlatoDelCarrito(platoId = "chicha", nombre = "Chicha morada", precio = 800, cantidad = 1),
        ),
    )

    private class CarritoFalso(inicial: Carrito) : CarritoRepository {
        val carrito = MutableStateFlow<Carrito?>(inicial)
        override fun observarCarrito(): Flow<Carrito?> = carrito
        override suspend fun leerCarrito(): Carrito? = carrito.value
        override suspend fun agregar(restauranteId: String, restauranteNombre: String, item: ItemCarrito) = Unit
        override suspend fun cambiarCantidad(clave: String, cantidad: Int) = Unit
        override suspend fun quitar(clave: String) = Unit
        override suspend fun vaciar() {
            carrito.value = null
        }
    }

    private class PedidosFalso : PedidosRepository {
        var enviado: Triple<Carrito, Modalidad, MetodoPago>? = null
        override suspend fun crearPedido(
            carrito: Carrito,
            modalidad: Modalidad,
            metodoPago: MetodoPago,
            direccion: DireccionEntrega?,
        ): PedidoCreado {
            enviado = Triple(carrito, modalidad, metodoPago)
            return PedidoCreado("pedido-1", 101)
        }
        override fun observarPedido(pedidoId: String): Flow<Pedido?> = flowOf(null)
        override fun observarPedidosRecientes(comensalUid: String): Flow<List<Pedido>> = flowOf(emptyList())
        override suspend fun cancelarPedido(pedidoId: String) = Unit
        override fun observarHistorialPedidos(comensalUid: String): Flow<List<Pedido>> = flowOf(emptyList())
    }

    private class ComensalFalso : ComensalRepository {
        override suspend fun obtenerPerfil(uid: String) = Result.success(Comensal(uid = uid))
        override fun observarPerfil(uid: String): Flow<Comensal> = flowOf(Comensal(uid = uid))
        override suspend fun actualizarPerfil(uid: String, nombre: String, telefono: String) = Result.success(Unit)
        override suspend fun actualizarDirecciones(uid: String, direcciones: List<Direccion>) = Result.success(Unit)
        override suspend fun actualizarPreferenciasNotificacion(uid: String, notificarReservas: Boolean, notificarResenas: Boolean) =
            Result.success(Unit)
        override suspend fun subirFoto(uid: String, rutaLocal: String) = Result.success("")
        override suspend fun actualizarFoto(uid: String, fotoUrl: String) = Result.success(Unit)
        override suspend fun eliminarCuenta() = Result.success(Unit)
    }

    private class CartaFalsa : CartaRepository {
        override fun observarCategorias(restauranteId: String): Flow<List<CategoriaCarta>> = flowOf(emptyList())
        override fun observarPlatos(restauranteId: String): Flow<List<Plato>> = flowOf(emptyList())
        override fun observarMenu(restauranteId: String, fecha: String): Flow<MenuDeHoy?> = flowOf(null)
    }

    private class GeocodificacionFalsa : GeocodificacionRepository {
        override suspend fun coordenadasDe(direccion: String) = Coordenadas(-12.0561, -77.0844)
    }

    private class AuthFalso : AuthRepository {
        override val currentUser = SesionUsuario("lucia", "lucia@prueba.test", "Lucía", true, null)
        override suspend fun register(name: String, email: String, password: String) = Result.success(Unit)
        override suspend fun login(email: String, password: String) = Result.success(currentUser)
        override suspend fun loginConGoogle(): Result<SesionUsuario?> = Result.success(null)
        override suspend fun sendVerification() = Result.success(Unit)
        override suspend fun reloadAndCheckVerified() = Result.success(true)
        override suspend fun sendPasswordReset(email: String) = Result.success(Unit)
        override fun logout() = Unit
    }

    private val carrito = CarritoFalso(carritoInicial)
    private val pedidos = PedidosFalso()

    private fun texto(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun abrirPedido() {
        val comensal = ComensalFalso()
        val disponibilidad = ObservarDisponibilidadMenuUseCase(ObservarMenuDeHoyUseCase(CartaFalsa()))
        val viewModel = TuPedidoViewModel(
            ObservarCarritoUseCase(carrito),
            ObservarPerfilUseCase(comensal),
            CambiarCantidadCarritoUseCase(carrito),
            QuitarDelCarritoUseCase(carrito),
            AgregarDireccionUseCase(comensal),
            CrearPedidoUseCase(pedidos, carrito, UbicarDireccionEntregaUseCase(GeocodificacionFalsa())),
            RetirarMenuVencidoUseCase(carrito, disponibilidad),
            AuthFalso(),
        )
        reglaCompose.setContent {
            AppcomensalTheme { TuPedidoScreen(onVolver = {}, onSeguirPedido = {}, viewModel = viewModel) }
        }
    }

    @Test
    fun muestraLosPlatosDelCarritoYElTotal() {
        abrirPedido()

        reglaCompose.onNodeWithText("Lomo saltado").assertExists()
        reglaCompose.onNodeWithText("Chicha morada").assertExists()
        reglaCompose.onAllNodesWithText("S/ 56.00", substring = true).assertCountEquals(3)
    }

    @Test
    fun enRecojoYEfectivoEnviaElPedidoSinPedirHuella() {
        abrirPedido()
        reglaCompose.onNodeWithText(texto(R.string.pedido_recojo)).performScrollTo().performClick()
        reglaCompose.onNodeWithText(texto(R.string.pedido_pago_efectivo)).performScrollTo().performClick()

        val confirmar = texto(R.string.pedido_confirmar).substringBefore("S/").trim()
        reglaCompose.onNodeWithText(confirmar, substring = true).performClick()

        reglaCompose.waitUntil(5_000) { pedidos.enviado != null }
        assertEquals(Triple(carritoInicial, Modalidad.RECOJO, MetodoPago.EFECTIVO), pedidos.enviado)
        reglaCompose.waitUntil(5_000) { carrito.carrito.value == null }
    }
}
