# Unofficial Natura Fork for Minecraft 1.20.1

An unofficial port of [Natura](https://www.curseforge.com/minecraft/mc-mods/natura),
maintained by **nanianjinxiu** and based on the original Minecraft 1.12.2 mod.

Natura adds trees, plants, crops, berries, clouds, building blocks and Nether mobs.
This port adapts those systems to Minecraft 1.20.1, including modern registries,
recipes, loot tables, tags, world generation and entity rendering.
Cloud generation and Heatscar Spider natural spawning are disabled by default
and can be enabled in the mod configuration.

## Requirements

- Minecraft 1.20.1
- Minecraft Forge 47.4.28
- [Mantle](https://www.curseforge.com/minecraft/mc-mods/mantle) 1.11.104 or newer
- Java 17 for development

## Building from source

Use the included Gradle Wrapper with JDK 17. Gradle resolves the declared
dependencies; they do not need to be copied into the repository.

Windows:

```powershell
.\gradlew.bat build
```

Linux / macOS:

```sh
./gradlew build
```

Generated models and other required resources are included in
`src/generated/resources`. Local data generators are not included in the public
repository; building the checked-in project does not require running them.

## Credits and licensing

Natura was originally created by **mDiyo** and developed by the
**Natura / SlimeKnights contributors**. This port is independently maintained
and is not an official SlimeKnights release.

- [Original source](https://github.com/SlimeKnights/Natura/tree/1.12)
- [Original license declaration](https://github.com/SlimeKnights/Natura/blob/1.12/LICENSE.md)
- [Licensing](LICENSE.md): most code under CC0 1.0; textures and binaries under CC BY 3.0
- [Attribution and changes](NOTICE.md)

## History

Earlier development commits were lost, so the first public commit contains a
large amount of existing work as a single project snapshot.
