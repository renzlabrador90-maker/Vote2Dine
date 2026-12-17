# Vote2Dine

Vote2Dine is a Java Swing desktop app that helps families choose meals using ranked-choice voting and Instant Runoff Voting (IRV).

## Features

- Manage family members and meal choices
- Rank meals by preference
- Calculate winners using IRV
- Plan meals through a modern desktop interface

## Requirements

- JDK 11 or newer

## Run the App

From the project directory, compile and run:

```bash
javac -sourcepath src -d bin src/main/Main.java
java -cp bin main.Main
```

## Project Structure

- `src/main` - Application entry point
- `src/model` - Data models
- `src/election` - Voting logic
- `src/ui` - User interface
- `src/theme` - Application styling

## How IRV Works

Votes are counted using each person's highest-ranked active choice. If no meal receives a majority, the lowest-ranked choice is removed and its votes are transferred. This repeats until a winner is found.
