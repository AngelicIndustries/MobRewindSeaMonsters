# Mob Rewind: Sea Monsters wiki

A backport of [Thalassophobia](https://modrinth.com/mod/thalasophobia) to Minecraft 1.7.10.

## How the assets get here

Both the client and dedicated server need the original Thalassophobia jar for models, textures and sounds.
If Dep Ensurer cannot find or obtain the required version, startup stops and lists the missing file.
[Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer)
downloads [Thalassophobia 1.8 for Forge 1.20.1](https://www.curseforge.com/minecraft/mc-mods/thalassophobia/files/8302577)
on first launch or upgrade and verifies its SHA-1. You can leave the old 1.7.2 jar in the cache.
Sea Monsters reads the geometry and animations directly. Dep Ensurer serves the textures and sounds
listed in `gradle.properties`.

The CurseForge build of Dep Ensurer has no downloader. For that build or an offline installation,
put `Thalassophobia-forge-1.20.1-1.8.jar` in `depensurer/jars/` on each client and the server.
If you use the `mods/` folder shown on the error screen, Dep Ensurer disables the modern mod and uses its assets.

For the swimmers' vanilla sounds, the client downloads individual files from Mojang with the bundled
[MCLib Asset Director](https://github.com/makamys/MCLib/wiki/AssetDirector). No separate installation is needed.

## Mobs

* Adult Colossoteus
* [Reef, deep-water and freshwater fish](Fish.md) include Clownfish, Black Clownfish, Blue Tang, Lionfish, Moray Eel, Barracuda, Coelacanth, Viperfish and Arapaima.
* [Marine reptiles and other hunters](Marine-reptiles.md) include Alpha Reaverfish, Archelon, Baby Colossoteus, Basilosaurus, Hesperornis, the rideable Ichthyosaurus, Leech, Liopleurodon, Mosasaurus and Plesiosaur.
* [Swordfish, Narwhal and Whale Shark](Ocean-giants.md#swordfish-and-narwhal) range from warm seas to frozen oceans.
* [Whale, Leedsichthys, Riffhead, Tusoteuthis and Dunkleosteus](Ocean-giants.md) include a harvestable fish, a living reef and a squid that blinds nearby divers.
* [Seafloor species](Seafloor.md) include Crab, Yeti Crab, Japanese Spider Crab, Sea Pickle, Sea Sludge, Sea Urchin, Giant Clam, Megastar, Bathotrap and Maka Maka.
* [Zapfin, Cnidaria, Sea Phantom and Electrophorus](Open-water-swimmers.md#electric-swimmers) can shock divers on contact.
* [Sea Horse, Alligator Gar, Jellyfish, Sea Snake, Eurypterid, Ammonite, Orthoceras and Reaverfish](Open-water-swimmers.md#coastal-and-deep-water-species)
* [Goldfish, Octus, Anomalocaris, Panderodus, Vertebrat, Cookie Cutter Shark, Megapiranha and Puffer](Open-water-swimmers.md#goldfish-and-small-predators)
* [Glow Fish, Anglerfish and Gulper Eel](Open-water-swimmers.md#deep-ocean-fish), three luminous species you can catch with water buckets. Glow Fish and Anglerfish light nearby blocks with Supernova and Angelica dynamic lights enabled.
* [Shark](Open-water-swimmers.md#shark), which seeks wounded swimmers
* [Helicoprion](Open-water-swimmers.md#helicoprion), a deep-ocean predator with glowing eyes
* [Xiphactinus](Open-water-swimmers.md#xiphactinus), a hunter with four skins and prey for larger predators
* [Bull Shark](Open-water-swimmers.md#bull-shark), a group hunter with two skins
* [Megalodon](Open-water-swimmers.md#megalodon), a solitary predator with a placeable jaw trophy
* [Manta](Open-water-swimmers.md#manta), a hostile swimmer with a poisonous sting
* Basking Shark, Sunfish, Tuna and Oarfish, four passive [open-water swimmers](Open-water-swimmers.md)

Sea Bird is excluded from the backport. Mob Rewind already provides Blobfish, Catfish (including the large
variant), Frilled Shark and Hammerhead Shark through Alex's Mobs. Sea Monsters skips those duplicates.

## Configuration

`config/mobrewindseamonsters/mobrewindseamonsters.cfg`: spawning, spawn weight, block breaking, despawn range and
tracing switches for tuning the AI.

Electric Shock, Mother's Call and Leech Infection use potion IDs 43, 44 and 45 by default. If another mod uses
one of these slots, set `electricShockPotionId`, `mothersCallPotionId` or `leechInfectionPotionId` to a free
ID in that file. Use the same values on the server and all clients, then restart.

`config/behavioral/mobrewindseamonsters/colossoteus.json`: what the Colossoteus hunts, players and villagers unless
changed, as Behavioral's tuning files take it. `"hunts+": ["#water"]` adds fish and squid; `"hunts-": ["Villager"]`
leaves villagers alone. `colossoteus.defaults.json` beside it lists the selectors.

## Development

Use JDK 25. Gradle compiles the optional prey integration against Mob Rewind. The default game runs without it.

```sh
./gradlew build
./gradlew runServer -PgameTests=seamonsters,colossoteusscenes
```

The `seamonsters` filter includes `seamonsterscolossoteus`, `seamonstersocean`, `seamonstersfish`,
`seamonstersfishcrowd` and `seamonstersshoal`. Use `-PgameTests=seamonstersfish,seamonstersshoal` for the
1.8 additions and their crowd tests. The shoal group covers Swordfish, Narwhal, Whale Shark
and Japanese Spider Crab.

Add `-PwithMobRewind` to load the published Mob Rewind build. To test a local build, pass `-PmobRewindJar=<path to dev jar>` or `-PbehavioralJar=<path to dev jar>`
to both commands. The same keys work in a gitignored `local.properties`. Rebuild the dev jars after changing them.

## External spawning

To give another spawner control of a species, set `S:mode=external` under its name in
`config/mobrewindseamonsters/spawning.cfg`, then restart. Add the species to the other
spawner in every biome and dimension where you want it. The switch applies everywhere.
It skips native depth, light and time checks. With current Behavioral, fish still need
water and room when the spawner calls the normal placement check. Crab and Hesperornis
can also use dry ground with solid support.

For example, this Rift Flux entry allows Viperfish in the Overworld's Deep Ocean.
Put it in `mobspawning` under `S:Whitelist` in `config/riftflux.cfg`.

```text
mobrewindseamonsters.viperfish|16|3-8|0||24
```

The fourth field takes dimension IDs. The sixth takes biome IDs or names. Use additional
rows for other combinations. Empty dimension IDs allow every dimension, including Mystcraft ages.
