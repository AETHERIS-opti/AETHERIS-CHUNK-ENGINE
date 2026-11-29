# AETHERIS CHUNK ENGINE 0.1.1 — auditoría de continuación

Fecha: 2026-11-28

## Estado real del workspace

Se continuó sobre el proyecto fuente 0.1.0 existente. No había un JAR previo ni binarios de Forge/Gradle/JDK 8 en el workspace. No se reconstruyó el proyecto desde cero.

## Hallazgos de código

1. El punto de hook previsto es técnicamente coherente con el código de `ChunkRenderDispatcher` de Minecraft 1.8.9: el constructor llama a `Runtime.getRuntime().availableProcessors()` y el valor se usa para calcular `j`, el número de `ChunkRenderWorker`. `j` también determina el número predeterminado de `RegionRenderCacheBuilder` cuando el argumento del constructor es negativo.
2. El reemplazo ASM conserva la forma de la pila: el `Runtime` que antes era receptor de `INVOKEVIRTUAL Runtime.availableProcessors()I` pasa como argumento a `INVOKESTATIC ChunkWorkerPolicy.availableProcessors(Runtime)I`. El descriptor produce el mismo entero y consume el mismo objeto.
3. La política `effectiveProcessorCount(detected, cap, true)` limita el valor que entra en la fórmula vanilla a `cap + 2`; por tanto, la parte `availableProcessors() - 2` no excede el límite configurado, salvo el mínimo vanilla de un trabajador. La restricción de memoria vanilla todavía puede reducirlo más.
4. Un límite de trabajadores no garantiza mejor FPS. Menos workers reducen concurrencia y el número asociado de builders en el camino de constructor predeterminado, pero pueden aumentar el atraso de reconstrucciones. No existe benchmark de juego en este entorno.
5. Se añadió `@IFMLLoadingPlugin.TransformerExclusions({"com.aetheris.chunk"})` para excluir las clases propias del pipeline de transformación y evitar problemas de carga recursiva del transformer/policy.
6. Se añadieron mensajes explícitos para los casos en que no aparece el constructor exacto o no existe exactamente una llamada coincidente. En ambos casos el transformer devuelve el bytecode original.

## Contrato ASM que debe validarse en runtime

- Clase: `net.minecraft.client.renderer.chunk.ChunkRenderDispatcher`.
- Método: `<init>(I)V`.
- Instrucción buscada: `INVOKEVIRTUAL java/lang/Runtime.availableProcessors()I`.
- Reemplazo: `INVOKESTATIC com/aetheris/chunk/core/ChunkWorkerPolicy.availableProcessors(Ljava/lang/Runtime;)I`.
- Cardinalidad requerida: exactamente una instrucción coincidente en ese constructor.
- Efecto previsto: ninguna otra instrucción ni método se cambia deliberadamente.
- Fallo: retorno del `basicClass` original.

La comprobación estática del descriptor y de la pila no equivale a verificar el bytecode real que recibe LaunchWrapper. Eso requiere Forge/LaunchWrapper/ASM del runtime exacto y ejecutar el transformer contra la clase 1.8.9 en el orden real de carga.

## Entorno y pruebas ejecutadas

- Runtime disponible: OpenJDK 21.0.12, 64 bits.
- `javac` disponible: 21.0.12.
- `gradle`: no instalado.
- JDK 8: no instalado.
- Caché local ForgeGradle/Forge: no encontrada.
- Minecraft 1.8.9: no ejecutable en el workspace.
- Linux x86 de 32 bits: no disponible.

Se ejecutó compilación aislada de la política sin dependencias Minecraft/Forge usando `javac --release 8`, y el smoke test de seis aserciones. Esto valida esa clase independiente y su bytecode Java 8, no el mod completo.

## Pendiente / no afirmado

- No se compiló el proyecto completo con ForgeGradle 2.1.
- No se obtuvo un JAR instalable.
- No se inspeccionó el bytecode transformado real con ASM/`javap`.
- No se verificó el registro real del coremod en FML.
- No se arrancó Minecraft, no se entró a un mundo y no se ejecutó benchmark.
- No se probaron interacciones con OptiFine, PolyPatcher, BetterFps, MemoryFix ni Phosphor.
- No se ha demostrado compatibilidad x86/32-bit ni estabilidad en 2 GB.

## Veredicto

Estado: **fuente auditada parcialmente; validación de integración bloqueada**. No cumple el criterio de finalización solicitado. No generar ni distribuir un JAR como instalable hasta completar la compilación Forge y la validación del transformer/runtime.

## Continuación 0.1.2

La política predeterminada se cambió de un límite de uno a dos trabajadores para reducir el riesgo de cuello de botella en reconstrucción; el límite uno continúa siendo configurable. El transformer ahora hace una lectura estructural del bytecode emitido y solo marca la transformación como aplicada si encuentra exactamente la sustitución esperada.

Se añadieron pruebas ASM/JUnit de éxito y fail-open, más scripts separados para build completo y smoke test independiente. En esta sesión `scripts/test-policy.sh` pasó 8/8 aserciones y confirmó bytecode major 52. `scripts/build.sh` se ejecutó y se detuvo de forma explícita al detectar OpenJDK 21.0.12.1; no están instalados JDK 8 ni Gradle 2.14.1. No se generó JAR y no se probó Minecraft.
