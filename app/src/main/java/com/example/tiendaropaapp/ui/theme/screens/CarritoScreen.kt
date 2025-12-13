package com.example.tiendaropaapp.ui.screens



import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.tiendaropaapp.database.CarritoItem
import com.example.tiendaropaapp.viewmodel.CarritoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    onBack: () -> Unit,
    onNavigateToHome: () -> Unit,

    viewModel: CarritoViewModel = viewModel()
) {
    val context = LocalContext.current


    val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    val idUsuario = sharedPref.getInt("user_id", 0)


    val carritoItems by viewModel.carritoItems.collectAsState()
    val puntosDisponibles by viewModel.puntosDisponibles.collectAsState()
    val usarPuntos by viewModel.usarPuntos.collectAsState()
    val resumen by viewModel.resumenCompra.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    var showVaciarDialog by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        viewModel.cargarDatosUsuario(idUsuario)
    }


    LaunchedEffect(mensajeError) {
        mensajeError?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.limpiarError()
        }
    }


    if (showVaciarDialog) {
        AlertDialog(
            onDismissRequest = { showVaciarDialog = false },
            title = { Text("Vaciar Carrito") },
            text = { Text("¿Eliminar todos los productos?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.vaciarCarrito()
                    showVaciarDialog = false
                }) { Text("Sí, vaciar") }
            },
            dismissButton = { TextButton(onClick = { showVaciarDialog = false }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Carrito") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } },
                actions = {
                    if (carritoItems.isNotEmpty()) {
                        IconButton(onClick = { showVaciarDialog = true }) { Icon(Icons.Default.Delete, "Vaciar") }
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (carritoItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 64.sp)
                    Text("Tu carrito está vacío", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = onNavigateToHome, modifier = Modifier.padding(top=16.dp)) { Text("Ir a Comprar") }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {


                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(carritoItems) { item ->
                        CarritoItemCard(
                            item = item,
                            onUpdateCantidad = { nuevaCant -> viewModel.actualizarCantidad(item.id, nuevaCant) },
                            onEliminar = { viewModel.eliminarItem(item.id) }
                        )
                    }
                }


                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {


                        if (puntosDisponibles >= 40) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tienes $puntosDisponibles puntos", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        "Canjeable por ${resumen.porcentajeDescuento}% de descuento",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Switch(
                                    checked = usarPuntos,
                                    onCheckedChange = { viewModel.toggleUsarPuntos(it) }
                                )
                            }
                            Divider(modifier = Modifier.padding(vertical = 12.dp))
                        } else if (puntosDisponibles > 0) {
                            Text("Tienes $puntosDisponibles puntos (Mínimo 40 para canjear)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Divider(modifier = Modifier.padding(vertical = 12.dp))
                        }


                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal")
                            Text("$${String.format("%,.0f", resumen.subtotal)}")
                        }

                        if (usarPuntos && resumen.descuentoDinero > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Descuento (${resumen.porcentajeDescuento}%)", color = MaterialTheme.colorScheme.primary)
                                Text("- $${String.format("%,.0f", resumen.descuentoDinero)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total a Pagar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("$${String.format("%,.0f", resumen.totalFinal)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.procesarCanjeYCompra(idUsuario) {
                                    Toast.makeText(context, "¡Compra realizada con éxito!", Toast.LENGTH_LONG).show()
                                    onNavigateToHome()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            Text("Pagar $${String.format("%,.0f", resumen.totalFinal)}", fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun CarritoItemCard(
    item: CarritoItem,
    onUpdateCantidad: (Int) -> Unit,
    onEliminar: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Producto") },
            text = { Text("¿Deseas eliminar ${item.nombreProducto} del carrito?") },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminar()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (item.imagenUrl != null && item.imagenUrl.isNotEmpty()) {
                    AsyncImage(
                        model = item.imagenUrl,
                        contentDescription = item.nombreProducto,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = "📷", fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))


            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.nombreProducto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${item.talla ?: ""} • ${item.color ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$${String.format("%,.0f", item.precio)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))


                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (item.cantidad > 1) {
                                onUpdateCantidad(item.cantidad - 1)
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "${item.cantidad}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = { onUpdateCantidad(item.cantidad + 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Add, "Aumentar", modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(
                        onClick = { showDeleteDialog = true }
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}