@echo off
setlocal
if "%~1"=="" (
  echo Drag a file onto this script to compress it.
  pause
  exit /b 2
)
set "APP=%~dp0target\huffman-compressor-1.0.0.jar"
if not exist "%APP%" (
  echo Build the project first with: mvn package
  pause
  exit /b 2
)
java -jar "%APP%" --compress "%~f1" "%~f1.huf"
pause
