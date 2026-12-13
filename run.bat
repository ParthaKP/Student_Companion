@echo off
if not exist database mkdir database
mvn -q compile dependency:copy-dependencies
if errorlevel 1 exit /b 1
java -cp "target/classes;target/dependency/*" studentcompanion.Main
