@echo off
setlocal
title Tres En Raya
rem Busca el JAR junto a este script o en la carpeta target de Maven:
set "JAR=%~dp0TresEnRaya.jar"
if not exist "%JAR%" set "JAR=%~dp0target\TresEnRaya.jar"
if not exist "%JAR%" goto sinjar
where java >nul 2>nul
if errorlevel 1 goto sinjava
java -jar "%JAR%"
if errorlevel 1 echo Si el juego no ha llegado a abrirse, comprueba que tienes Java 11 o superior.& pause
exit /b

:sinjar
echo No se encuentra TresEnRaya.jar. Puedes crearlo con: mvn package
pause
exit /b 1

:sinjava
echo No se encuentra Java. Instala Java 11 o superior y vuelve a intentarlo.
pause
exit /b 1
