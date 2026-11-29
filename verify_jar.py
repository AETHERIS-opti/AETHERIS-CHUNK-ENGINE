#!/usr/bin/env python3
import hashlib
import os
import sys
import zipfile

REQUIRED = {
    "com/aetheris/chunk/AetherisChunkEngine.class",
    "com/aetheris/chunk/client/ChunkEngineCommand.class",
    "com/aetheris/chunk/core/AetherisCorePlugin.class",
    "com/aetheris/chunk/core/AetherisChunkTransformer.class",
    "com/aetheris/chunk/core/ChunkWorkerPolicy.class",
    "mcmod.info",
    "META-INF/MANIFEST.MF",
}
EXPECTED_MANIFEST = {
    "FMLCorePlugin": "com.aetheris.chunk.core.AetherisCorePlugin",
    "FMLCorePluginContainsFMLMod": "true",
    "ForceLoadAsMod": "true",
    "Minecraft-Version": "1.8.9",
    "Forge-Version": "11.15.1.1902",
}

def fail(message):
    print("ERROR: " + message, file=sys.stderr)
    raise SystemExit(1)

def main():
    if len(sys.argv) != 2:
        fail("uso: python3 scripts/verify_jar.py <mod.jar>")
    path = sys.argv[1]
    if not os.path.isfile(path) or os.path.getsize(path) == 0:
        fail("el JAR no existe o está vacío: " + path)

    try:
        with zipfile.ZipFile(path, "r") as jar:
            names = jar.namelist()
            if len(names) != len(set(names)):
                fail("hay entradas duplicadas en el JAR")
            missing = sorted(REQUIRED.difference(names))
            if missing:
                fail("faltan entradas: " + ", ".join(missing))
            class_names = [name for name in names if name.endswith(".class")]
            if not class_names:
                fail("no hay clases compiladas")
            for name in class_names:
                data = jar.read(name)
                if len(data) < 8 or data[:4] != b"\xca\xfe\xba\xbe":
                    fail("archivo .class inválido: " + name)
                major = int.from_bytes(data[6:8], "big")
                if major != 52:
                    fail("bytecode distinto de Java 8 en {}: major {}".format(name, major))

            manifest_text = jar.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
            manifest = {}
            for line in manifest_text.replace("\r\n", "\n").split("\n"):
                if line and ":" in line:
                    key, value = line.split(":", 1)
                    manifest[key.strip()] = value.strip()
            for key, expected in EXPECTED_MANIFEST.items():
                if manifest.get(key) != expected:
                    fail("manifest {} esperado {!r}, recibido {!r}".format(key, expected, manifest.get(key)))

            mcmod = jar.read("mcmod.info").decode("utf-8", "replace")
            if '"modid": "aetherischunkengine"' not in mcmod:
                fail("mcmod.info no registra el modid esperado")
    except zipfile.BadZipFile:
        fail("el archivo no es un JAR/ZIP válido")

    digest = hashlib.sha256()
    with open(path, "rb") as source:
        for block in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(block)
    checksum_path = os.path.join(os.path.dirname(path), "SHA256SUMS.txt")
    with open(checksum_path, "w", encoding="ascii") as output:
        output.write("{}  {}\n".format(digest.hexdigest(), os.path.basename(path)))
    print("JAR STRUCTURE OK: {}".format(path))
    print("CLASS FILES: {} (all major version 52 / Java 8)".format(len(class_names)))
    print("SHA-256: {}".format(digest.hexdigest()))

if __name__ == "__main__":
    main()
