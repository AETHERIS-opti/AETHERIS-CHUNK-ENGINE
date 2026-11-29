# AETHERIS CHUNK ENGINE — investigación técnica y estado de validación

## 1. Hechos de implementación examinados

### `RenderGlobal`

La referencia MCP 1.8.9 examinada contiene un `ChunkRenderDispatcher` creado como campo de `RenderGlobal`; conserva `chunksToUpdate` como `LinkedHashSet<RenderChunk>`. Durante `setupTerrain`, consume/rota ese conjunto, ejecuta `updateChunkNow` para chunks cercanos y reintroduce trabajo pendiente. Esto significa que ya hay deduplicación por identidad en el conjunto de chunks pendientes de `RenderGlobal`, pero eso no prueba deduplicación global de todas las tareas que llegan al dispatcher.

La misma ruta procesa chunks cercanos sincrónicamente mediante `updateChunkNow`, por lo que no sería seguro retrasar todas las reconstrucciones o aplicar un presupuesto arbitrario por frame.

### `ChunkRenderDispatcher`

El código MCP consultado para 1.8.9 muestra:

- `queueChunkUpdates` creada con capacidad fija de 100.
- `updateChunkLater(RenderChunk)` crea un `ChunkCompileTaskGenerator`, registra un callback para retirar esa tarea de la cola al terminar y realiza `offer`; si falla, termina la tarea.
- El constructor calcula `i` a partir del heap máximo, `j` a partir de `availableProcessors() - 2` y el límite de memoria `i / 5`.
- Si se usa el constructor por defecto (`-1`), `countRenderBuilders` se calcula como `clamp(j * 8, 1, i)`.
- Se crea un `ChunkRenderWorker` por cada iteración de `k < j`, más un worker auxiliar con builder propio.
- Los uploads se procesan desde la cola correspondiente en la ruta principal del dispatcher.

Por tanto, el único punto de intervención seleccionado para esta fase es limitar la consulta de procesadores empleada para calcular `j`, sin reordenar, eliminar ni cancelar tareas.

## 2. Auditoría de mods

| Candidato | Evidencia localizada | Decisión para este módulo |
|---|---|---|
| PolyPatcher 1.10.3 | La página de Modrinth consultada para el identificador de versión `uJQgj3TS` declara Minecraft 1.12.2. La ficha de PolyPatcher describe el proyecto para 1.8.9 y 1.12.2, pero la evidencia de versión concreta 1.10.3 no acredita 1.8.9. | No se incorpora ni se marca compatible como 1.8.9. Debe seleccionarse un archivo cuya ficha exacta declare 1.8.9. |
| BetterFps 1.2.0 | El repositorio público es auténtico y LGPL-2.1. Existe un reporte histórico para 1.8.9/Forge 11.15.1.1722 que aclara que esa versión no añade un botón en Options y usa F12 para su panel. Eso no demuestra compatibilidad con Forge 11.15.1.1902 ni mejoras concretas del scheduler. | No se integra; evitar solapar funciones de math/optimizaciones no relacionadas al chunk. Prueba exacta pendiente. |
| MemoryFix (prplz) | Repositorio público archivado, descrito expresamente como mod Forge 1.8.9 para fugas de memoria asociadas a capas OptiFine, iconos de resource packs grandes y `System.gc()` al cambiar mundo. | Complementario de memoria, no sustituye el scheduler de chunks. No se incorpora en este JAR. |
| OptiFine 1.8.9 | Cambia componentes de renderizado y el comportamiento de buffers/visibilidad puede variar según versión/configuración. No hay prueba de coexistencia con este transformador en este entorno. | Compatibilidad no confirmada; probar con la build exacta de OptiFine que use la instalación. |
| Phosphor Legacy Forge | Proyecto de port de optimización de iluminación para 1.8.9 listado en la comunidad de mods útiles. | Optimiza un área diferente; interacción de carga de mundo y render chunk requiere prueba real. No se incorpora. |

## 3. Alcance de la optimización activa

El hook afecta exclusivamente a la decisión de paralelismo que realiza el constructor de `ChunkRenderDispatcher`. No toca:

- `RenderChunk.rebuildChunk` ni `resortTransparency`.
- `ChunkCompileTaskGenerator` ni su estado de cancelación.
- La cola `queueChunkUpdates`.
- `VisGraph`, el resultado de visibilidad, o las caras generadas.
- `RegionRenderCacheBuilder` internals.
- VBO/display lists, contexto OpenGL o uploads.
- World data, paquetes de red, movimiento o mecánicas.

El hook reemplaza `INVOKEVIRTUAL java/lang/Runtime.availableProcessors()I` por `INVOKESTATIC ChunkWorkerPolicy.availableProcessors(Ljava/lang/Runtime;)I` solo en `<init>(I)V` y solo si encuentra exactamente una coincidencia. Si la clase o la instrucción no coincide, devuelve el bytecode original.

## 4. Estado de pruebas

### Ejecutadas en esta sesión

- Revisión estática de la fórmula de paralelismo y el tamaño de builders en el código consultado de 1.8.9.
- Revisión estática de que el proyecto no cambia geometría, visibilidad ni llamadas OpenGL.
- La política de CPU se mantiene aislada en una clase Java sin imports de Minecraft/Forge para poder compilarse y probarse por separado.

### No ejecutadas

- `gradle build` con ForgeGradle 2.1.
- Reobfuscation y validación del manifest dentro del JAR final.
- Arranque real de Minecraft con Forge 11.15.1.1902.
- Linux x86/Java 8 real.
- OptiFine, PolyPatcher, BetterFps, MemoryFix y Phosphor en una misma matriz de compatibilidad.
- FPS promedio, 1% lows, frametime, consumo CPU, GC, heap y tiempo de reconstrucción.

No hay resultados sintéticos ni FPS inventados en este informe.

## 5. Próxima etapa técnica antes de ampliar el motor

1. Compilar con JDK 8 y ForgeGradle 2.1 contra exactamente `1.8.9-11.15.1.1902-1.8.9`.
2. Inspeccionar bytecode original y transformado de `ChunkRenderDispatcher.<init>(I)V`; verificar que el stack descriptor se mantiene válido.
3. Arrancar el juego limpio y revisar que el coremod y `@Mod` se descubren.
4. Comparar `workerCap=1`, `workerCap=2` y política desactivada bajo la misma escena, sin mods adicionales.
5. Verificar que el ritmo de reconstrucción no introduce chunks incompletos o demoras visibles.
6. Repetir con cada mod opcional por separado, usando versiones exactas.

La deduplicación de reconstrucciones queda deliberadamente fuera hasta modelar las garantías de invalidación/cancelación de `RenderChunk` y `ChunkCompileTaskGenerator` con pruebas dentro del cliente real.
