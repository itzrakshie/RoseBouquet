#!/bin/sh
# usage: ./run.sh [png | video | frame <seconds>]
set -e
javac -encoding utf8 -d build src/*.java
java -cp build Main "$@"
