#!/usr/bin/env bash
# Build your project report: report/html/index.html and report/Project-Report.pdf
# Needs Java 17+ (and Chrome or Edge for the PDF) - see HOW-TO.md, section 2.
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  echo " Java was not found. Install a JDK 17 or newer (adoptium.net) and open a new terminal."
  exit 1
fi
java tools/ReportBuilder.java
