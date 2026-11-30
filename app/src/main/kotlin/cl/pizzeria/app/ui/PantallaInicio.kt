package cl.pizzeria.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.pizzeria.app.ui.theme.PizzeriaTheme
import cl.pizzeria.data.ResumenPizzeria

// Pantalla inicial (S5): saludo + resumen con total de clientes, total de pedidos y último cliente registrado.
@Composable
fun PantallaInicio(
    resumen: ResumenPizzeria?,
    cargando: Boolean,
    onActualizar: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Bienvenidos a la mejor pizzería de la ciudad",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(text = "Resumen del sistema", style = MaterialTheme.typography.titleMedium)

        // El resumen aparece con Fade In cuando el módulo de datos termina de generarlo.
        AnimatedVisibility(
            visible = resumen != null,
            enter = fadeIn(tween(500)) + expandVertically(tween(500)),
            exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
        ) {
            if (resumen != null) {
                ContenidoResumen(resumen)
            }
        }

        if (resumen == null && !cargando) {
            Text(text = "Aún no hay datos para mostrar.")
        }

        Button(onClick = onActualizar, enabled = !cargando) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Actualizar resumen")
        }
    }
}

@Composable
private fun ContenidoResumen(resumen: ResumenPizzeria) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaDato(
                modifier = Modifier.weight(1f),
                icono = Icons.Default.Person,
                valor = resumen.totalClientes.toString(),
                titulo = "Clientes registrados"
            )
            TarjetaDato(
                modifier = Modifier.weight(1f),
                icono = Icons.AutoMirrored.Filled.List,
                valor = resumen.totalPedidos.toString(),
                titulo = "Pedidos realizados"
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Último cliente registrado", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = resumen.ultimoCliente ?: "Sin clientes todavía",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        Text(text = resumen.mensaje, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TarjetaDato(
    modifier: Modifier,
    icono: ImageVector,
    valor: String,
    titulo: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(imageVector = icono, contentDescription = null)
            Text(text = valor, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(text = titulo, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaInicioPreview() {
    PizzeriaTheme {
        PantallaInicio(
            resumen = ResumenPizzeria(totalClientes = 3, totalPedidos = 5, ultimoCliente = "Camila Soto"),
            cargando = false,
            onActualizar = {}
        )
    }
}
