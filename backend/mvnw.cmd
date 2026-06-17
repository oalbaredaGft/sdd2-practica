@echo off
setlocal

REM %~dp0 always ends with \, which makes "path\" a Windows CMD escape sequence
REM (\") that breaks argument parsing when the path contains spaces (e.g. "OneDrive - GFT").
REM Fix: strip the trailing backslash before using the path in a quoted -D argument.
SET PROJ_DIR=%~dp0
IF "%PROJ_DIR:~-1%"=="\" SET PROJ_DIR=%PROJ_DIR:~0,-1%

SET WRAPPER_JAR=%PROJ_DIR%\.mvn\wrapper\maven-wrapper.jar
SET WRAPPER_PROPERTIES=%PROJ_DIR%\.mvn\wrapper\maven-wrapper.properties

IF NOT EXIST "%WRAPPER_JAR%" (
  ECHO maven-wrapper.jar not found at %WRAPPER_JAR%
  ECHO Please run: Invoke-WebRequest https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar -OutFile .mvn/wrapper/maven-wrapper.jar
  EXIT /B 1
)

IF "%JAVA_HOME%"=="" (
  SET JAVA_EXEC=java
) ELSE (
  SET JAVA_EXEC="%JAVA_HOME%\bin\java"
)

%JAVA_EXEC% -Dmaven.multiModuleProjectDirectory="%PROJ_DIR%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
EXIT /B %ERRORLEVEL%
