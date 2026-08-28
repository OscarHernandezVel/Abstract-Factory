@echo off
REM Compila el proyecto y genera un JAR ejecutable.
REM Uso:
REM   build.bat
REM   java -jar banco-abstract-factory.jar

setlocal enabledelayedexpansion

set SRC_DIR=src
set BUILD_DIR=build
set CLASSES_DIR=%BUILD_DIR%\classes
set JAR_NAME=banco-abstract-factory.jar

echo == Limpiando compilaciones anteriores ==
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
if exist "%JAR_NAME%" del /q "%JAR_NAME%"
mkdir "%CLASSES_DIR%"

echo == Compilando fuentes Java ==
dir /s /b "%SRC_DIR%\*.java" > "%BUILD_DIR%\sources.txt"
javac -encoding UTF-8 -d "%CLASSES_DIR%" @"%BUILD_DIR%\sources.txt"
if errorlevel 1 goto :error

echo == Empaquetando JAR ejecutable ==
jar cfm "%JAR_NAME%" MANIFEST.MF -C "%CLASSES_DIR%" .
if errorlevel 1 goto :error

echo == Listo ==
echo JAR generado en: %JAR_NAME%
echo.
echo Antes de ejecutar, defina su API Key de Grok (xAI):
echo   set GROK_API_KEY=su_api_key
echo.
echo Ejecutar con:
echo   java -jar %JAR_NAME%
goto :eof

:error
echo.
echo La compilacion fallo. Revise los mensajes anteriores.
exit /b 1
