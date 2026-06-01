# Java RPG Farming Simulator

A small top-down farming game written in Java with Swing and AWT. The game focuses on a clear progression loop: plant, water, grow, harvest, sell, and expand.

## Overview

This project is a compact 2D farming simulator built for a university-style submission. It includes a playable farm map, NPC dialogue, seasonal crops, inventory management, saving and loading, audio, and a menu system.

## Features

- Top-down 2D gameplay with 32x32 pixel tiles
- Farming loop with planting, watering, growth, harvesting, and selling
- NPC shopkeeper and villager dialogue
- Multiple crops with seasonal availability
- Inventory, stamina, and progression systems
- Save and load support with multiple slots
- Title, pause, settings, and controls screens
- Audio effects, ambient sound, and adjustable volume
- Keyboard controls for movement, interaction, menus, and hotbar selection

## Technology

- Java 17 source target
- Swing and AWT for rendering and input
- File-based resources under `src/main/resources`
- Desktop-friendly resolution of 960x540

## Project Structure

- `src/main/java` - game source code
- `src/main/resources` - maps, tiles, sprites, and other runtime assets
- `.vscode` - optional VS Code run and debug configuration

## Running the Game

In VS Code, run the task named `Run Game (build & run)`.

From a terminal, compile and start the game with:

```powershell
$sourceFiles = Get-ChildItem -Path src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory -Force -Path out | Out-Null
javac --release 17 -d out $sourceFiles
Copy-Item -Path (Join-Path $PWD 'src/main/resources/*') -Destination out -Recurse -Force
java -cp out com.farmgame.Main
```

## Controls

- `WASD` - move
- `E` or `Space` - interact
- `P` or `Esc` - pause
- Arrow keys - menu navigation
- `Enter` - confirm
- `Backspace` - go back in menus
- `1`-`9` - hotbar selection
- `T` - sleep
- `F1`-`F3` - load save slots
- `Shift` + `F1`-`F3` - save slots

## Save Files

Save data is stored in the user profile under `.java_rpg_saves`.

## Notes

- The project is organized so it can be opened and run directly in an IDE.
- The source code is kept separate from generated output so the repository stays clean.