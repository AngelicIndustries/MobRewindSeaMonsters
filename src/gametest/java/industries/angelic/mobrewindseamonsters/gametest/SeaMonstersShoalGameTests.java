package industries.angelic.mobrewindseamonsters.gametest;

import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.Controls;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.common.PotionElectricShock;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlueTang;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantSiphonophore;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJapaneseSpiderCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityNarwhal;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanGiant;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySwordfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVariantFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhaleShark;
import industries.angelic.mobrewindseamonsters.common.entity.Habitat;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class SeaMonstersShoalGameTests {

    private static <E extends EntityVariantFish> E reload(TestContext t, E fish) {
        fish.setCustomNameTag("Foam");
        fish.getRNG()
            .setSeed(4096);
        fish.onSpawnWithEgg(null);
        fish.setHealth(fish.getMaxHealth() - 1);
        E fresh = Reload.of(t, fish);
        fresh.getRNG()
            .setSeed(42);
        t.check(
            fresh.getClass() == fish.getClass() && fresh.getHealth() == fish.getHealth()
                && "Foam".equals(fresh.getCustomNameTag())
                && fresh.textureName()
                    .equals(fish.textureName()),
            "reload");
        t.always(
            "foreign writes",
            () -> t.brain(fresh)
                .foreignWrites() == 0);
        return fresh;
    }

    private static void wall(TestContext t) {
        t.player("Watcher", 14, 0);
        t.fill(-13, 0, -13, 13, 9, 13, Blocks.water);
        t.fill(-1, 0, 0, 1, 9, 0, Blocks.glass);
    }

    private static EntityBlueTang target(TestContext t, int y) {
        EntityBlueTang fish = t.spawnAt(EntityBlueTang::new, 0, y, 5, false);
        t.turnOff(fish, "swim");
        return fish;
    }

    @GameTest(description = "Swordfish pursues a tang around a wall after reload")
    public static void swordfish(TestContext t) {
        wall(t);
        EntityBlueTang prey = target(t, 4);
        EntitySwordfish fish = reload(t, t.spawnAt(EntitySwordfish::new, 0, 4, -5, false));
        t.sequence()
            .waitUntil("hunts tang", () -> fish.getAttackTarget() == prey, 100)
            .waitUntil("strike", () -> fish.posZ > t.z(2) && prey.getHealth() == 0, 280)
            .succeed();
    }

    @GameTest(description = "Japanese Spider Crab walks around a submerged wall to catch a tang")
    public static void japaneseSpiderCrab(TestContext t) {
        wall(t);
        EntityBlueTang prey = target(t, 0);
        EntityJapaneseSpiderCrab crab = reload(t, t.spawn(EntityJapaneseSpiderCrab::new, 0, -5));
        t.always("stays on floor", () -> crab.posY < t.y(1));
        t.sequence()
            .waitUntil("hunts tang", () -> crab.getAttackTarget() == prey, 100)
            .waitUntil("claws", () -> crab.posZ > t.z(2) && prey.getHealth() == 0, 280)
            .succeed();
    }

    @GameTest(description = "A struck narwhal alerts its pod and charges past a wall")
    public static void narwhal(TestContext t) {
        wall(t);
        EntityBlueTang attacker = target(t, 4);
        EntityNarwhal fish = reload(t, t.spawnAt(EntityNarwhal::new, 0, 4, -6, false));
        EntityNarwhal pod = t.spawnAt(EntityNarwhal::new, 6, 4, -9, false);
        t.turnOff(fish, "swim");
        t.turnOff(pod, "swim");
        t.turnOff(pod, "melee");
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(fish.getAttackTarget() == null && pod.getAttackTarget() == null, "neutral");
                fish.attackEntityFrom(DamageSource.causeMobDamage(attacker), 2);
            })
            .waitUntil("alerts pod", () -> fish.getAttackTarget() == attacker && pod.getAttackTarget() == attacker, 30)
            .waitUntil("tusk", () -> fish.posZ > t.z(1) && attacker.getHealth() == 0, 330)
            .succeed();
    }

    private static void pool(TestContext t) {
        t.fill(-17, 0, -17, 17, 13, 17, Blocks.water);
    }

    private static <E extends EntityOceanGiant> void panic(TestContext t, Function<World, E> factory) {
        pool(t);
        E fish = reload(t, t.spawnAt(factory, 0, 5, 0, false));
        t.turnOff(fish, "swim");
        EntityPlayer player = t.player("Diver", 0, -8)
            .entity();
        if (fish instanceof EntityWhaleShark) t.check("whale_shark2".equals(fish.textureName()), "second skin");
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                Entity[] parts = fish.getParts();
                Entity end = parts[parts.length - 1];
                t.check(end.getDistanceSqToEntity(fish) > 9 && end.canBeCollidedWith(), "extended body");
                float health = fish.getHealth();
                t.check(
                    end.attackEntityFrom(DamageSource.causePlayerDamage(player), 2) && fish.getHealth() < health,
                    "damage via rear section");
            })
            .waitUntil("panic", () -> "panic".equals(t.activity(fish)), 30)
            .waitUntil("flees", () -> fish.getDistanceSq(t.x(0), t.y(5), t.z(0)) > 1, 90)
            .then(() -> t.check(fish.getAttackTarget() == null, "passive"))
            .succeed();
    }

    @GameTest(description = "Whale shark keeps its second skin and flees a hit on the tail")
    public static void whaleShark(TestContext t) {
        panic(t, EntityWhaleShark::new);
    }

    @GameTest(description = "Giant siphonophore flees a blow to the lower coil after reload")
    public static void giantSiphonophore(TestContext t) {
        panic(t, EntityGiantSiphonophore::new);
    }

    private static void route(TestContext t, Function<World, ? extends EntityOceanGiant> factory) {
        pool(t);
        t.player("Watcher", 18, 0);
        t.fill(-1, 0, 0, 1, 13, 0, Blocks.glass);
        EntityOceanGiant fish = t.spawnAt(factory, 0, 5, -8, false);
        t.turnOff(fish, "swim");
        t.always(
            "foreign writes",
            () -> t.brain(fish)
                .foreignWrites() == 0);
        t.sequence()
            .waitTicks(2)
            .then(
                () -> t.check(
                    Controls.of(fish)
                        .navigation()
                        .moveTo(t.x(0), t.y(5), t.z(9), 30),
                    "route"))
            .waitUntil("turns past wall", () -> Math.abs(fish.posX - t.x(0)) > 2)
            .waitUntil("clears wall", () -> fish.posZ > t.z(5))
            .succeed();
    }

    @GameTest(timeout = 450, description = "Whale shark swims around a full height barrier")
    public static void whaleSharkWall(TestContext t) {
        route(t, EntityWhaleShark::new);
    }

    @GameTest(timeout = 1400, description = "Siphonophore swims around a full height barrier")
    public static void siphonophoreWall(TestContext t) {
        route(t, EntityGiantSiphonophore::new);
    }

    @GameTest(description = "Siphonophore coils up at a wall and extends again")
    public static void coil(TestContext t) {
        pool(t);
        EntityGiantSiphonophore fish = t.spawnAt(EntityGiantSiphonophore::new, 0, 5, 0, false);
        t.turnOff(fish, "swim");
        Entity loop = fish.getParts()[2];
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                t.check(loop.canBeCollidedWith(), "open");
                t.setBlock(-6, 8, -3, Blocks.stone);
            })
            .waitTicks(2)
            .then(() -> {
                t.check(!loop.canBeCollidedWith(), "coil in wall");
                t.setBlock(-6, 8, -3, Blocks.water);
            })
            .waitTicks(8)
            .then(() -> t.check(loop.canBeCollidedWith(), "stayed closed"))
            .succeed();
    }

    @GameTest(description = "Siphonophore shocks bare hands and contact without refreshing the effect")
    public static void shock(TestContext t) {
        pool(t);
        EntityGiantSiphonophore fish = t.spawnAt(EntityGiantSiphonophore::new, 0, 5, 0, false);
        EntityPlayer diver = t.player("Diver", 0, -10)
            .entity();
        DamageSource hit = DamageSource.causePlayerDamage(diver);
        PotionElectricShock shock = PotionElectricShock.instance;
        diver.inventory.mainInventory[diver.inventory.currentItem] = new ItemStack(Items.stick);
        fish.attackEntityFrom(hit, 1);
        t.check(!diver.isPotionActive(shock), "armed");
        diver.inventory.mainInventory[diver.inventory.currentItem] = null;
        fish.attackEntityFrom(hit, 2);
        t.check(
            diver.isPotionActive(shock) && diver.getActivePotionEffect(shock)
                .getDuration() == 100
                && diver.getActivePotionEffect(shock)
                    .getAmplifier() == 0,
            "bare hand");
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                for (int i = 0; i < 200; i++) fish.onCollideWithPlayer(diver);
                t.check(
                    diver.getActivePotionEffect(shock)
                        .getDuration() < 100,
                    "refreshed");
                diver.removePotionEffect(shock.id);
                for (int i = 0; i < 200; i++) fish.onCollideWithPlayer(diver);
                t.check(diver.isPotionActive(shock), "touch");
            })
            .succeed();
    }

    @GameTest(description = "Swordfish can cut passersby but narwhals and spider crabs only strike their attacker")
    public static void contact(TestContext t) {
        pool(t);
        contact(
            t,
            new EntitySwordfish(t.world()),
            t.player("Bill", 10, 1)
                .entity(),
            3,
            false);
        contact(
            t,
            new EntityNarwhal(t.world()),
            t.player("Tusk", 10, 5)
                .entity(),
            4,
            true);
        contact(
            t,
            new EntityJapaneseSpiderCrab(t.world()),
            t.player("Claw", 10, 9)
                .entity(),
            2,
            true);
        t.sequence()
            .succeed();
    }

    private static void contact(TestContext t, EntityVariantFish fish, EntityPlayer diver, int damage,
        boolean targeted) {
        fish.setPosition(t.x(0), t.y(2), t.z(0));
        fish.getRNG()
            .setSeed(42);
        if (targeted) {
            for (int i = 0; i < 200; i++) fish.onCollideWithPlayer(diver);
            t.check(diver.getHealth() == 20, "passerby");
            fish.setAttackTarget(diver);
        }
        for (int i = 0; i < 200 && diver.getHealth() == 20; i++) fish.onCollideWithPlayer(diver);
        t.check(diver.getHealth() == 20 - damage, "contact " + fish.textureName());
    }

    @GameTest(description = "The tusk and tail reach obstacles outside the main boxes")
    public static void sections(TestContext t) {
        pool(t);
        EntityNarwhal narwhal = t.spawnAt(EntityNarwhal::new, 0, 4, 0, false);
        EntityWhaleShark shark = t.spawnAt(EntityWhaleShark::new, 7, 4, 0, false);
        t.setBlock(0, 4, 2, Blocks.glass);
        t.setBlock(7, 5, -8, Blocks.glass);
        t.check(
            !EntityNarwhal.BEHAVIOR.clearance()
                .fitsAt(
                    narwhal,
                    EntityNarwhal.BEHAVIOR.clearance()
                        .pose(narwhal)),
            "tusk");
        t.check(
            !EntityWhaleShark.BEHAVIOR.clearance()
                .fitsAt(
                    shark,
                    EntityWhaleShark.BEHAVIOR.clearance()
                        .pose(shark)),
            "tail");
        t.setBlock(0, 4, 2, Blocks.water);
        t.setBlock(7, 5, -8, Blocks.water);
        t.check(
            EntityNarwhal.BEHAVIOR.clearance()
                .fitsAt(
                    narwhal,
                    EntityNarwhal.BEHAVIOR.clearance()
                        .pose(narwhal)),
            "tusk clear");
        t.check(
            EntityWhaleShark.BEHAVIOR.clearance()
                .fitsAt(
                    shark,
                    EntityWhaleShark.BEHAVIOR.clearance()
                        .pose(shark)),
            "tail clear");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Familiar and high seas require 33 dark water blocks and put crabs on the bed")
    public static void depths(TestContext t) {
        net.minecraft.world.GameRules rules = t.world()
            .getGameRules();
        boolean spawn = rules.getGameRuleBooleanValue("doMobSpawning");
        t.onEnd(() -> rules.setOrCreateGameRule("doMobSpawning", Boolean.toString(spawn)));
        rules.setOrCreateGameRule("doMobSpawning", "true");
        for (int surface : new int[] { 63, 190 }) {
            int top = surface - (int) t.y(0);
            t.fill(-6, top - 41, -6, 6, top - 41, 6, Blocks.stone);
            t.fill(-6, top - 40, -6, 6, top - 1, 6, Blocks.water);
            t.onEnd(() -> t.fill(-6, top - 41, -6, 6, top - 1, 6, Blocks.air));
            EntityGiantSiphonophore fish = new EntityGiantSiphonophore(t.world());
            for (int depth : new int[] { 32, 33, 37 }) {
                fish.setPosition(t.x(0), surface - depth, t.z(0));
                t.check(fish.getCanSpawnHere() == (depth >= 33), "depth " + depth + " at " + surface);
            }
            EntityJapaneseSpiderCrab crab = new EntityJapaneseSpiderCrab(t.world());
            crab.setPosition(t.x(0), surface - 5, t.z(0));
            t.check(crab.getCanSpawnHere() && crab.posY == surface - 40, "crab seabed " + surface);
            rules.setOrCreateGameRule("doMobSpawning", "false");
            t.check(!fish.getCanSpawnHere(), "spawning disabled");
            rules.setOrCreateGameRule("doMobSpawning", "true");
            t.setBlock(0, top - 38, 0, Blocks.glowstone);
            t.check(!fish.getCanSpawnHere(), "bright");
            t.setBlock(0, top - 38, 0, Blocks.water);
            t.check(fish.getCanSpawnHere(), "light cleared");
            t.setBlock(0, top - 21, 0, Blocks.air);
            t.check(!fish.getCanSpawnHere(), "interrupted water");
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Original names, spawn groups, attributes, models and animations")
    public static void species(TestContext t) {
        t.check(
            Habitat.FROZEN.includes(BiomeGenBase.frozenOcean) && !Habitat.FROZEN.includes(BiomeGenBase.ocean)
                && !Habitat.OPEN.includes(BiomeGenBase.frozenOcean),
            "temperature");
        species(
            t,
            new EntitySwordfish(t.world()),
            "swordfish",
            BiomeGenBase.ocean,
            17,
            3,
            8,
            1.2,
            1,
            20,
            3,
            6,
            "swim",
            "attack");
        species(
            t,
            new EntityNarwhal(t.world()),
            "narwhal",
            BiomeGenBase.frozenOcean,
            16,
            2,
            7,
            1,
            1.1,
            30,
            3,
            6,
            "swim",
            "attack");
        species(
            t,
            new EntityWhaleShark(t.world()),
            "whale_shark",
            BiomeGenBase.deepOcean,
            14,
            1,
            4,
            2.2,
            1.6,
            70,
            5,
            0,
            "swim");
        species(
            t,
            new EntityGiantSiphonophore(t.world()),
            "giant_siphonophore",
            BiomeGenBase.deepOcean,
            12,
            1,
            1,
            6.5,
            2.86,
            60,
            0,
            0,
            "swim");
        species(
            t,
            new EntityJapaneseSpiderCrab(t.world()),
            "japanese_spider_crab",
            BiomeGenBase.deepOcean,
            25,
            3,
            5,
            .96,
            .96,
            15,
            8,
            3,
            "walk",
            "aggressive",
            "attack");
        t.sequence()
            .succeed();
    }

    private static void species(TestContext t, EntityVariantFish fish, String id, BiomeGenBase biome, int weight,
        int min, int max, double width, double height, int health, int armor, int damage, String... clips) {
        t.check(("mobrewindseamonsters." + id).equals(EntityList.getEntityString(fish)), id + " registration");
        t.check(GameRegistry.findItem(MobRewindSeaMonsters.MODID, "spawn_egg_" + id) != null, id + " egg");
        boolean found = false;
        for (Object entry : biome.getSpawnableList(EnumCreatureType.waterCreature)) {
            BiomeGenBase.SpawnListEntry spawn = (BiomeGenBase.SpawnListEntry) entry;
            if (spawn.entityClass == fish.getClass())
                found = spawn.itemWeight == weight && spawn.minGroupCount == min && spawn.maxGroupCount == max;
        }
        t.check(found && fish.getMaxSpawnedInChunk() == max, id + " group");
        t.check(
            Math.abs(fish.width - width) < .001 && Math.abs(fish.height - height) < .001
                && fish.getHealth() == health
                && fish.getTotalArmorValue() == armor
                && fish.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                    .getBaseValue() == damage,
            id + " stats");
        ModelOceanFish model = new ModelOceanFish(id);
        t.check(
            model.getBakedModel(fish) != null && model.getBakedAnimation(fish, "animation." + id + ".idle") != null
                && model.getTextureResource(fish)
                    .getResourcePath()
                    .equals("textures/entities/" + id + ".png"),
            id + " model");
        for (String clip : clips)
            t.check(model.getBakedAnimation(fish, "animation." + id + "." + clip) != null, id + " " + clip);
    }

    @GameTest(description = "Player catches stay within the original loot tables")
    public static void catches(TestContext t) {
        EntityPlayer diver = t.player("Fisher", 10, 10)
            .entity();
        int dust = 0, toxin = 0;
        for (int i = 0; i < 24; i++) {
            EntitySwordfish sword = kill(t, diver, EntitySwordfish::new, i);
            int scales = count(sword, SeaMonstersItems.FISH_SCALE);
            t.check(
                between(sword, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1, 3) && (scales == 0 || scales == 2)
                    && count(sword, SeaMonstersItems.FIN) <= 2,
                "swordfish");
            EntityWhaleShark shark = kill(t, diver, EntityWhaleShark::new, i);
            int meat = count(shark, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
            scales = count(shark, SeaMonstersItems.FISH_SCALE);
            t.check(
                (meat == 3 || meat == 6) && (scales == 2 || scales == 5)
                    && count(shark, SeaMonstersItems.FIN) <= 1
                    && count(shark, SeaMonstersItems.TOOTH) == 0,
                "whale shark");
            EntityNarwhal narwhal = kill(t, diver, EntityNarwhal::new, i);
            t.check(
                between(narwhal, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1, 7)
                    && count(narwhal, SeaMonstersItems.FISH_SCALE) <= 3
                    && count(narwhal, Items.dye) <= 2,
                "narwhal");
            EntityGiantSiphonophore colony = kill(t, diver, EntityGiantSiphonophore::new, i);
            dust += count(colony, Items.glowstone_dust);
            toxin += count(colony, SeaMonstersItems.NATURAL_TOXIN);
            t.check(
                count(colony, Items.glowstone_dust) <= 4 && count(colony, SeaMonstersItems.NATURAL_TOXIN) <= 6,
                "colony");
            t.check(count(kill(t, diver, EntityJapaneseSpiderCrab::new, i), SeaMonstersItems.RAW_CRAB) == 1, "crab");
        }
        t.check(dust > 0 && toxin > 0, "missing siphonophore loot");
        t.sequence()
            .succeed();
    }

    private static <E extends EntityVariantFish> E kill(TestContext t, EntityPlayer diver, Function<World, E> factory,
        int seed) {
        E fish = factory.apply(t.world());
        fish.setPosition(t.x(0), t.y(1), t.z(0));
        fish.getRNG()
            .setSeed(seed * 7919L);
        fish.captureDrops = true;
        fish.attackEntityFrom(DamageSource.causePlayerDamage(diver), 200);
        return fish;
    }

    private static int count(EntityVariantFish fish, Item item) {
        int total = 0;
        for (EntityItem drop : fish.capturedDrops) if (drop.getEntityItem()
            .getItem() == item) total += drop.getEntityItem().stackSize;
        return total;
    }

    private static boolean between(EntityVariantFish fish, Item item, int min, int max) {
        int n = count(fish, item);
        return n >= min && n <= max;
    }
}
