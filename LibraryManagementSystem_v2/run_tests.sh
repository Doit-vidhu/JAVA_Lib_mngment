#!/bin/sh
cd "$(dirname "$0")"
javac -d out src/*.java || exit 1
java -cp out Main < sample_input.txt > actual.txt
if diff actual.txt expected_output.txt > /dev/null; then echo "SAMPLE TEST: PASS"; else echo "SAMPLE TEST: FAIL"; diff actual.txt expected_output.txt; fi
