#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAVAC_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAR_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}jar"

for tool in "$JAVA_BIN" "$JAVAC_BIN" "$JAR_BIN"; do
  if ! command -v "$tool" >/dev/null 2>&1; then
    echo "ERROR: herramienta requerida no disponible: $tool" >&2
    exit 2
  fi
done

JAVA_VERSION="$("$JAVA_BIN" -version 2>&1 | head -n 1)"
if [[ "$JAVA_VERSION" != *'1.8.'* && "$JAVA_VERSION" != *'version "8'* ]]; then
  echo "ERROR: ForgeGradle 2.1 requiere ejecutar el build con JDK 8." >&2
  echo "Detectado: $JAVA_VERSION" >&2
  exit 2
fi

if command -v ./gradlew >/dev/null 2>&1; then
  GRADLE_CMD=(./gradlew)
elif command -v gradle >/dev/null 2>&1; then
  GRADLE_CMD=(gradle)
else
  echo "ERROR: no se encontró Gradle ni gradlew." >&2
  echo "Se requiere Gradle 2.14.1 para este proyecto ForgeGradle 2.1." >&2
  exit 2
fi

GRADLE_VERSION="$("${GRADLE_CMD[@]}" --version 2>&1 | grep -m1 '^Gradle ' || true)"
if [[ "$GRADLE_VERSION" != "Gradle 2.14.1" ]]; then
  echo "ERROR: se requiere Gradle 2.14.1; detectado: ${GRADLE_VERSION:-desconocido}" >&2
  exit 2
fi

"${GRADLE_CMD[@]}" --no-daemon clean test build

ARTIFACT="$ROOT/build/libs/AETHERIS_CHUNK_ENGINE_1.8.9.jar"
if [[ ! -s "$ARTIFACT" ]]; then
  echo "ERROR: Gradle terminó pero no generó el JAR esperado: $ARTIFACT" >&2
  exit 3
fi

CONTENTS="$("$JAR_BIN" tf "$ARTIFACT")"
for expected in \
  'com/aetheris/chunk/AetherisChunkEngine.class' \
  'com/aetheris/chunk/core/AetherisCorePlugin.class' \
  'com/aetheris/chunk/core/AetherisChunkTransformer.class' \
  'com/aetheris/chunk/core/ChunkWorkerPolicy.class' \
  'mcmod.info' \
  'META-INF/MANIFEST.MF'; do
  if ! grep -Fxq "$expected" <<<"$CONTENTS"; then
    echo "ERROR: falta un componente requerido dentro del JAR: $expected" >&2
    exit 4
  fi
done

echo "BUILD OK: $ARTIFACT"
sha256sum "$ARTIFACT"
