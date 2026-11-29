#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
command -v "$JAVA_BIN" >/dev/null 2>&1 || { echo "ERROR: java no disponible" >&2; exit 2; }
JAVA_VERSION="$("$JAVA_BIN" -version 2>&1 | head -n 1)"
if [[ "$JAVA_VERSION" != *'1.8.'* && "$JAVA_VERSION" != *'version "8'* ]]; then
  echo "ERROR: ForgeGradle 2.1 requiere JDK 8. Detectado: $JAVA_VERSION" >&2
  exit 2
fi

gradle --version
gradle --no-daemon clean test build
python3 scripts/verify_jar.py build/libs/AETHERIS_CHUNK_ENGINE_1.8.9.jar
