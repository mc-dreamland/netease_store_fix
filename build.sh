#!/usr/bin/env bash
# Builds build/netease_store_fix-1.0.0.jar against the libraries of the local 1.21.11 NeoForge instance.
set -euo pipefail
cd "$(dirname "$0")"

LIB=../libraries
CP=(
  "$LIB/net/neoforged/neoforge/21.11.45/neoforge-21.11.45-universal.jar"
  "$LIB/net/neoforged/minecraft-client-patched/21.11.45/minecraft-client-patched-21.11.45.jar"
  "$LIB/net/neoforged/fancymodloader/loader/10.0.36/loader-10.0.36.jar"
  "$LIB/net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar"
  "$LIB/net/neoforged/bus/8.0.5/bus-8.0.5.jar"
  "$LIB/io/netty/netty-buffer/4.2.7.Final/netty-buffer-4.2.7.Final.jar"
  "$LIB/io/netty/netty-common/4.2.7.Final/netty-common-4.2.7.Final.jar"
  "$LIB/org/slf4j/slf4j-api/2.0.17/slf4j-api-2.0.17.jar"
  "$LIB/com/mojang/logging/1.6.11/logging-1.6.11.jar"
)
CLASSPATH=$(IFS=';'; echo "${CP[*]}")

rm -rf build
mkdir -p build/classes
javac --release 21 -Xlint:all -cp "$CLASSPATH" -d build/classes $(find src/main/java -name '*.java')
cp -r src/main/resources/. build/classes/
jar --create --file build/netease_store_fix-1.0.0.jar -C build/classes .
echo "built build/netease_store_fix-1.0.0.jar"
