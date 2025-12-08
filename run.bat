@echo off
setlocal

echo ==============================================
echo TrafficEye Application Launcher
echo ==============================================
echo.
echo Ensure you have JDK 17 or JDK 21 installed and JAVA_HOME set.
echo Current JAVA_HOME: %JAVA_HOME%
echo.

.\mvnw.cmd spring-boot:run

pause
