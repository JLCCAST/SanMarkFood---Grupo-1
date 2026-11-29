package com.equipo.sanmarkfood.comensal.presentation.historial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.equipo.sanmarkfood.comensal.R
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.EstadoPedido
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.ItemPedido
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.MetodoPago
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Modalidad
import com.equipo.sanmarkfood.comensal.domain.model.pedidos.Pedido
import com.equipo.sanmarkfood.comensal.presentation.reservas.EtiquetaEstadoReserva
import com.equipo.sanmarkfood.comensal.presentation.reservas.FilaTicket
import com.equipo.sanmarkfood.comensal.presentation.reservas.LineaPerforada
import com.equipo.sanmarkfood.comensal.presentation.reservas.TicketReserva
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ListaHistorialPedidos(
    pedidoEnCurso: Pedido?,
    pedidosPasados: List<Pedido>,
    repitiendo: Boolean,
    onAbrirEnCurso: (String) -> Unit,
    onAbrirDetalle: (Pedido) -> Unit,
    onRepetirPedido: (Pedido) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (pedidoEnCurso != null) {
            Text(
                text = stringResource(R.string.historial_pedidos_en_curso_titulo),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            TarjetaPedidoEnCurso(
                pedido = pedidoEnCurso,
                onVerSeguimiento = { onAbrirEnCurso(pedidoEnCurso.id) },
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (pedidosPasados.isNotEmpty()) {
            Text(
                text = stringResource(R.string.historial_pedidos_pasados_titulo),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            pedidosPasados.forEach { pedido ->
                TarjetaPedidoPasado(
                    pedido = pedido,
                    repitiendo = repitiendo,
                    onClick = { onAbrirDetalle(pedido) },
                    onRepetir = { onRepetirPedido(pedido) },
                )
            }
        }
    }
}

@Composable
private fun TarjetaPedidoEnCurso(
    pedido: Pedido,
    onVerSeguimiento: () -> Unit,
) {
    val forma = RoundedCornerShape(14.dp)
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colors.primaryContainer.copy(alpha = 0.35f))
            .border(1.5.dp, colors.primary, forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pedido.restauranteNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(
                        R.string.historial_pedido_numero,
                        pedido.numero.toString().padStart(4, '0'),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            EtiquetaEstadoReserva(
                texto = stringResource(R.string.seguimiento_en_vivo),
                fondo = colors.primary,
                tinta = colors.onPrimary,
            )
        }
        Text(
            text = resumenItems(pedido),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Button(
            onClick = onVerSeguimiento,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.historial_pedido_ver_seguimiento),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TarjetaPedidoPasado(
    pedido: Pedido,
    repitiendo: Boolean,
    onClick: () -> Unit,
    onRepetir: () -> Unit,
) {
    val forma = RoundedCornerShape(14.dp)
    val colors = MaterialTheme.colorScheme
    val (textoEstado, fondoEstado, tintaEstado) = estiloEstadoPedido(pedido.estado)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colors.surfaceContainerLowest)
            .border(1.dp, colors.outlineVariant, forma)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = pedido.restauranteNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatearFechaPedido(pedido.creadoEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            EtiquetaEstadoReserva(
                texto = textoEstado,
                fondo = fondoEstado,
                tinta = tintaEstado,
            )
        }

        Text(
            text = resumenItems(pedido),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        HorizontalDivider(color = colors.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatearSoles(pedido.total),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            OutlinedButton(
                onClick = onRepetir,
                enabled = !repitiendo,
                border = BorderStroke(1.dp, colors.primary),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.historial_pedido_repetir),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaDetallePedidoPasado(
    pedido: Pedido,
    repitiendo: Boolean,
    onCerrar: () -> Unit,
    onRepetir: (Pedido) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (textoEstado, fondoEstado, tintaEstado) = estiloEstadoPedido(pedido.estado)

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.historial_pedido_numero,
                        pedido.numero.toString().padStart(4, '0'),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
                EtiquetaEstadoReserva(
                    texto = textoEstado,
                    fondo = fondoEstado,
                    tinta = tintaEstado,
                )
            }

            Text(
                text = pedido.restauranteNombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
            )

            val filasInfo = buildList {
                add(FilaTicket(stringResource(R.string.historial_detalle_fecha), formatearFechaPedido(pedido.creadoEn)))
                add(
                    FilaTicket(
                        stringResource(R.string.historial_detalle_modalidad),
                        stringResource(
                            if (pedido.modalidad == Modalidad.DELIVERY) R.string.seguimiento_delivery
                            else R.string.seguimiento_recojo
                        ),
                    )
                )
                if (pedido.modalidad == Modalidad.DELIVERY && !pedido.direccion.isNullOrBlank()) {
                    add(FilaTicket(stringResource(R.string.historial_detalle_direccion), pedido.direccion))
                }
                add(
                    FilaTicket(
                        stringResource(R.string.historial_detalle_pago),
                        stringResource(
                            when (pedido.metodoPago) {
                                MetodoPago.BILLETERA -> R.string.historial_pago_billetera
                                MetodoPago.TARJETA -> R.string.historial_pago_tarjeta
                                MetodoPago.EFECTIVO -> R.string.historial_pago_efectivo
                            }
                        ),
                    )
                )
            }

            TicketReserva(
                titulo = stringResource(R.string.historial_detalle_titulo),
                filas = filasInfo,
            )

            // Lista de ítems del pedido pasado
            val forma = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(forma)
                    .background(colors.surfaceContainerLowest)
                    .border(1.dp, colors.outlineVariant, forma)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.historial_detalle_productos),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                pedido.items.forEach { item ->
                    FilaItemDetalle(item = item, agotado = pedido.seAgoto(item))
                }
                LineaPerforada(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.historial_detalle_total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = formatearSoles(pedido.total),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                    )
                }
            }

            Button(
                onClick = { onRepetir(pedido) },
                enabled = !repitiendo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (repitiendo) {
                    CircularProgressIndicator(
                        color = colors.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(imageVector = Icons.Outlined.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.historial_pedido_repetir),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaItemDetalle(item: ItemPedido, agotado: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = "${item.cantidad}x ${item.nombre}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            if (item.entrada != null && item.segundo != null) {
                Text(
                    text = "${item.entrada} + ${item.segundo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (agotado) {
                Text(
                    text = stringResource(R.string.historial_detalle_agotado_nota),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.error,
                )
            }
        }
        Text(
            text = formatearSoles(item.precio * item.cantidad),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SinPedidosHistorial(onVerLocales: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.historial_pedidos_vacio_titulo),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.historial_pedidos_vacio_mensaje),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(onClick = onVerLocales) {
            Text(stringResource(R.string.home_tab_explorar), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DialogoReemplazarCarrito(
    pedido: Pedido,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.historial_reemplazar_carrito_titulo)) },
        text = {
            Text(
                stringResource(
                    R.string.historial_reemplazar_carrito_mensaje,
                    pedido.restauranteNombre,
                )
            )
        },
        confirmButton = {
            Button(onClick = onConfirmar) {
                Text(stringResource(R.string.historial_reemplazar_carrito_confirmar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(stringResource(R.string.historial_reemplazar_carrito_cancelar))
            }
        },
    )
}

@Composable
fun DialogoSinItemsDisponibles(onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.historial_sin_items_titulo)) },
        text = { Text(stringResource(R.string.historial_sin_items_mensaje)) },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text(stringResource(R.string.historial_entendido))
            }
        },
    )
}

@Composable
private fun estiloEstadoPedido(estado: EstadoPedido): Triple<String, Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (estado) {
        EstadoPedido.ENTREGADO -> Triple(
            stringResource(R.string.historial_estado_entregado),
            colors.secondaryContainer,
            colors.onSecondaryContainer,
        )
        EstadoPedido.RECHAZADO -> Triple(
            stringResource(R.string.historial_estado_rechazado),
            colors.errorContainer,
            colors.onErrorContainer,
        )
        EstadoPedido.CANCELADO -> Triple(
            stringResource(R.string.historial_estado_cancelado),
            colors.surfaceVariant,
            colors.onSurfaceVariant,
        )
        else -> Triple(
            stringResource(R.string.seguimiento_en_vivo),
            colors.primaryContainer,
            colors.onPrimaryContainer,
        )
    }
}

@Composable
private fun resumenItems(pedido: Pedido): String {
    val totalUnidades = pedido.items.sumOf { it.cantidad }
    val nombres = pedido.items.joinToString(", ") { "${it.cantidad}x ${it.nombre}" }
    return if (totalUnidades == 1) {
        stringResource(R.string.historial_pedido_un_item, nombres)
    } else {
        stringResource(R.string.historial_pedido_items_resumen, totalUnidades, nombres)
    }
}

private fun formatearSoles(centimos: Int): String =
    String.format(Locale.US, "S/ %.2f", centimos / 100.0)

private fun formatearFechaPedido(millis: Long?): String {
    if (millis == null || millis <= 0L) return ""
    val formato = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale("es", "PE"))
    formato.timeZone = TimeZone.getTimeZone("America/Lima")
    return formato.format(Date(millis))
}