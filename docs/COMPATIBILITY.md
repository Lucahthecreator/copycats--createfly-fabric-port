# Compatibility and build guide

All five Copycats+ v1.25 builds are stable and fully supported on Fabric. See the [README](../README.MD#installation) for installation instructions.

## Supported versions

Choose dependencies built for your Minecraft version. The table lists minimum Fabric Loader versions and tested Fabric API and Create Fly builds.

| Minecraft | Java | Fabric Loader | Fabric API | Create Fly |
| :--- | :---: | :--- | :--- | :--- |
| [1.21.10](../backport-1.21.10/README.md) | 21 | 0.19.2+ | 0.138.4+1.21.10 | 1.21.10-6.0.8-6 or 1.21.10-6.0.9-2 |
| [1.21.11](../backport-1.21.11/README.md) | 21 | 0.19.2+ | 0.141.6+1.21.11 | 1.21.11-6.0.9-5 |
| 26.1, 26.1.1, 26.1.2 | 25 | 0.19.2+ | 0.152.1+26.1.2 | 26.1.2-6.0.9-4 |
| 26.2 | 25 | 0.19.2+ | 0.152.2+26.2 | 26.2-6.0.9-2 or 26.2-rc-2-6.0.9-1 |
| 26.3 | 25 | 0.20.1+ | 0.165.2+26.3 or 0.169.4+26.3 | 26.3-6.0.9-2 or 26.3-6.0.9-3 |

The `26.1+` JAR accepts 26.1, 26.1.1, and 26.1.2. Testing for this group used 26.1.2. Every other JAR accepts only its named Minecraft version.

## Create Fly version compatibility

The 26.x builds accept Create Fly versions from `6.0.9-1` up to, but excluding, `6.0.10`. The minimum is `6.0.8-6` for Minecraft 1.21.10 and `6.0.9-5` for 1.21.11. The same upper limit applies to both backports.

## Rendering and pane lighting

The v1.25 update keeps the same dependency ranges as v1.24. Fabric’s Indigo renderer now checks each side once per block during a chunk rebuild. Other renderers may handle face visibility differently. When reporting missing faces, include the renderer, copied material, and neighboring block.

Copycat Panes no longer run a block entity tick. Dedicated server tests on 1.21.10, 1.21.11, 26.1.2, 26.2, and 26.3 confirmed that a pane with an ochre froglight lit the block above it to level 14. Switching to stone returned the light level to 0.

## Artifacts

| Target | Build output |
| :--- | :--- |
| Fabric root project | `build/libs/` |
| 1.21.10 Fabric backport | `backport-1.21.10/build/libs/` |
| 1.21.11 Fabric backport | `backport-1.21.11/build/libs/` |

The Windows build menu copies selected Fabric JARs to `dist/`.

## Build commands

Use the Java version in the target row. On Windows, use `gradlew.bat` and the matching `.bat` or PowerShell helper where provided.

```bash
# Fabric root project, selecting the Minecraft target
./gradlew build -Ptarget_version=26.1.2
./gradlew build -Ptarget_version=26.2
./gradlew build -Ptarget_version=26.3

# Fabric 1.21.11 backport
./gradlew -p backport-1.21.11 build

# Fabric 1.21.10 backport
./gradlew -p backport-1.21.10 build

```
