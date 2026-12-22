# Mob Rewind: Sea Monsters

> [!CAUTION]
> Mob Rewind: Sea Monsters is extremely work in progress and not intended for use.

Thalassophobia's sea monsters, backported to Minecraft 1.7.10 as an add-on to Mob Rewind.

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindSeaMonsters/releases)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-sea-monsters)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-sea-monsters)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-sea-monsters)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindseamonsters/MobRewindSeaMonsters)
-->

## Features

* The Colossoteus, a deep-ocean leviathan 28 blocks long that hunts players and villagers, in boats, swimming or on
  the shore, with its sonar and fossil.
* [Marine reptiles and other hunters](wiki/Marine-reptiles.md) include Alpha Reaverfish, Archelon, Baby Colossoteus, Basilosaurus, Hesperornis, the rideable Ichthyosaurus, Leech, Liopleurodon, Mosasaurus and Plesiosaur.
* [Whale, Leedsichthys, Riffhead, Tusoteuthis and Dunkleosteus](wiki/Ocean-giants.md) include a harvestable fish, a living reef and a squid that blinds nearby divers.
* [Seafloor species](wiki/Seafloor.md) include Crab, Yeti Crab, Sea Pickle, Sea Sludge, Sea Urchin, Giant Clam, Megastar, Bathotrap and Maka Maka.
* [Zapfin, Cnidaria, Sea Phantom and Electrophorus](wiki/Open-water-swimmers.md#electric-swimmers) can shock divers on contact.
* [Sea Horse, Alligator Gar, Jellyfish, Sea Snake, Eurypterid, Ammonite, Orthoceras and Reaverfish](wiki/Open-water-swimmers.md#coastal-and-deep-water-species)
* [Goldfish, Octus, Anomalocaris, Panderodus, Vertebrat, Cookie Cutter Shark, Megapiranha and Puffer](wiki/Open-water-swimmers.md#goldfish-and-small-predators)
* [Glow Fish, Anglerfish and Gulper Eel](wiki/Open-water-swimmers.md#deep-ocean-fish), three luminous species you can catch with water buckets. Glow Fish and Anglerfish light nearby blocks with Supernova and Angelica dynamic lights enabled.
* [Shark](wiki/Open-water-swimmers.md#shark), which seeks wounded swimmers
* [Helicoprion](wiki/Open-water-swimmers.md#helicoprion), a deep-ocean predator with glowing eyes
* [Xiphactinus](wiki/Open-water-swimmers.md#xiphactinus), a hunter with four skins and prey for larger predators
* [Bull Shark](wiki/Open-water-swimmers.md#bull-shark), a group hunter with two skins
* [Megalodon](wiki/Open-water-swimmers.md#megalodon), a solitary predator with a placeable jaw trophy
* [Manta](wiki/Open-water-swimmers.md#manta), a hostile swimmer that hunts in groups and stings on contact.
* [Basking Shark, Sunfish, Tuna and Oarfish](wiki/Open-water-swimmers.md), passive swimmers with separate spawn weights,
  spawn eggs and player-kill drops.
* Models, textures and species-specific sounds come from the original Thalassophobia jar, which
  [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) fetches; nothing from it is redistributed.
* [MCLib](https://github.com/makamys/MCLib) fetches and caches the swimmers' vanilla 1.20.1 sounds on the client.
* AI on [Behavioral](https://github.com/AngelicIndustries/Behavioral), turning at the pace of its size.
* Camera shakes with An Extra Touch.

Details are in the [wiki](wiki/Home.md).

## Dependencies

* [Mob Rewind](https://github.com/AngelicIndustries/MobRewind) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/MobRewind/releases)
* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [b0a5a2b-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/b0a5a2b-snapshot) or a compatible later build [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/dep-ensurer) [![67](images/icons/67.png)](https://67minecraft.com/mod/dep-ensurer) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)

## Building

Run `./gradlew build` with JDK 25. See the [development notes](wiki/Home.md#development) for local builds.

## Credits

* [Thalassophobia](https://modrinth.com/mod/thalasophobia), whose sea monsters these are
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

Mob Rewind: Sea Monsters is not affiliated with or endorsed by the authors of Thalassophobia.

## License

`LGPL-3.0-only`. Thalassophobia's assets are not part of this mod; they stay under their own license and are read
from the original jar.

<br>

![license](images/license_small.png)
