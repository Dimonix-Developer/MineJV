# MineJV

MineJV is an Android launcher project for Minecraft: Java Edition.

## Current stage: version-catalog prototype

The Android app shell and a live version catalog are being built first. This prototype can retrieve and display entries from Mojang's official version manifest. **It does not yet download, install, authenticate, or launch Minecraft.**

## Planned roadmap

1. Android app shell and official version catalog.
2. Version installation and per-version profiles.
3. Official Microsoft account authentication.
4. Android Java runtime, graphics/input integration, and game launching.
5. Fabric and Forge installation where compatible.

## Build

Open the project in Android Studio, or run:

```bash
gradle :app:assembleDebug
```

The GitHub Actions workflow also builds the debug APK.

## Runtime research

A possible upstream runtime base is [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher), an Android Minecraft: Java Edition launcher licensed under LGPL-3.0. Before integrating any of its code, MineJV must preserve the applicable license, notices, source-availability obligations, and third-party licenses. This repository does not currently contain MojoLauncher code.

## Important

- A valid Minecraft: Java Edition license and an authorized Microsoft account are required to play.
- MineJV will not bypass authentication or distribute Minecraft game files.
- Compatibility depends on the device, Android version, graphics drivers, and Minecraft version.

## License

MineJV-authored starter code is licensed under the MIT License. This does not relicense third-party components or Minecraft assets.
