# Breathless

**A 2D survival game about the dangers of smoking, vaping and K-pods.** You dodge smokers, vapers and K-pod users across a school canteen, and quiz questions on health effects and Singapore's vaping laws stand between you and the next difficulty level. It's built in Java on a custom game engine layered on top of libGDX.

> Group project for INF1009 Object-Oriented Programming, Singapore Institute of Technology (Group 8).
> 🎬 **[Watch the gameplay video](https://youtu.be/Q7kCYiHI61A)**

![Main menu](docs/screenshots/main-menu.png)

---

## Contents
- [How it plays](#how-it-plays)
- [Game walkthrough](#game-walkthrough)
- [Architecture](#architecture)
- [Design patterns and OOP](#design-patterns-and-oop)
- [Tech stack](#tech-stack)
- [Running the game](#running-the-game)
- [Project structure](#project-structure)

---

## How it plays

- **Survive as long as you can.** Your score is the time you stay alive.
- **Three enemy types**, each standing for a real-world danger:

  | Enemy | Movement | Damage on contact |
  |---|---|---|
  | 🔵 Smoker | Walks a straight diagonal line across the screen | −20 HP |
  | 🟣 Vaper | Weaves across the screen in a sine wave | −35 HP |
  | 🟢 K-pod user | Patrols back and forth between two points | −100 HP (instant) |

- **Quiz-gated difficulty:** every 30 seconds a checkpoint quiz appears. Answer correctly to move up from **Easy → Medium → Hard**, which brings more enemies:

  | Difficulty | Unlocks at | Smokers | Vapers | K-pods |
  |---|---|---|---|---|
  | Easy | start | 3 | 2 | 1 |
  | Medium | 30 s + correct answer | 6 | 3 | 2 |
  | Hard | 60 s + correct answer | 9 | 5 | 3 |

- **A second life:** when your HP hits 0, you get one quiz question. Answer it correctly to fully revive, or get it wrong and the run ends. The death screen shows which enemy got you.
- **Persistent leaderboard:** scores are saved to a CSV file between sessions, and the top 5 are shown with their rank.

## Game walkthrough

### 1. Health advisory
The game opens with real facts about vaping, smoking and K-pods, and a reminder that the game doesn't promote smoking. Click anywhere to skip.

![Health advisory](docs/screenshots/health-advisory.png)

### 2. Main menu and settings
From the menu you can start, check the leaderboard, or open settings to **rebind every key** and adjust music and sound-effect volume.

| Settings | Leaderboard |
|---|---|
| ![Settings](docs/screenshots/settings.png) | ![Leaderboard](docs/screenshots/leaderboard.png) |

### 3. Enter a name and meet your enemies
Enter a username for the leaderboard, then a briefing screen introduces each enemy type before the game starts.

| Username | Know your enemies |
|---|---|
| ![Username](docs/screenshots/username.png) | ![Know your enemies](docs/screenshots/know-your-enemies.png) |

### 4. Survive
Move in all directions and press **Space** to boost. The HUD shows elapsed time, the current difficulty and your health bar.

![Gameplay](docs/screenshots/gameplay.png)

### 5. Quiz checkpoints
Questions come from a pool of 25 covering nicotine addiction, lung disease, Singapore's vaping laws and K-pod penalties. Answer with the 1/2/3 keys or by clicking.

![Checkpoint quiz](docs/screenshots/quiz.png)

### 6. End screen
The end screen shows your survival time, final difficulty, whether you used your second life, and your leaderboard rank. From there you can play again, view the leaderboard or return to the menu.

![End screen](docs/screenshots/end-screen.png)

---

## Architecture

The project has two layers:

- **Engine layer (`engine.*`):** reusable, game-agnostic subsystems coordinated by `EngineMaster`.
  | Subsystem | Responsibility |
  |---|---|
  | `SceneManager` | Scene lifecycle (show → update → render → hide → dispose) across 11 scenes |
  | `EntityManager` | Creates, updates and removes entities |
  | `MovementManager` | Applies movement behaviours (keyboard, straight line, sine wave, patrol) |
  | `CollisionManager` | Detects, resolves and dispatches collisions, with boundary policies (clamp, bounce, wrap, destroy) |
  | `IOManager` | Rebindable input actions, keyboard and mouse abstraction, output handling |
  | `AudioManager` | Background music per scene and sound effects with volume control |
- **Game layer (`game.*` + scenes):** Breathless-specific content such as enemy factories, quiz logic, difficulty progression and the leaderboard. It's built entirely on engine services.

Because gameplay rules sit in the game layer, the engine could run a different game without changes.

## Design patterns and OOP

- **Factory + Registry:** `SmokerFactory`, `VaperFactory` and `KpodFactory` implement `EntityFactory` and register with `EntityFactoryRegistry`, so new enemy types can be added without touching the spawning code.
- **Observer:** `CollisionListener` decouples damage logic from the collision engine. Scenes subscribe to collision events instead of the engine knowing about health.
- **Strategy:** each entity's `MovementType` picks its movement behaviour at runtime, and `BoundaryPolicy` sets what happens at screen edges.
- **Component-based entities:** `Transform`, `CollisionComponent`, `MovementStateComponent` and `PatrolComponent` are composed onto entities instead of using deep inheritance.
- **Abstraction and polymorphism:** every screen extends the abstract `Scene` class, and `SceneManager` drives them all through the same interface.
- **Encapsulation:** each manager owns its own state and exposes a small public API.

## Tech stack

| | |
|---|---|
| Language | Java 8+ |
| Framework | [libGDX](https://libgdx.com/) 1.14 (LWJGL3 desktop backend, FreeType fonts) |
| Build | Gradle (wrapper included) |
| Persistence | CSV-based leaderboard |

## Running the game

You need a JDK (version 8 or newer).

```bash
# macOS / Linux
./gradlew lwjgl3:run

# Windows
gradlew.bat lwjgl3:run
```

To build a runnable JAR:

```bash
./gradlew lwjgl3:jar     # output in lwjgl3/build/libs/
```

## Project structure

```
core/src/main/java/
├── engine/
│   ├── EngineMaster.java        # entry point that wires all managers together
│   ├── audio/                   # AudioManager
│   ├── collision/               # detection, resolution, listeners, boundary policies
│   ├── entity/                  # Entity, components, EntityManager, factory registry
│   ├── game/                    # difficulty, progression, leaderboard
│   ├── io/                      # input bindings, keyboard/mouse, output
│   ├── movement/                # MovementManager and movement types
│   ├── renderer/                # character, HUD and particle rendering
│   ├── scene/                   # 11 scenes, plus Scene and SceneManager
│   └── ui/                      # menu buttons
└── game/factory/                # Smoker, Vaper and K-pod factories
lwjgl3/                          # desktop launcher
assets/                          # sprites, backgrounds, music, fonts
```
