#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
find src/main/java -name '*.java' > build/sources.txt
target=todo.Main
if [ "${1:-}" = rtl ]; then target=todo.cli.RtlConsole; fi
if [ "${1:-}" = test ]; then
    find src/test/java -name '*.java' >> build/sources.txt
    target=todo.Acceptance
fi
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -Xlint:-options -encoding UTF-8 -d build/classes @build/sources.txt
exec java -Dfile.encoding=UTF-8 -cp build/classes "$target"
