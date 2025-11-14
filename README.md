# Type Race Game

A Java-based typing racing game where players race a car across a track by typing accurately and quickly. The faster and more accurate your typing, the faster your car moves.

## Technologies Used

- **Language**: Java
- **Interface**: Terminal/Console

## Features

- Real-time typing mechanics
- Visual track representation with car progress
- Timer to track race duration
- Typing speed affects car movement
- 50-character track length
- Visual feedback with car emoji

## Components

- `Track.java` - Manages the race track and car position
- `Timer.java` - Tracks elapsed time during the race
- `TypingHandler.java` - Processes typing input and speed
- `CarGame.java` - Main game controller

## Setup

1. Compile all Java files:
```bash
javac *.java
```

2. Run the game:
```bash
java CarGame
```

## Gameplay

- Type words or characters as prompted
- Your typing speed and accuracy determine how fast your car moves
- Race to reach the end of the 50-character track
- Timer shows your completion time

## Requirements

- Java Runtime Environment (JRE)
- Terminal/Console window
