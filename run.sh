#!/bin/sh
set -eu
mkdir -p database
if [ -n "${MAVEN_REPO_LOCAL:-}" ]; then
    mvn -q -Dmaven.repo.local="$MAVEN_REPO_LOCAL" compile \
        org.apache.maven.plugins:maven-dependency-plugin:3.11.0:copy-dependencies
else
    mvn -q compile org.apache.maven.plugins:maven-dependency-plugin:3.11.0:copy-dependencies
fi
exec java -Dstudentcompanion.database=database/student_companion.db \
    -cp 'target/classes:target/dependency/*' studentcompanion.WebApplication
