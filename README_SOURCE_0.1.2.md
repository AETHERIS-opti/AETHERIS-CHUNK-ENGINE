# AETHERIS CHUNK ENGINE 1.8.9 — 0.1.2

**Forge objetivo:** `1.8.9-11.15.1.1902-1.8.9`  
**Java objetivo:** Java 8  
**Estado:** fuente corregida y pruebas aisladas de política ejecutadas. El JAR Forge completo todavía no se ha compilado ni validado dentro de Minecraft.

## Qué hace esta versión

AETHERIS interviene únicamente en la decisión de paralelismo que toma `ChunkRenderDispatcher.<init>(I)V`. El transformer busca exactamente una llamada `Runtime.availableProcessors()I` y la cambia por `ChunkWorkerPolicy.availableProcessors(Runtime)I`. El receptor `Runtime` sigue en la pila y pasa como argumento estático, por lo que la forma de la pila y el valor de retorno se conservan.

Después de generar el bytecode, el transformer vuelve a leerlo y comprueba que el constructor contiene exactamente una llamada estática esperada y ninguna llamada virtual original. Si el constructor, la llamada o la verificación no coinciden, devuelve el arreglo de bytes original. No modifica la cola de compilación, las reglas de cancelación, geometría, visibilidad, buffers GL, mundo ni paquetes.

## Gestión de trabajadores

El valor predeterminado de `workerCap` ahora es `2`: limita a un máximo de dos trabajadores calculados por la fórmula vanilla, sin exigir que siempre existan dos. La propia restricción de memoria del dispatcher puede reducirlo a uno. `workerCap=1` sigue disponible para equipos extremadamente limitados; `3` o `4` permiten más paralelismo en equipos con más recursos.

El límite también reduce, indirectamente, el número predeterminado de `RegionRenderCacheBuilder`, porque el constructor vanilla relaciona ese número con la cantidad de trabajadores. No se afirma que esto aumente FPS: la reducción de memoria/contención puede intercambiarse por un menor ritmo máximo de reconstrucción.

## Instalación

1. Compila el proyecto con las instrucciones de abajo.
2. Verifica que el artefacto sea `build/libs/AETHERIS_CHUNK_ENGINE_1.8.9.jar` y que el script de build haya comprobado las clases y el manifiesto.
3. Copia el JAR compilado a la carpeta `mods` de la instancia Minecraft 1.8.9 con Forge 11.15.1.1902.
4. Inicia el juego y revisa `logs/latest.log` buscando el mensaje de transformación aplicada. Si el patrón ASM no coincide, el mod conserva el bytecode recibido y el juego sigue con el dispatcher original.
5. Tras el primer arranque, ajusta `config/aetheris_chunk_engine.properties` y reinicia Minecraft para que los cambios surtan efecto.

Comandos disponibles si el mod carga:

- `/aetherischunk stats`
- `/aetherischunk reset`

## Configuración

Se genera `config/aetheris_chunk_engine.properties`:

```properties
enabled=true
workerManagementEnabled=true
workerCap=2
diagnosticsEnabled=true
```

`workerCap` acepta de 1 a 4. `enabled=false` o `workerManagementEnabled=false` conserva la cantidad de procesadores detectada. Los diagnósticos registran la decisión tomada al construir el dispatcher; el número de trabajadores/builders que muestra es una estimación reproducida de la fórmula vanilla, no un contador de hilos muestreado en vivo.

## Compilación completa

Requisitos estrictos del proyecto heredado:

- JDK 8 (no solo JRE).
- Gradle 2.14.1.
- Acceso a Maven Forge y Maven Central para resolver ForgeGradle y dependencias.
- ForgeGradle 2.1 y mappings MCP `stable_22`, configurados en `build.gradle`.

Ejecuta:

```bash
./scripts/build.sh
```

El script verifica Java 8 y Gradle 2.14.1, ejecuta `clean test build` y valida que el JAR contenga el mod, core plugin, transformer, política, `mcmod.info` y manifiesto. No crea un archivo sustituto si Gradle falla.

Para ejecutar solo las pruebas aisladas de la política de trabajadores:

```bash
./scripts/test-policy.sh
```

Este segundo script no compila el mod Forge ni valida el transformer; compila únicamente `ChunkWorkerPolicy` y su smoke test con bytecode Java 8.

## Estado de validación de esta entrega

- Política de trabajadores compilada a bytecode major 52 con `javac --release 8`.
- 8 aserciones del smoke test ejecutadas y superadas.
- Se añadió una suite JUnit/ASM para probar la sustitución real en una clase sintética, el fail-open ante constructor ausente/duplicado y el no-op ante otras clases; requiere ejecutar Gradle para validarse.
- El intento de build completo se detuvo antes de Gradle porque el contenedor solo tiene OpenJDK 21.0.12.1. No está instalado JDK 8 ni Gradle, y las descargas externas no están disponibles en este entorno.
- No existe todavía JAR instalable. No se ha ejecutado el cliente Minecraft, por lo que no hay verificación de arranque, mundo, logs de runtime, Linux x86 ni benchmark.

## Alcance pendiente

La prioridad siguiente es compilar y ejecutar `test` con el toolchain indicado; inspeccionar el JAR reobfuscado y el bytecode transformado con Forge/LaunchWrapper; después arrancar Minecraft 1.8.9 con Forge 11.15.1.1902 y comparar la carga de chunks con `workerCap=1`, `2` y política desactivada. La compatibilidad con OptiFine y otros mods de renderizado sigue sin confirmarse.

**Performance First. Stability First. Compatibility First.**

## Build remoto con GitHub Actions

Se incluye `.github/workflows/build.yml`. En cuanto el proyecto esté alojado en GitHub, el workflow prepara JDK 8 y Gradle 2.14.1 en `ubuntu-22.04`, ejecuta las pruebas y la tarea `build` de ForgeGradle 2.1, valida el contenido y el bytecode Java 8 y publica el JAR más su checksum como artifact. También puede iniciarse manualmente con `workflow_dispatch`.

La sesión actual no tiene un repositorio AETHERIS conectado a la integración GitHub y el contenedor no puede resolver dominios externos. Por eso el workflow está preparado en el código fuente, pero no se ha ejecutado en un runner remoto y no existe un binario de esta entrega.
