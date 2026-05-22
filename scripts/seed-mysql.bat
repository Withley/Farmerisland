@echo off
REM Resets farmerisland DB and starts API once to run Flyway migrations + seed data
echo Resetting MySQL database farmerisland...
mysql -u root -pfarhad20111! -e "DROP DATABASE IF EXISTS farmerisland; CREATE DATABASE farmerisland CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
if errorlevel 1 (
  echo Failed. Is MySQL running? Is password correct?
  pause
  exit /b 1
)
echo Database reset. Now run: start.bat
pause
