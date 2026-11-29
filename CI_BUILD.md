# Compilación externa reproducible

Se añadió `.github/workflows/build.yml`. En un repositorio GitHub, el workflow instala Temurin JDK 8, descarga Gradle 2.14.1, ejecuta `clean test build` (ForgeGradle 2.1 conserva la reobfuscación para Forge 1.8.9), verifica las clases, `mcmod.info`, manifiesto y bytecode major 52, y publica el JAR junto con SHA-256 como artifact de Actions.

Para activarlo, el contenido de este proyecto debe estar en un repositorio GitHub y debe ejecutarse `workflow_dispatch` o hacerse push a `main`/`master`. Este espacio de trabajo no tiene un repositorio AETHERIS instalado/conectado en la integración GitHub, y el entorno de ejecución no resuelve DNS externo; por ello no se pudo publicar el commit ni iniciar el runner remoto desde esta sesión. El workflow queda preparado, pero no se afirma que haya corrido ni que haya generado un binario.
