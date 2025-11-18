# Jungle Game - COMP3211 Software Engineering Project

A command-line implementation of the classic Jungle (Dou Shou Qi) board game, developed using object-oriented design principles and the MVC architectural pattern.

## 📋 Project Overview

**Course**: COMP3211 Software Engineering  
**Institution**: Hong Kong Polytechnic University  
**Academic Year**: 2025 Fall  

Jungle is a two-player strategic board game where each player controls 8 animal pieces with different ranks and abilities. The goal is to either move a piece into the opponent's den or capture all opponent pieces.

## ✨ Key Features

- ✅ **Complete Game Implementation**: All 10 user stories (US1-US10) implemented
- ✅ **Interactive Command-Line Interface**: Intuitive text-based gameplay
- ✅ **Comprehensive Game Rules**: All piece movements, capture logic, and win conditions
- ✅ **Special Abilities**: Rat water movement, Lion/Tiger jumping, trap mechanics
- ✅ **Undo Functionality**: Undo up to 3 moves per game
- ✅ **Save/Load**: Persistent game state via .jungle files
- ✅ **Record/Replay**: Record games to .record files and replay them
- ✅ **Error Handling**: Robust validation and clear error messages
- ✅ **MVC Architecture**: Clean separation of Model, View, and Controller

## 🎮 Game Rules Summary

### Board Layout
- **Size**: 7 columns × 9 rows
- **Terrain**: 
  - Den (D0/D1): Each player's home base
  - Traps (T0/T1): Three traps surrounding each den
  - Water (~~): Two river sections in the middle

### Game Pieces (Rank 1-8)
1. **Rat (鼠)** - Rank 1
   - Can enter water
   - Can capture Elephant (special rule)
   - Cannot capture Elephant from water
2. **Cat (貓)** - Rank 2
3. **Dog (狗)** - Rank 3
4. **Wolf (狼)** - Rank 4
5. **Leopard (豹)** - Rank 5
6. **Tiger (虎)** - Rank 6
   - Can jump over rivers
7. **Lion (獅)** - Rank 7
   - Can jump over rivers
8. **Elephant (象)** - Rank 8
   - Cannot capture Rat

### Movement Rules
- All pieces move **one square** horizontally or vertically
- **Lion and Tiger** can jump over rivers (horizontal or vertical)
  - Jump blocked if Rat is in water between
- **Rat** is the only piece that can enter water
- Cannot move into own den

### Capture Rules
- Higher rank captures lower rank
- Equal rank can capture each other
- **Exception**: Rat can capture Elephant (but not from water)
- **Exception**: Elephant cannot capture Rat
- **Trap Rule**: Any piece in opponent's trap can be captured by any enemy piece

### Win Conditions
1. Move any piece into opponent's den
2. Capture all opponent pieces

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)**: Version 11 or higher (JDK 17 recommended)
- **IDE** (Recommended): IntelliJ IDEA Community Edition
- **Alternative**: Eclipse, VS Code with Java extensions, or command-line tools

### Installation

1. **Clone or Download** the project:
   ```bash
   git clone <repository-url>
   cd JungleGame
   ```

2. **Verify Java Installation**:
   ```bash
   java -version
   ```
   Should show Java 11 or higher.

### Building the Project

#### Using IntelliJ IDEA:
1. Open IntelliJ IDEA
2. File → Open → Select `JungleGame` folder
3. Build → Build Project (Ctrl+F9)

#### Using Command Line:
```bash
# Compile all source files
javac -d out -sourcepath src src/**/*.java src/*.java

# Verify compilation
ls out/  # Should show compiled .class files
```

### Running the Game

#### Using IntelliJ IDEA:
1. Open `Main.java`
2. Right-click → Run 'Main.main()' (Shift+F10)
3. Game will start in the console

#### Using Command Line:
```bash
# Run from project root
java -cp out Main
```

#### Expected Output:
```
================================
   WELCOME TO JUNGLE GAME!
================================
Symbols:
  RA/RB = Rat (Player A/B)
  CA/CB = Cat
  ...

Enter Player 0 name (or press Enter for random):
```

## 🎯 How to Play

### Starting a Game
1. Launch the application
2. Enter player names (or press Enter for random names)
3. Game board will be displayed

### Command Syntax

All commands are entered in the console:

| Command | Syntax | Description |
|---------|--------|-------------|
| **move** | `move <fromRow> <fromCol> <toRow> <toCol>` | Make a move |
| **undo** | `undo` | Undo last move (max 3) |
| **save** | `save <filename>` | Save game to .jungle file |
| **load** | `load <filename>` | Load game from .jungle file |
| **record** | `record <filename>` | Start recording to .record file |
| **replay** | `replay <filename>` | Replay from .record file |
| **help** | `help` | Show command help |
| **quit** | `quit` | Exit game |

### Example Game Session

```
Current Player: Alice
Enter command: move 2 0 3 0
INFO: Move successful!

[Board updated - Leopard moved]

Current Player: Bob
Enter command: move 6 6 5 6
INFO: Move successful!

Enter command: save mygame
INFO: Game saved to mygame.jungle

Enter command: undo
INFO: Move undone!

Enter command: help
[Commands displayed]
```

### Board Symbols

#### Pieces
- **RA/RB**: Rat (Player A/B)
- **CA/CB**: Cat
- **DA/DB**: Dog
- **WA/WB**: Wolf
- **LA/LB**: Leopard
- **TA/TB**: Tiger
- **IA/IB**: Lion (I = 獅)
- **EA/EB**: Elephant

#### Terrain
- **D0/D1**: Den (Player 0/1)
- **T0/T1**: Trap (Player 0/1)
- **~~**: Water
- **..**: Land

## 📁 Project Structure

```
JungleGame/
├── src/
│   ├── model/                 # Core game logic (REQUIRED package)
│   │   ├── Position.java      # Board position with terrain checks
│   │   ├── Piece.java         # Game pieces with ranks and rules
│   │   ├── Player.java        # Player management
│   │   ├── Board.java         # Game board state
│   │   ├── Game.java          # Main game coordinator
│   │   └── GameState.java     # State snapshot for undo
│   ├── view/                  # User interface
│   │   └── ConsoleView.java   # Console display logic
│   ├── controller/            # Game control
│   │   └── GameController.java # Command processing & game loop
│   ├── io/                    # File operations
│   │   ├── GameSaver.java     # Save/load functionality
│   │   └── GameRecorder.java  # Record/replay functionality
│   └── Main.java              # Application entry point
├── test/                      # Unit tests
│   └── model/
│       ├── PositionTest.java
│       ├── PieceTest.java
│       ├── BoardTest.java
│       ├── GameTest.java
│       └── PlayerTest.java
├── docs/                      # Documentation
│   ├── SRS.pdf
│   ├── DesignDocument.pdf
│   ├── DeveloperManual.pdf
│   ├── UserManual.pdf
│   └── RequirementsCoverage.csv
└── README.md                  # This file
```

## 🏗️ Architecture

### Design Pattern: Model-View-Controller (MVC)

**Model (Business Logic)**:
- `Position`: Coordinate system and terrain properties
- `Piece`: Animal pieces with movement and capture rules
- `Player`: Player state and piece management
- `Board`: Game board state and piece positions
- `Game`: Game flow coordinator and rule enforcement
- `GameState`: State snapshots for undo functionality

**View (User Interface)**:
- `ConsoleView`: All display logic (board, status, messages)

**Controller (Coordination)**:
- `GameController`: Command processing, game loop, user input handling

**File I/O (Persistence)**:
- `GameSaver`: Serialization for save/load
- `GameRecorder`: Text-based recording for replay

### Software Engineering Principles Applied

- ✅ **Encapsulation**: Private fields, public methods
- ✅ **Separation of Concerns**: MVC pattern
- ✅ **Single Responsibility**: Each class has one clear purpose
- ✅ **Information Hiding**: Implementation details hidden
- ✅ **Cohesion**: Related functionality grouped together
- ✅ **Loose Coupling**: Minimal dependencies between components
- ✅ **Design by Contract**: Clear method signatures and behaviors
- ✅ **Memento Pattern**: GameState for undo functionality
- ✅ **Command Pattern**: Controller processes user commands

## 🧪 Testing

### Running Unit Tests

#### Using IntelliJ IDEA:
1. Right-click `test` folder → Run 'All Tests'
2. Or right-click individual test class → Run
3. View results in Test Runner panel

#### Using Command Line:
```bash
# Compile tests
javac -d out -cp out:junit-platform-console-standalone-1.10.0.jar test/**/*.java

# Run tests
java -jar junit-platform-console-standalone-1.10.0.jar -cp out --scan-classpath
```

### Test Coverage
- **Model Package**: >85% line coverage
- **Total Tests**: 45+ unit tests
- **Coverage Report**: Available in `docs/TestCoverageReport.txt`

### Test Suites
1. Position Tests (terrain checks, validation)
2. Piece Tests (movement, capture rules)
3. Player Tests (piece management)
4. Board Tests (placement, movement, state)
5. Game Tests (game flow, win conditions, undo)

## 📖 Documentation

### Available Documents
1. **Software Requirements Specification (SRS.pdf)**
   - 34 functional requirements
   - 10 non-functional requirements
   - User stories mapping

2. **Design Document (DesignDocument.pdf)**
   - Architecture diagrams (MVC)
   - Class diagrams
   - Sequence diagrams

3. **Developer Manual (DeveloperManual.pdf)**
   - Build instructions
   - IDE setup
   - Code structure explanation

4. **User Manual (UserManual.pdf)**
   - How to play
   - Command reference
   - Troubleshooting

5. **Requirements Coverage Report (RequirementsCoverage.csv)**
   - Traceability matrix
   - Implementation status

## 🐛 Troubleshooting

### Common Issues

**Issue**: "Cannot find or load main class Main"
- **Solution**: Rebuild project (Build → Rebuild Project in IntelliJ)

**Issue**: "java: release version 17 not supported"
- **Solution**: File → Project Structure → Set Language level to 17

**Issue**: Tests don't run
- **Solution**: Mark test folder as Test Sources Root, add JUnit 5 library

**Issue**: "Invalid move" when move should be valid
- **Solution**: Check coordinates (0-indexed), verify piece ownership, check terrain

**Issue**: Save/Load not working
- **Solution**: Check file permissions, verify .jungle extension

## 🤝 Development Team

[Your names and student IDs here]

## 📜 License & Academic Integrity

This project is developed for COMP3211 Software Engineering course at Hong Kong Polytechnic University. 

**Academic Integrity Statement**: This project represents original work completed by the development team. All external resources and references are properly documented in the project deliverables.

## 📞 Support

For questions or issues:
- Check the User Manual (docs/UserManual.pdf)
- Review test cases for expected behavior
- Contact course instructor or teaching assistants

## 🎯 Project Status

**Current Version**: 1.0  
**Status**: ✅ Complete  
**Last Updated**: November 2025

### Deliverables Status
- ✅ Source Code (Implementation)
- ✅ Unit Tests (JUnit 5)
- ✅ Documentation (SRS, Design, Manuals)
- ✅ Demo Video
- ✅ Presentation

## 🙏 Acknowledgments

- Course Instructor: Dr. Max Yu Pei
- COMP3211 Teaching Team
- Dou Shou Qi (鬥獸棋) Traditional Game

---

**Enjoy Playing Jungle Game!** 🦁🐯🐘🐀
