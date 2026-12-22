# Mob Rewind: Sea Monsters

A standalone backport of Thalassophobia's sea monsters to Minecraft 1.7.10.

![logo](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindSeaMonsters/releases)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-sea-monsters)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-sea-monsters)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-sea-monsters)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindseamonsters/MobRewindSeaMonsters)
-->

![A Colossoteus surfaces beside a boat at sunset with Complementary Unbound shaders](images/screenshots/colossoteus.png)

> [!WARNING]
> This snapshot is for testing. Back up your world before adding or updating the mod.

## Features

* Explore rivers, coasts and deep oceans with [58 mobs](wiki/Home.md#mobs) from Thalassophobia.
* Hunt a [Megalodon](wiki/Open-water-swimmers.md#megalodon) for its jaw trophy, or listen for the sonar of the
  28-block Colossoteus. It hunts players and villagers even on shore.
* [Saddle an Ichthyosaurus](wiki/Marine-reptiles.md#riding-an-ichthyosaurus) and steer it underwater.
* Catch [Glow Fish and Anglerfish](wiki/Open-water-swimmers.md#deep-ocean-fish) with a water bucket.
  With Supernova and Angelica dynamic lights enabled, both light up nearby blocks.
* Watch for [electric swimmers](wiki/Open-water-swimmers.md#electric-swimmers) and
  [seafloor predators](wiki/Seafloor.md). A [Tusoteuthis](wiki/Ocean-giants.md) can blind you with ink.
* An Extra Touch adds camera shake to the Alpha Reaverfish and Colossoteus roars.

See the [wiki](wiki/Home.md) for habitats, drops and configuration.

## Dependencies

Install the regular Sea Monsters jar and these builds on both client and server for Forge 1.7.10.
Skip the developer and source jars.

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [2ea3377-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/2ea3377-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [bc9abeb-snapshot](https://github.com/AngelicIndustries/Salamander/releases/tag/bc9abeb-snapshot) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) [0.0.1](https://github.com/AngelicIndustries/DepEnsurer/releases/tag/0.0.1) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) [3a910d4-snapshot](https://github.com/AngelicIndustries/AngelLib/releases/tag/3a910d4-snapshot) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [0.12.20](https://github.com/GTNewHorizons/GTNHLib/releases/tag/0.12.20) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Use `+unimixins-all` and `+depensurer-0.0.1.jar`. The CurseForge build of Dep Ensurer omits the downloader.
On first launch, both sides need internet access to fetch Thalassophobia's assets.
Keep the 1.20.1 jar out of your 1.7.10 `mods` folder. See [asset setup](wiki/Home.md#how-the-assets-get-here).

[Mob Rewind](https://github.com/AngelicIndustries/MobRewind) is optional. With it installed, predators also
hunt Blobfish, Catfish, Frilled Sharks and Hammerhead Sharks.

## Building

Run `./gradlew build` with JDK 25. See the [development notes](wiki/Home.md#development) for local builds.

## Credits

* The [Thalassophobia](https://modrinth.com/mod/thalasophobia) team for the original mobs, models, animations and sounds
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

Mob Rewind: Sea Monsters is not affiliated with or endorsed by the authors of Thalassophobia.

## License

[LGPL-3.0-only](LICENSE). Thalassophobia's assets stay under their own license. Sea Monsters reads them
from the original jar and does not redistribute them.

<br>

[![GNU LGPL v3](images/license_small.png)](LICENSE)
