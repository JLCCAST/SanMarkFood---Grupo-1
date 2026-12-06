package com.equipo.sanmarkfood.comensal.presentation.auth

import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.equipo.sanmarkfood.comensal.R
import com.equipo.sanmarkfood.comensal.domain.model.auth.ErrorAuth
import com.equipo.sanmarkfood.comensal.domain.model.auth.SesionUsuario
import com.equipo.sanmarkfood.comensal.domain.repository.AuthRepository
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.RegistrarCuentaUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.ValidarContrasenaRegistroUseCase
import com.equipo.sanmarkfood.comensal.domain.usecase.auth.ValidarCorreoUseCase
import com.equipo.sanmarkfood.comensal.ui.theme.AppcomensalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RegistroScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private class AuthFalso : AuthRepository {
        var registro: Result<Unit> = Result.success(Unit)
        var registrado: Triple<String, String, String>? = null
        override val currentUser: SesionUsuario? = null
        override suspend fun register(name: String, email: String, password: String): Result<Unit> {
            registrado = Triple(name, email, password)
            return registro
        }
        override suspend fun login(email: String, password: String): Result<SesionUsuario> = Result.failure(ErrorAuth.Desconocido)
        override suspend fun loginConGoogle(): Result<SesionUsuario?> = Result.success(null)
        override suspend fun sendVerification(): Result<Unit> = Result.success(Unit)
        override suspend fun reloadAndCheckVerified(): Result<Boolean> = Result.success(false)
        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)
        override fun logout() = Unit
    }

    private val auth = AuthFalso()
    private val gestor = GestorSesion(auth)

    private fun texto(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun abrirRegistro() {
        val viewModel = RegistroViewModel(
            RegistrarCuentaUseCase(auth, ValidarCorreoUseCase(), ValidarContrasenaRegistroUseCase()),
            gestor,
        )
        reglaCompose.setContent {
            AppcomensalTheme { RegistroScreen(onIrAInicioSesion = {}, viewModel = viewModel) }
        }
    }

    private fun escribir(campo: Int, valor: String) {
        reglaCompose.onAllNodes(hasSetTextAction())[campo].performScrollTo().performTextInput(valor)
    }

    private fun llenarFormulario(contrasena: String = "sanmarcos1") {
        escribir(NOMBRE, "Lucía")
        escribir(CORREO, "lucia@prueba.test")
        escribir(CONTRASENA, contrasena)
    }

    private fun aceptarTerminos() {
        reglaCompose.onNode(hasClickAction() and hasText(texto(R.string.politica_privacidad), substring = true))
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun botonCrear() = reglaCompose.onNodeWithText(texto(R.string.registro_boton_crear)).performScrollTo()

    @Test
    fun elBotonSeHabilitaSoloConTodoCompleto() {
        abrirRegistro()
        botonCrear().assertIsNotEnabled()

        llenarFormulario(contrasena = "corta1")
        aceptarTerminos()
        botonCrear().assertIsNotEnabled()

        escribir(CONTRASENA, "234")
        botonCrear().assertIsEnabled()
    }

    @Test
    fun alCrearLaCuentaPideConfirmarElCorreo() {
        abrirRegistro()
        llenarFormulario()
        aceptarTerminos()
        botonCrear().performClick()
        reglaCompose.waitForIdle()

        assertEquals(Triple("Lucía", "lucia@prueba.test", "sanmarcos1"), auth.registrado)
        assertEquals(EstadoSesion.PorVerificar("lucia@prueba.test", enviadoAhora = true), gestor.estado.value)
    }

    @Test
    fun siElCorreoYaExisteMuestraElError() {
        auth.registro = Result.failure(ErrorAuth.CorreoYaRegistrado)
        abrirRegistro()
        llenarFormulario()
        aceptarTerminos()
        botonCrear().performClick()

        reglaCompose.onNodeWithText(texto(R.string.error_correo_en_uso)).assertExists()
        assertEquals(EstadoSesion.SinSesion, gestor.estado.value)
    }

    private companion object {
        const val NOMBRE = 0
        const val CORREO = 1
        const val CONTRASENA = 2
    }
}
