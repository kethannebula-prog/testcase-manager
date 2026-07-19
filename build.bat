@echo off
REM Build script for Test Case Manager
REM Requires: Java 8+, Maven 3.6+

if "%JAVA_HOME%"=="" (
  echo JAVA_HOME not set. Using java from PATH.
)

if not exist "pom.xml" (
  echo Run this script from the project root directory.
  exit /b 1
)

echo Building Test Case Manager...
call mvn clean package -DskipTests

if %errorlevel% equ 0 (
  echo.
  echo Build successful! WAR created at: target\testcase-manager.war
  echo Deploy to Tomcat webapps directory.
) else (
  echo.
  echo Build failed. Check errors above.
  exit /b %errorlevel%
)
