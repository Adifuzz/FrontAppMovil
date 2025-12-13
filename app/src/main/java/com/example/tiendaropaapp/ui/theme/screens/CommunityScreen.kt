package com.example.tiendaropaapp.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.* // Importante para by remember, mutableStateOf, etc.
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.tiendaropaapp.model.Look
import com.example.tiendaropaapp.model.Producto
import com.example.tiendaropaapp.viewmodel.CommunityState
import com.example.tiendaropaapp.viewmodel.CommunityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    onBack: () -> Unit,
    viewModel: CommunityViewModel = viewModel()
) {
    // --- ESTADOS DEL VIEWMODEL ---
    val state by viewModel.state.collectAsState()
    val productosDisponibles by viewModel.productos.collectAsState()
    val mensajeUpload by viewModel.mensajeUpload.collectAsState()

    // --- CONTEXTO Y USUARIO ACTUAL ---
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    val idUsuarioActual = sharedPref.getInt("user_id", 0)

    // --- ESTADOS LOCALES (FORMULARIOS) ---
    var showDialog by remember { mutableStateOf(false) }
    var descripcion by remember { mutableStateOf("") }
    var imagenUrl by remember { mutableStateOf("") }

    // --- ESTADOS PARA EL DROPDOWN (SELECTOR DE PRENDA) ---
    var expanded by remember { mutableStateOf(false) }
    var productoSeleccionado by remember { mutableStateOf<Producto?>(null) }

    // --- EFECTOS (CARGA Y MENSAJES) ---

    // 1. Cargar datos al entrar (enviando mi ID para ver si ya voté)
    LaunchedEffect(Unit) {
        viewModel.cargarDatos(idUsuarioActual)
    }

    // 2. Escuchar mensajes del ViewModel (Toasts de éxito o error al subir)
    LaunchedEffect(mensajeUpload) {
        mensajeUpload?.let { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
            // Si fue exitoso (contiene el check ✅), cerramos el diálogo y limpiamos
            if (mensaje.contains("✅")) {
                showDialog = false
                descripcion = ""
                imagenUrl = ""
                productoSeleccionado = null
            }
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comunidad de Estilos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Subir Look")
            }
        }
    ) { padding ->

        // --- DIÁLOGO DE SUBIDA (NUEVO LOOK) ---
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Nuevo Look") },
                text = {
                    Column {
                        Text("Elige la prenda y comparte tu estilo")
                        Spacer(modifier = Modifier.height(16.dp))

                        // --- SELECTOR DE PRODUCTO (DROPDOWN) ---
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = productoSeleccionado?.nombre ?: "Selecciona una prenda",
                                onValueChange = {},
                                readOnly = true, // No editable manualmente
                                label = { Text("Prenda *") },
                                trailingIcon = {
                                    IconButton(onClick = { expanded = !expanded }) {
                                        Icon(Icons.Default.ArrowDropDown, "Desplegar")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.heightIn(max = 250.dp) // Scroll si hay muchos productos
                            ) {
                                if (productosDisponibles.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Cargando productos...") },
                                        onClick = { expanded = false }
                                    )
                                } else {
                                    productosDisponibles.forEach { producto ->
                                        DropdownMenuItem(
                                            text = { Text(producto.nombre) },
                                            onClick = {
                                                productoSeleccionado = producto
                                                expanded = false
                                                // Auto-llenar imagen si está vacía
                                                if (imagenUrl.isEmpty()) {
                                                    imagenUrl = producto.imagenUrl ?: ""
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        // ---------------------------------------

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripción *") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = imagenUrl,
                            onValueChange = { imagenUrl = it },
                            label = { Text("URL de la imagen *") },
                            placeholder = { Text("https://...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // VALIDACIONES ANTES DE ENVIAR
                            when {
                                productoSeleccionado == null -> Toast.makeText(context, "⚠️ Selecciona una prenda", Toast.LENGTH_SHORT).show()
                                descripcion.isEmpty() -> Toast.makeText(context, "⚠️ Escribe una descripción", Toast.LENGTH_SHORT).show()
                                imagenUrl.isEmpty() -> Toast.makeText(context, "⚠️ Falta la imagen", Toast.LENGTH_SHORT).show()
                                idUsuarioActual == 0 -> Toast.makeText(context, "❌ Error de sesión. Relogueate.", Toast.LENGTH_SHORT).show()
                                else -> {
                                    // ENVIAR AL VIEWMODEL
                                    viewModel.subirLook(
                                        idUsuario = idUsuarioActual,
                                        descripcion = descripcion,
                                        urlImagen = imagenUrl,
                                        idProducto = productoSeleccionado!!.idProducto ?: 0
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Publicar (+50 pts)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // --- LISTA DE LOOKS (MURO) ---
        Box(modifier = Modifier.padding(padding)) {
            when (state) {
                is CommunityState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is CommunityState.Success -> {
                    val looks = (state as CommunityState.Success).looks
                    if (looks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Text("Sé el primero en subir un look")
                        }
                    } else {
                        LazyColumn {
                            items(looks) { look ->
                                LookCard(
                                    look = look,
                                    currentUserId = idUsuarioActual,
                                    onVote = {
                                        if (idUsuarioActual != 0) {
                                            viewModel.votarLook(look.idLook, idUsuarioActual)
                                        } else {
                                            Toast.makeText(context, "Inicia sesión para votar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                is CommunityState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(
                            text = (state as CommunityState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// --- COMPONENTE TARJETA DE LOOK ---
@Composable
fun LookCard(
    look: Look,
    currentUserId: Int,
    onVote: () -> Unit
) {
    // Lógica visual del botón
    val esMiLook = look.idUsuario == currentUserId
    val yaVote = look.yaVotado // Este campo debe existir en tu modelo Look.kt

    // El botón se deshabilita si es mi look (para siempre) O si ya voté (temporalmente/visualmente)
    // Nota: A veces queremos dejarlo habilitado pero que no haga nada, o deshabilitado visualmente.
    // Aquí lo deshabilitaremos para que sea claro.
    val botonHabilitado = !esMiLook && !yaVote

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Imagen
            AsyncImage(
                model = look.imagenUrl,
                contentDescription = null,
                modifier = Modifier
                    .height(300.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Cabecera: Usuario y Contador
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = look.nombreUsuario ?: "Usuario",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "❤️ ${look.totalVotos}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                // Chip de Prenda Etiquetada
                if (!look.nombreProducto.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AssistChip(
                        onClick = { /* Opcional: Ir al producto */ },
                        label = { Text("Vistiendo: ${look.nombreProducto}") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.ShoppingBag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = look.descripcion, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))

                // Botón de Votar
                Button(
                    onClick = onVote,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = botonHabilitado,
                    colors = ButtonDefaults.buttonColors(
                        // Si ya voté, lo mostramos verde pero deshabilitado.
                        // Si es mi look, gris standard.
                        disabledContainerColor = if (yaVote)
                            Color(0xFF4CAF50) // Verde éxito
                        else
                            MaterialTheme.colorScheme.surfaceVariant,

                        disabledContentColor = if (yaVote)
                            Color.White
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                ) {
                    when {
                        esMiLook -> Text("Es tu Look")
                        yaVote -> Text("¡Ya votaste! ❤️")
                        else -> Text("Votar Estilo (+20 pts)")
                    }
                }
            }
        }
    }
}