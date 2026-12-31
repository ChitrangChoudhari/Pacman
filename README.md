# Pacman

A Pacman game written in Java with the built-in AWT/Swing libraries. It builds on [this coding tutorial](https://youtu.be/lB_J-VNMVpE) and adds a main menu, power pellets, lives, a pause menu and a second map.

![Pacman screenshot](https://github.com/user-attachments/assets/9f16553b-9092-4894-b740-b8903ed24fa9)

*Screenshot from the original tutorial.*

## Features

- Main menu with a map selector
- Two maps (see [Known issues](#known-issues))
- Power pellets that let you eat ghosts for 8 seconds
- Three lives, score and session high score
- Pause menu with resume, restart and main menu options

## Getting started

You need a Java Development Kit (JDK), version 8 or newer. There are no other dependencies.

```bash
git clone https://github.com/ChitrangChoudhari/Pacman.git
cd Pacman
javac -encoding UTF-8 *.java
java GameMenu
```

In VS Code, you can also open the folder and run `GameMenu.java`. See [how to set up Java in VS Code](https://youtu.be/BB0gZFpukJU).

## Controls

| Key | Action |
|---|---|
| Arrow keys | Move (applied when the key is released) |
| Esc | Pause menu |

## How to play

Eat all the small white pellets to clear the map, and avoid the ghosts.

| Item | Effect |
|---|---|
| White pellet | +10 points |
| Cyan power pellet | Ghosts turn scared for 8 seconds |
| Scared ghost | +50 points, and it returns to its starting position |
| Normal ghost | You lose a life |

Clearing the map reloads it, keeping your score and lives.

## Editing the maps

Maps are defined in the `maps` array in `PacMan.java`. Each is a grid of 21 rows by 19 columns.

| Character | Tile |
|---|---|
| `X` | Wall |
| (space) | Pellet |
| `B` | Power pellet |
| `P` | Pacman start |
| `r`, `b`, `p`, `o` | Red, blue, pink and orange ghost |
| `O` | Empty tile |

To add a map, add another grid to the array and an entry to `mapOptions` in `GameMenu.java`.

## Project structure

```
├── GameMenu.java   # Entry point and main menu
├── PacMan.java     # Game loop, maps, movement and collisions
└── Images/         # Sprites
```

## Known issues

- Choosing Map 2 in the menu still starts Map 1.
- The game loop starts while the menu is still open, so ghosts are already moving when you click **Start Game**.
- The side openings don't wrap around, so Pacman can leave the screen.
- The power pellet timer keeps running while the game is paused.
- The high score resets when you return to the main menu or close the game.

## Credits

Based on the Java Pacman [coding tutorial](https://youtu.be/lB_J-VNMVpE).
