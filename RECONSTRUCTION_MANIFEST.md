# Registro de reconstrucción del proyecto

## Procedencia usada

- ZIP fuente proporcionado en la conversación: `AETHERIS_CHUNK_ENGINE_0.1.2_SOURCE.zip`.
- Repositorio indicado: `https://github.com/AETHERIS-opti/AETHERIS-CHUNK-ENGINE`.
- Rama observada en GitHub: `main`.
- Se recuperó el `README.md` de la raíz de `main`. Las rutas consultadas para `build.gradle`, `settings.gradle`, `gradle.properties`, workflow, scripts y clases bajo `src/` devolvieron HTTP 404 en el repositorio en el momento de la inspección. Por eso no se atribuye al remoto ningún código fuente que no se pudo recuperar; los originales Java y tests se conservaron desde el ZIP proporcionado.

## Código original preservado

### Producción

- `src/main/java/com/aetheris/chunk/AetherisChunkEngine.java`
- `src/main/java/com/aetheris/chunk/client/ChunkEngineCommand.java`
- `src/main/java/com/aetheris/chunk/core/AetherisCorePlugin.java`
- `src/main/java/com/aetheris/chunk/core/AetherisChunkTransformer.java`
- `src/main/java/com/aetheris/chunk/core/ChunkWorkerPolicy.java`
- `src/main/resources/mcmod.info`

### Pruebas

- `src/test/java/com/aetheris/chunk/core/AetherisChunkTransformerTest.java`
- `src/test/java/com/aetheris/chunk/core/ChunkWorkerPolicyTest.java`
- `src/test/java/com/aetheris/chunk/core/PolicySmokeTest.java`

### Documentación previa

- `docs/RESEARCH_AND_VALIDATION.md`
- `docs/ENGINEERING_AUDIT_0.1.1.md`
- `docs/STATUS_0.1.2.md`
- `docs/README_SOURCE_0.1.2.md` — copia byte-identical del README original del ZIP y del README recuperado de la raíz de `main`.

Los archivos anteriores se preservaron. El README original se conserva en `docs/README_SOURCE_0.1.2.md`; `README.md` se actualizó para describir la infraestructura resultante y sus limitaciones sin afirmar una compilación Forge inexistente. El README local original coincide byte por byte con el README recuperado del repositorio (Git blob SHA `10fb5647c83bcd49d817d050a814dbda0690873a`).

## Infraestructura creada o completada

- `build.gradle` — configuración ForgeGradle 2.1, Forge 1.8.9, Java 8, stable_22, ASM 5.0.3, JUnit 4.12 y manifiesto coremod.
- `settings.gradle` y `gradle.properties`.
- `gradlew`, `gradlew.bat` y `gradle/wrapper/gradle-wrapper.properties` — bootstrap propio que descarga Gradle 2.14.1 y comprueba el SHA-256 oficial.
- `gradle/wrapper/README.md` — explica que no contiene el JAR oficial del wrapper Java.
- `.github/workflows/build.yml` — build de JDK 8 en runner Linux con test, build y subida del JAR verificado.
- `scripts/build.sh` — build completo y validación posterior.
- `scripts/verify_jar.py` — auditoría ZIP, clases, major version 52, metadata y manifest, y SHA-256.
- `scripts/test-policy.sh` — smoke test aislado de la política de trabajadores.

## Cambios en código de producción

No se sustituyó ninguna implementación Java original. Los cambios de esta reconstrucción se concentran en infraestructura, scripts y documentación.

## Huella del ZIP fuente de entrada

`AETHERIS_CHUNK_ENGINE_0.1.2_SOURCE.zip` — SHA-256 `39a6a1c9710add1e488355fd532c42c265a0f2536419201b59fb655b68f66cff`.

## Resultado comprobado en este entorno

- 8 comprobaciones de `PolicySmokeTest` superadas.
- La clase de política compiló con `javac --release 8` y reportó major version 52.
- `bash -n` pasó para los scripts Bash.
- `python3 -m py_compile scripts/verify_jar.py` pasó.
- No se pudo descargar Gradle: DNS externo no resuelve `services.gradle.org`, `maven.minecraftforge.net` ni `repo.maven.apache.org` en este entorno.
- Solo está instalado OpenJDK 21; ForgeGradle 2.1 requiere la toolchain heredada Java 8/Gradle 2.14.1.
- No se ejecutó el workflow remoto ni se compiló el JAR; no hay SHA-256 de binario ni prueba dentro de Minecraft.
