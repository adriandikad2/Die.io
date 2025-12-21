# Diep.io Recreation in LibGDX with Backend Leaderboard

This is a recreation of the popular game Diep.io built using LibGDX with additional backend functionality to save player scores to a leaderboard.

## Features

### Game Features
- Tank movement with WASD controls and mouse aiming
- Shooting mechanics with different projectile patterns based on tank type
- Shape consumption for experience points and level progression
- Enemy AI tanks that chase and shoot at the player
- Visual effects for explosions and impacts
- Upgrade system with multiple tank classes (Basic, Flank Guard, Trapper, Smasher, Assassin, Destroyer)
- Smooth camera following player tank
- Object pooling for performance optimization

### Design Patterns Implemented
1. **Game Loop Pattern** - Core game loop handles input, updates, and rendering
2. **Singleton Pattern** - For game state management
3. **Factory Method Pattern** - For creating different types of tanks and entities
4. **Object Pool Pattern** - Efficient management of bullets, shapes, and enemy tanks with enemy respawn cooldown system
5. **Template Pattern** - Common behavior in game entities with specific implementations
6. **Facade Pattern** - Simplified interface to complex subsystems

### Backend Features
- REST API for saving player scores
- Leaderboard functionality with top 10 scores
- Database persistence using H2 (development) or PostgreSQL (production)
- Score tracking including XP, level, and tank type

## Backend API Endpoints

- `POST /api/leaderboard/score` - Save a player's score
- `GET /api/leaderboard/top10` - Get top 10 scores by points
- `GET /api/leaderboard/top10bylevel` - Get top 10 players by level
- `GET /api/leaderboard/all` - Get all scores

## Running the Game

### Running the Backend
1. Navigate to the backend directory: `cd backend`
2. Run the backend: `./gradlew bootRun` (Linux/Mac) or `gradlew.bat bootRun` (Windows)
3. The backend will start on port 80 and the H2 console will be available at `/h2-console`

### Running the Game
1. Navigate to the project root directory
2. Build the project: `./gradlew lwjgl3:run` (Linux/Mac) or `gradlew.bat lwjgl3:run` (Windows)

## Project Structure

- `core/` - Main game logic and entities
- `lwjgl3/` - Desktop launcher using LWJGL3
- `backend/` - Spring Boot backend for leaderboard functionality
 - `model/` - Data models for leaderboard entries
  - `repository/` - JPA repositories
  - `service/` - Business logic services
  - `controller/` - REST API controllers

## How the Backend Integrates with the Game

The backend provides REST endpoints that the game can call to save player scores. When a player's game ends, the game client sends a request to the backend with the player's final score, level, XP, and other relevant data. This data is stored in the database and can be retrieved to display leaderboards.


This project is a recreation of the popular game [Diep.io](https://diep.io/) built using the LibGDX framework. The game features tank battles in a 2D arena where players control tanks, shoot shapes, gain experience, level up, and upgrade their tanks.

## Features

- Tank movement and shooting mechanics
- Shape consumption for experience points
- Tank upgrades and leveling system
- Enemy AI tanks that chase and shoot at the player
- Visual effects for explosions and impacts
- Object pooling for performance optimization
- Design patterns implementation for clean architecture
- Smooth camera following player tank

## Design Patterns Implemented

### 1. Game Loop Pattern
The core game loop handles input, updates game state, and renders graphics at a consistent frame rate.

### 2. Singleton Pattern
Used for managing game state and ensuring single instances of critical managers.

### 3. Factory Method Pattern
Used for creating different types of tanks and game entities with varying properties.

### 4. Object Pool Pattern
Implemented for efficient management of bullets, shapes, and enemy tanks to reduce garbage collection.

### 5. Template Pattern
Used for defining common behavior in game entities while allowing specific implementations.

### 6. Facade Pattern
Provides a simplified interface to the complex subsystems of the game.

## Game Mechanics

- **Movement**: Use WASD keys to move your tank
- **Aiming**: Move mouse to aim your tank
- **Shooting**: Left-click to shoot bullets
- **Upgrades**: Gain experience by consuming shapes and defeating enemies, level up to choose upgrades
- **Shapes**: Consume colored shapes to gain experience points
- **Enemies**: Defeat enemy tanks to gain experience and prevent them from overwhelming you

## Tank Types

- **Basic**: Standard tank with balanced stats
- **Flank Guard**: Has additional side barrels for wider attack angles
- **Trapper**: Shoots traps that stay in place
- **Smasher**: Larger body that grows as it consumes shapes
- **Assassin**: Long-range tank with higher damage
- **Destroyer**: Multiple barrels for high damage output

## Project Structure

- `com.finpro.frontend.game`: Core game logic
- `com.finpro.frontend.game.entities`: Game entities (tanks, shapes, bullets)
- `com.finpro.frontend.game.pool`: Object pooling implementations
- `com.finpro.frontend.game.facade`: Facade pattern implementation
- `com.finpro.frontend.game.states`: Game state management
- `com.finpro.frontend.game.physics`: Collision detection

## How to Run

1. Make sure you have Java 8 or higher installed
2. Clone the repository
3. Import the project into your IDE as a Gradle project
4. Run the `Lwjgl3Launcher` class in the `lwjgl3` module

## Controls

- **WASD**: Move tank
- **Mouse**: Aim tank
- **Left-click**: Shoot

## Architecture

The game follows a component-based architecture with clear separation of concerns:

- **GameWorld**: Manages all game entities and game logic
- **GameFacade**: Provides simplified interface to complex subsystems
- **Entity System**: Base class for all game objects
- **Object Pools**: For efficient resource management
- **State Management**: For different game states (playing, game over, etc.)

## Performance Optimizations

- Object pooling to minimize garbage collection
- Efficient collision detection algorithms
- Smooth rendering with shape batching
- Camera following with smooth interpolation

## License

This project is created for educational purposes as part of an Object-Oriented Programming course.
