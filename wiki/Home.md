# Mob Rewind: Sea Monsters wiki

A standalone backport of [Thalassophobia](https://modrinth.com/mod/thalasophobia) to Minecraft 1.7.10.
[Mob Rewind](https://github.com/AngelicIndustries/MobRewind) is optional.

## How the assets get here

Sea Monsters reads models, textures and sounds from the original jar.
[Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer)
downloads the original Thalassophobia 1.7.2 jar from Modrinth or CurseForge on first launch, checks its hash, and
serves the files listed as `depensurer.thalassophobia.include` in `gradle.properties`. Without the jar the mobs stay
out of the game.

For an offline installation, copy the verified `depensurer/jars/Thalassophobia-forge-1.20.1-1.7.2.jar`
from a working instance into the same folder on each client and the server.

For the swimmers' vanilla sounds, the client downloads individual files from Mojang with the bundled
[MCLib Asset Director](https://github.com/makamys/MCLib/wiki/AssetDirector). No separate installation is needed.

## Mobs

* Adult Colossoteus
* [Marine reptiles and other hunters](Marine-reptiles.md) include Alpha Reaverfish, Archelon, Baby Colossoteus, Basilosaurus, Hesperornis, the rideable Ichthyosaurus, Leech, Liopleurodon, Mosasaurus and Plesiosaur.
* [Whale, Leedsichthys, Riffhead, Tusoteuthis and Dunkleosteus](Ocean-giants.md) include a harvestable fish, a living reef and a squid that blinds nearby divers.
* [Seafloor species](Seafloor.md) include Crab, Yeti Crab, Sea Pickle, Sea Sludge, Sea Urchin, Giant Clam, Megastar, Bathotrap and Maka Maka.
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

Add `-PwithMobRewind` to load the published Mob Rewind build. To test a local build, pass `-PmobRewindJar=<path to dev jar>` or `-PbehavioralJar=<path to dev jar>`
to both commands. The same keys work in a gitignored `local.properties`. Rebuild the dev jars after changing them.
