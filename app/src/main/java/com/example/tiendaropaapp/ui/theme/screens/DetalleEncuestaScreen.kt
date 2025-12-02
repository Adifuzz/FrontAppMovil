package com.example.tiendaropaapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiendaropaapp.viewmodel.EncuestaViewModel
import com.example.tiendaropaapp.viewmodel.DetalleEncuestaState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleEncuestaScreen(
    idEncuesta: Int,
    onBack: () -> Unit,
    onNavigateToResultados: (Int) -> Unit,
    viewModel: EncuestaViewModel = viewModel()
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    val idUsuario = sharedPref.getInt("user_id", 0)

    val detalleState by viewModel.detalleEncuestaState.collectAsState()
    val votoExitoso by viewModel.votoExitoso.collectAsState()

    var selectedOption by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.obtenerDetalleEncuesta(idEncuesta, idUsuario)
    }

    LaunchedEffect(votoExitoso) {
        if (votoExitoso) {
            Toast.makeText(context, "¡Voto registrado exitosamente! ✅", Toast.LENGTH_SHORT).show()
            viewModel.resetVotoExitoso()
            onNavigateToResultados(idEncuesta)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Encuesta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (detalleState) {
            is DetalleEncuestaState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is DetalleEncuestaState.Success -> {
                val success = detalleState as DetalleEncuestaState.Success
                val encuesta = success.encuesta
                val opciones = success.opciones
                val yaVoto = success.yaVoto

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    // Título
                    Text(
                        text = encuesta.titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Descripción
                    if (encuesta.descripcion != null) {
                        Text(
                            text = encuesta.descripcion,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (yaVoto) {
                        // Ya votó - mostrar mensaje y botón de resultados
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "✅ Ya has votado en esta encuesta",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { onNavigateToResultados(idEncuesta) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Ver Resultados")
                                }
                            }
                        }
                    } else {
                        // Puede votar - mostrar opciones
                        Text(
                            text = "Selecciona una opción:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Opciones
                        opciones.forEach { opcion ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .selectable(
                                        selected = selectedOption == opcion.idOpcion,
                                        onClick = { selectedOption = opcion.idOpcion }
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedOption == opcion.idOpcion)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedOption == opcion.idOpcion,
                                        onClick = { selectedOption = opcion.idOpcion }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = opcion.textoOpcion,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón votar
                        Button(
                            onClick = {
                                selectedOption?.let { idOpcion ->
                                    viewModel.votar(idEncuesta, idOpcion, idUsuario)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = selectedOption != null
                        ) {
                            Text("Enviar Voto", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            is DetalleEncuestaState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (detalleState as DetalleEncuestaState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {}
        }
    }
}