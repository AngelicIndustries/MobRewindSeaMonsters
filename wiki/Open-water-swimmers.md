# Open-water swimmers

All four fish are passive. Basking Shark, Sunfish and Oarfish can flee when hit. A random swim takes
priority over a panic dash, so a fish may finish its turn or start another swim. Tuna only cruises.
A hit can still knock it back. All four keep animating in place while submerged.

| Species | Health | Armor | Natural habitat in 1.7.10 | Weight | Group | Config option |
| --- | ---: | ---: | --- | ---: | ---: | --- |
| Basking Shark | 60 | 5 | Deep Ocean | 16 | 1–4 | `baskingSharkSpawnWeight` |
| Sunfish | 30 | 2 | Ocean and Deep Ocean | 20 | 1–4 | `sunfishSpawnWeight` |
| Tuna | 20 | 3 | Ocean, Deep Ocean and Frozen Ocean | 25 | 3–12 | `tunaSpawnWeight` |
| Oarfish | 50 | 2 | Deep Ocean | 15 | 1 | `oarfishSpawnWeight` |

The original uses warm and cold ocean variants that 1.7.10 lacks. The table lists spawn rules.
The water creature cap and vanilla cluster limit can reduce group sizes, particularly for Tuna.
Each fish needs two water blocks vertically. Set its weight to zero in
`config/mobrewindseamonsters/mobrewindseamonsters.cfg` and restart to disable natural spawns.
Spawn eggs still work with natural spawning off. All four need the Thalassophobia jar described
in the [setup notes](Home.md).

## What to try

* Watch a fish dive, turn and come to rest. Its body should tilt with the dive. A single hit should never
  cause a lasting shake or a counterattack.
* Spawn a spare fish on dry ground. After about ten seconds it starts taking wither damage. Put it back
  in water to clear the effect. The backport saves the time spent stranded across chunk reloads.
* With mob loot enabled, kill a spare fish yourself. A Basking Shark drops three raw fish meat and two
  scales, with independent 70% chances of three more of each and a 20% chance of a fin. A Sunfish or Oarfish drops
  one raw fish meat plus four independent 60% rolls for another piece. Bone meal, bone and each of three
  scales have an 80% chance apiece. Environmental kills give no catch.
* Tuna yields zero to eight raw fish meat. Each of four rolls has a 70% chance of a piece. Each success
  gives another 70% chance of a second piece. A player kill also triggers the legacy Monster Hunter
  achievement subject to its usual prerequisites, even when mob loot is off.

## Implementation notes

The original 1.7.2 release uses a 10° yaw step and a 5° pitch step. The swimmer motor normalizes forward
and vertical input together before accelerating, including the Basking Shark's 30× panic request. The
legacy knockback resistance attribute caps at 1, which gives the shark full resistance. All four models
and their idle and swim clips load directly from the original jar.

Oarfish keeps the original 2.6 × 1.2 combat hitbox. In the backport it favors room for the tail when
picking swim destinations. Behavioral checks the body, tail sweep and crest against blocks on turns
and horizontal moves. This approximates the animation. A fin can still intersect the seabed on a dive.

## Sounds

Sea Monsters includes MCLib's Asset Director. On first launch the client requests the six vanilla
sound events used by Thalassophobia from Minecraft 1.20.1. The Basking Shark uses guardian hurt and
death sounds. Sunfish and Oarfish use pufferfish sounds. Tuna uses salmon sounds. The friendly
creatures volume slider controls all four. The original tropical fish and salmon ambient events
have no clips.

Asset Director caches the 13 distinct clips locally. If the client has no registration for one of these
events, it uses the 1.7.10 neutral hurt or death sound. Dedicated servers send the event name and
do not download the clips.

The test group is `seamonstersocean`. Use the [development instructions](Home.md#development) with both
sibling dev jars to check the swimmer motor, damage response, stranding, reloads, loot, habitat and assets.
