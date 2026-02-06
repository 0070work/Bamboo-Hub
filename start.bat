@echo off

rem Start backend service
start "Backend Service" cmd /k "cd %~dp0 && mvn spring-boot:run"

rem Wait for 3 seconds to ensure backend service has enough time to start
ping 127.0.0.1 -n 3 > nul

rem Start frontend service
start "Frontend Service" cmd /k "cd %~dp0\frontend && npm run serve"

rem Display startup information
echo Project starting...
echo Backend service address: http://localhost:8081
echo Frontend service address: http://localhost:3302
echo Please wait for services to fully start before accessing