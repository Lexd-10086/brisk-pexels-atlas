@echo off
echo Starting ImgHub Backend...
echo Please make sure MySQL and Redis are running.
echo.

REM Try to find Maven in common locations
set MAVEN_CMD=
if exist "C:\Program Files\Apache\maven\bin\mvn.cmd" (
    set MAVEN_CMD="C:\Program Files\Apache\maven\bin\mvn.cmd"
    goto found
)
if exist "C:\Program Files (x86)\Apache\maven\bin\mvn.cmd" (
    set MAVEN_CMD="C:\Program Files (x86)\Apache\maven\bin\mvn.cmd"
    goto found
)

REM Check if mvnw exists
if exist "mvnw.cmd" (
    set MAVEN_CMD="mvnw.cmd"
    goto found
)

echo Maven not found. Please install Maven or use IntelliJ IDEA to run the project.
echo.
echo To install Maven:
echo 1. Download from: https://maven.apache.org/download.cgi
echo 2. Extract and add to PATH
echo.
echo Or run directly from IntelliJ IDEA:
echo 1. Open the pom.xml file in IntelliJ
echo 2. Right-click and select "Run 'ImgHubApplication'"
echo.
pause
exit /b 1

:found
echo Using Maven: %MAVEN_CMD%
%MAVEN_CMD% spring-boot:run
pause
