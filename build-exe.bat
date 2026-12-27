@echo off
setlocal
py -3.12 -m pip install --upgrade pip
py -3.12 -m pip install -r requirements.txt
py -3.12 -m PyInstaller --noconfirm --clean --onefile --windowed --name "ANGEL CLIENT" launcher\main.py
if errorlevel 1 exit /b 1
echo Build complete: dist\ANGEL CLIENT.exe
pause
