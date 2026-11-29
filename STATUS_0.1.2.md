# AETHERIS CHUNK ENGINE 0.1.2 — estado técnico

## Cambios

- Versión de proyecto elevada a 0.1.2.
- Capacidad predeterminada equilibrada: `workerCap=2`; el modo de un trabajador sigue disponible en configuración.
- Transformer: exige una sola coincidencia exacta dentro de `<init>(I)V`, mantiene el fail-open y verifica estructuralmente el bytecode emitido antes de aceptar la transformación.
- Build script: requiere JDK 8 y Gradle 2.14.1, ejecuta pruebas y verifica clases/manifiesto dentro del JAR.
- Nuevo test ASM/JUnit: transformación exacta, fail-open ante constructor ausente o patrón duplicado y no-op en clase ajena.

## Ejecución comprobada aquí

| Comprobación | Resultado |
|---|---|
| `scripts/test-policy.sh` | PASS |
| Aserciones smoke de política | 8/8 |
| Bytecode de `ChunkWorkerPolicy` | major 52 (Java 8) |
| `scripts/build.sh` | Bloqueado antes de Gradle: OpenJDK 21 detectado |
| JDK 8 | No disponible |
| Gradle 2.14.1 | No disponible |
| Suite ASM/JUnit | Añadida, no ejecutada en este entorno |
| JAR Forge/reobfuscado | No generado |
| Transformación LaunchWrapper en runtime | No probada |
| Arranque y benchmark Minecraft | No probados |

No se registran FPS, frametime ni resultados de juego porque el cliente no se pudo ejecutar. La política aislada es una verificación parcial; no equivale a compilación del mod.
