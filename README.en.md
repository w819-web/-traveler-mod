# Traveler's Workshop (旅人の工房)

A Minecraft Java Edition mod built for NeoForge. Explore ruins, discover ancient ore, and craft equipment and travel utilities.

## Compatibility

- Minecraft: 1.21.1
- NeoForge: 21.1.x (the supplied Gradle project is configured for 21.1.77)
- Java: 21

## Features

- Nine world-generation structures:
  - Buried Temple
  - Cliff Watchtower
  - Forest Altar
  - Frozen Outpost
  - Mossy Temple
  - Old Mine
  - Ruined Fort
  - Sunken Ruins
  - Underground Forge
- Ancient Ore and Deepslate Ancient Ore, with world-generation data.
- Ancient Alloy materials, tools, and armor.
- Hand Lantern with a player-held dynamic-light feature.
- Camp Kit that places a bed and a lit campfire.
- Explorer maps and related crafting/trading data.

## Building from source

1. Install a Java 21 JDK.
2. Open the project directory in a terminal.
3. Run the Gradle build:

   ```bash
   ./gradlew build
   ```

   On Windows:

   ```bat
   gradlew.bat build
   ```

The built JAR is normally generated under `build/libs/`.

## Project layout

- `src/main/java/` — Java source code.
- `src/main/resources/` — mod metadata, textures, models, recipes, tags, and world-generation data.
- `build.gradle`, `settings.gradle`, `gradle.properties` — Gradle and NeoForge build configuration.

## License

The supplied mod metadata declares the MIT license. A complete license text should be included in the repository before redistribution.
