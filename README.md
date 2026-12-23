# Java Library Manager

A console application in plain Java that models a small library: a book catalogue loaded from CSV, members, borrowing, returning and late fines. The rules live in one class (<code>Library</code>) that is separate from the console menu, so they can be tested without any input or output.

> A learning project for my portfolio. All names and books are fictional demo data.

## Problem it solves

A small reading room needs to know who has which book, when it is due, and what is overdue. Doing this on paper leads to lost books and unfair fines. This app keeps the rules in one place and applies them every time.

## Features

- Book catalogue with several copies per title, loaded from <code>sample/books.csv</code>
- Borrowing rules: 14-day loan, at most 3 books per member, no second copy of the same book, no borrowing while something is overdue
- Returning with an automatic fine of 5 per day late
- Overdue report
- A "jump ahead N days" menu option to try late returns without waiting
- Clear errors through a custom <code>LibraryException</code>
- Dates are passed in as parameters, which makes the date rules easy to test

## Tech stack

Java 17 or newer (uses switch arrows and <code>var</code>), no external libraries, no build tool. A tiny test runner is included.

## Project structure

~~~
java-library-manager/
├── build.sh                         # compile (and optionally run tests)
├── sample/books.csv                 # demo catalogue
├── src/main/java/library/
│   ├── Book.java                    # a title with total copies
│   ├── Member.java
│   ├── Loan.java                    # due date, return date, days overdue
│   ├── Library.java                 # all the rules
│   ├── LibraryException.java
│   ├── CsvLoader.java               # reads the catalogue
│   └── Main.java                    # console menu
└── src/test/java/library/
    └── LibraryTests.java            # 10 tests, no framework
~~~

## Setup

~~~bash
java -version        # 17 or newer
./build.sh           # compiles into ./out
~~~

On Windows without Bash, run the same two commands by hand:

~~~
javac -d out src/main/java/library/*.java src/test/java/library/*.java
java -cp out library.Main
~~~

## Usage

~~~bash
java -cp out library.Main            # uses sample/books.csv
java -cp out library.Main my.csv     # your own catalogue
~~~

The menu offers: list books, borrow, return, overdue, jump ahead, quit. Example: borrow ISBN 1001 as member M1, jump ahead 20 days, open the overdue list (it shows the title, the member and "6 days late"), then return the book. The return reports "Returned late. Fine: 30".

## Running the tests

~~~bash
./build.sh test
~~~

Prints one PASS or FAIL line per test and a summary such as "10 passed, 0 failed". The exit code is 1 if any test fails. The tests cover due dates, copy counts, the loan limit, fines, the overdue rule, and unknown or duplicate ids.

## Limitations and next steps

- Data lives in memory only; nothing is saved when the program ends.
- The CSV reader does not handle commas inside titles.
- No reservations, renewals or per-member history.
- Next ideas: save to a file or database, add renewals, replace the test runner with JUnit.
