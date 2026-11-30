package cl.pizzeria.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.Cliente
import cl.pizzeria.data.Pedido
import cl.pizzeria.data.Producto
import cl.pizzeria.utilidades.formatearPrecio
import cl.pizzeria.utilidades.validarCantidad

// Registro y listado de pedidos: se elige cliente, producto y cantidad (validada con el rango 1-100).
@Composable
fun PantallaPedidos(
    clientes: List<Cliente>,
    menu: List<Producto>,
    pedidos: List<Pedido>,
    cargando: Boolean,
    onRegistrar: (Cliente, Producto, Int, (Boolean) -> Unit) -> Unit
) {
    var indiceCliente by rememberSaveable { mutableStateOf(-1) }
    var idProducto by rememberSaveable { mutableStateOf(-1) }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Registro de pedidos", style = MaterialTheme.typography.titleLarge)

        Text(text = "1. Selecciona el cliente", style = MaterialTheme.typography.titleMedium)
        if (clientes.isEmpty()) {
            Text(text = "Primero registra un cliente en la sección Clientes.")
        }
        clientes.forEachIndexed { indice, cliente ->
            OpcionSeleccionable(
                texto = cliente.nombre,
                seleccionado = indice == indiceCliente,
                onSeleccionar = { indiceCliente = indice }
            )
        }
        errores["cliente"]?.let { MensajeError(it) }

        Text(text = "2. Selecciona el producto", style = MaterialTheme.typography.titleMedium)
        menu.forEach { producto ->
            OpcionSeleccionable(
                texto = "${producto.nombre} · ${formatearPrecio(producto.precio)}",
                seleccionado = producto.id == idProducto,
                onSeleccionar = { idProducto = producto.id }
            )
        }
        errores["producto"]?.let { MensajeError(it) }

        Text(text = "3. Indica la cantidad", style = MaterialTheme.typography.titleMedium)
        CampoFormulario("Cantidad (1 a 100)", cantidad, { cantidad = it }, errores["cantidad"], KeyboardType.Number)

        Button(
            onClick = {
                val cliente = clientes.getOrNull(indiceCliente)
                val producto = menu.firstOrNull { it.id == idProducto }
                val erroresNuevos = mutableMapOf<String, String>()
                if (cliente == null) erroresNuevos["cliente"] = "Selecciona un cliente."
                if (producto == null) erroresNuevos["producto"] = "Selecciona un producto."
                erroresNuevos.putAll(validarCantidad(cantidad))
                errores = erroresNuevos

                if (cliente != null && producto != null && erroresNuevos.isEmpty()) {
                    onRegistrar(cliente, producto, cantidad.trim().toInt()) { registrado ->
                        if (registrado) {
                            indiceCliente = -1
                            idProducto = -1
                            cantidad = "1"
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar pedido")
        }

        Text(
            text = "Pedidos realizados (${pedidos.size})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        pedidos.asReversed().forEach { pedido ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Pedido #${pedido.id} · ${pedido.cliente.nombre}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    pedido.lineas.forEach { linea ->
                        Text(text = "${linea.producto.nombre} x${linea.cantidad} = ${formatearPrecio(linea.subtotal)}")
                    }
                    if (pedido.descuentoTotal > 0) {
                        Text(
                            text = "Descuento: -${formatearPrecio(pedido.descuentoTotal)}",
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(text = "Total: ${formatearPrecio(pedido.total)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
