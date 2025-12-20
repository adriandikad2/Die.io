# Diep.io Recreation in LibGDX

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
