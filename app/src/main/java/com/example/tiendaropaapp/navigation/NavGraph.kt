package com.example.tiendaropaapp.navigation

import com.example.tiendaropaapp.ui.screens.TrendingScreen
import com.example.tiendaropaapp.ui.screens.CommunityScreen
import com.example.tiendaropaapp.ui.screens.PuntosScreen
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.tiendaropaapp.ui.screens.*
import com.example.tiendaropaapp.viewmodel.ProductoViewModel
import com.example.tiendaropaapp.viewmodel.ProductosState
import com.example.tiendaropaapp.ui.screens.EncuestasScreen
import com.example.tiendaropaapp.ui.screens.DetalleEncuestaScreen
import com.example.tiendaropaapp.ui.screens.ResultadosScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // Pantalla de Login
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // Pantalla de Registro
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Pantalla Home (Catálogo)
        composable("home") {
            HomeScreen(
                onNavigateToDetail = { productoId ->
                    navController.navigate("detalle/$productoId")
                },
                onNavigateToCart = {
                    navController.navigate("carrito")
                },
                onNavigateToProfile = {
                    navController.navigate("perfil")
                },
                onNavigateToQRScanner = {
                    navController.navigate("qr_scanner")
                },
                onNavigateToFavoritos = {
                    navController.navigate("favoritos")
                },
                onNavigateToEncuestas = {
                    navController.navigate("encuestas")
                },
                onNavigateToPuntos = {
                    navController.navigate("puntos")
                },
                onNavigateToTrending = {
                    navController.navigate("trending")
                },
                onNavigateToCommunity = { // <--- AGREGAR ESTA LÍNEA
                    navController.navigate("comunidad")
                },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // Pantalla de Detalle de Producto
        composable("detalle/{productoId}") { backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId")?.toIntOrNull() ?: 0
            val viewModel: ProductoViewModel = viewModel()
            val productosState by viewModel.productosState.collectAsState()

            when (productosState) {
                is ProductosState.Success -> {
                    val productos = (productosState as ProductosState.Success).productos
                    val producto = productos.find { it.idProducto == productoId }

                    if (producto != null) {
                        DetalleProductoScreen(
                            producto = producto,
                            onBack = { navController.popBackStack() },
                            onNavigateToCart = { navController.navigate("carrito") }
                        )
                    } else {
                        // Producto no encontrado
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Producto no encontrado")
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { navController.popBackStack() }) {
                                    Text("Volver")
                                }
                            }
                        }
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        // Pantalla de Carrito
        composable("carrito") {
            CarritoScreen(
                onBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // Pantalla de Perfil
        composable("perfil") {
            val context = LocalContext.current
            val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

            val nombreCompleto = sharedPref.getString("user_name", "Usuario") ?: "Usuario"
            val email =
                sharedPref.getString("user_email", "email@ejemplo.com") ?: "email@ejemplo.com"
            val telefono = sharedPref.getString("user_telefono", null)
            val direccion = sharedPref.getString("user_direccion", null)

            PerfilScreen(
                nombreCompleto = nombreCompleto,
                email = email,
                telefono = telefono,
                direccion = direccion,
                onBack = { navController.popBackStack() },
                onLogout = {
                    // Limpiar datos de sesión
                    with(sharedPref.edit()) {
                        clear()
                        apply()
                    }
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // Pantalla de QR Scanner
        composable(route = "qr_scanner") {
            QRScannerScreen(
                onBack = { navController.popBackStack() },
                onQRScanned = { qrContent ->
                    val productoid = qrContent.toIntOrNull()
                    if (productoid != null) {
                        navController.navigate(route = "detalle/$productoid") {
                            popUpTo(route = "qr_scanner") { inclusive = true }
                        }
                    }
                }
            )
        }

        // Pantalla de Favoritos
        composable(route = "favoritos") {
            FavoritosScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { productoId ->
                    navController.navigate(route = "detalle/$productoId")
                }
            )
        }

        // Pantalla de Encuestas
        composable(route = "encuestas") {
            EncuestasScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetalle = { idEncuesta ->
                    navController.navigate("encuesta_detalle/$idEncuesta")
                }
            )
        }

        // Pantalla de Detalle de Encuesta
        composable(route = "encuesta_detalle/{idEncuesta}") { backStackEntry ->
            val idEncuesta = backStackEntry.arguments?.getString("idEncuesta")?.toIntOrNull() ?: 0
            DetalleEncuestaScreen(
                idEncuesta = idEncuesta,
                onBack = { navController.popBackStack() },
                onNavigateToResultados = { idEnc ->
                    navController.navigate("resultados/$idEnc") {
                        popUpTo("encuesta_detalle/$idEnc") { inclusive = true }
                    }
                }
            )
        }

        // Pantalla de Resultados
        composable(route = "resultados/{idEncuesta}") { backStackEntry ->
            val idEncuesta = backStackEntry.arguments?.getString("idEncuesta")?.toIntOrNull() ?: 0
            ResultadosScreen(
                idEncuesta = idEncuesta,
                onBack = { navController.popBackStack() }
            )
        }

        // Pantalla de Puntos
        composable(route = "puntos") {
            PuntosScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = "trending") {
            TrendingScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { productoId ->
                    navController.navigate("detalle/$productoId")
                }
            )
        }

        composable("comunidad") {
            CommunityScreen(onBack = { navController.popBackStack() })
        }
    }
}