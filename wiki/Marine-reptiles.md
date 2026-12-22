# Marine reptiles and other hunters

| Mob | Health | Armor | Attack | Spawn weight | Group | Habitat |
| --- | ---: | ---: | ---: | ---: | --- | --- |
| Alpha Reaverfish | 700 | 15 | 25 | 3 | 1 | Deep Ocean |
| Archelon | 40 | 12 | 10 | 17 | 1-4 | Ocean, Deep Ocean |
| Dead Archelon | 20 | 12 | None | 5 | 1 | Ocean, Deep Ocean |
| Baby Colossoteus | 60 | 2 | 5 | 15 | 1-2 | Ocean, Frozen Ocean |
| Basilosaurus | 150 | 8 | 12 | 11 | 1 | Ocean, Deep Ocean |
| Hesperornis | 15 | 3 | 6 | 50 | 2-7 on shore, 2-4 in water | Beach, Stone Beach, Ocean |
| Ichthyosaurus | 50 | 8 | None | 17 | 1-6 | Ocean |
| Leech | 12 | 0 | 1 | 5 | 7-20 | Swampland, River |
| Liopleurodon | 150 | 10 | 16 | 12 | 1 | Deep Ocean |
| Mosasaurus | 250 | 20 | 17 | 10 | 1-2 | Deep Ocean |
| Plesiosaur | 120 | 15 | 12 | 14 | 2-6 | Deep Ocean |

Attack is melee damage on Normal before armor. Set a spawn weight to zero to disable natural spawns.
Mother's Call and Leech Infection use potion IDs 44 and 45 by default. If those slots are taken, choose
two free IDs in the Sea Monsters config on both client and server before starting the game.

## Riding an Ichthyosaurus

Hold raw Glow Fish to lure one. Feed it, then use a saddle while it has Regeneration II (five seconds).
It keeps its name and gains a saddle texture. Right-click with an empty hand to mount. Hold forward and
look down to dive or up to surface. Back up to reverse and sneak to dismount. Bring Water Breathing.
Another raw Glow Fish heals a saddled animal for eight health and refreshes regeneration.
The saddle drops on a player kill.

## Archelon, Baby Colossoteus and Leech

Archelon hunts Jellyfish, Octus, Cnidaria and Sea Phantom. A kill by Mosasaurus, Liopleurodon, Alpha
Reaverfish, Plesiosaur or Baby Colossoteus leaves a carcass. It rises to the surface and gives nearby
divers Nausea. Shell drops use Et Futurum scutes when available and fish scales otherwise.

Baby Colossoteus is a separate hunter. Hitting one marks the attacker with Mother's Call for ten seconds.
An adult can switch targets if its nearest vulnerable player within 5,000 blocks has the mark.

A Leech can latch onto its victim after a bite or contact. The Leech disappears and the victim gets
Leech Infection, which occasionally costs health and hunger. Milk clears it. An infected host's death
releases a Leech. Catch a free Leech with a water bucket.

## Hesperornis

Hesperornis walks on shore and swims after Goldfish, Glow Fish and Leeches. It has a 1 in 20,000
chance per tick to lay an edible egg. The egg gives Saturation for a minute. Cook the meat in a furnace.

## Large predators

Alpha Reaverfish, Basilosaurus, Liopleurodon, Mosasaurus and Plesiosaur have extra body hitboxes.
Press F3+B to see them. Give the Alpha plenty of space to turn. It roars on arrival and gives nearby
Reaverfish Regeneration, Strength and Resistance for ten seconds. A kill by an entity drops an Alpha
Fang and a placeable Alpha Skull. With An Extra Touch installed, all three Alpha roars shake the
camera for 3.5 seconds. The effect fades with distance. An explicit sound shake entry for
`thalassophobia:entity.alpha_reaverfish.roar` in An Extra Touch overrides the default.

Basilosaurus hunts other sharks and large fish. The backport uses its regular swimming form. The
original's separate jumping spawn sequence is absent. Liopleurodon, Mosasaurus and Plesiosaur drop
placeable fossils on 80%, 90% and 80% of player kills respectively.

## Recovering displays

Hit the head, body, flippers or tail to recover a placed fossil. Each section damages the same display
and breaking it returns one item. The Alpha Skull and Orthoceras Cone also have hitboxes along their
full length. Press F3+B to see the cyan outlines.
