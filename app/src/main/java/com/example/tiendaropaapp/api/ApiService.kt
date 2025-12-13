package com.example.tiendaropaapp.api

import com.example.tiendaropaapp.model.PuntosUsuario
import com.example.tiendaropaapp.model.HistorialPuntos
import com.example.tiendaropaapp.model.Encuesta
import com.example.tiendaropaapp.model.Usuario
import com.example.tiendaropaapp.model.Producto
import com.example.tiendaropaapp.model.Categoria
import com.example.tiendaropaapp.model.Look
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Endpoints de Usuarios
    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(@Body usuario: Usuario): Response<Map<String, Any>>

    @POST("api/usuarios/login")
    suspend fun login(@Body credenciales: Map<String, String>): Response<Map<String, Any>>

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): Response<List<Usuario>>

    // Endpoints de Productos
    @GET("api/productos")
    suspend fun obtenerProductos(): Response<List<Producto>>

    @GET("api/productos/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Int): Response<Producto>

    @GET("api/productos/categoria/{idCategoria}")
    suspend fun obtenerProductosPorCategoria(@Path("idCategoria") idCategoria: Int): Response<List<Producto>>

    @GET("api/productos/disponibles")
    suspend fun obtenerProductosDisponibles(): Response<List<Producto>>

    // Endpoints de Categorías
    @GET("api/categorias")
    suspend fun obtenerCategorias(): Response<List<Categoria>>


    // Endpoints de Favoritos
    @POST("api/favoritos/agregar")
    suspend fun agregarFavorito(@Body favorito: Map<String, Int>): Response<Map<String, Any>>

    @HTTP(method = "DELETE", path = "api/favoritos/eliminar", hasBody = false)
    suspend fun eliminarFavorito(@Query("idUsuario") idUsuario: Int, @Query("idProducto") idProducto: Int): Response<Map<String, Any>>

    @GET("api/favoritos/usuario/{idUsuario}")
    suspend fun obtenerFavoritosUsuario(@Path("idUsuario") idUsuario: Int): Response<List<Producto>>

    @GET("api/favoritos/verificar")
    suspend fun verificarFavorito(@Query("idUsuario") idUsuario: Int, @Query("idProducto") idProducto: Int): Response<Map<String, Any>>


    // ==================== ENCUESTAS ====================
    @GET("api/encuestas/activas")
    suspend fun obtenerEncuestasActivas(): Response<List<Encuesta>>

    @GET("api/encuestas/{idEncuesta}")
    suspend fun obtenerEncuesta(@Path("idEncuesta") idEncuesta: Int): Response<Map<String, Any>>

    @POST("api/encuestas/{idEncuesta}/votar")
    suspend fun votar(
        @Path("idEncuesta") idEncuesta: Int,
        @Body datos: Map<String, Int>
    ): Response<Map<String, Any>>

    @GET("api/encuestas/{idEncuesta}/ya-voto")
    suspend fun verificarYaVoto(
        @Path("idEncuesta") idEncuesta: Int,
        @Query("idUsuario") idUsuario: Int
    ): Response<Map<String, Any>>

    @GET("api/encuestas/{idEncuesta}/resultados")
    suspend fun obtenerResultados(@Path("idEncuesta") idEncuesta: Int): Response<Map<String, Any>>

    // ==================== PUNTOS ====================
    @GET("api/puntos/usuario/{idUsuario}")
    suspend fun obtenerPuntosUsuario(@Path("idUsuario") idUsuario: Int): Response<PuntosUsuario>

    @GET("api/puntos/historial/{idUsuario}")
    suspend fun obtenerHistorialPuntos(@Path("idUsuario") idUsuario: Int): Response<List<HistorialPuntos>>

    // ==================== TRENDING ====================
    @POST("api/trending/registrar")
    suspend fun registrarVisualizacion(@Body datos: Map<String, Int>): Response<Map<String, Any>>

    @GET("api/trending/productos")
    suspend fun obtenerProductosTrending(@Query("limite") limite: Int = 10): Response<List<Map<String, Any>>>

    @GET("api/trending/es-trending/{idProducto}")
    suspend fun verificarEsTrending(@Path("idProducto") idProducto: Int): Response<Map<String, Any>>

    @GET("api/looks")
    suspend fun obtenerLooks(@Query("idUsuarioVisita") idUsuario: Int): Response<List<Look>>

    @POST("api/looks/publicar")
    suspend fun publicarLook(@Body look: Look): Response<Look>

    @POST("api/looks/{idLook}/votar")
    suspend fun votarLook(
        @Path("idLook") idLook: Int,
        @Body body: Map<String, Int>
    ): Response<Map<String, Any>>

    // En ApiService.kt dentro de la sección PUNTOS
    @POST("api/puntos/canjear")
    suspend fun canjearPuntos(@Body datos: Map<String, Any>): Response<Map<String, Any>>


}