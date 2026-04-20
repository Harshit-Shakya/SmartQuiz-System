# Smart Quiz System

Smart Quiz System is a Java Swing + MySQL desktop application with separate admin and student flows.

## Features

- User registration and login for `admin` and `student`
- Password hashing for newly registered users, with migration support for older accounts
- Admin dashboard with live counts for questions, students, and quiz attempts
- Add, edit, view, and delete quiz questions
- Student quiz flow with navigation, progress tracking, and result submission
- Results dashboard with percentage, pass rate, and latest attempt summary
- Automatic schema migration for older `questions` and `users` table formats

## Project Structure

- `src/` contains all Java source files
- `lib/` contains the MySQL Connector/J driver
- `.vscode/` contains VS Code Java settings and launch config

## Requirements

- Java JDK 8 or later
- MySQL Server 8.x
- MySQL JDBC driver in `lib/mysql-connector-j-9.6.0.jar`

## Database Setup

The app connects to:

- Database: `smartquiz`
- User: `root`
- Password: empty by default

Update those values in `app.properties` if your local setup is different.

The application auto-creates these tables if they do not exist:

- `users`
- `questions`
- `quiz_results`

It also auto-migrates older schemas where possible.

## Run

From the project `src` folder:

```powershell
javac *.java
java Main
```

## Suggested Demo Flow

1. Register a student account.
2. Log in as admin.
3. Add or edit quiz questions.
4. Log in as the student.
5. Attempt the quiz and submit.
6. Log in again as admin and open `View Results`.

## Notes

- Existing older users are migrated so their passwords can still work after hashing support is added.
- Existing older questions tables are migrated to the newer column names automatically.
- Password hashing here uses SHA-256 without external libraries to keep the project lightweight and self-contained.
