# Seafloor species

These ten species use the [same original jar](Home.md#how-the-assets-get-here) as the other swimmers.
Crabs, Sea Pickle, Sea Sludge and Megastar walk over solid ground underwater. They sink when
released above the seabed. Sea Urchin, Giant Clam and Bathotrap settle in place. Maka Maka changes
form during combat.

| Species | Health | Armor | Weight | Group | Habitat in 1.7.10 |
| --- | ---: | ---: | ---: | --- | --- |
| Crab | 10 | 7 | 20 | 3-5 | Ocean, Deep Ocean, River, Beach and Stone Beach |
| Yeti Crab | 20 | 8 | 25 | 3-5 | Frozen Ocean and Deep Ocean |
| Sea Pickle | 10 | 7 | 25 | 3-5 | Ocean and Deep Ocean |
| Sea Sludge | 10 | 2 | 25 | 1-3 | All oceans |
| Sea Urchin | 10 | 10 | 25 | 1-6 | All oceans |
| Japanese Spider Crab | 15 | 8 | 25 | 3-5 | Deep Ocean floor |
| Giant Clam | 40 | 10 | 18 | 1-3 | Ocean and Deep Ocean |
| Megastar | 30 | 10 | 25 | 1-8 | All oceans |
| Bathotrap | 20 | 5 | 20 | 1-4 | All oceans |
| Maka Maka, buried | 20 | 5 | 25 | 1-3 | Ocean and Deep Ocean |
| Maka Maka, swimming | 40 | 5 | 8 | 5-12 | Ocean |

Set the corresponding spawn weight to zero and restart to disable a natural spawn. Crab has an
additional dark beach spawn with weight 50 and groups of 2-4, controlled by `shoreCrabSpawnWeight`.
Maka Maka has separate `makaMakaSpawnWeight` and `makaMakaSwimSpawnWeight` options. The raised
form only appears when something disturbs the buried one. The table maps modern temperature
variants to the available 1.7.10 ocean biomes.

## What to try

Use a water bucket on any of the first five species. Release it against a submerged block.
The bucket rules match [Glow Fish](Open-water-swimmers.md#deep-ocean-fish). Block with a sword
to prevent a contact roll. Melee attacks are separate. Damage below is in health points on Normal.

* **Crab and Yeti Crab** hunt Sea Sludge, Glow Fish, Goldfish and Sea Pickle. Crab also hunts
  Octus. Yeti Crab attacks buried and raised Maka Maka. They retaliate when hit. A crab only
  pinches a player it is targeting. Both drop one Raw Crab on a player kill. Smelt it to
  double its food value from two to four.
* **Japanese Spider Crab** spawns on the seabed. It hunts Sea Sludge, Glow Fish, Goldfish, Blue Tang,
  both clownfish, Octus and Sea Pickle. A claw strike deals three damage. A player who hits it can
  also take two damage on contact. It drops one Raw Crab on a player kill. The weight setting is
  `japaneseSpiderCrabSpawnWeight`.
* **Sea Pickle** has seven skins and wanders without attacking. Player kills can drop string
  and slimeballs. The extra sea pickle block drop needs an Et Futurum sea pickle.
* **Sea Sludge** has five skins. It flees Megastar and panics when hurt. Stranding it for
  more than ten seconds starts wither damage. Each feeding drops one slimeball and costs
  one plant in Survival. Use seagrass on modern. On 1.7.10 it eats the following plants.
  * Vanilla lily pads and `etfuturum:seagrass` if registered.
  * Biomic seagrass (including tall, turtle, manatee, fern, sickle and matted varieties),
    flowering lily pads and giant lily pads.
  * Plant Mega Pack common eelgrass, river eelgrass, dwarf hair grass, mondo grass and
    water lilies of any color.
* **Sea Urchin** has a 5% chance each tick of unblocked contact to sting for four damage.
* **Giant Clam** has ten skins. Right-click it to release bubbles and one pearl. The chance
  of a black pearl is 10%. Each clam has a ten-minute cooldown that survives saving and reloading.
* **Megastar** has six skins and hunts players, Crab, Yeti Crab, Sea Sludge and Sea Pickle.
  Its melee attack deals eight damage. Contact can deal five more.
* **Bathotrap** draws in submerged Survival players from up to 12 blocks away. It can also
  draw in nearby Crab, Octus, Glow Fish, Goldfish, Panderodus, Eurypterid and Cookie Cutter Shark.
  Compare a Sea Pickle, which it ignores. Its bite deals five damage. In legacy each diver
  receives a separate pull that respects walls. The original uses teleport commands.
* **Maka Maka** starts buried when spawned with an egg. A hit makes it emerge at 20 health.
  It can reach 2.5 blocks. A kill sends it underground again. Defeat the raised form to release
  a 40-health swimmer. Both exposed forms bite for seven and can deal five on contact.
  Legacy carries the name tag across form changes.

Bathotrap and all three crabs use their original prey lists. The walkers use Behavioral's sinking
ground navigation. The `seamonstersocean` game tests cover ledges, hunting, bucket releases,
pearl cooldowns, form changes and the swimmer's turning pivot.
