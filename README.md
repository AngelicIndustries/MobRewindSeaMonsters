# Mob Rewind: Sea Monsters

A backport of Thalassophobia's sea monsters to Minecraft 1.7.10.

![logo](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindSeaMonsters/releases)
![forge](images/badges/forge.png)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-sea-monsters)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-sea-monsters)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-sea-monsters)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindseamonsters/MobRewindSeaMonsters)
-->

![A Colossoteus bares its teeth just below the surface, seen from above with Complementary Unbound shaders](images/screenshots/colossoteus.png)

## Features

* [71 mobs](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Home.md#mobs) across rivers, coasts and oceans.
* [Swordfish, Narwhal and Whale Shark](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Ocean-giants.md#swordfish-and-narwhal) and the [Japanese Spider Crab](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Seafloor.md).
* A [rideable Ichthyosaurus](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Marine-reptiles.md#riding-an-ichthyosaurus) and a placeable [Megalodon jaw](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Open-water-swimmers.md#megalodon).
* [Electric shocks](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Open-water-swimmers.md#electric-swimmers), [blinding ink](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Ocean-giants.md#tusoteuthis) and Colossoteus sonar.
* Dynamic lighting for [Glow Fish and Anglerfish](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Open-water-swimmers.md#deep-ocean-fish) with Supernova and Angelica.
* Camera shake for Alpha Reaverfish and Colossoteus roars with An Extra Touch.

See the [wiki](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Home.md) for habitats, drops and configuration.

## Dependencies

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [53108de-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/53108de-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [bc9abeb-snapshot](https://github.com/AngelicIndustries/Salamander/releases/tag/bc9abeb-snapshot) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) [0.0.1](https://github.com/AngelicIndustries/DepEnsurer/releases/tag/0.0.1) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) [3a910d4-snapshot](https://github.com/AngelicIndustries/AngelLib/releases/tag/3a910d4-snapshot) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [0.12.20](https://github.com/GTNewHorizons/GTNHLib/releases/tag/0.12.20) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [0.3.1](https://github.com/LegacyModdingMC/UniMixins/releases/tag/0.3.1) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Use `+unimixins-all` and `+depensurer-0.0.1.jar`. Both the client and dedicated server require the original Thalassophobia 1.8 jar for assets.
Dep Ensurer downloads it on first launch or upgrade.
For offline installs or the CurseForge build of Dep Ensurer, see [asset setup](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Home.md#how-the-assets-get-here).

## Building

Run `./gradlew build` with JDK 25. See the [development notes](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/wiki/Home.md#development) for local builds.

## Credits

* The [Thalassophobia](https://modrinth.com/mod/thalasophobia) team for the original mobs, models, animations and sounds
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

Mob Rewind: Sea Monsters is not affiliated with or endorsed by the authors of Thalassophobia.

## License

[LGPL-3.0-only](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/LICENSE). Thalassophobia's assets stay under their own license. Sea Monsters reads them
from the original jar and does not redistribute them.

<br>

[![GNU LGPL v3](images/license_small.png)](https://github.com/AngelicIndustries/MobRewindSeaMonsters/blob/master/LICENSE)
