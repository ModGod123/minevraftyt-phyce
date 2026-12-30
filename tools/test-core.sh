#!/bin/sh
# Runs the core tests without Minecraft or a network, using the JUnit and Gson that come with Gradle.
set -e
cd "$(dirname "$0")/.."
G="${GRADLE_HOME:-/opt/gradle}/lib"
CP="$G/junit-4.13.2.jar:$G/hamcrest-core-1.3.jar:$(ls "$G"/gson-*.jar)"
rm -rf build/core && mkdir -p build/core
javac -encoding UTF-8 -Xlint:all -cp "$CP" -d build/core $(find src/main/java/dev/phyce/core src/test/java -name '*.java')
java -cp "build/core:src/main/resources:$CP" org.junit.runner.JUnitCore $(cd src/test/java && find . -name '*Test.java' | sed 's|^\./||; s|/|.|g; s|\.java$||')
