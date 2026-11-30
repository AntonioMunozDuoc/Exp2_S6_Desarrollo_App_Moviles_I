# PizzeriaApp - Avanzando hacia Android Studio (PMY2201)

**Alumno:** Antonio Muñoz
**Asignatura:** Desarrollo App Móviles I (PMY2201) - Duoc UC
**Evaluación:** Actividad sumativa Experiencia 2, Semana 6 ("Avanzando hacia Android Studio")
**Repositorio:** https://github.com/AntonioMunozDuoc/Exp2_S6_Desarrollo_App_Moviles_I

Aplicación Android en Kotlin con Jetpack Compose para la gestión de una pizzería (clientes, productos y pedidos). Sobre la base modular de la semana 5 incorpora **animaciones Fade In/Out**, un **menú desplegable con íconos** y **notificaciones de progreso** conectadas al módulo de datos.

## Tecnologías

| Tecnología | Uso en el proyecto |
| --- | --- |
| Kotlin 2.1 | Lenguaje de toda la aplicación. |
| Jetpack Compose + Material 3 | Interfaz: pantallas, `AnimatedVisibility`, `DropdownMenu`, indicadores de progreso. |
| ViewModel + LiveData | Estado compartido entre el módulo de datos y la interfaz (`observeAsState`). |
| Kotlin Coroutines | Tareas asíncronas con demora simulada (`delay`, `viewModelScope`). |
| Gradle (Kotlin DSL + version catalog) | Construcción y modularización (`gradle/libs.versions.toml`). |
| Android Studio | Entorno de desarrollo y pruebas en AVD. |

## Estructura modular

```
PizzeriaApp/
├── settings.gradle.kts          (declara :app, :data y :utilidades)
├── build.gradle.kts
├── gradle/libs.versions.toml    (versiones y dependencias)
├── app/                         MÓDULO UI (Jetpack Compose)
│   └── src/main/kotlin/cl/pizzeria/app/
│       ├── MainActivity.kt
│       ├── viewmodel/PizzeriaViewModel.kt
│       └── ui/
│           ├── PizzeriaApp.kt        (Scaffold, barra superior, navegación con Fade In/Out)
│           ├── Componentes.kt        (MenuPrincipal, IndicadorProgreso, campos de formulario)
│           ├── Pantalla.kt           (enum con título e ícono de cada pantalla)
│           ├── PantallaInicio.kt     (resumen)
│           ├── PantallaClientes.kt
│           ├── PantallaProductos.kt
│           ├── PantallaPedidos.kt
│           └── theme/Theme.kt
├── data/                        MÓDULO DE DATOS (Kotlin puro)
│   └── src/main/kotlin/cl/pizzeria/data/
│       ├── Categoria.kt, Cliente.kt, Producto.kt, Pedido.kt
│       ├── ResumenPizzeria.kt
│       └── PizzeriaRepository.kt
├── utilidades/                  MÓDULO DE UTILIDADES (Kotlin puro)
│   └── src/main/kotlin/cl/pizzeria/utilidades/
│       ├── Validaciones.kt, Precios.kt, Texto.kt, Registro.kt
├── docs/PRUEBAS.md              (plan y registro de pruebas)
└── capturas/                    (evidencias de la entrega)
```

Dependencias entre módulos: `:app` → `:data` y `:utilidades`; `:data` → `:utilidades`.

## Cumplimiento de los requerimientos

| Requerimiento (instrucciones S6) | Dónde se implementa |
| --- | --- |
| **Paso 1.** Fade In al iniciar la pantalla principal. | `PizzeriaApp.kt`: `contenidoVisible` parte en `false` y un `LaunchedEffect` lo activa; `ContenidoAnimado` envuelve el contenido en `AnimatedVisibility` con `fadeIn(tween(600))`. |
| **Paso 1.** Fade Out al cambiar de pantalla (por ejemplo, de la principal al registro de pedidos). | `navegarA()` en `PizzeriaApp.kt`: oculta el contenido (`fadeOut(tween(300))`), espera a que termine, cambia de pantalla y lo vuelve a mostrar con Fade In. |
| **Paso 1.** Usar `AnimatedVisibility`. | `ContenidoAnimado` en `PizzeriaApp.kt` (transición entre pantallas), `PantallaInicio.kt` (aparición del resumen) e `IndicadorProgreso` en `Componentes.kt` (fade combinado con `expandVertically`/`shrinkVertically` para evitar saltos de diseño). |
| **Paso 2.** Menú desplegable con `DropdownMenu` accesible desde un botón en la barra superior. | `MenuPrincipal` en `Componentes.kt`, ubicado en las `actions` del `TopAppBar` (`PizzeriaApp.kt`). |
| **Paso 2.** Acceso a clientes, productos y pedidos con íconos. | `Pantalla.kt` define el ícono de cada opción (`Home`, `Person`, `ShoppingCart`, `List`); el menú los muestra como `leadingIcon` y marca la pantalla actual con un check. |
| **Paso 3.** Indicador de progreso (`CircularProgressIndicator` / `LinearProgressIndicator`) con State o LiveData. | `IndicadorProgreso` en `Componentes.kt` usa ambos; el estado (`EstadoCarga`) vive en un `LiveData` del `PizzeriaViewModel` y se observa con `observeAsState`. |
| **Paso 3.** Mensajes personalizados ("Cargando datos...", "Generando resumen..."). | `PizzeriaViewModel.kt`: `cargarResumen`, `registrarCliente` y `registrarPedido` cambian el mensaje según la etapa ("Guardando cliente...", "Guardando pedido...", "Generando resumen..."). |
| **Paso 4.** Integrar animaciones, menú y progreso con las funcionalidades existentes. | El menú navega a las pantallas de registro y listado; cada cambio de pantalla dispara las animaciones; el progreso aparece mientras `PizzeriaRepository` (módulo de datos) carga, guarda o resume. |
| **Paso 5.** Pruebas y validación en AVD o dispositivo físico. | `docs/PRUEBAS.md`. |
| **Paso 6.** Entrega: proyecto, capturas y archivo comprimido. | Este proyecto (repositorio de GitHub y archivo comprimido) + carpeta `capturas/`. |

## Cumplimiento de la pauta de evaluación

| Criterio | Evidencia |
| --- | --- |
| 1. Animaciones con `AnimatedVisibility` (carga inicial y navegación). | Fade In inicial, Fade Out/In entre pantallas, bloqueo de toques mientras se navega (`navegando`) y respuesta al botón Atrás (`BackHandler`). Duraciones centralizadas en `DURACION_FADE_IN_MS` y `DURACION_FADE_OUT_MS`. |
| 2. Menú con `DropdownMenu`, navegación e íconos. | `MenuPrincipal`; contenido con ancho máximo de 640 dp y desplazamiento vertical para pantallas pequeñas y tablets. |
| 3. Notificaciones con Progress Indicator y mensajes claros. | `IndicadorProgreso` + `EstadoCarga`; los botones de acción se deshabilitan mientras hay una tarea en curso. |
| 4. Integración entre animaciones, menú y progreso. | Un único `PizzeriaViewModel` y una única raíz (`PizzeriaApp`) coordinan navegación, estado de carga y avisos (Snackbar). |
| 5. Pruebas documentadas. | `docs/PRUEBAS.md` (casos, resultado esperado y registro por dispositivo). |
| 6. Entrega completa. | Proyecto en el repositorio de GitHub, README, documentación de pruebas y las 12 capturas de la carpeta `capturas/` (listadas en la sección Capturas). |

## Modelo y reglas de negocio

- **Clientes:** dos clientes son iguales si coinciden nombre y correo, sin distinguir mayúsculas ni espacios sobrantes (`Cliente.equals`); el registro rechaza duplicados.
- **Productos:** `Producto` incluye un `descuento` (0.15 en *Gourmet Trufa* y 0.20 en *Combo Familiar*).
- **Pedidos:** una línea por producto con cantidad entre 1 y 100; el total descuenta la promoción de cada producto.
- **Validaciones (módulo :utilidades):** nombre, correo (Regex), teléfono (formato `+XX (XXX) XXX-XXXX`), dirección y cantidad.
- **Datos iniciales:** al abrir la app se cargan 2 clientes y 1 pedido de ejemplo para que el resumen no parta vacío.

## Instalación y uso

Requisitos:

- **Android Studio** reciente (se usó Android Studio Rabbit). Incluye el JDK necesario.
- **SDK de Android 36** (Android Studio lo ofrece descargar al sincronizar).
- **JDK entre 17 y 23** para Gradle 8.13. Si el IDE detecta una versión más nueva (por ejemplo Java 25), elegir **Use JVM 21**.
- Un **AVD** (por ejemplo, Pixel 4 con imagen API 31 o superior) o un teléfono con depuración USB.

Pasos:

1. Clonar el repositorio o descargar el ZIP: `https://github.com/AntonioMunozDuoc/Exp2_S6_Desarrollo_App_Moviles_I`
2. **Guardar el proyecto en una ruta sin tildes ni "ñ"** (por ejemplo `C:\Proyectos\PizzeriaApp`); en Windows el Android Gradle Plugin falla si la ruta tiene caracteres especiales.
3. En Android Studio ir a **File > Open** y elegir la carpeta `PizzeriaApp` (la que contiene `settings.gradle.kts`). Esperar la sincronización de Gradle (descarga dependencias y, si falta, el SDK 36).
4. Seleccionar el AVD en la barra superior y presionar **Run** (triángulo verde).
5. Si el IDE ofrece actualizar el Android Gradle Plugin, no es necesario aceptarlo: el proyecto está configurado con AGP 8.11 y Gradle 8.13.

### Cómo probar la aplicación

1. **Fade In y progreso:** al abrir la app se ve "Cargando datos..." y luego "Generando resumen..."; aparece el resumen (2 clientes, 1 pedido, último cliente Diego Rojas).
2. **Menú:** tocar el ícono de tres puntos (arriba a la derecha) y elegir **Clientes**: la pantalla actual se desvanece y la nueva aparece con Fade In.
3. **Validaciones:** en Clientes probar `algo@` como correo, `12345` como teléfono y campos vacíos.
4. **Registro:** crear un cliente válido; se ve el progreso, el aviso inferior y el resumen actualizado en Inicio.
5. **Pedidos:** elegir cliente, producto y cantidad (probar `0`, `101` y `abc`); con *Combo Familiar* x2 el total es $35.184.

Más casos en `docs/PRUEBAS.md`.

## Capturas

Las evidencias están en la carpeta `capturas/` (formato PNG):

| Archivo | Contenido |
| --- | --- |
| `01 Estructura Modular.png` | Android Studio, vista Project, con los módulos `app`, `data` y `utilidades`. |
| `02 Fade In Inicio.png` | Pantalla de inicio con el contenido apareciendo (Fade In). |
| `03 Fade Out Transicion.png` | Cambio de pantalla con el contenido desvaneciéndose (Fade Out). |
| `04 Menu Desplegable.png` | Menú abierto con las 4 opciones e íconos. |
| `05 Progreso Cargando Datos.png` | Indicador de progreso con "Cargando datos...". |
| `06 Progreso Generando Resumen.png` | Indicador de progreso con "Generando resumen...". |
| `07 Progreso Guardando.png` | Indicador de progreso al guardar un cliente o pedido. |
| `08 Clientes Validaciones.png` | Errores de validación en el formulario de clientes. |
| `09 Cliente Registrado.png` | Aviso de cliente registrado correctamente. |
| `10 Pedido Registrado.png` | Pedido registrado con total y descuento. |
| `11 Resumen Final.png` | Inicio con el resumen actualizado. |
| `12 Segundo Dispositivo.png` | La aplicación corriendo en un segundo dispositivo. |
