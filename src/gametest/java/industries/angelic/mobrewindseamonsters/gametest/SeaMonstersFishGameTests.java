package industries.angelic.mobrewindseamonsters.gametest;

import java.util.function.Function;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.RawAnimation;
import com.geckolib.loading.math.MolangContext;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArapaima;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBarracuda;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlackClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlueTang;
import industries.angelic.mobrewindseamonsters.common.entity.EntityClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCoelacanth;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLionfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMorayEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanPredator;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVariantFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityViperfish;
import industries.angelic.mobrewindseamonsters.common.entity.Habitat;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class SeaMonstersFishGameTests {

    private static void tank(TestContext t) {
        t.fill(-12, 0, -12, 12, 8, 12, Blocks.water);
    }

    @GameTest(description = "Clownfish panics in a group and survives reload and capture")
    public static void clownfish(TestContext t) {
        panic(t, EntityClownfish::new, SeaMonstersItems.CLOWNFISH_BUCKET);
    }

    @GameTest(description = "Black clownfish panics in a group and survives reload and capture")
    public static void blackClownfish(TestContext t) {
        panic(t, EntityBlackClownfish::new, SeaMonstersItems.BLACK_CLOWNFISH_BUCKET);
    }

    @GameTest(description = "Blue tang panics in a group and survives reload and capture")
    public static void blueTang(TestContext t) {
        panic(t, EntityBlueTang::new, SeaMonstersItems.BLUE_TANG_BUCKET);
    }

    @GameTest(description = "Lionfish panics in a group and survives reload and capture")
    public static void lionfish(TestContext t) {
        panic(t, EntityLionfish::new, SeaMonstersItems.LIONFISH_BUCKET);
    }

    @GameTest(timeout = 380, description = "Moray eel hunts after reload and swims past a barrier")
    public static void morayEel(TestContext t) {
        hunt(t, EntityMorayEel::fromEgg);
    }

    @GameTest(timeout = 380, description = "Barracuda hunts after reload and swims past a barrier")
    public static void barracuda(TestContext t) {
        hunt(t, EntityBarracuda::new);
    }

    @GameTest(description = "Coelacanth panics in a group and survives reload and capture")
    public static void coelacanth(TestContext t) {
        panic(t, EntityCoelacanth::new, SeaMonstersItems.COELACANTH_BUCKET);
    }

    @GameTest(timeout = 380, description = "Viperfish hunts after reload and swims past a barrier")
    public static void viperfish(TestContext t) {
        hunt(t, EntityViperfish::new);
    }

    @GameTest(timeout = 380, description = "Arapaima hunts after reload and swims past a barrier")
    public static void arapaima(TestContext t) {
        hunt(t, EntityArapaima::new);
    }

    @GameTest(description = "Spawn lists, eggs, forms, cooked catches and original clips")
    public static void species(TestContext t) {
        tank(t);
        t.check(ThirdPartyAssets.has("thalassophobia"), "Thalassophobia jar");
        EntityPlayer diver = t.player("Fisher", 10, 10)
            .entity();
        species(t, diver, "clownfish", new EntityClownfish(t.world()), BiomeGenBase.ocean, 10, 2, 5);
        species(t, diver, "black_clownfish", new EntityBlackClownfish(t.world()), BiomeGenBase.ocean, 8, 2, 5);
        species(t, diver, "blue_tang", new EntityBlueTang(t.world()), BiomeGenBase.ocean, 10, 2, 5);
        species(t, diver, "lionfish", new EntityLionfish(t.world()), BiomeGenBase.ocean, 8, 1, 4);
        species(t, diver, "moray_eel", new EntityMorayEel(t.world()), BiomeGenBase.ocean, 28, 1, 3);
        species(t, diver, "barracuda", new EntityBarracuda(t.world()), BiomeGenBase.ocean, 18, 2, 8);
        species(t, diver, "coelacanth", new EntityCoelacanth(t.world()), BiomeGenBase.deepOcean, 15, 1, 4);
        species(t, diver, "viperfish", new EntityViperfish(t.world()), BiomeGenBase.deepOcean, 16, 3, 8);
        species(t, diver, "arapaima", new EntityArapaima(t.world()), BiomeGenBase.river, 24, 2, 5);
        t.sequence()
            .succeed();
    }

    private static <E extends EntityOceanFish> E reload(TestContext t, E fish) {
        fish.setCustomNameTag("Pearl");
        fish.getRNG()
            .setSeed(4096);
        fish.onSpawnWithEgg(null);
        String texture = fish instanceof EntityVariantFish ? ((EntityVariantFish) fish).textureName() : null;
        E fresh = Reload.of(t, fish);
        fresh.getRNG()
            .setSeed(42);
        t.check("Pearl".equals(fresh.getCustomNameTag()) && fresh.getClass() == fish.getClass(), "fish identity");
        if (fish instanceof EntityBarracuda) t.check("barracuda2".equals(texture), "alternate skin");
        if (texture != null) t.check(texture.equals(((EntityVariantFish) fresh).textureName()), "skin");
        t.always(
            "foreign writes",
            () -> t.brain(fresh)
                .foreignWrites() == 0);
        return fresh;
    }

    private static void panic(TestContext t, Function<World, ? extends EntityOceanFish> factory, Item bucket) {
        tank(t);
        EntityOceanFish fish = reload(t, t.spawnAt(factory, 0, 4, 0, false));
        EntityOceanFish neighbor = t.spawnAt(factory, 2, 4, 0, false);
        EntityPlayer diver = t.player("Diver", 0, -4)
            .entity();
        t.sequence()
            .waitTicks(3)
            .then(() -> t.check(fish.attackEntityFrom(DamageSource.causePlayerDamage(diver), 1), "hit"))
            .waitUntil("panic", () -> "panic".equals(t.activity(fish)), 35)
            .waitUntil("swimming", () -> fish.getDistanceSq(t.x(0), t.y(4), t.z(0)) > 1, 80)
            .then(() -> {
                t.check(fish.getAttackTarget() == null && neighbor.getAttackTarget() == null, "retaliation");
                catchFish(t, fish, diver, bucket);
            })
            .succeed();
    }

    private static void catchFish(TestContext t, EntityOceanFish fish, EntityPlayer diver, Item bucket) {
        diver.inventory.mainInventory[diver.inventory.currentItem] = new ItemStack(Items.water_bucket);
        t.check(
            diver.interactWith(fish) && fish.isDead
                && diver.getHeldItem()
                    .getItem() == bucket,
            "wrong bucket");
    }

    private static void hunt(TestContext t, Function<World, ? extends EntityOceanFish> factory) {
        tank(t);
        t.fill(-2, 0, 0, 2, 5, 0, Blocks.glass);
        EntityBlueTang prey = t.spawnAt(EntityBlueTang::new, 0, 4, 5, false);
        t.turnOff(prey, "swim");
        EntityOceanFish fish = reload(t, t.spawnAt(factory, 0, 4, -5, false));
        t.sequence()
            .waitUntil("selects blue tang", () -> fish.getAttackTarget() == prey, 90)
            .waitUntil("bites through to far side", () -> fish.posZ > t.z(2) && prey.getHealth() <= 0, 270)
            .succeed();
    }

    @GameTest(description = "A viperfish hunts a diver and can be caught in a water bucket")
    public static void diver(TestContext t) {
        tank(t);
        EntityViperfish fish = t.spawnAt(EntityViperfish::new, 0, 2, -6, false);
        EntityPlayer player = t.player("Diver", 0, 2)
            .entity();
        t.sequence()
            .waitUntil("hunter", () -> fish.getAttackTarget() == player, 100)
            .waitUntil("bite", () -> player.getHealth() < player.getMaxHealth(), 160)
            .then(() -> catchFish(t, fish, player, SeaMonstersItems.VIPERFISH_BUCKET))
            .succeed();
    }

    @GameTest(description = "A hit alerts nearby barracudas")
    public static void alert(TestContext t) {
        tank(t);
        EntityBarracuda fish = t.spawn(EntityBarracuda::new, 0, -4);
        EntityBarracuda other = t.spawn(EntityBarracuda::new, 3, -4);
        EntityPlayer player = t.player("Diver", 0, 4)
            .entity();
        t.sequence()
            .waitTicks(4)
            .then(() -> fish.attackEntityFrom(DamageSource.causePlayerDamage(player), 1))
            .waitUntil(
                "both target the attacker",
                () -> fish.getAttackTarget() == player && other.getAttackTarget() == player,
                25)
            .succeed();
    }

    @GameTest(description = "Every hit knocks a barracuda back, less than a fish without resistance")
    public static void knockback(TestContext t) {
        tank(t);
        EntityBarracuda fish = t.spawn(EntityBarracuda::new, -2, -4);
        EntityArapaima reference = t.spawn(EntityArapaima::new, 2, -4);
        reference.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(0);
        EntityPlayer player = t.player("Diver", 0, 4)
            .entity();
        double[] start = new double[2];
        TestContext.Sequence hits = t.sequence()
            .waitTicks(4);
        for (int i = 0; i < 6; i++) {
            int hit = i;
            hits = hits.then(() -> {
                start[0] = fish.posZ;
                start[1] = reference.posZ;
                fish.attackEntityFrom(DamageSource.causePlayerDamage(player), .5F);
                reference.attackEntityFrom(DamageSource.causePlayerDamage(player), .5F);
            })
                .waitTicks(3)
                .then(() -> {
                    double pushed = start[0] - fish.posZ, full = start[1] - reference.posZ;
                    t.check(pushed > .3 && pushed < full, "hit " + hit + ": moved " + pushed + " of " + full);
                })
                .waitTicks(12);
        }
        hits.succeed();
    }

    @GameTest(description = "An arapaima ignores an unarmed swimmer until hit")
    public static void arapaimaRevenge(TestContext t) {
        tank(t);
        EntityArapaima fish = t.spawn(EntityArapaima::new, 0, -5);
        EntityPlayer player = t.player("Diver", 0, 5)
            .entity();
        t.sequence()
            .waitTicks(30)
            .then(() -> {
                t.check(fish.getAttackTarget() == null, "unprovoked");
                fish.attackEntityFrom(DamageSource.causePlayerDamage(player), 1);
            })
            .waitUntil("retaliates", () -> fish.getAttackTarget() == player, 25)
            .succeed();
    }

    @GameTest(description = "A dark pool under a thick cave roof supports viperfish")
    public static void cave(TestContext t) {
        int floor = 110 - (int) t.y(0);
        t.fill(-5, floor, -5, 5, floor + 3, 5, Blocks.water);
        t.fill(-5, floor + 6, -5, 5, floor + 43, 5, Blocks.stone);
        t.onEnd(() -> t.fill(-5, floor, -5, 5, floor + 43, 5, Blocks.air));
        EntityViperfish fish = new EntityViperfish(t.world());
        fish.setPosition(t.x(0), t.y(floor + 1), t.z(0));
        t.check(fish.getCanSpawnHere(), "abyssal cave");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "A lionfish stings once without refreshing the poison")
    public static void sting(TestContext t) {
        tank(t);
        EntityLionfish fish = t.spawn(EntityLionfish::new, 0, 0);
        EntityPlayer diver = t.player("Diver", 4, 4)
            .entity();
        fish.onCollideWithPlayer(diver);
        t.check(
            diver.isPotionActive(Potion.poison) && diver.getActivePotionEffect(Potion.poison)
                .getAmplifier() == 1
                && diver.getActivePotionEffect(Potion.poison)
                    .getDuration() == 200,
            "poison II");
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                fish.onCollideWithPlayer(diver);
                t.check(
                    diver.getActivePotionEffect(Potion.poison)
                        .getDuration() < 200,
                    "refresh");
            })
            .succeed();
    }

    @GameTest(description = "Metal armor attracts barracudas, leather does not")
    public static void armor(TestContext t) {
        tank(t);
        EntityBarracuda fish = t.spawn(EntityBarracuda::new, 0, -6);
        EntityPlayer diver = t.player("Diver", 0, 5)
            .undying()
            .entity();
        diver.inventory.armorInventory[3] = new ItemStack(Items.leather_helmet);
        t.sequence()
            .waitTicks(15)
            .then(() -> {
                t.check(fish.getAttackTarget() == null, "leather");
                diver.inventory.armorInventory[3] = new ItemStack(Items.iron_helmet);
            })
            .waitUntil("iron attracts barracuda", () -> fish.getAttackTarget() == diver, 15)
            .succeed();
    }

    @GameTest(description = "A buried eel bites without leaving its burrow")
    public static void ambush(TestContext t) {
        tank(t);
        EntityMorayEel eel = reload(t, t.spawn(EntityMorayEel::new, 0, 0));
        EntityCoelacanth prey = t.spawn(EntityCoelacanth::new, 0, 1);
        t.turnOff(prey, "swim");
        t.always("eel moved", () -> eel.getDistanceSq(t.x(0), t.y(0), t.z(0)) < .01);
        t.sequence()
            .waitUntil("eight damage", () -> prey.getHealth() == 0, 120)
            .succeed();
    }

    @GameTest(description = "Only non-cold seas get reefs and rivers, swamps and jungles get arapaima")
    public static void biomes(TestContext t) {
        t.check(
            !Habitat.REEF.includes(BiomeGenBase.frozenOcean) && !Habitat.REEF.includes(BiomeGenBase.deepOcean)
                && Habitat.REEF.includes(BiomeGenBase.ocean),
            "reef");
        t.check(
            Habitat.FRESH.includes(BiomeGenBase.river) && Habitat.FRESH.includes(BiomeGenBase.swampland)
                && Habitat.FRESH.includes(BiomeGenBase.jungle)
                && !Habitat.FRESH.includes(BiomeGenBase.ocean),
            "freshwater");
        t.check(Habitat.DEEP.includes(BiomeGenBase.deepOcean) && !Habitat.DEEP.includes(BiomeGenBase.ocean), "deep");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "A natural moray buries itself and emerges when struck")
    public static void burrow(TestContext t) {
        tank(t);
        EntityMorayEel eel = reload(t, t.spawnAt(EntityMorayEel::new, 0, 1, 0, false));
        t.check(eel.buried() && eel.getTotalArmorValue() == 5 && eel.width == .8F, "buried state");
        t.sequence()
            .waitUntil("settles", () -> eel.posY < t.y(.1), 80)
            .then(() -> {
                t.check(eel.attackEntityFrom(DamageSource.generic, 1) && eel.isDead, "no emergence");
                for (Object candidate : t.world()
                    .getEntitiesWithinAABB(EntityMorayEel.class, eel.boundingBox.expand(2, 2, 2))) {
                    EntityMorayEel active = (EntityMorayEel) candidate;
                    if (active == eel) continue;
                    t.onEnd(active::setDead);
                    t.check(
                        !active.buried() && active.width == 1.4F && "Pearl".equals(active.getCustomNameTag()),
                        "emerged form");
                    return;
                }
                t.fail("no active moray");
            })
            .succeed();
    }

    @GameTest(description = "Depth and light follow the surface at vanilla and tall sea levels")
    public static void deep(TestContext t) {
        int coelDepth = SeaMonstersConfig.coelacanthMinimumDepth, viperDepth = SeaMonstersConfig.viperfishMinimumDepth;
        t.onEnd(() -> {
            SeaMonstersConfig.coelacanthMinimumDepth = coelDepth;
            SeaMonstersConfig.viperfishMinimumDepth = viperDepth;
        });
        for (int surface : new int[] { 63, 190 }) {
            int top = surface - (int) t.y(0);
            t.fill(-4, top - 40, -4, 4, top - 1, 4, Blocks.water);
            t.onEnd(() -> t.fill(-4, top - 40, -4, 4, top - 1, 4, Blocks.air));
            EntityCoelacanth coel = new EntityCoelacanth(t.world());
            EntityViperfish viper = new EntityViperfish(t.world());
            SeaMonstersConfig.coelacanthMinimumDepth = 23;
            SeaMonstersConfig.viperfishMinimumDepth = 27;
            for (int depth : new int[] { 10, 22, 23, 26, 27, 36 }) {
                coel.setPosition(t.x(0), surface - depth, t.z(0));
                viper.setPosition(t.x(0), surface - depth, t.z(0));
                t.check(coel.getCanSpawnHere() == (depth >= 23), "coelacanth " + surface + " " + depth);
                t.check(viper.getCanSpawnHere() == (depth >= 27), "viperfish " + surface + " " + depth);
            }
            SeaMonstersConfig.coelacanthMinimumDepth = 8;
            SeaMonstersConfig.viperfishMinimumDepth = 9;
            coel.setPosition(t.x(0), surface - 8, t.z(0));
            viper.setPosition(t.x(0), surface - 8, t.z(0));
            t.check(coel.getCanSpawnHere() && !viper.getCanSpawnHere(), "independent shallow pool limits");
            viper.setPosition(t.x(0), surface - 9, t.z(0));
            t.check(viper.getCanSpawnHere(), "configured Viperfish depth");
            t.setBlock(1, top - 9, 0, Blocks.glowstone);
            t.check(!coel.getCanSpawnHere() && !viper.getCanSpawnHere(), "bright water");
        }
        t.sequence()
            .succeed();
    }

    private static Item item(String name) {
        return GameRegistry.findItem(MobRewindSeaMonsters.MODID, name);
    }

    private static void species(TestContext t, EntityPlayer diver, String id, EntityOceanFish fish, BiomeGenBase biome,
        int weight, int min, int max) {
        t.check(("mobrewindseamonsters." + id).equals(EntityList.getEntityString(fish)), id + " registration");
        t.check(item("spawn_egg_" + id) != null, id + " egg");
        boolean found = false;
        for (Object entry : biome.getSpawnableList(EnumCreatureType.waterCreature)) {
            BiomeGenBase.SpawnListEntry spawn = (BiomeGenBase.SpawnListEntry) entry;
            if (spawn.entityClass == fish.getClass())
                found = spawn.itemWeight == weight && spawn.minGroupCount == min && spawn.maxGroupCount == max;
        }
        t.check(found && fish.getMaxSpawnedInChunk() == max, id + " spawn group");
        ModelOceanFish model = new ModelOceanFish(id);
        t.check(
            model.getTextureResource(fish)
                .getResourcePath()
                .equals("textures/entities/" + id + ".png"),
            id + " skin");
        fish.setPosition(t.x(0), t.y(4), t.z(0));
        t.check(fish.handleWaterMovement(), id + " dry");
        AnimatableManager<EntityOceanFish> manager = fish.getAnimatableInstanceCache()
            .getManagerForId(fish.getEntityId());
        OceanFishMotor motor = new OceanFishMotor(fish);
        for (int tick = 0; tick < 20; tick++) {
            fish.prevPosX = fish.posX;
            fish.prevPosY = fish.posY;
            fish.prevPosZ = fish.posZ;
            if (tick >= 10) fish.setPosition(fish.posX + .1, fish.posY, fish.posZ);
            motor.commit(null);
            fish.moveEntityWithHeading(0, 0);
            model.setCustomAnimations(
                fish,
                1,
                AnimationProcessor.createModelPose(
                    fish,
                    manager,
                    model.getBakedAnimations(fish),
                    model.getBakedModel(fish),
                    tick,
                    MolangContext.EMPTY),
                1);
            if (tick == 9 || tick == 19) {
                String key = "animation." + id + (tick == 9 ? ".idle" : ".swim");
                t.check(
                    model.getBakedAnimation(fish, key) != null && RawAnimation.begin()
                        .thenLoop(key)
                        .equals(
                            manager.getAnimationControllers()
                                .get("movement")
                                .getCurrentRawAnimation()),
                    key);
            }
        }
        if (fish instanceof EntityOceanPredator)
            t.check(model.getBakedAnimation(fish, "animation." + id + ".attack") != null, id + " bite");
        if (fish instanceof EntityMorayEel) t.check(model.getBakedAnimation(fish, "ground") != null, "buried");
        Item meat = item("thalassophobia_raw_" + id);
        if (meat != null) t.check(
            FurnaceRecipes.smelting()
                .getSmeltingResult(new ItemStack(meat))
                .getItem() == item("thalassophobia_cooked_" + id),
            id + " cooking");
        else meat = SeaMonstersItems.THALASSOPHOBIA_RAW_FISH;
        fish.attackEntityFrom(DamageSource.causePlayerDamage(diver), 200);
        for (EntityItem drop : fish.capturedDrops) if (drop.getEntityItem()
            .getItem() == meat) return;
        t.fail(id + " missing catch");
    }
}
