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

## Development

* Builds against Mob Rewind and Behavioral from the Angelic Maven; `-PmobRewindJar=<dev jar>` and
  `-PbehavioralJar=<dev jar>`, or the same keys in `local.properties`, use local builds.
* `./gradlew runServer -PgameTests=seamonsters` runs the game tests headless.
