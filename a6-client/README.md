# a6 Visual Client

Original crimson-and-black Fabric client-side visual mod for Minecraft Java 1.21.11.

## Features
- Right Shift ClickGUI with module toggles
- FPS/status HUD and coordinates
- Live WASD/space keystrokes
- Armor durability panel
- Active potion-effect count
- Optional minimal crimson crosshair
- Persistent settings in config/a6.properties

## Requirements
- Minecraft Java 1.21.11
- Java 21
- Fabric Loader compatible with 1.21.11
- Fabric API for 1.21.11
- Gradle 8.14+

## Build
Run `gradle build` from this folder. The output JAR should appear in `build/libs/`.

## Install
Install Fabric for 1.21.11, then copy the built JAR and matching Fabric API JAR into `.minecraft/mods`.

## Default controls
- Right Shift: ClickGUI
- H: toggle HUD
- K: toggle keystrokes
- J: toggle armor panel
- C: toggle crosshair

The project is source-only at this commit; no compiled JAR is included yet. Compatibility must be verified by running the Gradle build locally.
