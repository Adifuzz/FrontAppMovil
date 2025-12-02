package com.example.tiendaropaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiendaropaapp.viewmodel.EncuestaViewModel
import com.example.tiendaropaapp.viewmodel.ResultadosState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosScreen(
    idEncuesta: Int,
    onBack: () -> Unit,
    viewModel: EncuestaViewModel = viewModel()
) {
    val resultadosState by viewModel.resultadosState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.obtenerResultados(idEncuesta)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultados") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (resultadosState) {
            is ResultadosState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is ResultadosState.Success -> {
                val resultados = (resultadosState as ResultadosState.Success).resultados
                val encuestaMap = resultados["encuesta"] as? Map<String, Any>
                val opcionesConVotos = resultados["opciones"] as? List<Map<String, Any>>
                val totalVotos = (resultados["totalVotos"] as? Double)?.toInt() ?: 0

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    // Título encuesta
                    encuestaMap?.let { encuesta ->
                        Text(
                            text = encuesta["titulo"] as? String ?: "",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Total de votos
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "📊 Total de votos: $totalVotos",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Resultados por opción
                    opcionesConVotos?.let { opciones ->
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(opciones) { opcion ->
                                val textoOpcion = opcion["textoOpcion"] as? String ?: ""
                                val votos = (opcion["votos"] as? Double)?.toInt() ?: 0
                                val porcentaje = if (totalVotos > 0) {
                                    (votos.toFloat() / totalVotos * 100)
                                } else {
                                    0f
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = textoOpcion,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "$votos votos",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Barra de progreso
                                        LinearProgressIndicator(
                                            progress = porcentaje / 100f,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(12.dp),
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "${porcentaje.toInt()}%",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is ResultadosState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (resultadosState as ResultadosState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {}
        }
    }
}