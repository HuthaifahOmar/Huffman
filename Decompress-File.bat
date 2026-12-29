@echo off
setlocal
if "%~1"=="" (
  echo Drag a .huf file onto this script to decompress it.
  pause
  exit /b 2
)
set "APP=%~dp0target\huffman-compressor-1.0.0.jar"
if not exist "%APP%" (
  echo Build the project first with: mvn package
  pause
  exit /b 2
)
set "OUT=%~dpn1"
java -jar "%APP%" --decompress "%~f1" "%OUT%"
pause
