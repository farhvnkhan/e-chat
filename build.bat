@echo off
REM compiles all the java stuff into e-chat.jar (u need jdk for this btw)
cd /d "%~dp0"
if exist out rmdir /s /q out
javac --release 8 -Xlint:-options -d out src\*.java || (pause & exit /b)
jar cfe e-chat.jar Client -C out .
echo Built e-chat.jar
pause
