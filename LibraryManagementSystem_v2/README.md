# Library Management System - Version 2

## Run (VS Code, Command Prompt terminal)
    cd src
    javac *.java
    java Main < ..\sample_input.txt

## Run all checks in one go
    run_tests.bat        (Windows)
    ./run_tests.sh       (Mac/Linux)

## What changed from version 1
1. CommandProcessor: a table of commands (name -> field count + handler).
   Adding a command = one register(...) line. Main now only reads input.
2. Bad input no longer crashes: unknown command, wrong number of fields,
   non-numeric or negative days, unknown member type -> "ERROR ..." line.
3. MemberType enum creates members; an unknown type is an error
   (v1 silently made it FACULTY).
4. Rules moved into the objects that own them:
   Member.checkCanBorrow(), LibraryItem.checkBorrowable().
5. Loan stores the fine rate when created - no cast in fine().
6. Member.getLoans() is read-only; only Library can add/remove loans.
7. Reports use streams; reservation hand-over is its own method.
8. Test scripts plus extra test inputs (reserve_test, bad_input_test).

## Classes
- LibraryItem (abstract) -> Book, Magazine, ReferenceBook
- Borrowable (interface) -> Book, Magazine
- Member (abstract) -> Student, Staff, Faculty; MemberType enum creates them
- Loan, Library, CommandProcessor, Main
- LibraryException + 7 subclasses (InvalidCommandException is new)
