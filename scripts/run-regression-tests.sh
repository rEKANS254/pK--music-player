#!/bin/sh
set -eu

root="$(cd "$(dirname "$0")/.." && pwd)"
out="${TMPDIR:-/tmp}/pk-regression-tests"
rm -rf "$out"
mkdir -p "$out/classes"

# Wire the AGP JVM unit-test task into local regression runs. The Gradle task
# discovers QueueUtilsJUnitTest (a JUnit wrapper around the plain main() checks);
# CI runs the task explicitly (blocking) and sets PK_SKIP_GRADLE_TEST=1 here to
# avoid duplicate work. Locally the Gradle task is best-effort because cached
# lint/JUnit tooling can be incomplete; the plain javac/java runner below remains
# authoritative offline.
if [ "${PK_SKIP_GRADLE_TEST:-0}" != "1" ]; then
  if ! (cd "$root" && gradle testDebugUnitTest --no-daemon --offline); then
    echo "warning: gradle testDebugUnitTest failed; see Gradle output above" >&2
  fi
fi

# Preserve the original custom runner as the authoritative check.
javac -d "$out/classes" \
  "$root/app/src/main/java/com/rekans/pk/QueueUtils.java" \
  "$root/app/src/test/java/com/rekans/pk/QueueUtilsTest.java"

java -cp "$out/classes" com.rekans.pk.QueueUtilsTest
