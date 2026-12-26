# MineJV

MineJV is an Android launcher project for Minecraft: Java Edition.

## Graphics and Java runtime

MineJV now uses the open-source [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher) Android runtime as its rendering and game-execution foundation. The upstream project provides Java/LWJGL execution, Android input/window integration, and graphics backends including GL4ES, OpenLTW, and Vulkan/Zink where supported by the device.

The runtime is included as the `runtime` Git submodule, pinned to the upstream `v3_openjdk` revision. The CI build creates a MineJV-branded debug APK from that source. This is a real Java Edition runtime, not a Windows virtual machine.

## Build

The GitHub Actions workflow checks out the runtime submodule and builds:

```bash
cd runtime
./gradlew :app_mojo:assembleFullDebug
```

Required toolchain: JDK 17, Android SDK 36, NDK 29.0.14206865, CMake 3.22.1, and Gradle 8.14.5.

## Performance

No fixed FPS is promised. Actual performance depends on the phone's GPU/driver, thermals, Minecraft version, render distance, resolution, shaders, and mods. MineJV will expose renderer and resolution settings supported by the upstream runtime.

## Licensing

The upstream runtime is licensed under GNU LGPL-3.0. Its source is available in the `runtime` submodule and at the upstream repository. Preserve the upstream license and third-party notices when redistributing builds. MineJV-authored starter files retain their MIT license; this does not relicense upstream code, Minecraft assets, or other third-party components.

## Account and game files

Use official Minecraft game files and authorized account access. MineJV does not provide Minecraft assets or bypass account authentication.
