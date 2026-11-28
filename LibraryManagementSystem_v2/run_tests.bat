@echo off
cd /d "%~dp0src"
javac -d ..\out *.java || exit /b 1
cd ..
java -cp out Main < sample_input.txt > actual.txt
fc actual.txt expected_output.txt > nul && (echo SAMPLE TEST: PASS) || (echo SAMPLE TEST: FAIL & fc actual.txt expected_output.txt)
