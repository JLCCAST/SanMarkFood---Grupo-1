package com.equipo.sanmarkfood.restaurante.presentation.panel

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.equipo.sanmarkfood.restaurante.R
import com.equipo.sanmarkfood.restaurante.avisos.puedeMostrarAvisos
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.CategoriaRestaurante
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.DatosLocal
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.EstadoRestaurante
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.Horario
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.Restaurante
import com.equipo.sanmarkfood.restaurante.domain.model.gestion_restaurante.Ubicacion
import com.equipo.sanmarkfood.restaurante.presentation.auth.BotonPrincipal
import com.equipo.sanmarkfood.restaurante.presentation.dashboard.NegocioScreen
import com.equipo.sanmarkfood.restaurante.presentation.gestion_restaurante.EstadoLocal
import com.equipo.sanmarkfood.restaurante.presentation.gestion_restaurante.MensajeErrorRestaurante
import com.equipo.sanmarkfood.restaurante.presentation.menu.CartaScreen
import com.equipo.sanmarkfood.restaurante.presentation.menu.MenuHoyScreen
import com.equipo.sanmarkfood.restaurante.presentation.menu.ModoArmarMenu
import com.equipo.sanmarkfood.restaurante.presentation.menu.SeccionMenu
import com.equipo.sanmarkfood.restaurante.presentation.pedidos.BandejaPedidos
import com.equipo.sanmarkfood.restaurante.presentation.pedidos.CabeceraPedidos
import com.equipo.sanmarkfood.restaurante.presentation.resenas.ResenasScreen
import com.equipo.sanmarkfood.restaurante.presentation.reservas.ReservasScreen
import com.equipo.sanmarkfood.restaurante.ui.theme.ApprestauranteTheme

/**
 * Panel del local con la barra inferior del prototipo: Pedidos · Reservas · Menú · Reseñas · Negocio.
 * Por ahora «Pedidos» muestra el estado del local (R5), «Menú» el menú de hoy (M1) y la carta (M7), y
 * «Negocio» la sección «Tu local» de O6; lo demás muestra un aviso hasta que lleguen HU09, HU12 y HU21.
 */
@Composable
fun PanelLocalScreen(
    onEditarPerfil: () -> Unit,
    onCorregir: () -> Unit,
    onEditarHorario: () -> Unit,
    onAgregarPlato: () -> Unit,
    onEscanearCarta: () -> Unit,
    onAbrirPlato: (platoId: String) -> Unit,
    onArmarMenu: (ModoArmarMenu) -> Unit,
    onFotoPizarra: () -> Unit,
    onEntregarConCodigo: () -> Unit,
    onAbrirPedido: (pedidoId: String) -> Unit,
    onSesionCerrada: () -> Unit,
    viewModel: PanelLocalViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PanelLocalContenido(
        uiState = uiState,
        onElegirPestana = viewModel::onElegirPestana,
        onReintentar = viewModel::onReintentar,
        onCambiarRecepcion = viewModel::onCambiarRecepcion,
        onCargarCarta = viewModel::onCargarCarta,
        onElegirSeccionMenu = viewModel::onElegirSeccionMenu,
        onEditarPerfil = onEditarPerfil,
        onCorregir = onCorregir,
        onEditarHorario = onEditarHorario,
        onAgregarPlato = onAgregarPlato,
        onEscanearCarta = onEscanearCarta,
        onAbrirPlato = onAbrirPlato,
        onArmarMenu = onArmarMenu,
        onFotoPizarra = onFotoPizarra,
        onEntregarConCodigo = onEntregarConCodigo,
        onAbrirPedido = onAbrirPedido,
        onSesionCerrada = onSesionCerrada,
    )
}

@Composable
private fun PanelLocalContenido(
    uiState: PanelLocalUiState,
    onElegirPestana: (PestanaPanel) -> Unit,
    onReintentar: () -> Unit,
    onCambiarRecepcion: (Boolean) -> Unit,
    onCargarCarta: () -> Unit,
    onElegirSeccionMenu: (SeccionMenu) -> Unit,
    onEditarPerfil: () -> Unit,
    onCorregir: () -> Unit,
    onEditarHorario: () -> Unit,
    onAgregarPlato: () -> Unit,
    onEscanearCarta: () -> Unit,
    onAbrirPlato: (platoId: String) -> Unit,
    onArmarMenu: (ModoArmarMenu) -> Unit,
    onFotoPizarra: () -> Unit,
    onEntregarConCodigo: () -> Unit,
    onAbrirPedido: (pedidoId: String) -> Unit,
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PedirPermisoDeAvisos(
        pedir = uiState.restaurante?.estado == EstadoRestaurante.PENDIENTE ||
            uiState.restaurante?.estado == EstadoRestaurante.APROBADO,
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { BarraPanel(actual = uiState.pestana, onElegir = onElegirPestana) },
    ) { relleno ->
        val contenido = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno)
        val aprobado = uiState.restaurante?.estado == EstadoRestaurante.APROBADO
        val rechazado = uiState.restaurante?.estado == EstadoRestaurante.RECHAZADO
        when (uiState.pestana) {
            PestanaPanel.PEDIDOS -> PestanaPedidos(
                uiState = uiState,
                onReintentar = onReintentar,
                onCambiarRecepcion = onCambiarRecepcion,
                onCorregir = onCorregir,
                onCargarCarta = onCargarCarta,
                onEntregarConCodigo = onEntregarConCodigo,
                onAbrirPedido = onAbrirPedido,
                modifier = contenido,
            )
            PestanaPanel.RESERVAS -> {
                val horario = uiState.restaurante?.horario
                if (aprobado && horario != null) {
                    ReservasScreen(horario = horario, onEditarHorario = onEditarHorario, modifier = contenido)
                } else {
                    PestanaProvisional(
                        icono = R.drawable.ic_reservas,
                        texto = stringResource(R.string.provisional_reservas_pendiente),
                        modifier = contenido,
                    )
                }
            }
            PestanaPanel.MENU -> when (uiState.seccionMenu) {
                SeccionMenu.HOY -> MenuHoyScreen(
                    onElegirSeccion = onElegirSeccionMenu,
                    onArmarMenu = onArmarMenu,
                    onFotoPizarra = onFotoPizarra,
                    modifier = contenido,
                )
                SeccionMenu.CARTA -> CartaScreen(
                    onElegirSeccion = onElegirSeccionMenu,
                    onAgregarPlato = onAgregarPlato,
                    onEscanearCarta = onEscanearCarta,
                    onAbrirPlato = onAbrirPlato,
                    modifier = contenido,
                )
            }
            PestanaPanel.RESENAS -> if (aprobado) {
                ResenasScreen(modifier = contenido)
            } else {
                PestanaProvisional(
                    icono = R.drawable.ic_resenas,
                    texto = stringResource(R.string.provisional_resenas_pendiente),
                    modifier = contenido,
                )
            }
            PestanaPanel.NEGOCIO -> NegocioScreen(
                conIndicadores = aprobado,
                // Rechazado, cambiar los datos es corregirlos: termina en «Guardar y reenviar a revisión» (R7).
                onEditarPerfil = if (rechazado) onCorregir else onEditarPerfil,
                onEditarHorario = onEditarHorario,
                onSesionCerrada = onSesionCerrada,
                modifier = contenido,
            )
        }
    }
}

@Composable
private fun PestanaPedidos(
    uiState: PanelLocalUiState,
    onReintentar: () -> Unit,
    onCambiarRecepcion: (Boolean) -> Unit,
    onCorregir: () -> Unit,
    onCargarCarta: () -> Unit,
    onEntregarConCodigo: () -> Unit,
    onAbrirPedido: (pedidoId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val restaurante = uiState.restaurante
    val error = uiState.error
    when {
        error != null -> Column(
            modifier = modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MensajeErrorRestaurante(error = error)
            BotonPrincipal(texto = stringResource(R.string.arranque_reintentar), onClick = onReintentar)
        }
        restaurante == null -> Box(modifier = modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        // Solo un local aprobado puede pausar: mientras está en revisión no recibe pedidos de todas formas.
        restaurante.estado == EstadoRestaurante.APROBADO -> Column(modifier = modifier) {
            CabeceraPedidos(
                recibiendo = !restaurante.pausado,
                cambiando = uiState.cambiandoPausa,
                error = uiState.errorPausa,
                onCambiarRecepcion = onCambiarRecepcion,
                onEntregarConCodigo = onEntregarConCodigo,
            )
            BandejaPedidos(
                onEntregarConCodigo = onEntregarConCodigo,
                onAbrirPedido = onAbrirPedido,
                modifier = Modifier.weight(1f),
            )
        }
        else -> EstadoLocal(
            restaurante = restaurante,
            platosEnCarta = uiState.platosEnCarta,
            onCorregir = onCorregir,
            onCargarCarta = onCargarCarta,
            modifier = modifier,
        )
    }
}

// Aviso de las pestañas que todavía no existen. Cada HU reemplaza la suya.
@Composable
private fun PestanaProvisional(@DrawableRes icono: Int, texto: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PedirPermisoDeAvisos(pedir: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(pedir) {
        if (pedir && !puedeMostrarAvisos(context)) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun BarraPanel(actual: PestanaPanel, onElegir: (PestanaPanel) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        PestanaPanel.entries.forEach { pestana ->
            NavigationBarItem(
                selected = pestana == actual,
                onClick = { onElegir(pestana) },
                icon = { Icon(painter = painterResource(pestana.icono), contentDescription = null) },
                // labelMedium del tema es el de las etiquetas en mayúsculas (con espaciado), no sirve aquí.
                label = { Text(text = stringResource(pestana.etiqueta), style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

private val restauranteDeEjemplo = Restaurante(
    datos = DatosLocal(
        nombre = "La Sazón de Doña Carmen",
        categoria = CategoriaRestaurante.CRIOLLA,
        direccion = "Av. Venezuela 3450",
        ubicacion = Ubicacion.CiudadUniversitaria,
        telefono = "987654321",
        portadaUrl = null,
        logoUrl = null,
    ),
    estado = EstadoRestaurante.APROBADO,
    horario = Horario.PorDefecto,
    rechazo = null,
    pausado = false,
)

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PanelLocalPreview() {
    ApprestauranteTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PanelLocalContenido(
                uiState = PanelLocalUiState(
                    pestana = PestanaPanel.PEDIDOS,
                    restaurante = restauranteDeEjemplo,
                    platosEnCarta = 5,
                ),
                onElegirPestana = {},
                onReintentar = {},
                onCambiarRecepcion = {},
                onCargarCarta = {},
                onElegirSeccionMenu = {},
                onEditarPerfil = {},
                onCorregir = {},
                onEditarHorario = {},
                onAgregarPlato = {},
                onEscanearCarta = {},
                onAbrirPlato = {},
                onArmarMenu = {},
                onFotoPizarra = {},
                onEntregarConCodigo = {},
                onAbrirPedido = {},
                onSesionCerrada = {},
            )
        }
    }
}
