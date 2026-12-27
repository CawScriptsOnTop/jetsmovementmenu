#!/bin/sh
# Gradle wrapper bootstrap — downloads gradle if needed
# For CI, gradle/actions/setup-gradle handles this.
# For local builds, replace with the real gradlew from:
#   gradle wrapper --gradle-version 8.2

GRADLE_VERSION=8.2
APP_NAME="Gradle"
CLASSPATH="gradle/wrapper/gradle-wrapper.jar"

# Fallback: use system gradle if wrapper jar missing
if [ ! -f "$CLASSPATH" ]; then
    echo "Gradle wrapper jar not found. Using system gradle..."
    exec gradle "$@"
fi

exec java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
