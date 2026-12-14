#!/bin/sh
#
# Gradle start up script for UN*X
#
# Important for running:
# (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is
#     non-POSIX compliant, you must make this script executable with the
#     shebang explicitly pointing to a POSIX-compliant shell (e.g. /bin/bash).
# (2) This script requires a JVM to be present on the system. You can use
#     any JVM 1.8 or later.
# (3) This script must be run from the same directory as the gradle wrapper
#     JAR file. If you need to run it from a different directory, copy the
#     gradle wrapper JAR file to that directory.
#
# Gradle wrapper jar location relative to this script.
WRAPPER_JAR="gradle/wrapper/gradle-wrapper.jar"

# Determine the directory where this script is located.
# This approach works even if the script is invoked via a symlink.
APP_HOME=$(cd "$(dirname "$0")" && pwd -P)

# Resolve the location of the Gradle wrapper jar.
WRAPPER_JAR_PATH="$APP_HOME/$WRAPPER_JAR"

# Check if the wrapper jar exists.
if [ ! -f "$WRAPPER_JAR_PATH" ]; then
    echo "ERROR: Gradle wrapper JAR not found at: $WRAPPER_JAR_PATH"
    echo "Please run 'gradle wrapper' to generate it, or download it from:"
    echo "https://github.com/gradle/gradle/raw/v8.5.0/gradle/wrapper/gradle-wrapper.jar"
    exit 1
fi

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD="maximum"

# For Cygwin, ensure paths are in UNIX format before anything is touched.
if [ "$(uname -s)" = "CYGWIN" ]; then
    APP_HOME=$(cygpath --unix "$APP_HOME")
    WRAPPER_JAR_PATH=$(cygpath --unix "$WRAPPER_JAR_PATH")
fi

# Increase the maximum file descriptors if we can.
if [ "$MAX_FD" = "maximum" -o "$MAX_FD" = "max" ]; then
    # Use the maximum available
    MAX_FD_LIMIT=$(ulimit -H -n)
    if [ $? -eq 0 ]; then
        if [ "$MAX_FD_LIMIT" != "unlimited" ]; then
            ulimit -n $MAX_FD_LIMIT
        fi
    fi
fi

# Setup the classpath for the wrapper.
CLASSPATH="$WRAPPER_JAR_PATH"

# Use JAVA_HOME if available
if [ -z "$JAVACMD" ]; then
    if [ -n "$JAVA_HOME" ]; then
        JAVACMD="$JAVA_HOME/bin/java"
    else
        JAVACMD="java"
    fi
fi

# Execute Gradle.
exec "$JAVACMD" $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS \
    -classpath "$CLASSPATH" \
    org.gradle.wrapper.GradleWrapperMain "$@"