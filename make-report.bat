@echo off
rem Build your project report: report\html\index.html and report\Project-Report.pdf
rem Needs Java 17+ (and Chrome or Edge for the PDF) - see HOW-TO.md, section 2.
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo  Java was not found. Install a JDK 17 or newer ^(adoptium.net^) and open a new Command Prompt.
  exit /b 1
)
java tools\ReportBuilder.java
