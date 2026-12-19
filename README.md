# Nyx Client (Fabric, Minecraft 1.21.11 only)

Toolchain (matches the official FabricMC/fabric-example-mod `1.21.11` branch; build.gradle refuses any other MC version):
- Minecraft 1.21.11 | Yarn 1.21.11+build.4 | Fabric Loader 0.20.1 | Fabric API 0.141.7+1.21.11
- Loom 1.19-SNAPSHOT (plugin id `net.fabricmc.fabric-loom-remap`) | Java 21 | Gradle 9.8.2 (wrapper included)

## Build
    ./gradlew build        (Windows: gradlew.bat build)
Output: `build/libs/nyx-client-0.1.0.jar` (not the `-sources` jar). First run downloads Gradle, Minecraft and mappings.
Dev run: `./gradlew runClient`.

## Install
Fabric Loader 0.20.1+ for 1.21.11, then put the jar and Fabric API (0.141.7+1.21.11 or newer for 1.21.11) in `.minecraft/mods/`.

## Use
RIGHT SHIFT opens the ClickGUI. Left-click toggles a module, right-click expands its settings (or collapses a window header).
Drag headers to move, drag the bottom-right corner to resize, mouse wheel scrolls. Bind row: click, press a key (ESC/Backspace clears).
Config: `.minecraft/config/nyx/default.json`.
