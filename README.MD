
<div align="center">

<img src="reconstructed/src/main/resources/copycats_icon_bordered.png" width="104" alt="Copycats+ icon" />

# Copycats+ · Create Fly Port

An unofficial Fabric port of **Create: Copycats+** for **Create Fly**, maintained by [lucahTheCreator](https://github.com/Lucahthecreator) with permission from the Copycats+ team.

[![Fabric](https://img.shields.io/badge/Loader-Fabric-dbd4c5?style=flat-square)](docs/COMPATIBILITY.md)
[![Compatibility checks](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/actions/workflows/compatibility.yml/badge.svg)](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/actions/workflows/compatibility.yml)

[**CurseForge**](https://www.curseforge.com/minecraft/mc-mods/createfly-copycats-port/files) ·
[**Modrinth**](https://modrinth.com/mod/copycats+-createfly-port/versions) ·
[**Changelog**](CHANGELOG.md) ·
[**Report a bug**](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/issues/new?template=bug_report.yml)

</div>

Apply block textures to slabs, stairs, slopes, doors, and more. Give each face of a Copycat Box a different material, or use Copycat shafts and cogwheels in working Create machines.

## Supported Minecraft versions

**All five v1.25 Fabric builds are stable and fully supported** on clients and dedicated servers.

| Minecraft | Choose the JAR labeled | Java |
| :--- | :--- | :---: |
| 1.21.10 | `1.21.10` | 21 |
| 1.21.11 | `1.21.11` | 21 |
| 26.1, 26.1.1, 26.1.2 | `26.1+` | 25 |
| 26.2 | `26.2` | 25 |
| 26.3 | `26.3` | 25 |

The `26.1+` JAR covers only the three versions listed above. Minecraft 26.2 and 26.3 each need their own JAR. See the [compatibility guide](docs/COMPATIBILITY.md) for tested Create Fly and Fabric versions.

## Installation

1. Install the matching Java version and Fabric Loader.
2. Add Fabric API, Create Fly, and the matching Copycats+ JAR to your `mods` folder. Remove any older Copycats+ JAR first.
3. For multiplayer, install the same mod versions on the server and each client.

Published files on CurseForge and Modrinth may lag behind the source version.

## Help and feedback

[Search issues](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/issues) · [Ask a question](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/issues/new?template=question.yml) · [Report a compatibility issue](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/issues/new?template=compatibility.yml) · [Suggest a feature](https://github.com/Lucahthecreator/copycats--createfly-fabric-port/issues/new?template=enhancement.yml)

Include your Minecraft, Fabric Loader, Fabric API, Create Fly, and Copycats+ versions, steps to reproduce the problem, and a log or screenshot.

Connected textures can vary with Continuity and resource packs. ColorLight tinting and lighting may look different on copied surfaces. For rendering issues, include the affected material, resource pack, and rendering mods.

## Building and testing

On Windows, open **`Copycats Build and Test.bat`** to build one or all five JARs into `dist/` or launch a development client. For Gradle commands and output paths, see the [build guide](docs/COMPATIBILITY.md#build-commands).

In supported development clients, run `/copycats_test` to place a block gallery near you. This command is disabled in normal installations.

<details>
<summary>Rendering diagnostics and source layout</summary>

After the first launch, open `config/copycats-debug.properties`. Set `enabled=true` and turn on a category such as `face_hiding=true` or `ct=true`. Changes take effect while the game is running. Use `limit` to cap log output and set `enabled=false` when finished. Search logs for `[Copycats Debug/` or `Create Fly normals compatibility:`.

- `patches/src/main/java` contains the main compatibility patches.
- `reconstructed/src/main/java` contains reconstructed sources. Only selected files are compiled into releases.
- `backport-*` contains separate Fabric projects for Minecraft 1.21.x.
- `scripts/` contains build, test, and launch helpers.

</details>

## Credits and permission

| Project | Credits |
| :--- | :--- |
| **Original Copycats+** | Lysine, Bennyboy1695, Redcat_XVIII, and the Copycats+ team |
| **Create Fly** | ZurrTum and contributors |
| **Fabric port** | lucahTheCreator |
| **Bug testing** | [E-Thang](https://github.com/E-Thang) and [Samp-ul](https://github.com/Samp-ul) |

[Original Copycats+](https://github.com/copycats-plus/copycats) ·
[Create Fly](https://github.com/ZurrTum/Create-Fly) ·
[License](LICENSE)

<details>
<summary><strong>Permission to publish this unofficial port</strong></summary>

Bennyboy1695 granted permission on behalf of the Copycats+ team under these conditions:

- The source code must remain visible on GitHub.
- This port should be archived or deprecated when Copycats+ officially supports the corresponding version.

![Permission from the Copycats+ team](docs/permission.png)

Original Copycats+ code, assets, and features belong to their respective developers.

Permission to use code contributed by lucahTheCreator does not automatically grant redistribution rights to the original Copycats+ code.

Additional public forks or adaptations should obtain the necessary permission from the original Copycats+ team.

</details>
