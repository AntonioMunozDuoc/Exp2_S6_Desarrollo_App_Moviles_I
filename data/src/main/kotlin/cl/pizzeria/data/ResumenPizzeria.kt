package cl.pizzeria.data

// Datos que muestra la pantalla de inicio (S5): totales y último cliente registrado.
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String?
) {
    val mensaje: String
        get() = "Hay $totalClientes cliente(s) registrado(s) y $totalPedidos pedido(s) realizado(s). " +
            "Último cliente: ${ultimoCliente ?: "sin registros"}."
}
