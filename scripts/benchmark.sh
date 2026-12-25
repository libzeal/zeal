#!/bin/bash

# Runs the benchmarks. Any arguments are passed to JMH, such as:
#
#   benchmark.sh                     All benchmarks
#   benchmark.sh StringValue         Only the matching benchmarks
#   benchmark.sh -f 1 -wi 1 -i 3     A quick, but less precise, run

SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" &>/dev/null && pwd)
PROJECT_ROOT=$SCRIPT_DIR/..

cd "$PROJECT_ROOT" || exit 1

mvn -Pbenchmarks test "-Dbenchmarks=-prof gc $*"
