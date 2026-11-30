package cl.pizzeria.data

import cl.pizzeria.utilidades.Registro
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria. Las funciones suspendidas simulan una demora de carga (como una red o una base de datos)
 * para que la interfaz muestre los indicadores de progreso de la actividad.
 */
class PizzeriaRepository {

    private val registroClientes = Registro<Cliente>()
    private val listaPedidos = mutableListOf<Pedido>()
    private var siguienteIdPedido = 1
    private var datosCargados = false

    val menu: List<Producto> = listOf(
        Producto(1, "Margarita", Categoria.PIZZA, 8990.0),
        Producto(2, "Pepperoni", Categoria.PIZZA, 10990.0),
        Producto(3, "Gourmet Trufa", Categoria.PIZZA, 15990.0, descuento = 0.15),
        Producto(4, "Combo Familiar", Categoria.PIZZA, 21990.0, descuento = 0.20),
        Producto(5, "Bebida 1,5 L", Categoria.BEBIDA, 2490.0),
        Producto(6, "Queso extra", Categoria.INGREDIENTE, 1200.0)
    )

    // Carga los datos de ejemplo la primera vez; en las siguientes solo simula la demora.
    suspend fun cargarDatosIniciales() {
        delay(DEMORA_CARGA_MS)
        if (datosCargados) return
        datosCargados = true

        val camila = Cliente("Camila Soto", "camila.soto@mail.cl", "+56 (912) 345-6789", "Av. Siempre Viva 742")
        val diego = Cliente("Diego Rojas", "diego.rojas@mail.cl", "+56 (987) 654-3210", "Los Aromos 1520")
        registroClientes.registrar(camila)
        registroClientes.registrar(diego)
        listaPedidos.add(Pedido(siguienteIdPedido++, camila, listOf(LineaPedido(menu[2], 2))))
    }

    suspend fun generarResumen(): ResumenPizzeria {
        delay(DEMORA_RESUMEN_MS)
        return ResumenPizzeria(
            totalClientes = registroClientes.cantidad,
            totalPedidos = listaPedidos.size,
            ultimoCliente = registroClientes.todos().lastOrNull()?.nombre
        )
    }

    fun obtenerClientes(): List<Cliente> = registroClientes.todos()

    fun obtenerPedidos(): List<Pedido> = listaPedidos.toList()

    // Devuelve false si ya existía un cliente igual (mismo nombre y correo).
    suspend fun registrarCliente(cliente: Cliente): Boolean {
        delay(DEMORA_GUARDADO_MS)
        return registroClientes.registrar(cliente)
    }

    suspend fun registrarPedido(cliente: Cliente, producto: Producto, cantidad: Int): Pedido {
        delay(DEMORA_GUARDADO_MS)
        val pedido = Pedido(siguienteIdPedido++, cliente, listOf(LineaPedido(producto, cantidad)))
        listaPedidos.add(pedido)
        return pedido
    }

    private companion object {
        const val DEMORA_CARGA_MS = 1200L
        const val DEMORA_RESUMEN_MS = 800L
        const val DEMORA_GUARDADO_MS = 600L
    }
}
