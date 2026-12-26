# MineJV

MineJV is an Android launcher project for Minecraft: Java Edition.

## Project status

**Prototype stage.** This first version establishes the Android app shell and a live Minecraft version catalog. It does not yet install or launch the game.

## Planned features

- Browse Minecraft releases, snapshots, and older version entries from Mojang's official version manifest.
- Install and launch compatible versions through an Android Java runtime.
- Microsoft account sign-in using the official authentication flow.
- Fabric and Forge support where compatible.
- Separate game profiles, memory settings, and per-version settings.

## Important

- A valid Minecraft: Java Edition license and an authorized Microsoft account are required to play.
- MineJV will not bypass authentication or distribute Minecraft game files.
- Compatibility depends on Android device hardware, Android version, graphics drivers, and the selected Minecraft version.

## Build

Open this repository in Android Studio and run the `app` configuration. The project uses Gradle and Kotlin.

## Runtime direction

The project is intended to integrate an Android Minecraft Java runtime such as [MojoLauncher](https://github.com/minecraft-linux/mcpelauncher-manifest) only after checking the exact upstream project, its current source, and its license requirements. Any third-party notices and license terms must be preserved.

## License

The MineJV-authored starter code is provided under the MIT License. This does not relicense third-party components or Minecraft assets.
