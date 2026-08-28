#!/bin/bash
# Compila el proyecto y genera un JAR ejecutable.
# Uso:
#   ./build.sh
#   java -jar banco-abstract-factory.jar
set -e

SRC_DIR="src"
BUILD_DIR="build"
CLASSES_DIR="$BUILD_DIR/classes"
JAR_NAME="banco-abstract-factory.jar"

echo "== Limpiando compilaciones anteriores =="
rm -rf "$BUILD_DIR" "$JAR_NAME"
mkdir -p "$CLASSES_DIR"

echo "== Compilando fuentes Java =="
find "$SRC_DIR" -name "*.java" > "$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -d "$CLASSES_DIR" @"$BUILD_DIR/sources.txt"

echo "== Empaquetando JAR ejecutable =="
jar cfm "$JAR_NAME" MANIFEST.MF -C "$CLASSES_DIR" .

echo "== Listo =="
echo "JAR generado en: $JAR_NAME"
echo ""
echo "Antes de ejecutar, defina su API Key de Grok (xAI):"
echo "  export GROK_API_KEY=su_api_key"
echo ""
echo "Ejecutar con:"
echo "  java -jar $JAR_NAME"
