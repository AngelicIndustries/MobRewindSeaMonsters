# Open-water swimmers

Five species are passive. Basking Shark, Sunfish and Oarfish can flee when hit. A random swim takes
priority over a panic dash, so a fish may finish its turn or start another swim. Tuna only cruises.
A hit can still knock it back. Glow Fish can interrupt a swim to flee. Seven predators hunt players and the
Gulper Eel retaliates if attacked. All 13 swimmers use their idle
pose at rest. Swimming starts when they travel through the water, including straight dives.
Colossoteus also settles into its idle pose while it bobs in place.

| Species | Health | Armor | Natural habitat in 1.7.10 | Weight | Group | Config option |
| --- | ---: | ---: | --- | ---: | ---: | --- |
| Basking Shark | 60 | 5 | Deep Ocean | 16 | 1–4 | `baskingSharkSpawnWeight` |
| Sunfish | 30 | 2 | Ocean and Deep Ocean | 20 | 1–4 | `sunfishSpawnWeight` |
| Tuna | 20 | 3 | Ocean, Deep Ocean and Frozen Ocean | 25 | 3–12 | `tunaSpawnWeight` |
| Oarfish | 50 | 2 | Deep Ocean | 15 | 1 | `oarfishSpawnWeight` |
| Manta | 25 | 3 | Ocean and Deep Ocean | 25 | 6–12 | `mantaSpawnWeight` |
| Bull Shark | 30 | 5 | River and Ocean | 13 | 3–10 | `bullSharkSpawnWeight` |
| Megalodon | 150 | 10 | Ocean and Deep Ocean | 10 | 1 | `megalodonSpawnWeight` |
| Shark | 40 | 5 | Ocean, Deep Ocean and Frozen Ocean | 16 | 1–10 | `sharkSpawnWeight` |
| Helicoprion | 40 | 8 | Deep Ocean | 12 | 1–6 | `helicoprionSpawnWeight` |
| Xiphactinus | 25 | 3 | Ocean and Deep Ocean | 18 | 2–8 | `xiphactinusSpawnWeight` |
| Glow Fish | 3 | 0 | Deep Ocean at night in the Overworld | 120 | 8–16 | `glowFishSpawnWeight` |
| Anglerfish | 25 | 2 | Deep Ocean | 18 | 1–4 | `anglerfishSpawnWeight` |
| Gulper Eel | 20 | 1 | Deep Ocean | 20 | 1–5 | `gulperEelSpawnWeight` |

The original uses warm and cold ocean variants that 1.7.10 lacks. The table lists spawn rules.
The water creature cap and vanilla cluster limit can reduce group sizes, particularly for Glow Fish, Tuna, Manta and Bull Shark.
Glow Fish shares the water creature cap because 1.7.10 has no separate ambient water category.
Each fish needs two water blocks vertically. Set its weight to zero in
`config/mobrewindseamonsters/mobrewindseamonsters.cfg` and restart to disable natural spawns.
Spawn eggs still work with natural spawning off. All 13 need the Thalassophobia jar described
in the [setup notes](Home.md).

## What to try

* Watch a fish dive, turn and come to rest. Its body should tilt with the dive. A single hit should never
  cause a lasting shake. Passive fish should never retaliate.
* Spawn a spare fish on dry ground. After about ten seconds it starts taking wither damage. Put it back
  in water to clear the effect. The backport saves the time spent stranded across chunk reloads.
* With mob loot enabled, kill a spare fish yourself. A Basking Shark drops three raw fish meat and two
  scales, with independent 70% chances of three more of each and a 20% chance of a fin. A Sunfish or Oarfish drops
  one raw fish meat plus four independent 60% rolls for another piece. Bone meal, bone and each of three
  scales have an 80% chance apiece. Environmental kills give no catch.
* Tuna yields zero to eight raw fish meat. Each of four rolls has a 70% chance of a piece. Each success
  gives another 70% chance of a second piece. A player kill also triggers the legacy Monster Hunter
  achievement subject to its usual prerequisites, even when mob loot is off.

## Deep-ocean fish

Right-click one of these three fish with a water bucket. Use the filled bucket on a block face
with open space or water next to it. The original creates a fresh, persistent fish at full health.
A custom name does not carry over. Survival returns an empty bucket and Creative keeps the filled one.

* **Glow Fish** has luminous markings. A player kill drops one raw Glow Fish and has a 10% chance
  of bone meal. Smelting the fish gives one cooked Glow Fish and one experience point.
* **Anglerfish** has a glowing lure and hunts players within 30 blocks and Glow Fish.
  A bite deals six damage before armor on Normal. Contact can deal four damage separately.
  It disappears on Peaceful. A player kill gives one raw fish meat, a 70% chance of a second,
  a 10% chance of a shell and a 5% chance of a black pearl. With Et Futurum's prismarine
  crystals available, there is also a 70% chance of one crystal.
* **Gulper Eel** has glowing eyes and a luminous tail tip. It hunts Glow Fish within 40 blocks.
  It retaliates alone when hit. Its bite deals three damage before armor on Normal and contact
  can deal two only to its target. A player kill gives one raw fish meat with independent 60%
  and 50% chances of a scale and bone meal respectively. It stays on Peaceful.

Both predators roll for contact damage at 5% per tick in a non-air block. Sword blocking
prevents the contact hit. Goldfish and Octus are still missing from the original prey lists.

## Manta

Mantas target survival players within 16 blocks and alert nearby idle Mantas when hurt.
They use the water creature cap and disappear on Peaceful. Each has a 40% chance of the
alternate skin at spawn. Both skins persist across reloads.

* A bite deals six damage before armor on Normal. Manta can bite again after 20 ticks.
* Contact rolls a separate 5% chance per tick while the Manta is in a non-air block. A sting
  plays the attack sound, attempts three generic damage and applies Poison I for five seconds.
  Poison can apply even if the player is still immune to damage after a bite. Blocking with a
  sword in 1.7.10 or a shield in 1.20.1 prevents the sting. Creative players are immune.
* A player kill rolls meat and scales separately. Each has a 70% chance of one and, on success,
  a further 70% chance of a second. A fin has an independent 20% chance.

## Bull Shark

Bull Sharks can spot players within 30 blocks. A hurt shark alerts nearby idle Bull Sharks.
They also hunt Sunfish, Manta, Anglerfish, Gulper Eel and Catfish. They remain in the world on Peaceful. The second
skin has a 45% chance at spawn and persists across reloads.

* A bite deals eight damage on Normal before armor. Touching a shark in water carries a separate
  5% chance per tick of three damage. Blocking with a sword prevents this contact hit.
* A player kill drops one tooth, three raw fish meat and two scales. Two independent rolls can
  each add two teeth. Two more rolls can add three meat and three scales. Each roll has a 70%
  chance. A separate roll gives a fin 20% of the time.

## Shark

The Shark checks the nearest player first. It starts hunting if that player is in water, has
15 health or less (7½ hearts), is in Survival or Adventure and is within 20 blocks along each axis.
A closer healthy player can prevent the Shark from noticing an injured one. Healing alone does
not end a chase. Provoking the Shark can also trigger retaliation at full health.

It bites for eight damage on Normal. Contact can deal six damage only to its current target.
It hunts Sunfish, Manta, Anglerfish, Oarfish, large Catfish and Tuna. Its three skins occur about 49%, 21%
and 30% of the time.

## Helicoprion

Helicoprion hunts players within 30 blocks, plus Sunfish, Manta, Anglerfish, Xiphactinus, Blobfish, Tuna
and large Catfish. Its bite deals 11 damage on Normal and contact can deal six. Both skins
have glowing eyes. The second skin appears 40% of the time.

## Xiphactinus

Xiphactinus hunts players within 40 blocks, plus Sunfish, Gulper Eel, Glow Fish, Blobfish, Oarfish, Tuna and Catfish
of any size. Its bite deals eight damage on Normal and contact can deal five. It has four
skins. The three successive skin rolls can override earlier rolls, as in the original.

### Shared behavior of Shark, Helicoprion and Xiphactinus

All three can follow a rowing player, alert nearby members of their own species when hit
and drop the same loot as Bull Shark on a player kill. Contact rolls separately at 5% per
tick in a non-air block. Sword blocking prevents this damage. Shark and Helicoprion remain
on Peaceful. Xiphactinus disappears. Mob Rewind supplies Blobfish and Catfish. Prey species
still awaiting a port are absent from the target lists.

## Megalodon

Megalodon hunts players within 40 blocks and retaliates alone. It also hunts Sunfish, Oarfish,
large Catfish, Anglerfish, Xiphactinus and Tuna. It can follow a nearby player rowing a boat. Try this in creative to
avoid becoming its target. Megalodon disappears on Peaceful.

* A bite reaches 2.5 blocks and deals 14 damage on Normal before armor. Contact carries a
  separate 5% chance per tick of eight damage even while blocking.
* A player kill gives nine raw fish meat. The jaw has an 80% chance and the pearl a 40% chance.
  A 70% roll adds two meat, five scales and four teeth together. Three more 70% rolls can add
  four, four and three teeth independently.
* Place the jaw on a clear patch at least three blocks wide and two high. The trophy faces you.
  Aim at the bottom center to pick it up. Its anchor displaces water in 1.7.10.

The predators use Mob Rewind's Catfish sizes in place of Thalassophobia's two Catfish species.
Prey that have yet to be ported are absent from their target lists. Megalodon keeps its 3 × 2.5
combat box at its jaws. It turns around the midpoint of the resting model, 5.18 blocks behind
the jaws. Turning and swimming share a speed limit so the jaws sweep at most 0.30 blocks per
tick under the shark's own power. Clearance checks approximate the body during turns and dives.

Watch the shark approach a ledge after a dive. If it stalls for 12 ticks trying to turn, it
pushes horizontally toward the next waypoint while gradually leveling out. Normal swimming
resumes once it lines up or after 50 ticks. If the route ends with the shark still tilted, it
continues leveling out and can ease back to make room for its jaws. On a short, level swim it
can also back up to reach a waypoint between its jaws and the middle of its body.

## Implementation notes

The original 1.7.2 release uses a 10° yaw step and a 5° pitch step. The swimmer motor normalizes forward
and vertical input together before accelerating, including the Basking Shark's 30× panic request. The
legacy knockback resistance attribute caps at 1, which gives the shark full resistance. All 13 models
and their idle and swim clips load directly from the original jar. All 13 ignore currents.

Oarfish keeps the original 2.6 × 1.2 combat hitbox. In the backport it favors room for the tail when
picking swim destinations. Behavioral checks the body, tail sweep and crest against blocks on turns
and horizontal moves. This approximates the animation. A fin can still intersect the seabed on a dive.

## Sounds

Manta uses the original jar’s nine attack, hurt and death clips. Megalodon uses the original
12 ambient, attack, hurt and death clips. Xiphactinus gets attack, hurt and death sounds from the same jar.

MCLib's Asset Director requests 13 vanilla Minecraft 1.20.1 sound events and caches 25 distinct
clips on the client. The tropical fish and salmon ambient events have no clips. Dedicated servers
send the event name and do not download the audio.

Basking Shark, Bull Shark, Shark and Helicoprion use guardian hurt and death sounds. Anglerfish
uses elder guardian sounds. Glow Fish and Gulper Eel use tropical fish sounds, Sunfish and Oarfish
use pufferfish sounds and Tuna uses salmon sounds. Bull Shark, Shark, Helicoprion and Anglerfish
use the evoker fangs attack sound on contact. Buckets use the fish capture and water emptying sounds.

The test group is `seamonstersocean`. Use the [development instructions](Home.md#development) with both
sibling dev jars to check the swimmer motor, damage response, stranding, reloads, loot, habitat and assets.
