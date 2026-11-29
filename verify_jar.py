#!/usr/bin/env python3
"""Strict structural and Java 8 bytecode verifier for the built mod JAR."""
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
                fail("el ZIP/JAR contiene entradas duplicadas")
            missing = sorted(REQUIRED.difference(names))
            if missing:
                fail("faltan entradas requeridas: " + ", ".join(missing))

            class_names = [name for name in names if name.endswith(".class")]
            if not class_names:
                fail("no hay clases Java compiladas")
            wrong = []
            for name in class_names:
                data = jar.read(name)
                if len(data) < 8 or data[:4] != b"\xca\xfe\xba\xbe":
                    wrong.append(name + " (magic inválido)")
                    continue
                major = int.from_bytes(data[6:8], "big")
                if major != 52:
                    wrong.append(name + " (major=" + str(major) + ")")
            if wrong:
                fail("bytecode no Java 8: " + "; ".join(wrong))

            manifest_bytes = jar.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
            manifest = {}
            for line in manifest_bytes.replace("\r\n", "\n").split("\n"):
                if line and ":" in line:
                    key, value = line.split(":", 1)
                    manifest[key.strip()] = value.strip()
            for key, expected in EXPECTED_MANIFEST.items():
                if manifest.get(key) != expected:
                    fail("manifest incorrecto: {} debe ser {!r}, encontrado {!r}".format(key, expected, manifest.get(key)))

            mcmod = jar.read("mcmod.info").decode("utf-8", "replace")
            if '"modid": "aetherischunkengine"' not in mcmod:
                fail("mcmod.info no registra el modid esperado")
            if '"version": "0.1.2"' not in mcmod:
                fail("mcmod.info no contiene la versión expandida 0.1.2")
    except zipfile.BadZipFile:
        fail("el archivo no es un JAR/ZIP válido")

    digest = hashlib.sha256()
    with open(path, "rb") as source:
        for block in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(block)
    output_dir = os.path.dirname(path)
    checksum_path = os.path.join(output_dir, "SHA256SUMS.txt")
    with open(checksum_path, "w", encoding="ascii") as out:
        out.write("{}  {}\n".format(digest.hexdigest(), os.path.basename(path)))
    print("JAR STRUCTURE OK: {}".format(path))
    print("CLASS FILES: {} (all major version 52 / Java 8)".format(len(class_names)))
    print("SHA-256: {}".format(digest.hexdigest()))


if __name__ == "__main__":
    main()
