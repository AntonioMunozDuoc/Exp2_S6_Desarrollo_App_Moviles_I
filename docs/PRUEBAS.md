# Plan y registro de pruebas - Semana 6

**Proyecto:** PizzeriaApp | **Alumno:** Antonio Muñoz

## Dispositivos de prueba

| ID | Dispositivo | Versión de Android | Tipo |
| --- | --- | --- | --- |
| D1 | Pixel 4 (AVD) | Android 17, API 37 (imagen Google Play Intel x86_64) | Emulador, teléfono |
| D2 | (indicar modelo del segundo AVD o teléfono físico) | (indicar versión) | Emulador / físico |

Marcar cada celda con ✔ (cumple) o ✘ (falla, anotar el ajuste hecho) al ejecutar la prueba.

## Casos de prueba

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 |
| --- | --- | --- | --- | --- | --- |
| 1 | Fade In inicial | Abrir la app. | El contenido aparece de forma gradual (~0,6 s), sin saltos. | ☐ | ☐ |
| 2 | Progreso al iniciar | Observar la parte superior al abrir. | Barra y círculo de progreso con "Cargando datos..." y luego "Generando resumen..."; luego desaparecen con Fade Out. | ☐ | ☐ |
| 3 | Resumen en Inicio | Esperar a que termine la carga. | Se muestran 2 clientes, 1 pedido y último cliente "Diego Rojas". | ☐ | ☐ |
| 4 | Menú desplegable | Tocar el ícono de tres puntos. | Aparecen Inicio, Clientes, Productos y Pedidos, cada uno con ícono; la pantalla actual lleva un check. | ☐ | ☐ |
| 5 | Navegación con animación | Elegir "Clientes" en el menú. | La pantalla actual se desvanece (~0,3 s), cambia el título y la nueva aparece con Fade In. | ☐ | ☐ |
| 6 | Toques repetidos | Elegir varias opciones del menú en rápida sucesión. | La app no se bloquea ni muestra pantallas a medias; se atiende un cambio a la vez. | ☐ | ☐ |
| 7 | Botón Atrás | En Clientes, presionar Atrás. | Vuelve a Inicio con la misma transición Fade Out / Fade In. | ☐ | ☐ |
| 8 | Validación de cliente | En Clientes registrar con campos vacíos, luego correo `algo@` y teléfono `12345`. | Mensajes de error bajo cada campo; no se guarda nada. | ☐ | ☐ |
| 9 | Registro de cliente | Nombre "Ana Paz", correo `ana@mail.cl`, teléfono `56 911 111 1111`, dirección "Calle 12345". | Progreso "Guardando cliente..." y "Generando resumen..."; aviso "Cliente registrado correctamente."; la lista pasa a 3 y el formulario se limpia. | ☐ | ☐ |
| 10 | Cliente duplicado | Registrar de nuevo "ANA PAZ" con `ana@mail.cl`. | Aviso "Ese cliente ya está registrado..."; la lista sigue en 3. | ☐ | ☐ |
| 11 | Productos | Ir a Productos. | 6 productos con precio en formato chileno; promoción del 15% (Gourmet Trufa) y 20% (Combo Familiar). | ☐ | ☐ |
| 12 | Pedido sin datos | En Pedidos presionar "Registrar pedido" sin elegir nada. | Errores "Selecciona un cliente." y "Selecciona un producto."; no se crea el pedido. | ☐ | ☐ |
| 13 | Cantidad inválida | Probar `0`, `101` y `abc`. | Mensaje de error de cantidad en cada caso. | ☐ | ☐ |
| 14 | Pedido válido | Cliente "Ana Paz", Combo Familiar, cantidad 2. | Progreso "Guardando pedido..."; aviso con total **$35.184** (descuento 20% aplicado); el pedido aparece en la lista. | ☐ | ☐ |
| 15 | Resumen actualizado | Volver a Inicio. | Muestra 3 clientes, 2 pedidos y último cliente "Ana Paz". | ☐ | ☐ |
| 16 | Actualizar resumen | Presionar "Actualizar resumen". | Se muestra el progreso y el botón queda deshabilitado mientras dura. | ☐ | ☐ |
| 17 | Rotación | Rotar el dispositivo en cualquier pantalla. | Se conservan los datos y la pantalla actual; el contenido vuelve a aparecer con Fade In. | ☐ | ☐ |
| 18 | Modo oscuro | Activar el tema oscuro del sistema. | Colores legibles en todas las pantallas. | ☐ | ☐ |

## Decisiones de diseño y ajustes

- **Orden de la transición:** el cambio de pantalla se hace *después* del Fade Out (300 ms + 50 ms de margen); si se cambiara antes, el contenido nuevo aparecería de golpe y la animación de salida no se vería.
- **Bloqueo durante la navegación:** la variable `navegando` ignora toques mientras hay una transición en curso, para evitar cambios superpuestos.
- **Duraciones distintas:** Fade In de 600 ms (entrada más suave) y Fade Out de 300 ms (salida rápida para no hacer esperar al usuario).
- **Una sola tarea a la vez:** el `PizzeriaViewModel` ignora nuevas órdenes mientras hay una tarea en curso y los botones se deshabilitan, de modo que el indicador de progreso siempre refleja un estado coherente.
- **Mensaje de progreso conservado:** al terminar una tarea se mantiene el último texto para que no desaparezca antes de que termine el Fade Out del indicador.
- **Pantallas pequeñas y tablets:** el contenido tiene ancho máximo de 640 dp y desplazamiento vertical; el teclado no tapa los campos (`imePadding`).

## Observaciones de la ejecución

**Resultado:** D1: __ de 18 pruebas ✔ | D2: __ de 18 pruebas ✔ (completar con el conteo final).

**Orden de ejecución.** Los datos viven solo en memoria, por lo que las pruebas 9, 10, 14 y 15 se ejecutaron en ese orden y sin reiniciar la app entre ellas (al reiniciar vuelven los datos de ejemplo: 2 clientes y 1 pedido). En D2 se repitió la secuencia completa desde cero.

**Problemas encontrados durante el desarrollo y ajustes realizados:**

1. **Ruta del proyecto con caracteres especiales.** Al abrir el proyecto desde una carpeta con "ñ" (`Exp2_S6_Antonio_Muñoz`), el Android Gradle Plugin falló con el error "Your project path contains non-ASCII characters". *Ajuste:* se movió el proyecto a `C:\Proyectos\PizzeriaApp`.
2. **JVM incompatible con Gradle.** Android Studio detectó Java 25, pero Gradle 8.13 solo admite de la 8 a la 23. *Ajuste:* se configuró el IDE para usar JVM 21 (JetBrains Runtime incluido).
3. **Error de compilación en `PizzeriaApp.kt`.** `AnimatedVisibility` se llamaba dentro de un `Box` anidado en un `Column`, y Kotlin intentaba usar la versión de `ColumnScope` ("cannot be called in this context with an implicit receiver"). *Ajuste:* la llamada se movió a la función `ContenidoAnimado`, definida en el mismo archivo; el comportamiento de las animaciones no cambió.
4. **Saltos de diseño al aparecer el progreso.** El `IndicadorProgreso` y el resumen de Inicio solo usaban `fadeIn`/`fadeOut`, por lo que el contenido de abajo se desplazaba de golpe cuando aparecían o desaparecían. *Ajuste:* se combinó el fade con `expandVertically`/`shrinkVertically` (en `Componentes.kt` y `PantallaInicio.kt`), de modo que el cambio de tamaño también es gradual.

**Notas sobre las pruebas:**

- Pruebas 1, 2, 5 y 17 (animaciones): duran menos de un segundo; para las capturas se subieron temporalmente las duraciones a 3000 ms y luego se restauraron a 600 y 300 ms.
- Prueba 13: el campo de cantidad usa teclado numérico; si el emulador no permite escribir letras, el caso `abc` se valida con el teclado físico del computador.
- Prueba 18 (modo oscuro): el tema define un esquema de colores oscuro propio (`EsquemaOscuro`) y el texto toma sus colores del tema.
