@echo off
setlocal

set "DIR=%~dp0"
set "JAR=%DIR%target\app-0.0.1-SNAPSHOT.jar"

echo === Compilation ===
cd /d "%DIR%"
if exist "%DIR%mvnw.cmd" (
  echo Using Maven Wrapper
  call "%DIR%mvnw.cmd" package -DskipTests
) else (
  echo Using mvn from PATH
  call mvn package -DskipTests
)
set "BUILD_EXIT=%errorlevel%"
echo Build exit code: %BUILD_EXIT%
if not "%BUILD_EXIT%"=="0" (
  echo Compilation failed.
  exit /b %BUILD_EXIT%
)

if not exist "%JAR%" (
  echo JAR not found: %JAR%
  exit /b 1
)

echo.
echo === Lancement ===
echo URL: http://localhost:8080/
echo Ctrl+C pour arreter

if defined JAVA_HOME (
  echo Using JAVA_HOME: %JAVA_HOME%
  "%JAVA_HOME%\bin\java" -jar "%JAR%"
) else (
  echo Using java from PATH
  java -jar "%JAR%"
)

endlocal