@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo Kompilyatsiya qilinmoqda...
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\graflab\Main.java || (echo XATOLIK: kompilyatsiya muvaffaqiyatsiz & pause & exit /b 1)
echo Main-Class: graflab.Main> out\manifest.txt
jar cfm GrafLab.jar out\manifest.txt -C out graflab || (pause & exit /b 1)
echo Tayyor: GrafLab.jar yaratildi.
