#!/usr/bin/env bash
# Build a self-contained Ice-Cream-Wars.jar using only the JDK.
set -euo pipefail

cd "$(dirname "$0")"

JAVA_RELEASE="${JAVA_RELEASE:-25}"
BUILD_DIR="build"
CLASSES_DIR="$BUILD_DIR/classes"
JAR_NAME="Ice-Cream-Wars.jar"

echo "==> Cleaning old build output"
rm -rf "$BUILD_DIR"
mkdir -p "$CLASSES_DIR"

echo "==> Compiling Java sources (release $JAVA_RELEASE)"
mapfile -t sources < <(find src -name '*.java' -print)
javac --release "$JAVA_RELEASE" -encoding UTF-8 -d "$CLASSES_DIR" "${sources[@]}"

echo "==> Packaging $JAR_NAME (classes + res/)"
jar --create \
	--file "$JAR_NAME" \
	--main-class code.Game \
	-C "$CLASSES_DIR" . \
	-C . res

echo "==> Done: $JAR_NAME"
echo "    Run it with: ./run.sh"
