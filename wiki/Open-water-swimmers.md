# Basking Shark and Sunfish

Both species are passive. They can flee when hit. A random swim has priority over a panic dash, so a fish can
finish its turn or start a new swim during a chase. Both keep swimming in place while submerged.

| Species | Health | Armor | Natural habitat in 1.7.10 | Spawn weight |
| --- | ---: | ---: | --- | ---: |
| Basking Shark | 60 | 5 | Deep Ocean | 16 |
| Sunfish | 30 | 2 | Ocean and Deep Ocean | 20 |

The original uses warm and cold ocean variants that 1.7.10 lacks. Both fish spawn in groups of one to four
and require two water blocks vertically. Set `baskingSharkSpawnWeight` or `sunfishSpawnWeight` to zero in
`config/mobrewindseamonsters/mobrewindseamonsters.cfg` and restart to disable that species' natural spawns.
The spawn eggs still work when natural spawning is off. Both fish need the Thalassophobia jar described
in the [setup notes](Home.md).

## What to try

* Watch a fish dive, turn and come to rest. Its body should tilt with the dive. A single hit should never
  cause a lasting shake or a counterattack.
* Spawn a spare fish on dry ground. After about ten seconds it starts taking wither damage. Put it back
  in water to clear the effect. The backport saves the time spent stranded across chunk reloads.
* With mob loot enabled, kill a spare fish yourself. A Basking Shark drops three raw fish meat and two
  scales, with independent 70% chances of three more of each and a 20% chance of a fin. A Sunfish drops
  one raw fish meat plus four independent 60% rolls for another piece. Bone meal, bone and each of three
  scales have an 80% chance apiece. Environmental kills give no catch.

## Implementation notes

The original 1.7.2 release uses a 10° yaw step and a 5° pitch step. The swimmer motor normalizes forward
and vertical input together before accelerating, including the Basking Shark's 30× panic request. The
legacy knockback resistance attribute caps at 1, which gives the shark full resistance. The two models
and their idle and swim clips load directly from the original jar.

## Sounds

Sea Monsters includes MCLib's Asset Director. On first launch the client requests the four vanilla
sound events used by Thalassophobia from Minecraft 1.20.1. The Basking Shark uses guardian hurt and
death sounds. The Sunfish uses pufferfish hurt and death sounds. Both use the friendly creatures
volume slider. The tropical fish ambient event is empty in the original, so neither fish has an
ambient call.

Asset Director caches the nine clips locally. If the client has no registration for one of these
events, it uses the 1.7.10 neutral hurt or death sound. Dedicated servers send the event name and
do not download the clips.

The test group is `seamonstersocean`. Use the [development instructions](Home.md#development) with both
sibling dev jars to check the swimmer motor, damage response, stranding, reloads, loot, habitat and assets.
