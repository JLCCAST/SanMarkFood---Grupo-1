package com.equipo.sanmarkfood.restaurante.presentation.admin.moderacion

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.equipo.sanmarkfood.restaurante.R
import com.equipo.sanmarkfood.restaurante.domain.model.admin.DecisionModeracion
import com.equipo.sanmarkfood.restaurante.domain.model.admin.MotivoReporte
import com.equipo.sanmarkfood.restaurante.domain.model.admin.ResenaReportada
import com.equipo.sanmarkfood.restaurante.presentation.admin.CabeceraAdministracion
import com.equipo.sanmarkfood.restaurante.presentation.admin.MensajeErrorAdmin
import com.equipo.sanmarkfood.restaurante.presentation.admin.mensaje
import com.equipo.sanmarkfood.restaurante.presentation.auth.BotonPrincipal
import com.equipo.sanmarkfood.restaurante.presentation.resenas.Estrellas
import com.equipo.sanmarkfood.restaurante.ui.theme.ApprestauranteTheme

@Composable
fun ModeracionScreen(
    onSalir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ModeracionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ModeracionContenido(
        uiState = uiState,
        onSalir = onSalir,
        onReintentar = viewModel::onReintentar,
        onMantener = viewModel::onMantener,
        onEliminar = viewModel::onEliminar,
        onAvisoMostrado = viewModel::onAvisoMostrado,
        modifier = modifier,
    )
    uiState.confirmarEliminar?.let { reportada ->
        DialogoEliminar(
            comensal = nombreDelComensal(reportada),
            onConfirmar = viewModel::onConfirmarEliminar,
            onVolver = viewModel::onCancelarEliminar,
        )
    }
}

@Composable
private fun ModeracionContenido(
    uiState: ModeracionUiState,
    onSalir: () -> Unit,
    onReintentar: () -> Unit,
    onMantener: (ResenaReportada) -> Unit,
    onEliminar: (ResenaReportada) -> Unit,
    onAvisoMostrado: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val avisos = remember { SnackbarHostState() }
    val aviso = uiState.aviso
    val textoAviso = aviso?.let { textoDelAviso(it) }
    val ok = stringResource(R.string.moderacion_ok)
    LaunchedEffect(aviso) {
        if (textoAviso != null) {
            avisos.showSnackbar(textoAviso, actionLabel = ok, duration = SnackbarDuration.Long)
            onAvisoMostrado()
        }
    }

    Box(modifier = modifier) {
        ListaReportadas(
            uiState = uiState,
            onSalir = onSalir,
            onReintentar = onReintentar,
            onMantener = onMantener,
            onEliminar = onEliminar,
        )
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ListaReportadas(
    uiState: ModeracionUiState,
    onSalir: () -> Unit,
    onReintentar: () -> Unit,
    onMantener: (ResenaReportada) -> Unit,
    onEliminar: (ResenaReportada) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CabeceraAdministracion(
            titulo = stringResource(R.string.moderacion_titulo),
            subtitulo = stringResource(R.string.moderacion_subtitulo),
            onSalir = onSalir,
        )

        val error = uiState.error
        when {
            uiState.cargando -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            error != null -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MensajeErrorAdmin(error = error)
                BotonPrincipal(texto = stringResource(R.string.arranque_reintentar), onClick = onReintentar)
            }

            uiState.reportadas.isEmpty() -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.moderacion_vacio_titulo),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.moderacion_vacio_texto),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.reportadas, key = { it.clave }) { reportada ->
                    TarjetaReportada(
                        reportada = reportada,
                        enProceso = reportada.clave in uiState.enProceso,
                        onMantener = { onMantener(reportada) },
                        onEliminar = { onEliminar(reportada) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaReportada(
    reportada: ResenaReportada,
    enProceso: Boolean,
    onMantener: () -> Unit,
    onEliminar: () -> Unit,
) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(
                    R.string.moderacion_autor_local,
                    nombreDelComensal(reportada),
                    reportada.restauranteNombre.ifBlank { stringResource(R.string.moderacion_local) },
                ),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Estrellas(cantidad = reportada.estrellas)
        }
        Text(
            text = reportada.comentario ?: stringResource(R.string.moderacion_sin_comentario),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (reportada.comentario != null) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = pluralStringResource(R.plurals.moderacion_reportes, reportada.reportes, reportada.reportes),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            reportada.motivoPrincipal?.let { motivo ->
                Text(
                    text = stringResource(motivo.etiqueta()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (enProceso) {
            Box(modifier = Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onMantener, modifier = Modifier.weight(1f).height(44.dp)) {
                    Text(text = stringResource(R.string.moderacion_mantener), style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onEliminar,
                    modifier = Modifier.weight(1f).height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(text = stringResource(R.string.moderacion_eliminar), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DialogoEliminar(comensal: String, onConfirmar: () -> Unit, onVolver: () -> Unit) {
    AlertDialog(
        onDismissRequest = onVolver,
        title = { Text(stringResource(R.string.moderacion_eliminar_titulo, comensal)) },
        text = { Text(stringResource(R.string.moderacion_eliminar_texto)) },
        confirmButton = {
            TextButton(
                onClick = onConfirmar,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(R.string.moderacion_eliminar_confirmar))
            }
        },
        dismissButton = {
            TextButton(onClick = onVolver) { Text(stringResource(R.string.moderacion_volver)) }
        },
    )
}

@Composable
private fun nombreDelComensal(reportada: ResenaReportada): String =
    reportada.comensalNombre.ifBlank { stringResource(R.string.moderacion_comensal) }

@Composable
private fun textoDelAviso(aviso: AvisoModeracion): String = when (aviso) {
    is AvisoModeracion.Hecha -> stringResource(
        if (aviso.decision == DecisionModeracion.ELIMINAR) R.string.moderacion_eliminada else R.string.moderacion_mantenida,
        aviso.comensal.ifBlank { stringResource(R.string.moderacion_comensal) },
    )
    is AvisoModeracion.Fallo -> stringResource(aviso.error.mensaje())
}

@StringRes
internal fun MotivoReporte.etiqueta(): Int = when (this) {
    MotivoReporte.OFENSIVO -> R.string.moderacion_motivo_ofensivo
    MotivoReporte.FALSO -> R.string.moderacion_motivo_falso
    MotivoReporte.SPAM -> R.string.moderacion_motivo_spam
    MotivoReporte.OTRO -> R.string.moderacion_motivo_otro
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ModeracionPreview() {
    ApprestauranteTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ModeracionContenido(
                uiState = ModeracionUiState(
                    cargando = false,
                    reportadas = listOf(
                        ResenaReportada(
                            restauranteId = "1",
                            restauranteNombre = "Chifa Dragón Dorado",
                            resenaId = "a",
                            comensalNombre = "Usuario 4471",
                            estrellas = 1,
                            comentario = "[Reseña con insultos hacia el personal del local]",
                            reportes = 3,
                            motivos = mapOf(MotivoReporte.OFENSIVO to 3),
                            ultimoReporteEn = 0L,
                        ),
                        ResenaReportada(
                            restauranteId = "2",
                            restauranteNombre = "Verde Campus",
                            resenaId = "b",
                            comensalNombre = "Marco L.",
                            estrellas = 1,
                            comentario = "El ceviche estaba malogrado, no pidan aquí.",
                            reportes = 1,
                            motivos = mapOf(MotivoReporte.FALSO to 1),
                            ultimoReporteEn = 0L,
                        ),
                    ),
                ),
                onSalir = {},
                onReintentar = {},
                onMantener = {},
                onEliminar = {},
                onAvisoMostrado = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
