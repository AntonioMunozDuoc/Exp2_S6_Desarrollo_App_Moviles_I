package cl.pizzeria.data

import cl.pizzeria.utilidades.RANGO_CANTIDAD
import cl.pizzeria.utilidades.cantidadEnRango

// Una línea del pedido: un producto y cuántas unidades.
class LineaPedido(val producto: Producto, val cantidad: Int) {
    init {
        require(cantidadEnRango(cantidad)) {
            "Cantidad inválida para '${producto.nombre}': $cantidad (permitido: $RANGO_CANTIDAD)."
        }
    }

    val subtotal: Double get() = producto.precio * cantidad
    val descuento: Double get() = subtotal * producto.descuento
}

// Pedido de un cliente con una o más líneas.
class Pedido(
    val id: Int,
    val cliente: Cliente,
    val lineas: List<LineaPedido>
) {
    init {
        require(lineas.isNotEmpty()) { "El pedido debe tener al menos un producto." }
    }

    val subtotal: Double get() = lineas.sumOf { it.subtotal }
    val descuentoTotal: Double get() = lineas.sumOf { it.descuento }
    val total: Double get() = subtotal - descuentoTotal

    // Desestructuración: val (cliente, lineas, total) = pedido
    operator fun component1(): Cliente = cliente
    operator fun component2(): List<LineaPedido> = lineas
    operator fun component3(): Double = total
}
