@echo off
cd /d "%~dp0"
if not exist GrafLab.jar call build.bat
start "" javaw -jar GrafLab.jar
