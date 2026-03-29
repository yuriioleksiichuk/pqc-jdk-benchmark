#!/bin/bash
# run-all.sh

set -e  # зупинитись при будь-якій помилці

echo "=== Building all images ==="
docker compose build

echo "=== Running JDK 17 ==="
docker compose run --rm benchmark-jdk17
echo "JDK 17 done"

echo "=== Running JDK 21 ==="
docker compose run --rm benchmark-jdk21
echo "JDK 21 done"

echo "=== Running JDK 25 ==="
docker compose run --rm benchmark-jdk25
echo "JDK 25 done"

echo "=== All benchmarks complete ==="
echo "Results in ./results/"