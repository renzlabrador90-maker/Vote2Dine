# Vote2Dine - Family Meal Voting System

Vote2Dine is a modern Java Swing desktop application designed to help families decide on their weekly meals using the **Instant Runoff Voting (IRV)** system.

## Features
- **Family Management**: Add, edit, and manage family members with specific roles.
- **Meal Library**: Create a registry of meal ideas assigned to specific days of the week.
- **Ranked Voting**: Family members can rank meals in order of preference.
- **IRV Algorithm**: Automatically calculates the winner by eliminating the least popular choices and redistributing votes.
- **Modern UI**: A dark-themed, dashboard-style interface with custom components and smooth transitions.

## Project Structure
- `src/main`: Entry point and application setup.
- `src/model`: Core entities (Meal, FamilyMember, Ballot).
- `src/election`: IRV logic and election state management.
- `src/ui`: Swing components and page layouts.
- `src/theme`: Styling, colors, and UI utilities.

## How to Run
Since this project uses standard Java without external dependencies (other than the built-in Swing library), you can compile and run it directly.

### Prerequisites
- JDK 11 or higher installed.

### Fast Run (Windows)
Double-click the `run.bat` file in the root folder.

### Manual Run
**IMPORTANT**: You must run these commands from the **root** project directory (`Vote2Dine/`), NOT from inside the `src` folder.

#### Compilation
```bash
if not exist bin mkdir bin
javac -d bin src/main/*.java src/model/*.java src/election/*.java src/ui/*.java src/theme/*.java
```

#### Execution
```bash
java -cp bin main.Main
```

## How it Works (IRV)
1. **Round 1**: The system counts everyone's first-choice meal.
2. **Check for Winner**: If a meal has more than 50% of the votes, it wins immediately.
3. **Elimination**: If no meal has a majority, the meal(s) with the fewest votes are eliminated.
4. **Redistribution**: The votes for the eliminated meal are moved to the next choice on each voter's ballot.
5. **Repeat**: The process repeats until a meal reaches a majority.

## Author
Developed by Antigravity AI
