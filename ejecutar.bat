@echo off
REM Compila y ejecuta la aplicacion de consola con UTF-8 (para que las tildes se vean bien).
chcp 65001 > nul
cd /d "%~dp0"
call mvn -q -B compile dependency:build-classpath -Dmdep.outputFile=target\cp.txt || goto :error
for /f "usebackq delims=" %%a in ("target\cp.txt") do set "CP=%%a"
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "target\classes;%CP%" com.jcaa.usersmanagement.Main
goto :eof
:error
echo No se pudo compilar el proyecto.
pause
