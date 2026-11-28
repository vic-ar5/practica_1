package com.utcosta.practica1

import com.utcosta.practica1.domain.CalculadoraIncidencias
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias (JUnit 4) de la logica de negocio.
 * Se ejecutan con: ./gradlew :app:testDebugUnitTest
 */
class CalculadoraIncidenciasTest {

    @Test
    fun calculoDeTotalConIvaPorDefectoEsCorrecto() {
        val resultado = CalculadoraIncidencias.calcularTotal(
            cantidad = 3,
            precioUnitario = 100.0
        )

        assertEquals(300.00, resultado.subtotal, 0.001)
        assertEquals(48.00, resultado.iva, 0.001)
        assertEquals(348.00, resultado.total, 0.001)
    }

    @Test
    fun elCalculoRedondeaADosDecimales() {
        val resultado = CalculadoraIncidencias.calcularTotal(
            cantidad = 2,
            precioUnitario = 19.99
        )

        assertEquals(39.98, resultado.subtotal, 0.001)
        assertEquals(6.40, resultado.iva, 0.001)
        assertEquals(46.38, resultado.total, 0.001)
    }

    @Test
    fun tasaIvaCeroDejaElTotalIgualAlSubtotal() {
        val resultado = CalculadoraIncidencias.calcularTotal(
            cantidad = 5,
            precioUnitario = 10.0,
            tasaIva = 0.0
        )

        assertEquals(50.00, resultado.subtotal, 0.001)
        assertEquals(0.00, resultado.iva, 0.001)
        assertEquals(50.00, resultado.total, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun cantidadCeroLanzaExcepcion() {
        CalculadoraIncidencias.calcularTotal(cantidad = 0, precioUnitario = 10.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun precioNegativoLanzaExcepcion() {
        CalculadoraIncidencias.calcularTotal(cantidad = 1, precioUnitario = -5.0)
    }

    @Test
    fun validacionDeNombreYParseoDeEntradas() {
        assertFalse(CalculadoraIncidencias.validarNombreEquipo("ab"))
        assertTrue(CalculadoraIncidencias.validarNombreEquipo("Laptop HP"))

        assertEquals(3, CalculadoraIncidencias.parseCantidad("3"))
        assertNull(CalculadoraIncidencias.parseCantidad("0"))
        assertNull(CalculadoraIncidencias.parseCantidad("abc"))

        assertEquals(19.99, CalculadoraIncidencias.parsePrecio("19,99")!!, 0.001)
        assertNull(CalculadoraIncidencias.parsePrecio("-1"))
    }
}
