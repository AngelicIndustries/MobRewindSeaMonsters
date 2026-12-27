# Ocean giants

| Mob | Health | Armor | Attack | Spawn weight | Group | Habitat |
| --- | ---: | ---: | ---: | ---: | --- | --- |
| Whale | 200 | 10 | 10 | 15 | 1-2 | Ocean, Frozen Ocean, Deep Ocean |
| Leedsichthys | 300 | 10 | 12 | 10 | 1-3 | Deep Ocean |
| Riffhead | 300 | 10 | None | 11 | 2-5 | Deep Ocean |
| Tusoteuthis | 250 | 5 | 15 | 8 | 1 | Deep Ocean |
| Dunkleosteus | 120 | 25 | 18 | 10 | 1 | Deep Ocean |
| Swordfish | 20 | 3 | 6 | 17 | 3-8 | Non-cold oceans |
| Narwhal | 30 | 3 | 6 | 16 | 2-7 | Frozen Ocean |
| Whale Shark | 70 | 5 | None | 14 | 1-4 | Non-cold oceans |
| Giant Siphonophore | 60 | 0 | Shock | 12 | 1 | Deep Ocean |

Attack damage is on Normal before armor. Each species has a spawn weight in the mobs config.
Set its weight to zero and restart to disable natural spawns. Tusoteuthis and Dunkleosteus
disappear on Peaceful. The long swimmers turn around the midpoint of the resting model and
check the space behind their heads before turning. Their fins and flexible tips can cross a wall.

Press F3+B to see the cyan hitboxes along Whale, Leedsichthys, Dunkleosteus and the mantle
of Tusoteuthis. You can hit these sections with a weapon or an arrow and use a name tag on
them. The boxes follow turns and dives. They approximate the tail swing and leave out the
side fins and individual squid arms.

## Whale and Leedsichthys

Both leave divers alone until provoked. Their bites reach four blocks. Only their target can
take the separate eight damage on contact, with a 5% chance per tick. Blocking stops the
Whale contact roll. Both drop 9, 15 or 21 raw fish meat and 5, 10 or 15 scales on a player kill.
Megalodon and Tusoteuthis hunt Whale.

Right-click the head or body of a Leedsichthys with an empty hand to take 20 raw fish meat. It loses 50 health
one tick later and turns on the harvester after another second. Each fish has its own 60-second
cooldown, saved across reloads. The meat goes to the player who clicked. In the original it goes
to the nearest player. Smelt each piece for one cooked fish meat and one experience point.
Leedsichthys has two skins.

## Riffhead

The reef has a solid back. Try standing on it as it swims. A player kill yields 13 to 37 raw fish
meat and seven scales. With Biomic installed, the reef can also drop live coral and seagrass.
Plant Mega Pack supplies coral fragments and common eelgrass as alternatives. Et Futurum
supplies tuff when available.

## Tusoteuthis

It hunts players, adult Colossoteus, Sunfish, several sharks, Oarfish, Xiphactinus, Ammonite,
Orthoceras, Anglerfish and Whale. It can follow a moving boat. Its strike reaches four blocks.
Unblocked contact has a 5% chance per tick to deal ten damage.

A hit from a non-creative attacker has a 20% chance to release ink. With a player in the
16-block cube around it, the ink blinds survival players within ten blocks for 15 seconds.
Drink milk to clear the effect. The legacy client uses fewer particles and the vanilla
depth particles in place of squid ink. There are three skins. Player kills yield raw fish meat
and can also drop ink sacs and black pearls.

## Dunkleosteus

It hunts players, Ammonite, Orthoceras, Eurypterid, Sunfish and Oarfish. Hurting one can
alert others. Its bite reaches 2.5 blocks. Unblocked contact has a 5% chance per tick to
deal 12 damage. The long swimmers use the modern armor formula with zero toughness.
Otherwise 25 armor would stop all ordinary weapon damage in 1.7.10.

A player kill drops meat, scales and teeth, with chances for iron, shells, pearls and an 80%
chance of a skull. Place the skull facing any of six directions and use a pickaxe to recover it.
The block displaces water in 1.7.10.

## Swordfish and Narwhal

Swordfish hunt both clownfish, Blue Tang, Goldfish and Glow Fish. A passing Swordfish can cut
a diver for three damage even when chasing another fish. It drops one to three raw fish meat,
zero or two scales and up to two fins on a player kill. Its setting is `swordfishSpawnWeight`.

Narwhals leave divers alone until attacked. A hit alerts the pod. The tusk reaches three blocks
and a Narwhal can deal four extra damage on contact with its target. Player kills yield one to
seven raw fish meat, up to three scales and up to two bone meal. Use `narwhalSpawnWeight`.

Both contact attacks have a 5% chance per tick and can be blocked. The tusk, trunk and flukes
of a Narwhal have separate hitboxes. Use F3+B to see them.

## Whale Shark and Giant Siphonophore

Both flee when hit. You can strike the Whale Shark along its body and tail. Three in ten have
the second skin. They drop three or six raw fish meat, two or five scales and occasionally
a fin on a player kill. Use `whaleSharkSpawnWeight`.

Look for a glowing Giant Siphonophore at least 33 blocks below the water surface at light
level seven or lower. It draws its loops in near obstacles. An empty-handed hit causes five
seconds of Electric Shock. Unblocked contact has a 5% chance per tick to do the same. More hits
do not extend the shock. A player kill can yield up to four glowstone dust and six Natural Toxin.
Use `giantSiphonophoreSpawnWeight`.
