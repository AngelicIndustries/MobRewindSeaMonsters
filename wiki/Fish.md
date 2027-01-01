# Reef, deep-water and freshwater fish

| Species | Health | Bite | Weight | Group | Habitat | Bucket | Spawn weight setting |
| --- | ---: | ---: | ---: | ---: | --- | --- | --- |
| Clownfish | 3 | - | 10 | 2-5 | Reef | Yes | `clownfishSpawnWeight` |
| Black Clownfish | 3 | - | 8 | 2-5 | Reef | Yes | `blackClownfishSpawnWeight` |
| Blue Tang | 3 | - | 10 | 2-5 | Reef | Yes | `blueTangSpawnWeight` |
| Lionfish | 8 | - | 8 | 1-4 | Reef | Yes | `lionfishSpawnWeight` |
| Moray Eel | 20 | 8 buried, 5 swimming | 28 | 1-3 | Reef | No | `morayEelSpawnWeight` |
| Barracuda | 20 | 6 | 18 | 2-8 | Open ocean | No | `barracudaSpawnWeight` |
| Coelacanth | 8 | - | 15 | 1-4 | Deep water | Yes | `coelacanthSpawnWeight` |
| Viperfish | 15 | 3 | 16 | 3-8 | Deep water | Yes | `viperfishSpawnWeight` |
| Arapaima | 30 | 6 | 24 | 2-5 | Fresh water | No | `arapaimaSpawnWeight` |

Set a weight to zero in the [Sea Monsters config](Home.md#configuration) and restart to disable natural
spawns of that species. Spawn eggs still work.

The group sizes are spawn ranges. Fish swim independently. Actual groups depend on available space and mob caps.
Bite damage is before armor. A swimming predator touching an unprotected player also has a 5% chance each tick
to deal three damage, or two for Viperfish. Blocking prevents contact hits and stings.

## Reefs

Look in non-cold oceans outside Deep Ocean. Both clownfish and Blue Tang drop their own raw fish on a player
kill. Smelt one for a cooked fish and one experience point. Lionfish inflicts Poison II for ten seconds on
contact. Use a water bucket to catch any of these four fish. Releasing a bucket creates a persistent fish.

A natural Moray Eel settles on the bottom. Striking it brings out a swimming eel at full health.
A spawn egg gives the swimming form directly. Both forms hunt players and smaller fish.

## Open ocean and fresh water

Barracuda hunt small fish in non-cold oceans. They notice swimmers wearing even one piece of iron, gold or
diamond armor. Hitting one alerts others nearby. Two in five have the second skin.

Arapaima hunt fish in non-cold rivers, swamps and jungles. They retaliate if attacked.

## Deep water

Coelacanth flee and Viperfish hunt in Deep Ocean and deep parts of modded oceans. Look at least 23 blocks
below the surface for Coelacanth and 27 for Viperfish, at light level seven or lower.
Change `coelacanthMinimumDepth` and `viperfishMinimumDepth` in the `mobs` section of
`config/mobrewindseamonsters/mobrewindseamonsters.cfg`. Depth includes the block the fish
occupies. Vanilla requires another water block below it, so allow at least 24 and 28 blocks
of water respectively.
A deep cave pool with enough solid cover also qualifies if a spawner selects the species there.

## Other catches

Lionfish, Coelacanth and Viperfish drop one piece of raw fish meat on a player kill,
Barracuda and Moray Eel drop one to three, and Arapaima drop two to five. Barracuda can also drop up to
three teeth and two scales. Viperfish can drop up to two teeth. All species except the Moray Eel can drop
bone meal.
