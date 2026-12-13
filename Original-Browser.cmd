@echo off
cd /d "%~dp0"
py -3 OriginalBrowser.py
if errorlevel 1 pause
