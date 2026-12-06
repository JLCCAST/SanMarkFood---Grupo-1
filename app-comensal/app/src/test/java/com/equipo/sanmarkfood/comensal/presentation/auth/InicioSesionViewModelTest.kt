package com.equipo.sanmarkfood.comensal.presentation.auth

import com.equipo.sanmarkfood.comensal.domain.model.auth.ErrorAuth
import com.equipo.sanmarkfood.comensal.domain.model.auth.SesionUsuario
import com.equipo.sanmarkfood.comensal.domain.repository.AuthRepository
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.IniciarSesionConGoogleUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.IniciarSesionUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.ValidarCorreoUseCase
import com.equipo.sanmarkfood.comensal.presentation.ReglaDespachadorPrincipal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class InicioSesionViewModelTest {

    @get:Rule
    val regla = ReglaDespachadorPrincipal()

    private class AuthFalso : AuthRepository {
        var resultado: Result<SesionUsuario> = Result.success(sesion(verificado = true))
        var google: Result<SesionUsuario?> = Result.success(null)
        var intentos = 0
        override val currentUser: SesionUsuario? = null
        override suspend fun register(name: String, email: String, password: String): Result<Unit> = Result.success(Unit)
        override suspend fun login(email: String, password: String): Result<SesionUsuario> {
            intentos++
            return resultado
        }
        override suspend fun loginConGoogle(): Result<SesionUsuario?> = google
        override suspend fun sendVerification(): Result<Unit> = Result.success(Unit)
        override suspend fun reloadAndCheckVerified(): Result<Boolean> = Result.success(true)
        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)
        override fun logout() = Unit
    }

    private val auth = AuthFalso()
    private val gestor = GestorSesion(auth)
    private val vm = InicioSesionViewModel(
        IniciarSesionUseCase(auth, ValidarCorreoUseCase()),
        IniciarSesionConGoogleUseCase(auth),
        gestor,
    )

    @Test
    fun conCamposVaciosMuestraElErrorSinLlamarAFirebase() {
        vm.login("", "")

        assertEquals(ErrorAuth.CamposVacios, vm.uiState.value.error)
        assertEquals(0, auth.intentos)
    }

    @Test
    fun conUnCorreoMalEscritoMuestraElError() {
        vm.login("lucia@", "secreta1")

        assertEquals(ErrorAuth.CorreoInvalido, vm.uiState.value.error)
        assertEquals(0, auth.intentos)
    }

    @Test
    fun conCorreoVerificadoEntraALaApp() {
        vm.login(" lucia@datos.sanmarkfood.test ", "secreta1")

        assertEquals(EstadoSesion.Autenticado, gestor.estado.value)
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun sinVerificarVaAConfirmarElCorreo() {
        auth.resultado = Result.success(sesion(verificado = false))
        vm.login("lucia@datos.sanmarkfood.test", "secreta1")

        assertEquals(EstadoSesion.PorVerificar("lucia@datos.sanmarkfood.test"), gestor.estado.value)
    }

    @Test
    fun unaCuentaDeRestauranteSeRechazaYAlLimpiarSeBorraElError() {
        auth.resultado = Result.failure(ErrorAuth.CuentaDeOtroRol)
        vm.login("criolla@datos.sanmarkfood.test", "secreta1")

        assertEquals(ErrorAuth.CuentaDeOtroRol, vm.uiState.value.error)
        assertEquals(EstadoSesion.SinSesion, gestor.estado.value)
        vm.limpiarError()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun siSeCancelaGoogleQuedaSinSesionYSinError() {
        vm.continuarConGoogle()

        assertEquals(EstadoSesion.SinSesion, gestor.estado.value)
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargandoGoogle)
    }

    @Test
    fun explorarSinCuentaEntraComoInvitado() {
        vm.continuarComoInvitado()

        assertEquals(EstadoSesion.Invitado, gestor.estado.value)
    }

    private companion object {
        fun sesion(verificado: Boolean) = SesionUsuario(
            uid = "lucia",
            correo = "lucia@datos.sanmarkfood.test",
            nombre = "Lucía",
            correoVerificado = verificado,
            fechaCreacion = null,
        )
    }
}
