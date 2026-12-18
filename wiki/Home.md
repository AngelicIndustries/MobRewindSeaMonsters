# Mob Rewind: Sea Monsters wiki

An add-on to [Mob Rewind](https://github.com/AngelicIndustries/MobRewind) with the sea monsters of
[Thalassophobia](https://modrinth.com/mod/thalasophobia), backported to Minecraft 1.7.10.

## How the assets get here

Thalassophobia's models, textures and sounds can't be redistributed. [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer)
downloads the original Thalassophobia 1.7.2 jar from Modrinth or CurseForge on first launch, checks its hash, and
serves the files listed as `depensurer.thalassophobia.include` in `gradle.properties`. Without the jar the mobs stay
out of the game.

## Mobs

* Colossoteus

## Configuration

`config/mobrewindseamonsters/mobrewindseamonsters.cfg`: spawning, spawn weight, block breaking, despawn range and
tracing switches for tuning its AI.

`config/behavioral/mobrewindseamonsters/colossoteus.json`: what the Colossoteus hunts, players and villagers unless
changed, as Behavioral's tuning files take it. `"hunts+": ["#water"]` adds fish and squid; `"hunts-": ["Villager"]`
leaves villagers alone. `colossoteus.defaults.json` beside it lists the selectors.

## Development

Sea Monsters needs Behavioral 0.3.3 for its body, tail and navigation APIs. Until that version is on the Angelic
Maven, build the two sibling checkouts together. Run these commands from MobRewindSeaMonsters.

```sh
(cd ../Behavioral && VERSION=0.3.3 ./gradlew build)
behavioral="$PWD/../Behavioral/build/libs/behavioral-0.3.3-dev.jar"
./gradlew build -PbehavioralJar="$behavioral"
./gradlew runServer -PbehavioralJar="$behavioral" -PgameTests=seamonsterscolossoteus,colossoteusscenes
```

To test unpublished Mob Rewind changes too, add `-PmobRewindJar=<path to its dev jar>` to both Sea Monsters
commands. The same keys work in a gitignored `local.properties`. Rebuild the dev jars after changing either library.
