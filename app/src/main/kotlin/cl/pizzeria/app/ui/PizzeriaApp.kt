package cl.pizzeria.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.pizzeria.app.viewmodel.EstadoCarga
import cl.pizzeria.app.viewmodel.PizzeriaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Duración de las animaciones de transición (milisegundos).
const val DURACION_FADE_IN_MS = 600
const val DURACION_FADE_OUT_MS = 300

/**
 * Raíz de la app: barra superior con menú desplegable, indicador de progreso y contenido animado.
 *
 * - Fade In: el contenido aparece gradualmente al abrir la app y al llegar a cada pantalla.
 * - Fade Out: antes de cambiar de pantalla el contenido actual se desvanece; recién entonces se cambia el destino.
 * Ambos efectos usan AnimatedVisibility.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaApp(viewModel: PizzeriaViewModel = viewModel()) {
    val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
    val resumen by viewModel.resumen.observeAsState()
    val clientes by viewModel.clientes.observeAsState(emptyList())
    val pedidos by viewModel.pedidos.observeAsState(emptyList())
    val aviso by viewModel.aviso.observeAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var contenidoVisible by remember { mutableStateOf(false) }
    var navegando by remember { mutableStateOf(false) }

    // Fade In inicial: la primera composición parte invisible y enseguida se activa la animación.
    LaunchedEffect(Unit) {
        contenidoVisible = true
    }

    // Avisos puntuales (cliente guardado, pedido registrado, etc.).
    LaunchedEffect(aviso) {
        aviso?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.avisoMostrado()
        }
    }

    // Cambio de pantalla con Fade Out -> cambio de destino -> Fade In.
    fun navegarA(destino: Pantalla) {
        if (destino == pantalla || navegando) return
        scope.launch {
            navegando = true
            contenidoVisible = false
            delay(DURACION_FADE_OUT_MS + 50L)
            pantalla = destino
            contenidoVisible = true
            navegando = false
        }
    }

    BackHandler(enabled = pantalla != Pantalla.INICIO) {
        navegarA(Pantalla.INICIO)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = pantalla.titulo) },
                actions = {
                    MenuPrincipal(
                        pantallaActual = pantalla,
                        onSeleccionar = { navegarA(it) }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingInterno ->
        Column(modifier = Modifier.padding(paddingInterno)) {
            IndicadorProgreso(estado = estadoCarga)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .imePadding()
            ) {
                ContenidoAnimado(visible = contenidoVisible) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when (pantalla) {
                            Pantalla.INICIO -> PantallaInicio(
                                resumen = resumen,
                                cargando = estadoCarga.cargando,
                                onActualizar = { viewModel.cargarResumen() }
                            )

                            Pantalla.CLIENTES -> PantallaClientes(
                                clientes = clientes,
                                cargando = estadoCarga.cargando,
                                onRegistrar = { cliente, alTerminar ->
                                    viewModel.registrarCliente(cliente, alTerminar)
                                }
                            )

                            Pantalla.PRODUCTOS -> PantallaProductos(menu = viewModel.menu)

                            Pantalla.PEDIDOS -> PantallaPedidos(
                                clientes = clientes,
                                menu = viewModel.menu,
                                pedidos = pedidos,
                                cargando = estadoCarga.cargando,
                                onRegistrar = { cliente, producto, cantidad, alTerminar ->
                                    viewModel.registrarPedido(cliente, producto, cantidad, alTerminar)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Envuelve el contenido con Fade In / Fade Out (AnimatedVisibility). Va en una función aparte para que
// Kotlin no use la versión de ColumnScope, que no se puede llamar desde dentro del Box.
@Composable
private fun ContenidoAnimado(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = DURACION_FADE_IN_MS)),
        exit = fadeOut(animationSpec = tween(durationMillis = DURACION_FADE_OUT_MS)),
        modifier = Modifier.fillMaxSize()
    ) {
        content()
    }
}
