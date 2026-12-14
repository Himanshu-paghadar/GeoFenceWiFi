@rem
@rem Gradle startup script for Windows
@rem
@rem Important for running:
@rem (1) This script requires a JVM to be present on the system. You can use
@rem     any JVM 1.8 or later.
@rem (2) This script must be run from the same directory as the gradle wrapper
@rem     JAR file. If you need to run it from a different directory, copy the
@rem     gradle wrapper JAR file to that directory.
@rem

@if "%DEBUG%" == "" @echo off
@rem ##########################################################################
@rem Gradle startup script for Windows
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Resolve the location of the Gradle wrapper jar.
set WRAPPER_JAR=gradle\wrapper\gradle-wrapper.jar
set WRAPPER_JAR_PATH=%APP_HOME%\%WRAPPER_JAR%

@rem Check if the wrapper jar exists.
if not exist "%WRAPPER_JAR_PATH%" (
    echo ERROR: Gradle wrapper JAR not found at: %WRAPPER_JAR_PATH%
    echo Please run 'gradle wrapper' to generate it, or download it from:
    echo https://github.com/gradle/gradle/raw/v8.5.0/gradle/wrapper/gradle-wrapper.jar
    exit /b 1
)

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

@rem Execute Gradle
@rem The JAVACMD variable can be used to override the java command (e.g. javaw.exe).
@rem For Cygwin, ensure paths are in UNIX format before anything is touched.
if "%CYGWIN%"=="true" (
    set APP_HOME=%APP_HOME:\=/%
    set WRAPPER_JAR_PATH=%WRAPPER_JAR_PATH:\=/%
)

set CLASSPATH=%WRAPPER_JAR_PATH%

exec "%JAVACMD%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*