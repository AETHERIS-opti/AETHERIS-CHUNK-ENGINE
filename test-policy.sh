#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/build/policy-smoke"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAVAC_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAVAP_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}javap"
mkdir -p "$OUT"
rm -rf "$OUT"/*

command -v "$JAVAC_BIN" >/dev/null 2>&1 || { echo "ERROR: javac no disponible" >&2; exit 2; }
command -v "$JAVA_BIN" >/dev/null 2>&1 || { echo "ERROR: java no disponible" >&2; exit 2; }

if "$JAVAC_BIN" --help 2>&1 | grep -q -- '--release'; then
  "$JAVAC_BIN" --release 8 -encoding UTF-8 -d "$OUT" \
    "$ROOT/src/main/java/com/aetheris/chunk/core/ChunkWorkerPolicy.java" \
    "$ROOT/src/test/java/com/aetheris/chunk/core/PolicySmokeTest.java"
else
  "$JAVAC_BIN" -source 1.8 -target 1.8 -encoding UTF-8 -d "$OUT" \
    "$ROOT/src/main/java/com/aetheris/chunk/core/ChunkWorkerPolicy.java" \
    "$ROOT/src/test/java/com/aetheris/chunk/core/PolicySmokeTest.java"
fi

"$JAVA_BIN" -cp "$OUT" com.aetheris.chunk.core.PolicySmokeTest
if command -v "$JAVAP_BIN" >/dev/null 2>&1; then
  VERSION="$("$JAVAP_BIN" -verbose -classpath "$OUT" com.aetheris.chunk.core.ChunkWorkerPolicy | awk '/major version/ {print $3; exit}')"
  if [[ "$VERSION" != "52" ]]; then
    echo "ERROR: se esperaba bytecode Java 8 (major 52); se obtuvo ${VERSION:-desconocido}" >&2
    exit 5
  fi
  echo "BYTECODE OK: major version $VERSION (Java 8)"
fi
