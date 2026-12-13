@echo off
cd /d "%~dp0"
if not exist classes mkdir classes
javac -cp "jna.jar;acm.jar" -d classes src\*.java || goto fail
if exist recovered\*.wav copy recovered\*.wav classes\ >nul
java -cp "classes;acm.jar;jna.jar" Check acm || goto fail
java -cp classes AutoCheck || goto fail
java -cp classes Check || goto fail
java -cp "classes;acm.jar;jna.jar" Arcade acm
exit /b
:fail
pause
