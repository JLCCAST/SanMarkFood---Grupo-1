package com.equipo.sanmarkfood.restaurante.presentation.auth

import com.equipo.sanmarkfood.restaurante.domain.model.auth.ErrorAuth
import com.equipo.sanmarkfood.restaurante.domain.model.auth.EstadoSesion
import com.equipo.sanmarkfood.restaurante.domain.model.auth.Rol
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.DatosLocal
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.Horario
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.Restaurante
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.TipoFoto
import com.equipo.sanmarkfood.restaurante.domain.repository.AuthRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.DispositivosRepository
import com.equipo.sanmarkfood.restaurante.domain.repository.RestauranteRepository
import com.equipo.sanmarkfood.restaurante.domain.usecase.auth.IniciarSesionConGoogleUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.auth.IniciarSesionUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.auth.ObtenerEstadoSesionUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.auth.RecuperarContrasenaUseCase
import com.equipo.sanmarkfood.restaurante.domain.usecase.auth.RegistrarDispositivoUseCase
import com.equipo.sanmarkfood.restaurante.presentation.ReglaDespachadorPrincipal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InicioSesionViewModelTest {

    @get:Rule
    val regla = ReglaDespachadorPrincipal()

    private class AuthFalso : AuthRepository {
        var sesion: EstadoSesion = EstadoSesion.Activa(Rol.RESTAURANTE)
        var error: Exception? = null
        var conGoogle = true
        var intentos = 0
        var cerrada = false
        var recuperacion: String? = null
        override suspend fun registrar(correo: String, contrasena: String) = Unit
        override suspend fun enviarVerificacion() = Unit
        override suspend fun correoVerificado(): Boolean = true
        override suspend fun iniciarSesion(correo: String, contrasena: String) {
            intentos++
            error?.let { throw it }
        }
        override suspend fun iniciarSesionConGoogle(): Boolean = conGoogle
        override suspend fun estadoSesion(): EstadoSesion = sesion
        override fun cerrarSesion() {
            cerrada = true
        }
        override suspend fun eliminarCuenta() = Unit
        override suspend fun enviarRecuperacion(correo: String) {
            recuperacion = correo
        }
    }

    private class DispositivosFalso : DispositivosRepository {
        var registros = 0
        override fun registrar() {
            registros++
        }
        override fun renovar(token: String) = Unit
        override fun olvidar() = Unit
    }

    private class RestaurantesSinLocal : RestauranteRepository {
        override suspend fun obtener(): Restaurante? = null
        override fun observar(): Flow<Restaurante?> = emptyFlow()
        override suspend fun guardarDatos(datos: DatosLocal) = Unit
        override suspend fun guardarDatosYPedirRevision(datos: DatosLocal) = Unit
        override suspend fun subirFoto(tipo: TipoFoto, imagenLocal: String, alAvanzar: (fraccion: Float) -> Unit): String = ""
        override suspend fun enviarARevision(horario: Horario) = Unit
        override suspend fun reenviarARevision(datos: DatosLocal) = Unit
        override suspend fun guardarHorario(horario: Horario) = Unit
        override suspend fun cambiarPausa(pausado: Boolean) = Unit
    }

    private val auth = AuthFalso()
    private val dispositivos = DispositivosFalso()

    private fun viewModel(): InicioSesionViewModel {
        val estado = ObtenerEstadoSesionUseCase(auth, RestaurantesSinLocal())
        return InicioSesionViewModel(
            IniciarSesionUseCase(auth, estado),
            IniciarSesionConGoogleUseCase(auth, estado),
            RecuperarContrasenaUseCase(auth),
            RegistrarDispositivoUseCase(dispositivos),
        )
    }

    private fun InicioSesionViewModel.escribir(correo: String, contrasena: String) {
        onCambiarCorreo(correo)
        onCambiarContrasena(contrasena)
    }

    @Test
    fun conCamposVaciosMuestraElErrorSinLlamarAFirebase() {
        val vm = viewModel()
        vm.escribir(" ", "")
        vm.onIniciarSesion()

        assertEquals(ErrorAuth.CamposVacios, vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargando)
        assertEquals(0, auth.intentos)
    }

    @Test
    fun unLocalSinAltaTerminadaVaAlAltaYRegistraElCelular() {
        val vm = viewModel()
        vm.escribir("criolla@datos.sanmarkfood.test", "secreta")
        vm.onIniciarSesion()

        assertEquals(EstadoSesion.SinLocal, vm.uiState.value.sesion)
        assertNull(vm.uiState.value.error)
        assertEquals(1, dispositivos.registros)
    }

    @Test
    fun elAdministradorEntraSinRegistrarElCelular() {
        auth.sesion = EstadoSesion.Activa(Rol.ADMINISTRADOR)
        val vm = viewModel()
        vm.escribir("admin@prueba.test", "secreta")
        vm.onIniciarSesion()

        assertEquals(EstadoSesion.Activa(Rol.ADMINISTRADOR), vm.uiState.value.sesion)
        assertEquals(0, dispositivos.registros)
    }

    @Test
    fun unaCuentaDeComensalSeRechazaYCierraLaSesion() {
        auth.sesion = EstadoSesion.Activa(Rol.COMENSAL)
        val vm = viewModel()
        vm.escribir("lucia@datos.sanmarkfood.test", "secreta")
        vm.onIniciarSesion()

        assertEquals(ErrorAuth.CuentaDeComensal, vm.uiState.value.error)
        assertNull(vm.uiState.value.sesion)
        assertTrue(auth.cerrada)
    }

    @Test
    fun conCredencialesInvalidasMuestraElErrorYAlEscribirSeBorra() {
        auth.error = ErrorAuth.CredencialesInvalidas
        val vm = viewModel()
        vm.escribir("criolla@datos.sanmarkfood.test", "mala")
        vm.onIniciarSesion()

        assertEquals(ErrorAuth.CredencialesInvalidas, vm.uiState.value.error)
        vm.onCambiarContrasena("otra")
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun siSeCancelaGoogleNoHaySesionNiError() {
        auth.conGoogle = false
        val vm = viewModel()
        vm.onContinuarConGoogle()

        assertNull(vm.uiState.value.sesion)
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargandoGoogle)
    }

    @Test
    fun elEnlaceDeRecuperacionSeEnviaAlCorreoEscrito() {
        val vm = viewModel()
        vm.onCambiarCorreo(" criolla@datos.sanmarkfood.test ")
        vm.onAbrirRecuperacion()
        vm.onEnviarEnlace()

        assertEquals("criolla@datos.sanmarkfood.test", auth.recuperacion)
        assertTrue(vm.uiState.value.recuperacion?.enviado == true)
    }
}
