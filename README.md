# MineJV

MineJV is an original Android interface project for Minecraft: Java Edition.

## Current stage

- Original MineJV Android interface (not the MojoLauncher application).
- Official Mojang version catalogue.
- Saved graphics-profile selection in the interface.
- Android debug APK built by GitHub Actions.

The graphics-profile selector is currently UI configuration only. It does not yet switch Minecraft's real renderer, because the Java game runtime and renderer backend are not connected in this stage. No FPS target is guaranteed.

## Build

Use JDK 17, Android SDK 35, and Gradle 8.9:

```bash
gradle :app:assembleDebug
```

## Game files and accounts

MineJV does not include Minecraft game assets or bypass account authentication. Use authorized game files and account access.
