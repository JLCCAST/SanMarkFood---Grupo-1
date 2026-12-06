package com.equipo.sanmarkfood.restaurante.presentation.resenas

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.equipo.sanmarkfood.restaurante.R
import com.equipo.sanmarkfood.restaurante.domain.model.menu.inicioDeHoy
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.CalificacionLocal
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.ErrorResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.FiltroResenas
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.Resena
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.SentimientoResena
import com.equipo.sanmarkfood.restaurante.domain.model.resenas.VotoPlato
import com.equipo.sanmarkfood.restaurante.presentation.admin.fechaCorta
import com.equipo.sanmarkfood.restaurante.presentation.auth.BotonPrincipal
import com.equipo.sanmarkfood.restaurante.presentation.auth.CampoFormulario
import com.equipo.sanmarkfood.restaurante.ui.theme.ApprestauranteTheme
import com.equipo.sanmarkfood.restaurante.ui.theme.extendedColors
import java.util.Date
import java.util.Locale

private const val MILIS_POR_DIA = 86_400_000L

@Composable
fun ResenasScreen(
    modifier: Modifier = Modifier,
    viewModel: ResenasViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ResenasContenido(
        uiState = uiState,
        onElegirFiltro = viewModel::onElegirFiltro,
        onReintentar = viewModel::onReintentar,
        onResponder = viewModel::onResponder,
        onCambiarRespuesta = viewModel::onCambiarRespuesta,
        onCerrarHoja = viewModel::onCerrarHoja,
        onPublicarRespuesta = viewModel::onPublicarRespuesta,
        onAvisoMostrado = viewModel::onAvisoMostrado,
        modifier = modifier,
    )
}

@Composable
private fun ResenasContenido(
    uiState: ResenasUiState,
    onElegirFiltro: (FiltroResenas) -> Unit,
    onReintentar: () -> Unit,
    onResponder: (Resena) -> Unit,
    onCambiarRespuesta: (String) -> Unit,
    onCerrarHoja: () -> Unit,
    onPublicarRespuesta: () -> Unit,
    onAvisoMostrado: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val avisos = remember { SnackbarHostState() }
    val aviso = uiState.aviso
    val textoAviso = aviso?.let { textoDelAviso(it) }
    val ok = stringResource(R.string.resenas_ok)
    LaunchedEffect(aviso) {
        if (textoAviso != null) {
            avisos.showSnackbar(textoAviso, actionLabel = ok, duration = SnackbarDuration.Long)
            onAvisoMostrado()
        }
    }

    Box(modifier = modifier) {
        ListaConCabecera(
            uiState = uiState,
            onElegirFiltro = onElegirFiltro,
            onReintentar = onReintentar,
            onResponder = onResponder,
        )
        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }
    uiState.hojaResponder?.let { hoja ->
        HojaResponderResena(
            hoja = hoja,
            onCambiarRespuesta = onCambiarRespuesta,
            onCerrar = onCerrarHoja,
            onPublicar = onPublicarRespuesta,
        )
    }
}

@Composable
private fun ListaConCabecera(
    uiState: ResenasUiState,
    onElegirFiltro: (FiltroResenas) -> Unit,
    onReintentar: () -> Unit,
    onResponder: (Resena) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.resenas_titulo),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.displaySmall,
        )
        uiState.calificacion?.takeIf { it.total > 0 }?.let { CabeceraCalificacion(it) }
        FiltrosResenas(
            actual = uiState.filtro,
            sinResponder = uiState.cantidad(FiltroResenas.SIN_RESPONDER),
            negativas = uiState.cantidad(FiltroResenas.NEGATIVAS),
            onElegir = onElegirFiltro,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        val error = uiState.error
        when {
            error != null -> ErrorConReintento(error = error, onReintentar = onReintentar, modifier = Modifier.weight(1f))
            uiState.cargando -> Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            else -> ListaResenas(uiState = uiState, onResponder = onResponder, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CabeceraCalificacion(calificacion: CalificacionLocal) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(text = conUnDecimal(calificacion.promedio), style = MaterialTheme.typography.displayMedium)
            Text(
                text = pluralStringResource(R.plurals.resenas_total, calificacion.total, calificacion.total),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        calificacion.resumenIA?.let { resumen ->
            Text(
                text = stringResource(R.string.resenas_resumen_ia, resumen),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun FiltrosResenas(
    actual: FiltroResenas,
    sinResponder: Int,
    negativas: Int,
    onElegir: (FiltroResenas) -> Unit,
) {
    val colores = MaterialTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FiltroResenas.entries.forEach { filtro ->
            val seleccionado = filtro == actual
            FilterChip(
                selected = seleccionado,
                onClick = { onElegir(filtro) },
                label = {
                    Text(
                        text = when (filtro) {
                            FiltroResenas.TODAS -> stringResource(R.string.resenas_filtro_todas)
                            FiltroResenas.SIN_RESPONDER -> stringResource(R.string.resenas_filtro_sin_responder, sinResponder)
                            FiltroResenas.NEGATIVAS -> stringResource(R.string.resenas_filtro_negativas, negativas)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                modifier = Modifier.height(36.dp),
                colors = FilterChipDefaults.filterChipColors(
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = colores.pizarra,
                    selectedLabelColor = colores.sobreSuperficieFija,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = seleccionado,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = colores.pizarra,
                ),
            )
        }
    }
}

@Composable
private fun ListaResenas(uiState: ResenasUiState, onResponder: (Resena) -> Unit, modifier: Modifier = Modifier) {
    val visibles = uiState.visibles
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
    ) {
        if (uiState.sinConexion) {
            item { AvisoSinConexion() }
        }
        if (visibles.isEmpty()) {
            item { EstadoVacio(sinResenas = uiState.resenas.isEmpty(), filtro = uiState.filtro) }
        }
        itemsIndexed(visibles, key = { _, resena -> resena.id }) { indice, resena ->
            if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TarjetaResena(resena = resena, onResponder = { onResponder(resena) })
        }
    }
}

@Composable
private fun TarjetaResena(resena: Resena, onResponder: () -> Unit) {
    val nombre = resena.comensalNombre.ifBlank { stringResource(R.string.resenas_comensal) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Avatar(nombre = nombre)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = nombre, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = fechaRelativa(resena.creadoEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Estrellas(cantidad = resena.estrellas)
        }
        if (resena.negativa) EtiquetaNegativa(motivo = resena.motivo)
        resena.comentario?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
        if (resena.platos.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                resena.platos.forEach { voto -> ChipPlato(voto = voto) }
            }
        }
        val respuesta = resena.respuesta
        if (respuesta != null) {
            BloqueRespuesta(respuesta = respuesta)
        } else {
            OutlinedButton(
                onClick = onResponder,
                modifier = Modifier.height(40.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            ) {
                Text(text = stringResource(R.string.resenas_responder), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HojaResponderResena(
    hoja: HojaResponder,
    onCambiarRespuesta: (String) -> Unit,
    onCerrar: () -> Unit,
    onPublicar: () -> Unit,
) {
    val nombre = hoja.resena.comensalNombre.ifBlank { stringResource(R.string.resenas_comensal) }
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outline) },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.resenas_hoja_titulo, nombre),
                style = MaterialTheme.typography.headlineSmall,
            )
            hoja.resena.comentario?.let { comentario ->
                Text(
                    text = stringResource(R.string.resenas_cita, comentario),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CampoFormulario(
                etiqueta = stringResource(R.string.resenas_tu_respuesta_publica),
                valor = hoja.texto,
                onValorChange = onCambiarRespuesta,
                tipoTeclado = KeyboardType.Text,
                capitalizacion = KeyboardCapitalization.Sentences,
                ejemplo = stringResource(R.string.resenas_respuesta_ejemplo),
                mensaje = stringResource(R.string.resenas_respuesta_ayuda, nombre),
                minLineas = 4,
            )
            hoja.error?.let {
                Text(
                    text = stringResource(it.mensaje()),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = onCerrar, enabled = !hoja.enviando, modifier = Modifier.height(48.dp)) {
                    Text(text = stringResource(R.string.resenas_cancelar), style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onPublicar,
                    enabled = hoja.completa && !hoja.enviando,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    if (hoja.enviando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = LocalContentColor.current,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(text = stringResource(R.string.resenas_publicar), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun textoDelAviso(aviso: AvisoResenas): String = when (aviso) {
    is AvisoResenas.Publicada -> stringResource(
        R.string.resenas_aviso_publicada,
        aviso.comensal.ifBlank { stringResource(R.string.resenas_comensal) },
    )
}

@Composable
private fun Avatar(nombre: String) {
    val colores = MaterialTheme.colorScheme
    val (fondo, contenido) = listOf(
        colores.secondaryContainer to colores.onSecondaryContainer,
        colores.primaryContainer to colores.onPrimaryContainer,
        colores.tertiaryContainer to colores.onTertiaryContainer,
    )[Math.floorMod(nombre.hashCode(), 3)]
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).background(fondo).clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = nombre.first().uppercase(Locale.forLanguageTag("es-PE")),
            style = MaterialTheme.typography.titleSmall,
            color = contenido,
        )
    }
}

@Composable
internal fun Estrellas(cantidad: Int) {
    val descripcion = stringResource(R.string.resenas_estrellas, cantidad)
    Text(
        text = "★".repeat(cantidad) + "☆".repeat(5 - cantidad),
        modifier = Modifier.clearAndSetSemantics { contentDescription = descripcion },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
private fun EtiquetaNegativa(motivo: String?) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alerta),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onErrorContainer,
        )
        Text(
            text = if (motivo != null) stringResource(R.string.resenas_negativa_motivo, motivo) else stringResource(R.string.resenas_negativa),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun ChipPlato(voto: VotoPlato) {
    val nombre = voto.nombre ?: return
    val colores = MaterialTheme.colorScheme
    val (fondo, contenido) = if (voto.meGusto) colores.tertiaryContainer to colores.onTertiaryContainer
    else colores.errorContainer to colores.onErrorContainer
    val descripcion = stringResource(if (voto.meGusto) R.string.resenas_me_gusto else R.string.resenas_no_me_gusto, nombre)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = descripcion },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(if (voto.meGusto) R.drawable.ic_me_gusta else R.drawable.ic_no_me_gusta),
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = contenido,
        )
        Text(text = nombre, style = MaterialTheme.typography.labelSmall, color = contenido)
    }
}

@Composable
private fun BloqueRespuesta(respuesta: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.resenas_tu_respuesta),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = respuesta, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AvisoSinConexion() {
    Text(
        text = stringResource(R.string.resenas_sin_conexion),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onErrorContainer,
    )
}

@Composable
private fun EstadoVacio(sinResenas: Boolean, filtro: FiltroResenas) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_resenas),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (sinResenas) {
            Text(
                text = stringResource(R.string.resenas_vacio_titulo),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.resenas_vacio_texto),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = stringResource(textoVacio(filtro)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ErrorConReintento(error: ErrorResenas, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(error.mensaje()),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        BotonPrincipal(texto = stringResource(R.string.arranque_reintentar), onClick = onReintentar)
    }
}

@Composable
private fun fechaRelativa(fecha: Date): String {
    val hoy = inicioDeHoy().time
    val dias = if (fecha.time >= hoy) 0 else ((hoy - fecha.time) / MILIS_POR_DIA).toInt() + 1
    return when {
        dias == 0 -> stringResource(R.string.resenas_hoy)
        dias == 1 -> stringResource(R.string.resenas_ayer)
        dias < 7 -> pluralStringResource(R.plurals.resenas_hace_dias, dias, dias)
        dias < 35 -> (dias / 7).let { pluralStringResource(R.plurals.resenas_hace_semanas, it, it) }
        else -> fechaCorta(fecha.time)
    }
}

@StringRes
private fun textoVacio(filtro: FiltroResenas): Int = when (filtro) {
    FiltroResenas.SIN_RESPONDER -> R.string.resenas_vacio_sin_responder
    FiltroResenas.NEGATIVAS -> R.string.resenas_vacio_negativas
    FiltroResenas.TODAS -> R.string.resenas_vacio_titulo
}

@StringRes
internal fun ErrorResenas.mensaje(): Int = when (this) {
    ErrorResenas.SinConexion -> R.string.error_sin_conexion
    ErrorResenas.RespuestaInvalida -> R.string.error_respuesta_invalida
    ErrorResenas.NoEncontrada -> R.string.error_resena_no_encontrada
    ErrorResenas.Desconocido -> R.string.error_desconocido
}

private fun conUnDecimal(valor: Double): String = "%.1f".format(Locale.forLanguageTag("es-PE"), valor)

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ResenasPreview() {
    val ahora = Date()
    val resenas = listOf(
        Resena(
            id = "1", comensalNombre = "Carla V.", estrellas = 2,
            comentario = "Llegó frío y faltaba la chicha que venía con el menú.",
            platos = listOf(VotoPlato("p1", "Seco con frejoles", meGusto = false)),
            sentimiento = SentimientoResena.NEGATIVA, motivo = "llegó frío y faltó la bebida",
            respuesta = null, respondidoEn = null, creadoEn = ahora,
        ),
        Resena(
            id = "2", comensalNombre = "Luis M.", estrellas = 3,
            comentario = "La comida bien, pero a la 1 mi pedido demoró casi 20 minutos más de lo indicado.",
            platos = listOf(VotoPlato("p2", "Sopa de casa", meGusto = true), VotoPlato("p1", "Seco con frejoles", meGusto = false)),
            sentimiento = SentimientoResena.NEUTRA, motivo = null,
            respuesta = "Gracias, Luis. Estamos reforzando la cocina en la hora punta.",
            respondidoEn = ahora, creadoEn = Date(ahora.time - MILIS_POR_DIA),
        ),
    )
    ApprestauranteTheme {
        ResenasContenido(
            uiState = ResenasUiState(
                cargando = false,
                resenas = resenas,
                calificacion = CalificacionLocal(
                    promedio = 4.7,
                    total = 312,
                    resumenIA = "Lo que más destacan: porciones generosas y buen precio. Lo que más critican: la espera en hora punta.",
                ),
            ),
            onElegirFiltro = {},
            onReintentar = {},
            onResponder = {},
            onCambiarRespuesta = {},
            onCerrarHoja = {},
            onPublicarRespuesta = {},
            onAvisoMostrado = {},
        )
    }
}
