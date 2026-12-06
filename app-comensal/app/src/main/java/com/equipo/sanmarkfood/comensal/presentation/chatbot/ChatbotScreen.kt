
package com.equipo.sanmarkfood.comensal.presentation.chatbot

import androidx.compose.ui.res.stringResource
import com.equipo.sanmarkfood.comensal.R
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.AutorMensaje
import com.equipo.sanmarkfood.comensal.domain.model.chatbot.ErrorChatbot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    restauranteId: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatbotViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    var pregunta by remember { mutableStateOf("") }
    val context = LocalContext.current

    fun crearIntentReconocimiento(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-PE")
            putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.chatbot_habla_ahora))
        }
    }

    val reconocimientoVoz = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val textoReconocido = resultado.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()

            if (!textoReconocido.isNullOrBlank()) {
                pregunta = textoReconocido
            }
        }
    }

    val solicitarPermisoMicrofono = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            reconocimientoVoz.launch(crearIntentReconocimiento())
        } else {
            Toast.makeText(
                context,
                context.getString(R.string.chatbot_permiso_microfono),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun iniciarReconocimientoVoz() {
        val tienePermiso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {
            reconocimientoVoz.launch(crearIntentReconocimiento())
        } else {
            solicitarPermisoMicrofono.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun enviarPregunta() {
        if (pregunta.isNotBlank() && !estado.cargando) {
            viewModel.preguntar(restauranteId, pregunta)
            pregunta = ""
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.chatbot_titulo)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.chatbot_volver)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (estado.mensajes.isEmpty()) {
                Text(
                    text = stringResource(R.string.chatbot_bienvenida),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.mensajes) { mensaje ->
                    val esComensal = mensaje.autor == AutorMensaje.COMENSAL

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (esComensal) {
                            Arrangement.End
                        } else {
                            Arrangement.Start
                        }
                    ) {
                        Text(
                            text = mensaje.texto,
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(
                                    color = if (esComensal) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (estado.cargando) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(stringResource(R.string.chatbot_respondiendo))
                        }
                    }
                }
            }

            estado.error?.let { error ->
                Text(
                    text = when (error) {
                        ErrorChatbot.SinConexion ->
                            stringResource(R.string.chatbot_error_sin_conexion)
                        ErrorChatbot.SinRespuesta ->
                            stringResource(R.string.chatbot_error_sin_respuesta)
                        ErrorChatbot.Desconocido ->
                            stringResource(R.string.chatbot_error_desconocido)
                    },
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pregunta,
                    onValueChange = { pregunta = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.chatbot_placeholder)) },
                    enabled = !estado.cargando,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { enviarPregunta() }
                    )
                )

                IconButton(
                    onClick = { iniciarReconocimientoVoz() },
                    enabled = !estado.cargando
                ) {
                    Text(
                        text = "🎙️",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                IconButton(
                    onClick = { enviarPregunta() },
                    enabled = pregunta.isNotBlank() && !estado.cargando
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chatbot_enviar),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
