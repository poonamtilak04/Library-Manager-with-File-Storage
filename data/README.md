# Library Manager with File Storage

A Java console-based library management application that loads book records from CSV files, allows users to borrow and return books, tracks due dates, and saves changes for future sessions.

## Features

- Load book records from CSV files.
- Handle missing files and invalid CSV records without crashing.
- Borrow available books with a 14-day loan period.
- Return borrowed books.
- Validate member IDs and prevent duplicate borrowing.
- Search books by title or author.
- Track overdue books.
- Save updated records and reload them on the next run.

## Requirements

- Java JDK 17 or newer.
- No external libraries required.

## Build and Run

Open PowerShell in the project folder and compile:

```powershell
javac -d out (Get-ChildItem .\src\edvyro\library\*.java).FullName
```

Run the self-check:

```powershell
java -cp out edvyro.library.SelfCheck
```

Start the application:

```powershell
java -cp out edvyro.library.Main data/library-records-sample.csv
```

## Project Structure

- `Book.java` – Stores individual book details and borrowing status.
- `Status.java` – Defines available and borrowed book statuses.
- `Library.java` – Handles borrowing, returning, searching, and overdue tracking.
- `CsvStore.java` – Loads and saves book records using CSV files.
- `LoadResult.java` – Stores loaded books and loading warnings.
- `LibraryException.java` – Handles library rule violations.
- `LibraryApp.java` – Provides the console menu.
- `Main.java` – Starts the application.
- `SelfCheck.java` – Runs automated project checks.

## Testing

The project passed all 14 self-checks:

```text
14 passed, 0 failed
```

Tests cover CSV loading, invalid records, duplicate IDs, missing files, borrowing, returning, searching, overdue tracking, and saving/reloading records.

## Error Handling

Invalid CSV rows are skipped with warnings. Missing files are reported without crashing the application. Invalid borrowing and returning operations are handled using `LibraryException`.

## Future Improvements

- Add member registration and management.
- Add book categories and filtering.
- Add a graphical user interface.
- Store records in a database instead of CSV files.
