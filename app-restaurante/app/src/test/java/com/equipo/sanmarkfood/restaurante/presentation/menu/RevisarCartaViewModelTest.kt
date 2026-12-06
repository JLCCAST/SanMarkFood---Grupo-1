package com.equipo.sanmarkfood.restaurante.presentation.menu

import com.equipo.sanmarkfood.restaurante.domain.model.menu.Categoria
import com.equipo.sanmarkfood.restaurante.domain.model.menu.DatosMenu
import com.equipo.sanmarkfood.restaurante.domain.model.menu.DatosPlato
import com.equipo.sanmarkfood.restaurante.domain.model.menu.ErrorMenu
import com.equipo.sanmarkfood.restaurante.domain.model.menu.EstadoMenu
import com.equipo.sanmarkfood.restaurante.domain.model.menu.MenuDelDia
import com.equipo.sanmarkfood.restaurante.domain.model.menu.OpcionMenu
import com.equipo.sanmarkfood.restaurante.domain.model.menu.OrigenMenu
import com.equipo.sanmarkfood.restaurante.domain.model.menu.Plato
import com.equipo.sanmarkfood.restaurante.domain.model.menu.PlatoLeido
import com.equipo.sanmarkfood.restaurante.domain.repository.LecturaCartaRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.MenuRepository
import com.equipo.sanmarkfood.restaurante.domain.usecase.menu.AgregarPlatosLeidosUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.menu.ObtenerCartaLeidaUseCase
import com.equipo.sanmarkfood.restaurante.presentation.ReglaDespachadorPrincipal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RevisarCartaViewModelTest {

    @get:Rule
    val regla = ReglaDespachadorPrincipal()

    private class LecturaFalsa(private val platos: List<PlatoLeido>) : LecturaCartaRepository {
        override suspend fun leerCarta(foto: String): List<PlatoLeido> = platos
        override fun ultimaLectura(): List<PlatoLeido> = platos
    }

    private class MenuFalso : MenuRepository {
        val creados = mutableListOf<DatosPlato>()
        var error: ErrorMenu? = null
        override fun observarCategorias(): Flow<List<Categoria>> = emptyFlow()
        override suspend fun leerCategorias(): List<Categoria> {
            error?.let { throw it }
            return listOf(Categoria("p", "Platos", 0))
        }
        override suspend fun crearCategoria(nombre: String, orden: Int): Categoria = Categoria("c$orden", nombre, orden)
        override fun observarPlatos(): Flow<List<Plato>> = flowOf(emptyList())
        override suspend fun obtenerPlato(id: String): Plato? = null
        override suspend fun crearPlato(datos: DatosPlato, fotoLocal: String?) {
            creados += datos
        }
        override suspend fun actualizarPlato(plato: Plato, datos: DatosPlato, fotoLocal: String?) = Unit
        override suspend fun eliminarPlato(plato: Plato) = Unit
        override suspend fun cambiarAgotadoPlato(platoId: String, agotadoEl: String?) = Unit
        override fun observarMenu(fecha: String): Flow<MenuDelDia?> = emptyFlow()
        override suspend fun leerMenu(fecha: String): MenuDelDia? = null
        override suspend fun publicarMenu(fecha: String, datos: DatosMenu, origen: OrigenMenu) = Unit
        override suspend fun actualizarMenu(fecha: String, datos: DatosMenu, estado: EstadoMenu) = Unit
        override suspend fun guardarOpcionesMenu(fecha: String, entradas: List<OpcionMenu>, segundos: List<OpcionMenu>) = Unit
    }

    private val leidos = listOf(
        PlatoLeido("Lomo saltado", "24.00", "Platos"),
        PlatoLeido("Tallarines verdes", "", "Platos", precioDudoso = true),
        PlatoLeido("Chicha morada", "8.00", "Bebidas"),
    )
    private val menu = MenuFalso()

    private fun viewModel(platos: List<PlatoLeido> = leidos) = RevisarCartaViewModel(
        ObtenerCartaLeidaUseCase(LecturaFalsa(platos)),
        AgregarPlatosLeidosUseCase(menu),
    )

    @Test
    fun muestraLaLecturaAgrupadaYTodoMarcado() {
        val estado = viewModel().uiState.value

        assertEquals(listOf("Platos", "Bebidas"), estado.secciones.keys.toList())
        assertEquals(3, estado.marcadas)
        assertTrue(estado.filas[1].precioDudoso)
    }

    @Test
    fun corregirElPrecioQuitaElAvisoYDesmarcarCambiaLaCuenta() {
        val vm = viewModel()
        vm.onCambiarPrecio(1, "22")
        vm.onMarcar(2, false)

        val estado = vm.uiState.value
        assertEquals("22", estado.filas[1].precio)
        assertFalse(estado.filas[1].precioDudoso)
        assertEquals(2, estado.marcadas)
    }

    @Test
    fun unaFilaInvalidaSeMarcaYNoSeAgregaNada() {
        val vm = viewModel()
        vm.onAgregar()

        val estado = vm.uiState.value
        assertTrue(estado.error is ErrorMenu.PlatosLeidosInvalidos)
        assertTrue(estado.filas[1].invalida)
        assertFalse(estado.filas[0].invalida)
        assertFalse(estado.agregada)
        assertTrue(menu.creados.isEmpty())
    }

    @Test
    fun agregaSoloLasFilasMarcadas() {
        val vm = viewModel()
        vm.onMarcar(1, false)
        vm.onAgregar()

        assertTrue(vm.uiState.value.agregada)
        assertEquals(listOf("Lomo saltado", "Chicha morada"), menu.creados.map { it.nombre })
    }

    @Test
    fun sinConexionMuestraElErrorYDejaReintentar() {
        menu.error = ErrorMenu.SinConexion
        val vm = viewModel(leidos.filterNot { it.precioDudoso })
        vm.onAgregar()

        assertEquals(ErrorMenu.SinConexion, vm.uiState.value.error)
        assertFalse(vm.uiState.value.agregando)
        assertFalse(vm.uiState.value.agregada)
    }
}
