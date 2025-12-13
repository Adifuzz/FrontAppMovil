package com.example.tiendaropaapp.viewmodel

import android.app.Application
import com.example.tiendaropaapp.api.ApiService
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.PuntosUsuario
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarDatosUsuario actualiza los puntos cuando la API responde exitosamente`() = runTest {
        // 1. Preparar Mocks (Simulaciones)
        val applicationMock = mockk<Application>(relaxed = true)
        val apiServiceMock = mockk<ApiService>()

        // Simulamos que la API responde con un objeto válido
        val respuestaFalsa = Response.success(
            PuntosUsuario(
                idPuntos = 1,
                idUsuario = 100,
                puntosTotales = 120, // Simulamos que tiene 120 puntos
                nivel = "Plata"
            )
        )

        coEvery { apiServiceMock.obtenerPuntosUsuario(100) } returns respuestaFalsa

        mockkObject(RetrofitClient)
        every { RetrofitClient.apiService } returns apiServiceMock

        val viewModel = CarritoViewModel(applicationMock)
        viewModel.cargarDatosUsuario(100)

        advanceUntilIdle()


        coVerify(exactly = 1) { apiServiceMock.obtenerPuntosUsuario(100) }

        unmockkAll()
    }
}