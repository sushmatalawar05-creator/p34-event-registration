@echo off
rem Run all checks and print your score.   run-tests.bat        (or  run-tests.bat run  to run your program)
rem Needs Java 17+ and Apache Maven on the PATH - see HOW-TO.md, section 2.
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo  Java was not found. Install a JDK 17 or newer ^(adoptium.net^) and open a new Command Prompt.
  echo  See HOW-TO.md, section 2.
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo.
  echo  Maven ^(mvn^) was not found. This project needs Apache Maven to compile your code and run the checks.
  echo  Install it as described in HOW-TO.md, section 2 ^(download from maven.apache.org, add its bin folder
  echo  to PATH^), then close and reopen Command Prompt and check with:  mvn -v
  exit /b 1
)

if /i "%1"=="run" (
  call mvn -q -B compile || exit /b 1
  for /f "delims=" %%m in ('java tools\Score.java --main-class') do java -cp target\classes %%m
  exit /b
)
if exist target\surefire-reports rmdir /s /q target\surefire-reports
call mvn -B -q test -Dmaven.test.failure.ignore=true > target-test-output.log 2>&1
if not exist target\surefire-reports (
  findstr /R /C:"^\[ERROR\].*\.java" target-test-output.log >nul
  if errorlevel 1 (
    echo.
    echo  Maven could not run the tests. Its last messages were:
    powershell -NoProfile -Command "Get-Content target-test-output.log -Tail 15"
    echo.
    echo  The first run needs internet access so Maven can download JUnit. Check the connection and try again.
  )
)
findstr /R /C:"^\[ERROR\].*\.java" target-test-output.log
java tools\Score.java
del target-test-output.log
