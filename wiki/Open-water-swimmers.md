# Open-water swimmers

Eight species are passive. Basking Shark, Sunfish and Oarfish can flee when hit. A random swim takes
priority over a panic dash, so a fish may finish its turn or start another swim. Tuna only cruises.
A hit can still knock it back. Glow Fish and Goldfish can interrupt a swim to flee. Twenty-three predators hunt
players. Gulper Eel retaliates if attacked. Alligator Gar hunts fish and ignores players. All 33 swimmers use their idle
pose at rest. Swimming starts when they travel through the water, including straight dives.
Colossoteus also settles into its idle pose while it bobs in place.

When you use a spawn egg at the surface, a swimmer with water beneath it dips until its body
fits underwater. This works while you stand beside it. In shallow water, the seabed or a reef
behind a long fish can still block its descent.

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
| Goldfish | 3 | 0 | Taiga, Mega Taiga, Birch Forest and their hills | 5 | 5-10 | `goldfishSpawnWeight` |
| Octus | 8 | 0 | Ocean and Deep Ocean at night in the Overworld | 10 | 3-6 | `octusSpawnWeight` |
| Anomalocaris | 20 | 2 | Deep Ocean | 15 | 1-3 | `anomalocarisSpawnWeight` |
| Panderodus | 15 | 0 | Ocean, Deep Ocean and Swampland | 18 | 5-12 | `panderodusSpawnWeight` |
| Vertebrat | 12 | 0 | Ocean, Deep Ocean and Frozen Ocean | 20 | 5-12 | `vertebratSpawnWeight` |
| Cookie Cutter Shark | 20 | 0 | Deep Ocean | 16 | 1-3 | `cookieCutterSharkSpawnWeight` |
| Megapiranha | 15 | 2 | Ocean, River, Swampland, Jungle, Jungle Edge, Mega Taiga and their hills | 30 | 6-20 | `megapiranhaSpawnWeight` |
| Puffer | 30 | 2 | Ocean | 15 | 1-4 | `pufferSpawnWeight` |
| Sea Horse | 5 | 0 | Ocean | 15 | 4-20 | `seaHorseSpawnWeight` |
| Alligator Gar | 15 | 0 | River, Swampland, Taiga, Mega Taiga and their hills | 30 | 1-4 | `alligatorGarSpawnWeight` |
| Jellyfish | 10 | 0 | Overworld oceans and deep, dark cave pools | 40 | 13-30 | `jellyfishSpawnWeight` |
| Sea Snake | 20 | 2 | Ocean, Beach and River | 12 | 2-6 | `seaSnakeSpawnWeight` |
| Eurypterid | 15 | 3 | Deep Ocean and Frozen Ocean | 22 | 6-10 | `eurypteridSpawnWeight` |
| Ammonite | 20 | 10 | Deep Ocean | 15 | 2-6 | `ammonitaSpawnWeight` |
| Orthoceras | 30 | 20 | Deep Ocean | 14 | 1-3 | `orthocerasSpawnWeight` |
| Reaverfish | 40 | 5 | Ocean, Deep Ocean and Frozen Ocean | 16 | 1-4 | `reaverfishSpawnWeight` |
| Zapfin | 15 | 2 | Ocean and Deep Ocean | 15 | 2-5 | `zapfinSpawnWeight` |
| Cnidaria | 18 | 0 | Ocean, Deep Ocean and Frozen Ocean | 27 | 6-10 | `cnidariaSpawnWeight` |
| Sea Phantom | 30 | 0 | Deep Ocean at night | 18 | 2-5 | `seaPhantomSpawnWeight` |
| Electrophorus | 30 | 2 | Deep Ocean | 14 | 4-6 | `electrophorusSpawnWeight` |

The original uses warm and cold ocean variants that 1.7.10 lacks. The table lists spawn rules.
The water creature cap and vanilla cluster limit can reduce group sizes, particularly for Glow Fish, Tuna, Manta and Bull Shark.
Glow Fish shares the water creature cap because 1.7.10 has no separate ambient water category.
Each fish needs two water blocks vertically. Set its weight to zero in
`config/mobrewindseamonsters/mobrewindseamonsters.cfg` and restart to disable natural spawns.
Spawn eggs still work with natural spawning off. All 33 need the Thalassophobia jar described
in the [setup notes](Home.md).

## What to try

* Watch a fish dive, turn and come to rest. Its body should tilt with the dive. A single hit should never
  cause a lasting shake. Passive fish should never retaliate.
* Spawn a spare fish on dry ground, except Sea Snake and Eurypterid. After about ten seconds it starts taking wither damage. Put it back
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
* **Anglerfish** has a glowing lure and hunts players within 30 blocks, Glow Fish and Goldfish.
  A bite deals six damage before armor on Normal. Contact can deal four damage separately.
  It disappears on Peaceful. A player kill gives one raw fish meat, a 70% chance of a second,
  a 10% chance of a shell and a 5% chance of a black pearl. With Et Futurum's prismarine
  crystals available, there is also a 70% chance of one crystal.
* **Gulper Eel** has glowing eyes and a luminous tail tip. It hunts Glow Fish, Goldfish and Octus within 40 blocks.
  It retaliates alone when hit. Its bite deals three damage before armor on Normal and contact
  can deal two only to its target. A player kill gives one raw fish meat with independent 60%
  and 50% chances of a scale and bone meal respectively. It stays on Peaceful.

Both predators roll for contact damage at 5% per tick in a non-air block. Sword blocking
prevents the contact hit.

### Optional moving lights

With Supernova and Angelica dynamic lights enabled, Glow Fish and Anglerfish cast level 10 light.
In Supernova RGB mode, Glow Fish casts warm yellow light (10, 9, 2) and Anglerfish casts
blue-white light (7, 9, 10). RGB mode needs ChunkAPI. Scalar mode gives both the same color.
Turn off night vision and watch them pass a pale wall. The light follows the fish and disappears
when it dies or leaves. Angelica's entity settings can disable either source. The effect is
client-side and leaves spawning alone. The spots and lure stay luminous without these mods.

## Electric swimmers

All four hunt players and disappear on Peaceful. A normal attack and a shock are separate rolls.
Every tick of contact in water gives an unguarded Survival player a 5% chance of a shock.
Block with a sword before contact to prevent it. Milk clears an active shock. The fish themselves
are immune. Damage values below are health points on Normal before armor.

| Species | Melee | Contact | Electric Shock | What to look for |
| --- | ---: | ---: | --- | --- |
| Zapfin | 3 | 2 | I, 3 seconds | Four skins, glowing spines and a water bucket capture. Try a Panderodus or Sea Snake as prey. |
| Cnidaria | 4 | 2 | I, 3 seconds | Three skins. Compare the tentacles and hostile behavior with Jellyfish. |
| Sea Phantom | 5 | 3 | II, 5 seconds | Hunts Zapfin, Glow Fish and Octus. An attack has no separate animation. |
| Electrophorus | 5 | 3 | II, 5 seconds | Six skins, glowing markings and sparks that run along the body even when idle. |

Electric Shock shakes the view and has a 10% chance per tick to attempt another one or two points of
damage depending on strength. Normal damage immunity frames still apply. The default potion ID is 43.
If another mod uses that slot, set `electricShockPotionId` to the same free ID on the client and server
and restart both.

Zapfin and Electrophorus can drop Ionic Scales. Cnidaria and Sea Phantom drop slimeballs and can drop
Natural Toxin, as can Electrophorus. **Eating Natural Toxin is lethal in Survival and Adventure**, even at
full hunger. The item carries the original warning.

## Coastal and deep-water species

The first five take water buckets. All except Sea Horse and Alligator Gar disappear on Peaceful.
Bite damage assumes Normal difficulty before armor. Contact rolls separately at 5% per tick in
water for an unblocked survival player. Use a sword to block in 1.7.10.

| Species | Bite | Contact | What to try |
| --- | ---: | ---: | --- |
| Sea Horse | - | - | Look for five skins. A hit can cause a panic swim. It has no player-kill drop. |
| Alligator Gar | 4 | - | Try Glow Fish and Goldfish. All four variants ignore players, even when hit. |
| Jellyfish | - | - | Look for six colors. It drifts without stinging. Craft jelly with a loaf to make Jellyfish Jelly Bread. |
| Sea Snake | 5 | 3 | Contact inflicts Poison I for ten seconds. It hunts Octus, Megapiranha and Panderodus. |
| Eurypterid | 5 | 4 | Contact inflicts Poison I for two seconds. Try Sea Snake as prey. |
| Ammonite | 5 | 3 | A hit makes it flee. On 40% of contact hits the original blinds the Ammonite itself for five seconds and sprays ink in front of the player. Look for six skins. |
| Orthoceras | 7 | 4 | It hunts Eurypterid and Anomalocaris. On a player kill there is an 80% chance of a placeable cone. Sneak and right-click to rotate it 45 degrees. Break it to get it back. |
| Reaverfish | 6 | 5 | It follows rowing players and hunts Tuna and Puffer. The purple variant appears 40% of the time. |

Sea Snake and Eurypterid can survive on land. Jellyfish can also spawn outside oceans in
unlit, covered water at least 34 blocks below the local surface by default.
Set `jellyfishMinimumDepth` in the `mobs` section to adjust that cover. The built-in rule
still needs the Overworld, a roof and complete darkness outside Ocean, Deep Ocean and Frozen Ocean.
Ammonite uses the original ID `ammonita`. The backport uses
small clouds of vanilla smoke for squid ink. Orthoceras keeps its tentacles forward through
the idle and swim transitions.

## Goldfish and small predators

Goldfish is passive. The other seven hunt survival players and disappear on Peaceful.
Bites below assume Normal difficulty without armor. A separate contact roll has a 5% chance
per tick while touching a player in water. Sword blocking prevents the contact effect.
All except Anomalocaris and Puffer use the same bucket rules as Glow Fish.

| Species | Bite | Contact | What to try |
| --- | ---: | ---: | --- |
| Goldfish | - | - | Hit one gently to trigger flight. A player kill gives a raw Goldfish and sometimes bone meal. Cook it in a furnace. |
| Octus | 2 | - | Let it approach, then hit it. Panic takes priority over pursuit. With Et Futurum, a player kill has a 70% chance of a prismarine crystal. |
| Anomalocaris | 6 | 3 | Offer a Goldfish or Octus and watch the lunge. It shares Vertebrat's meat, tooth, bone, bone meal and scale rolls. |
| Panderodus | 3 | 2 | It hunts Goldfish without a separate bite animation. Look for four skin variants and up to two edible eyes on a player kill. |
| Vertebrat | 3 | 2 | Watch for brown, blue and orange variants. It hunts small Catfish, Octus and Frilled Shark. |
| Cookie Cutter Shark | 8 | 4 | Try Sunfish, Tuna and Puffer. The last can fight back. A player kill yields three meat, two scales and one to seven teeth in odd counts. |
| Megapiranha | 4 | 2 | Compare three skins and glowing markings. It hunts Gulper Eel and Anomalocaris as well as smaller fish. |
| Puffer | 5 | 3 | Contact applies Poison II for ten seconds. The fish switches to its inflated skin for five seconds after the last sting, even across a reload. |

Fractional armor below one point rounds down in 1.7.10. When Mob Rewind is installed, its two smaller Catfish
sizes stand in for the original regular Catfish. The largest stands in for Big Catfish.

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
They also hunt Sunfish, Manta, Anglerfish, Gulper Eel, Anomalocaris, Panderodus, Vertebrat, Megapiranha, Sea Snake, Alligator Gar and Catfish. They remain in the world on Peaceful. The second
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
It hunts Sunfish, Manta, Anglerfish, Anomalocaris, Oarfish, large Catfish and Tuna. Its three skins occur about 49%, 21%
and 30% of the time.

## Helicoprion

Helicoprion hunts players within 30 blocks, plus Sunfish, Manta, Anglerfish, Xiphactinus, Anomalocaris, Octus, Blobfish, Tuna
and large Catfish. Its bite deals 11 damage on Normal and contact can deal six. Both skins
have glowing eyes. The second skin appears 40% of the time.

## Xiphactinus

Xiphactinus hunts players within 40 blocks, plus Sunfish, Gulper Eel, Glow Fish, Megapiranha, Vertebrat, Panderodus, Cookie Cutter Shark, Octus, Puffer, Sea Snake, Alligator Gar, Blobfish, Oarfish, Tuna and Catfish
of any size. Its bite deals eight damage on Normal and contact can deal five. It has four
skins. The three successive skin rolls can override earlier rolls, as in the original.

### Shared behavior of Shark, Helicoprion and Xiphactinus

All three can follow a rowing player, alert nearby members of their own species when hit
and drop the same loot as Bull Shark on a player kill. Contact rolls separately at 5% per
tick in a non-air block. Sword blocking prevents this damage. Shark and Helicoprion remain
on Peaceful. Xiphactinus disappears. Mob Rewind optionally supplies Blobfish and Catfish. Prey species
still awaiting a port are absent from the target lists.

## Megalodon

Megalodon hunts players within 40 blocks and retaliates alone. It also hunts Sunfish, Oarfish,
large Catfish, Anglerfish, Xiphactinus, Reaverfish, Ammonite, Orthoceras, Whale and Tuna. It can follow a nearby player rowing a boat. Try this in creative to
avoid becoming its target. Megalodon disappears on Peaceful.

* A bite reaches 2.5 blocks and deals 14 damage on Normal before armor. Contact carries a
  separate 5% chance per tick of eight damage even while blocking.
* A player kill gives nine raw fish meat. The jaw has an 80% chance and the pearl a 40% chance.
  A 70% roll adds two meat, five scales and four teeth together. Three more 70% rolls can add
  four, four and three teeth independently.
* Place the jaw on a clear patch at least three blocks wide and two high. The trophy faces you.
  Aim at the bottom center to pick it up. Its anchor displaces water in 1.7.10.

With Mob Rewind installed, predators use its Catfish sizes in place of Thalassophobia's two Catfish species.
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

Thalassophobia 1.8 uses a 10-degree yaw step and a 5-degree pitch step. The swimmer motor normalizes forward
and vertical input together before accelerating, including the Basking Shark's 30× panic request. The
legacy knockback resistance attribute caps at 1, which gives the shark full resistance. All 33 models
and their idle and swim clips load directly from the original jar. All 33 ignore currents.

Oarfish keeps the original 2.6 × 1.2 combat hitbox. In the backport it favors room for the tail when
picking swim destinations. Behavioral checks the body, tail sweep and crest against blocks on turns
and horizontal moves. This approximates the animation. A fin can still intersect the seabed on a dive.

## Sounds

Manta uses the original jar’s nine attack, hurt and death clips. Megalodon uses the original
12 ambient, attack, hurt and death clips. Xiphactinus gets attack, hurt and death sounds from the same jar.
Vertebrat and Megapiranha share the original Vertebrat hurt and death sounds. Vertebrat also has
an ambient call and Megapiranha has its own attack sound. MCLib supplies Puffer's sting,
inflation and deflation sounds. Jellyfish and Eurypterid use their original hurt and death
sounds. Ammonite and Orthoceras share the original ammonite sounds.

Zapfin uses pufferfish hurt and death sounds. Cnidaria shares the Jellyfish sounds. Sea Phantom,
Electrophorus and Electric Shock use their original sounds from Thalassophobia.

MCLib's Asset Director caches the vanilla Minecraft 1.20.1 sounds on the client. The tropical fish, pufferfish and salmon ambient events have no clips. Dedicated servers
send the event name and do not download the audio.

Basking Shark, Bull Shark, Shark and Helicoprion use guardian hurt and death sounds. Anglerfish
uses elder guardian sounds. Glow Fish and Gulper Eel use tropical fish sounds, Sunfish and Oarfish
use pufferfish sounds and Tuna uses salmon sounds. Bull Shark, Shark, Helicoprion and Anglerfish
use the evoker fangs attack sound on contact. Buckets use the fish capture and water emptying sounds.

The test group is `seamonstersocean`. Use the [development instructions](Home.md#development) with both
sibling dev jars to check the swimmer motor, damage response, stranding, reloads, loot, habitat and assets.
