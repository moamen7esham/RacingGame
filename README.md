<<<<<<< HEAD
# 🏎️ Top-Down Racing Game

A local two-player **2D top-down racing game** built with **Java** and **JavaFX** as the final project for the *Programming II* course (Object-Oriented Programming).

Two players share one keyboard and race on the same track at the same time. Pick a vehicle, choose the number of laps, pass every checkpoint in order, dodge obstacles and oil spills, grab speed boosts, and cross the finish line first!

<!-- Add a screenshot or GIF here: ![Gameplay](docs/gameplay.png) -->

## ✨ Features

- **Vehicle selection screen**: each player picks a vehicle (Sports Car, Truck or Bike), sees its stats (top speed, acceleration, handling) and chooses 1, 3 or 5 laps.
- **3-2-1-GO countdown**: nobody can move until the race starts.
- **Split-keyboard multiplayer**: both players can steer, accelerate and brake at the same time.
- **Realistic steering (bonus)**: every vehicle has a heading angle, moves in the direction it faces (using `cos` / `sin`) and visually rotates. The handling value controls how fast it can turn.
- **Vehicles that behave differently**:

  | Vehicle | Top speed | Acceleration | Handling | Special behaviour |
  |---|---|---|---|---|
  | Sports Car | High | High | Medium | Loses control for a moment after hitting an obstacle |
  | Truck | Low | Low | Low | Obstacles slow it down much less |
  | Bike | Medium | Medium | High | Hitting an obstacle costs a lot of speed |

- **Track objects**:
  - 🟠 **Obstacles (cones)** slow the vehicle down, each vehicle reacts differently.
  - 🟡 **Boost pads** give a 2-second speed boost; the arrows point along the driving direction.
  - 🛢️ **Oil spills (bonus)** remove steering control for 1 second while the vehicle keeps sliding.
- **Checkpoint-based laps**: a lap only counts after all 5 checkpoints are crossed in order, so driving back and forth over the finish line does nothing.
- **Solid danger zones**: the red middle island and the red border are walls the vehicles can't cross, with animated *DANGER – DO NOT ENTER* signs.
- **HUD**: lap counter, vehicle name, speed (number + bar) and race timer for each player.
- **Winner popup**: shows the winner's name and total race time with **Restart** and **Back to Menu** buttons.
- **Debug mode**: press `F1` to show the invisible checkpoints.

## 🎮 Controls

| Action | Player 1 | Player 2 |
|---|---|---|
| Accelerate | `W` | `↑` |
| Brake / Reverse | `S` | `↓` |
| Steer left | `A` | `←` |
| Steer right | `D` | `→` |

## 🚀 Getting Started

**Requirements:** JDK 17 or newer and Maven.

```bash
git clone <your-repo-url>
cd RacingGame
mvn javafx:run
```

Or open the folder as a Maven project in NetBeans / IntelliJ IDEA / Eclipse and run the `ui.Main` class.

## 🧱 Project Structure

```
src/main/java
├── model/   Game logic only (no JavaFX)
│   ├── Vehicle (abstract), SportsCar, Truck, Bike, VehicleFactory
│   ├── TrackObject (abstract), Obstacle, Boost, OilSpill
│   └── Track, Checkpoint, Player, Rect
├── game/    GameEngine (race rules), ControlState, RaceConfig
└── ui/      JavaFX only: Main, MainApp, SelectionScene, RaceScene, VehicleSprite
```

The game logic (`model` and `game`) is completely separated from the JavaFX drawing code (`ui`).

## 🧠 OOP Concepts Used

| Concept | Where |
|---|---|
| **Abstraction** | `Vehicle` and `TrackObject` are abstract classes with abstract methods (`onCollision()`, `getSpecialEffect()`, `applyEffect()`) |
| **Inheritance** | `SportsCar`, `Truck`, `Bike` extend `Vehicle`; `Obstacle`, `Boost`, `OilSpill` extend `TrackObject` |
| **Encapsulation** | All fields (speed, position, laps, checkpoint index...) are private with getters and controlled setters |
| **Polymorphism** | The game loop calls `applyEffect(vehicle)` on whatever object a vehicle touches, without checking its type |

## 🛠️ Built With

- Java 17
- JavaFX 21 (`AnimationTimer` game loop, `Pane`, shapes, `ComboBox`, `ProgressBar`)
- Maven

## 👥 Team

| Name | Contribution |
|---|---|
| _Member 1_ | _e.g. Vehicle classes_ |
| _Member 2_ | _e.g. Track and track objects_ |
| _Member 3_ | _e.g. Game engine_ |
| _Member 4_ | _e.g. Selection screen and winner popup_ |

## 📄 License

This project was created for educational purposes as part of the Programming II course at Alexandria National University.
=======
# RacingGame
A local 2-player top-down racing game in Java &amp; JavaFX. Pick a vehicle, race on a shared keyboard, pass checkpoints in order, dodge obstacles and oil, and grab boosts to win. Built with OOP principles for Programming II.
>>>>>>> fd328296baa8bf0db57daaee0385cbb84cab9e58
