package com.example.tiendaropaapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiendaropaapp.viewmodel.PuntosViewModel
import com.example.tiendaropaapp.viewmodel.PuntosState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuntosScreen(
    onBack: () -> Unit,
    viewModel: PuntosViewModel = viewModel()
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    val idUsuario = sharedPref.getInt("user_id", 0)

    val puntosState by viewModel.puntosState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.obtenerPuntosYHistorial(idUsuario)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Puntos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (puntosState) {
            is PuntosState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is PuntosState.Success -> {
                val success = puntosState as PuntosState.Success
                val puntos = success.puntos
                val historial = success.historial

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tarjeta de puntos totales
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = when (puntos.nivel) {
                                    "Oro" -> Color(0xFFFFD700)
                                    "Plata" -> Color(0xFFC0C0C0)
                                    else -> Color(0xFFCD7F32) // Bronce
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Ícono de medalla
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .background(Color.White.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (puntos.nivel) {
                                            "Oro" -> "🥇"
                                            "Plata" -> "🥈"
                                            else -> "🥉"
                                        },
                                        fontSize = 48.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Nivel ${puntos.nivel}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "${puntos.puntosTotales} puntos",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Barra de progreso al siguiente nivel
                                val puntosParaSiguienteNivel = when (puntos.nivel) {
                                    "Bronce" -> 200
                                    "Plata" -> 500
                                    else -> 500 // Ya está en Oro
                                }

                                val progreso = if (puntos.nivel == "Oro") {
                                    1f
                                } else {
                                    (puntos.puntosTotales.toFloat() / puntosParaSiguienteNivel).coerceAtMost(1f)
                                }

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    LinearProgressIndicator(
                                        progress = progreso,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp),
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.3f)
                                    )

                                    if (puntos.nivel != "Oro") {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Faltan ${puntosParaSiguienteNivel - puntos.puntosTotales} puntos para nivel ${
                                                when (puntos.nivel) {
                                                    "Bronce" -> "Plata"
                                                    else -> "Oro"
                                                }
                                            }",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Título del historial
                    item {
                        Text(
                            text = "Historial de Puntos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Historial
                    if (historial.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Aún no tienes historial de puntos",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(historial) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.accion,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.fecha.substringBefore("T"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+${item.puntos}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            is PuntosState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (puntosState as PuntosState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {}
        }
    }
}