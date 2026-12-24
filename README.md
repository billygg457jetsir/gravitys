# Gravity Devil Fruit Mod (Minecraft 1.20.1 - Fabric - Java 17)

## Installation
1. Install **Fabric Loader** (>= 0.16.9) and **Fabric API** (>= 0.92.2+1.20.1) for Minecraft 1.20.1.
2. Place the built `gravity-fruit-1.0.0.jar` into your `mods/` folder (Singleplayer & Multiplayer).
3. Launch Minecraft with Java 17.

## Building from Source
```bash
gradle build
# Output JAR: build/libs/gravity-fruit-1.0.0.jar
```
Note: In offline/sandboxed environments without access to `maven.fabricmc.net` or Mojang Maven, Gradle Loom cannot download dependencies or produce a compiled JAR.

## Controls
- **M1 (empty hand)**: Gravity Combat (4-hit combo)
- **Z**: Gravity Pull
- **X**: Gravity Push
- **C (Hold & Release)**: Meteor (3 charge levels; configurable auto-release on max charge)
- **V**: Gravity Field
- **F**: Black Hole

## Configuration
Edit `config/gravityfruit.json` to adjust damage, cooldowns, energy costs, radii, meteor charge duration, PvP rules, and optional block destruction.
