package com.utcosta.practica1.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Resultado del calculo economico de una incidencia.
 */
data class Totales(
    val subtotal: Double,
    val iva: Double,
    val total: Double
)

/**
 * Logica de negocio aislada de la interfaz para poder probarla con JUnit.
 */
object CalculadoraIncidencias {

    const val TASA_IVA_DEFAULT = 0.16
    const val NOMBRE_MINIMO = 3

    fun calcularTotal(
        cantidad: Int,
        precioUnitario: Double,
        tasaIva: Double = TASA_IVA_DEFAULT
    ): Totales {
        require(cantidad > 0) { "La cantidad debe ser mayor que cero" }
        require(precioUnitario >= 0.0) { "El precio unitario no puede ser negativo" }
        require(tasaIva in 0.0..1.0) { "La tasa de IVA debe estar entre 0 y 1" }

        val subtotal = redondear(cantidad.toDouble() * precioUnitario)
        val iva = redondear(subtotal * tasaIva)
        val total = redondear(subtotal + iva)
        return Totales(subtotal = subtotal, iva = iva, total = total)
    }

    fun validarNombreEquipo(nombre: String): Boolean =
        nombre.trim().length >= NOMBRE_MINIMO

    fun parseCantidad(texto: String): Int? =
        texto.trim().toIntOrNull()?.takeIf { it > 0 }

    fun parsePrecio(texto: String): Double? =
        texto.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }

    fun redondear(valor: Double): Double =
        BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).toDouble()
}
