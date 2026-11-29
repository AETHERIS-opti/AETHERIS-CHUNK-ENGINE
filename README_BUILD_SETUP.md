# Archivos de infraestructura para AETHERIS CHUNK ENGINE

Este paquete agrega infraestructura de compilación y verificación. No reemplaza ni modifica las cinco clases Java existentes.

## Colocación

Extrae el ZIP en la raíz del repositorio `AETHERIS-opti/AETHERIS-CHUNK-ENGINE`, conservando las carpetas.

Los cinco archivos Java existentes deben seguir en la raíz con estos nombres exactos:

- `AetherisChunkEngine.java`
- `AetherisChunkTransformer.java`
- `AetherisCorePlugin.java`
- `ChunkWorkerPolicy.java`
- `ChunkEngineCommand.java`

`build.gradle` está configurado para compilar esos cinco archivos desde la raíz, sin exigir que los muevas todavía.

## Qué añade

- `build.gradle`, `settings.gradle`, `gradle.properties`
- `src/main/resources/mcmod.info`
- `src/test/java/.../ChunkWorkerPolicyBuildTest.java`
- `.github/workflows/build.yml`
- `scripts/build.sh`
- `scripts/verify_jar.py`
- `.gitignore`

## Cómo subirlo

Sube el contenido del ZIP a la raíz del repositorio. No subas el ZIP contenedor como sustituto de extraerlo. GitHub debe mostrar `.github/workflows/build.yml`, `build.gradle` y `src/` como rutas reales.

## Compilación automática

Después de subir los archivos, abre la pestaña Actions del repositorio. El workflow se ejecuta al hacer push a `main` o `master`, y también admite ejecución manual (`workflow_dispatch`).

Usa JDK 8 y Gradle 2.14.1. Si la compilación termina correctamente, publica el artefacto `AETHERIS_CHUNK_ENGINE_1.8.9` con el JAR y su SHA-256.

## Límites de esta entrega

Este paquete no incluye `gradle-wrapper.jar` ni un wrapper Gradle estándar. El workflow instala Gradle 2.14.1 en el runner. Para compilar localmente necesitas JDK 8 y Gradle 2.14.1 instalados.

La creación de este scaffold no demuestra que ForgeGradle resuelva dependencias, que el mod arranque ni que el transformer sea compatible en ejecución. Esas comprobaciones dependen del resultado real de GitHub Actions y de una prueba dentro de Minecraft 1.8.9 con Forge 11.15.1.1902.
