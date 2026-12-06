
package com.equipo.sanmarkfood.comensal.presentation.resenas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetalleResenasScreen(
    restauranteId: String,
    onVolver: () -> Unit,
    viewModel: DetalleResenasViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    BackHandler {
        onVolver()
    }

    var resenaSeleccionadaId by remember { mutableStateOf<String?>(null) }
    var motivoSeleccionado by remember { mutableStateOf("ofensivo") }

    LaunchedEffect(restauranteId) {
        viewModel.cargar(restauranteId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVolver) {
            Text("← Volver")
        }

        Text(
            text = "Reseñas del restaurante",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Filtrar por calificación",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = uiState.estrellasSeleccionadas == null,
                onClick = { viewModel.filtrarPorEstrellas(null) },
                label = { Text("Todas") }
            )

            (1..5).forEach { estrellas ->
                FilterChip(
                    selected = uiState.estrellasSeleccionadas == estrellas,
                    onClick = { viewModel.filtrarPorEstrellas(estrellas) },
                    label = { Text("$estrellas ★") }
                )
            }
        }

        uiState.mensajeDenuncia?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        when {
            uiState.cargando -> {
                Spacer(modifier = Modifier.weight(1f))
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            uiState.resenas.isEmpty() -> {
                Text(
                    text = "Todavía no hay reseñas para esta selección.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.resenas,
                        key = { it.id }
                    ) { resena ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = resena.comensalNombre,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "${"★".repeat(resena.estrellas.coerceIn(0, 5))} (${resena.estrellas}/5)",
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (!resena.comentario.isNullOrBlank()) {
                                    Text(
                                        text = resena.comentario,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                if (!resena.respuestaRestaurante.isNullOrBlank()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Respuesta del restaurante",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Text(
                                            text = resena.respuestaRestaurante,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                resena.creadoEn?.let { fecha ->
                                    Text(
                                        text = SimpleDateFormat(
                                            "dd/MM/yyyy HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(fecha)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        resenaSeleccionadaId = resena.id
                                        motivoSeleccionado = "ofensivo"
                                    }
                                ) {
                                    Text("Denunciar reseña")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (resenaSeleccionadaId != null) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.denunciando) {
                    resenaSeleccionadaId = null
                }
            },
            title = {
                Text("Denunciar reseña")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Selecciona el motivo de la denuncia:")

                    listOf(
                        "ofensivo" to "Contenido ofensivo",
                        "falso" to "Información falsa",
                        "spam" to "Spam",
                        "otro" to "Otro"
                    ).forEach { (valor, etiqueta) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = motivoSeleccionado == valor,
                                onClick = {
                                    motivoSeleccionado = valor
                                },
                                enabled = !uiState.denunciando
                            )

                            Text(
                                text = etiqueta,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.denunciando,
                    onClick = {
                        resenaSeleccionadaId?.let { id ->
                            viewModel.denunciar(id, motivoSeleccionado)
                        }
                        resenaSeleccionadaId = null
                    }
                ) {
                    Text("Enviar denuncia")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.denunciando,
                    onClick = {
                        resenaSeleccionadaId = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
