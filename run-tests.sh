#!/usr/bin/env bash
# Run all checks and print your score.   ./run-tests.sh        (or ./run-tests.sh run  to run your program)
# Needs Java 17+ and Apache Maven on the PATH - see HOW-TO.md, section 2.
cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1; then
  echo
  echo " Java was not found. Install a JDK 17 or newer (adoptium.net) and open a new terminal."
  echo " See HOW-TO.md, section 2."
  exit 1
fi
if ! command -v mvn >/dev/null 2>&1; then
  echo
  echo " Maven (mvn) was not found. This project needs Apache Maven to compile your code and run the checks."
  echo " Install it as described in HOW-TO.md, section 2 (Ubuntu/Debian: sudo apt install maven,"
  echo " macOS: brew install maven), then open a new terminal and check with:  mvn -v"
  exit 1
fi

if [ "$1" = "run" ]; then
  mvn -q -B compile && java -cp target/classes "$(java tools/Score.java --main-class)"
  exit $?
fi
rm -rf target/surefire-reports
mvn -B -q test -Dmaven.test.failure.ignore=true > target-test-output.log 2>&1
if [ ! -d target/surefire-reports ] && ! grep -qE "^\[ERROR\].*\.java" target-test-output.log; then
  echo
  echo " Maven could not run the tests. Its last messages were:"
  tail -15 target-test-output.log
  echo
  echo " The first run needs internet access so Maven can download JUnit. Check the connection and try again."
fi
grep -E "^\[ERROR\].*\.java" target-test-output.log | head -30
java tools/Score.java
rm -f target-test-output.log
