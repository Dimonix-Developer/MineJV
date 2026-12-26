# MineJV

MineJV is an original Android launcher interface project for Minecraft: Java Edition.

## Current features

- Original MineJV interface and official Mojang version catalogue.
- Graphics profile selector (Auto, OpenGL ES 2/3, Vulkan) and saved render-distance preference.
- Import and manage local mod JAR files.
- Import and manage shader-pack ZIP files.
- Import and manage resource-pack ZIP files.
- Files are stored in the app-private MineJV directory. Long-press an item in its manager to delete it.

## Important status

The import screens currently store and organize files; they do not activate mods, shaders, or resource packs in-game yet. The renderer selector and render-distance setting are saved UI preferences, not live renderer controls. A compatible Java Edition runtime, graphics backend, and mod-loader integration (such as Fabric/Forge/NeoForge as supported by each Minecraft version) must be connected before those features can affect gameplay. No fixed FPS is guaranteed.

Use mods and shader packs compatible with the exact Minecraft version and mod loader. Only import files from sources you trust.

## Build

JDK 17, Android SDK 35, Gradle 8.9:

```bash
gradle :app:assembleDebug
```

MineJV does not include Minecraft assets or bypass account authentication. Use authorized game files and account access.
