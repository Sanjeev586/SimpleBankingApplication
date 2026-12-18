# Simple Banking Application (Core Java)

A console-based beginner project demonstrating object-oriented programming, Java Collections, file handling, validation, and exception handling.

## Features
- Create a customer account with a generated account number.
- Login using account number and a 4-digit PIN.
- Deposit and withdraw money.
- Check account balance.
- View transaction history.
- Persist accounts and transactions in local text files.
- Validate menu choices, PINs, and monetary amounts.
- Store PINs as SHA-256 hashes rather than plain text.

## Tech stack
- Core Java (JDK 21)
- `Scanner`, `HashMap`, `ArrayList`
- Java File I/O (`java.nio.file`)
- `BigDecimal` for money calculations
- SHA-256 using Java's built-in security API

No JavaFX, Swing, database, Maven, or external libraries are required.

## Requirements
Install JDK 21 or later. Verify:
```bash
java -version
javac -version
```

## Run on Windows
Open a terminal in the project root:
```powershell
javac -d out src\*.java
java -cp out Main
```

## Run on macOS / Linux
```bash
javac -d out src/*.java
java -cp out Main
```

The application creates `data/accounts.txt` and `data/transactions.txt` automatically when it first runs. Keep the `data` folder alongside the application when moving it, because it contains the saved demo data.

## Important security note
This is an educational local-file project, not production banking software. SHA-256 hashing here is a learning improvement, but a real banking system needs salted, slow password hashing, secure authentication, encrypted storage, audit controls, concurrency protection, and a database-backed transaction design. Do not use real customer data or real banking credentials.

## GitHub upload
Create an empty GitHub repository, then run these commands from the project folder:
```bash
git init
git add .
git commit -m "Initial commit: Simple Banking Application"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/SimpleBankingApplication.git
git push -u origin main
```
Replace `YOUR-USERNAME` with your GitHub username and use your repository's actual URL.
