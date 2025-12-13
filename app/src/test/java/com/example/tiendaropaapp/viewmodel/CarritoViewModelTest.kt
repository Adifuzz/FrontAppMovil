package com.example.tiendaropaapp.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

class CarritoLogicaTest {

    private fun calcularPorcentajeDescuento(puntos: Int): Int {
        val bloquesCanje = puntos / 40
        // La regla es: bloques * 5%, con un tope de 100%
        return minOf(bloquesCanje * 5, 100)
    }

    @Test
    fun `dado 80 puntos, el descuento debe ser 10 por ciento`() {

        val puntosDisponibles = 80
        val resultado = calcularPorcentajeDescuento(puntosDisponibles)
        assertEquals(10, resultado)
    }

    @Test
    fun `dado 35 puntos, el descuento debe ser 0 por ciento`() {
        val puntosDisponibles = 35
        val resultado = calcularPorcentajeDescuento(puntosDisponibles)
        assertEquals(0, resultado)
    }

    @Test
    fun `dado 1000 puntos, el descuento no debe superar el 100 por ciento`() {
        val puntosDisponibles = 1000
        val resultado = calcularPorcentajeDescuento(puntosDisponibles)
        assertEquals(100, resultado)
    }
}