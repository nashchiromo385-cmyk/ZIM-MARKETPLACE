#!/usr/bin/env sh
set -e
APP_NAME="Gradle"
APP_BASE_NAME="${0##*/}"
DIRNAME=$(dirname "$0")
case "$DIRNAME" in
  .*) APP_HOME=$(cd "$DIRNAME" && pwd) ;;
  *) APP_HOME="$DIRNAME" ;;
esac
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
exec java $DEFAULT_JVM_OPTS $JAVA_OPTS -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
