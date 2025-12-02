package com.example.tiendaropaapp.ui.screens

import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.tiendaropaapp.viewmodel.TrendingViewModel
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.tiendaropaapp.database.CarritoDatabaseHelper
import com.example.tiendaropaapp.database.CarritoItem
import com.example.tiendaropaapp.model.Producto
import com.example.tiendaropaapp.viewmodel.FavoritoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProductoScreen(
    producto: Producto,
    onBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    favoritoViewModel: FavoritoViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dbHelper = remember { CarritoDatabaseHelper(context) }
    var cantidad by remember { mutableStateOf(1) }
    var showAddedDialog by remember { mutableStateOf(false) }

    val sharedPref = context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    val idUsuario = sharedPref.getInt("user_id", 0)

    //val trendingViewModel: TrendingViewModel = viewModel()
    Log.d("DetalleProducto", "ID Usuario desde SharedPreferences: $idUsuario")

    if (showAddedDialog) {
        AlertDialog(
            onDismissRequest = { showAddedDialog = false },
            title = { Text("Producto Agregado") },
            text = { Text("${producto.nombre} ha sido agregado al carrito") },
            confirmButton = {
                Button(onClick = { showAddedDialog = false }) {
                    Text("Continuar Comprando")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddedDialog = false
                    onNavigateToCart()
                }) {
                    Text("Ir al Carrito")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Imagen del producto
            AsyncImage(
                model = producto.imagenUrl,
                contentDescription = producto.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Nombre
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Precio
                Text(
                    text = "$${String.format("%,.0f", producto.precio)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Detalles
                if (producto.talla != null) {
                    DetailRow("Talla", producto.talla)
                }
                if (producto.color != null) {
                    DetailRow("Color", producto.color)
                }
                DetailRow("Stock disponible", producto.stock.toString())

                Spacer(modifier = Modifier.height(16.dp))

                // Descripción
                if (producto.descripcion != null) {
                    Text(
                        text = "Descripción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = producto.descripcion,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Selector de cantidad
                Text(
                    text = "Cantidad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (cantidad > 1) cantidad-- },
                            enabled = cantidad > 1
                        ) {
                            Text("➖", fontSize = 20.sp)
                        }

                        Text(
                            text = cantidad.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        IconButton(
                            onClick = { if (cantidad < producto.stock) cantidad++ },
                            enabled = cantidad < producto.stock
                        ) {
                            Text("➕", fontSize = 20.sp)
                        }
                    }

                    Text(
                        text = "Total: $${String.format("%,.0f", producto.precio * cantidad)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botón Agregar a Favoritos
                OutlinedButton(
                    onClick = {
                        favoritoViewModel.agregarFavorito(idUsuario, producto.idProducto ?: 0)
                        Toast.makeText(context, "Agregado a favoritos ❤️", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("❤️ Agregar a Favoritos")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón Agregar al Carrito
                Button(
                    onClick = {
                        scope.launch {
                            val item = CarritoItem(
                                idProducto = producto.idProducto ?: 0,
                                nombreProducto = producto.nombre,
                                precio = producto.precio,
                                cantidad = cantidad,
                                talla = producto.talla ?: "",
                                color = producto.color ?: "",
                                imagenUrl = producto.imagenUrl ?: ""
                            )
                            dbHelper.agregarAlCarrito(item)
                            showAddedDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = cantidad <= producto.stock
                ) {
                    Text("Agregar al Carrito")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}