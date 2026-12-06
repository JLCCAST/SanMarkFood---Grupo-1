package com.equipo.sanmarkfood.comensal.presentation.reservas

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.equipo.sanmarkfood.comensal.R
import com.equipo.sanmarkfood.comensal.domain.model.auth.SesionUsuario
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.CategoriaRestaurante
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.HorarioDia
import com.equipo.sanmarkfood.comensal.domain.model.descubrimiento.Restaurante
import com.equipo.sanmarkfood.comensal.domain.model.reservas.AnticipacionRecordatorio
import com.equipo.sanmarkfood.comensal.domain.model.reservas.Recordatorio
import com.equipo.sanmarkfood.comensal.domain.model.reservas.Reserva
import com.equipo.sanmarkfood.comensal.domain.model.reservas.SolicitudReserva
import com.equipo.sanmarkfood.comensal.domain.repository.AuthRepository
import com.equipo.sanmarkfood.comensal.domain.repository.RecordatoriosRepository
import com.equipo.sanmarkfood.comensal.domain.repository.ReservasRepository
import com.equipo.sanmarkfood.comensal.domain.repository.RestauranteRepository
import com.equipo.sanmarkfood.comensal.domain.usecase.descubrimiento.ObservarRestauranteUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.reservas.ObservarOcupacionUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.reservas.ObservarReservasUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.reservas.ProgramarRecordatorioUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.reservas.SolicitarReservaUseCase
import com.equipo.sanmarkfood.comensal.ui.theme.AppcomensalTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ReservarMesaScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private val local = Restaurante(
        id = "rincon",
        nombre = "Rincón de prueba",
        direccion = "Av. Universitaria 1801",
        categoria = CategoriaRestaurante.CRIOLLA,
        ubicacion = null,
        portadaUrl = "",
        logoUrl = "",
        pausado = false,
        calificacionPromedio = null,
        totalResenas = 0,
        horario = listOf("lun", "mar", "mie", "jue", "vie", "sab", "dom")
            .associateWith { HorarioDia(abierto = true, abre = "00:00", cierra = "23:59") },
    )

    private inner class RestaurantesFalso : RestauranteRepository {
        override suspend fun obtenerRestaurantesAprobados(): Result<List<Restaurante>> = Result.success(listOf(local))
        override fun observarRestaurantesAprobados(): Flow<List<Restaurante>> = flowOf(listOf(local))
    }

    private class ReservasFalso : ReservasRepository {
        var solicitud: SolicitudReserva? = null
        override fun observarReservas(comensalUid: String): Flow<List<Reserva>> = flowOf(emptyList())
        override fun observarReserva(reservaId: String): Flow<Reserva?> = flowOf(null)
        override fun observarOcupacion(restauranteId: String, fecha: String): Flow<Map<String, Int>> = flowOf(emptyMap())
        override suspend fun crearReserva(solicitud: SolicitudReserva): String {
            this.solicitud = solicitud
            return "reserva-1"
        }
        override suspend fun modificarReserva(reservaId: String, fecha: String, hora: String) = Unit
        override suspend fun cancelarReserva(reservaId: String) = Unit
    }

    private class RecordatoriosFalso : RecordatoriosRepository {
        override fun programar(recordatorio: Recordatorio, demoraMilis: Long) = Unit
        override fun cancelar(reservaId: String) = Unit
        override fun observarRecordatorios(): Flow<Map<String, AnticipacionRecordatorio>> = flowOf(emptyMap())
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

    private val reservas = ReservasFalso()

    private fun texto(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun abrirReserva(): ReservarMesaViewModel {
        val viewModel = ReservarMesaViewModel(
            SavedStateHandle(mapOf("restauranteId" to local.id)),
            ObservarRestauranteUseCase(RestaurantesFalso()),
            ObservarReservasUseCase(reservas, AuthFalso()),
            ObservarOcupacionUseCase(reservas),
            SolicitarReservaUseCase(reservas),
            ProgramarRecordatorioUseCase(RecordatoriosFalso()),
        )
        reglaCompose.setContent {
            AppcomensalTheme { ReservarMesaScreen(onVolver = {}, onVerActividad = {}, viewModel = viewModel) }
        }
        reglaCompose.waitUntil(5_000) { viewModel.uiState.value.horarios.isNotEmpty() }
        return viewModel
    }

    private fun botonSolicitar() = reglaCompose.onNodeWithText(texto(R.string.reserva_solicitar))

    @Test
    fun soloSePuedeSolicitarDespuesDeElegirUnaHora() {
        val viewModel = abrirReserva()
        botonSolicitar().assertIsNotEnabled()

        val hora = viewModel.uiState.value.horarios.first { !it.lleno }.hora
        reglaCompose.onAllNodesWithText(hora).onFirst().performScrollTo().performClick()

        botonSolicitar().assertIsEnabled()
    }

    @Test
    fun alSolicitarEnviaLaReservaYMuestraLaConfirmacion() {
        val viewModel = abrirReserva()
        val estado = viewModel.uiState.value
        val hora = estado.horarios.first { !it.lleno }.hora
        reglaCompose.onAllNodesWithText(hora).onFirst().performScrollTo().performClick()
        botonSolicitar().performClick()

        reglaCompose.waitUntil(5_000) { reservas.solicitud != null }
        assertEquals(SolicitudReserva(local.id, estado.fecha!!, hora, 2), reservas.solicitud)
        reglaCompose.onNodeWithText(texto(R.string.reserva_enviada_titulo)).assertExists()
    }
}
