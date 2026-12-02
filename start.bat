@echo off
setlocal

REM Build backend using Maven
call "%USERPROFILE%\\maven\\apache-maven-3.9.9\\bin\\mvn.cmd" -B -DskipTests clean package
if errorlevel 1 (
    echo Maven build failed.
    exit /b %errorlevel%
)

REM Start Docker containers (requires Docker Desktop running)
docker compose up --build

endlocal
