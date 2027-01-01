package industries.angelic.mobrewindseamonsters.gametest;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import org.joml.Vector3f;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.math.MolangContext;
import com.geckolib.renderer.base.GeoModelRenderer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.Controls;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.BoatRegistry;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.ClearanceMotor;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.behavioral.gametest.TestPlayer;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.client.model.TrophyGeometry;
import industries.angelic.mobrewindseamonsters.common.OceanEffects;
import industries.angelic.mobrewindseamonsters.common.PotionElectricShock;
import industries.angelic.mobrewindseamonsters.common.block.BlockOceanTrophy;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlligatorGar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfishSkull;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAmmonita;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnomalocaris;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBabyColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBasilosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBathotrap;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBullShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCnidaria;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCookieCutterShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDeadArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDisplayFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDunkleosteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityElectricFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityElectrophorus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityEurypterid;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantClam;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGoldfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHesperornis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurusTamed;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJellyfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeech;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeedsichthys;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodonFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMaka;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaInGround;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaSwim;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegapiranha;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegastar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaurusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanPredator;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOctus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthoceras;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthocerasCone;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPanderodus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaurFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPuffer;
import industries.angelic.mobrewindseamonsters.common.entity.EntityReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityRiffhead;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaHorse;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPhantom;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPickle;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSludge;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSnake;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaUrchin;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeafloor;
import industries.angelic.mobrewindseamonsters.common.entity.EntityShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTusoteuthis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVariantFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVertebrat;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhale;
import industries.angelic.mobrewindseamonsters.common.entity.EntityXiphactinus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityYetiCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityZapfin;
import industries.angelic.mobrewindseamonsters.common.entity.ai.LongBodyMotor;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.ItemOceanBucket;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public final class SeaMonstersOceanGameTests {

    private SeaMonstersOceanGameTests() {}

    @GameTest(description = "A quarter turn leaves the model midpoint in place and swings both ends equally")
    public static void megPivot(TestContext t) {
        EntityMegalodon shark = new EntityMegalodon(t.world());
        shark.setPosition(t.x(0), t.y(4), t.z(0));
        shark.rotationYaw = shark.rotationPitch = 0;
        ModelOceanFish model = new ModelOceanFish("megalodon");
        BakedGeoModel geo = model.getBakedModel(shark);
        ModelPose pose = ModelPose.create(geo);
        model.setCustomAnimations(shark, 1, pose, 0);
        double[] ends = { Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };
        GeoModelRenderer.render(geo, pose, bone -> true, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
            ends[0] = Math.min(ends[0], z);
            ends[1] = Math.max(ends[1], z);
        }, 1, 1, 1, 1);
        // After turning west the same point is east of the jaws instead of north.
        double center = (ends[0] + ends[1]) / 2;
        BodyClearance<EntityMegalodon> guard = EntityMegalodon.BEHAVIOR.clearance();
        BodyPose start = guard.pose(shark);
        BodyPose turned = guard.turned(shark, start, 90, 0);
        t.check(ends[1] - ends[0] > 11, "missing scaled model");
        t.check(
            Math.hypot(turned.x + center - start.x, turned.z - (start.z - center)) < .05,
            "model turns off center " + center);
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Long swimmers settle at a chase waypoint without rocking around their pivot")
    @SuppressWarnings("unchecked")
    public static void giantPitch(TestContext t) {
        t.fill(-8, 0, -24, 8, 16, 24, Blocks.water);
        int checked = 0;
        for (String name : EntityList.stringToClassMapping.keySet()) {
            Class<?> type = EntityList.stringToClassMapping.get(name);
            if (!EntityOceanFish.class.isAssignableFrom(type)) continue;
            Behavior<EntityOceanFish> behavior = (Behavior<EntityOceanFish>) Replacements.forClass(type);
            if (behavior == null || behavior.clearance() == null) continue;
            EntityOceanFish fish = (EntityOceanFish) EntityList.createEntityByName(name, t.world());
            Motor motor = behavior.createMotor(fish);
            if (!(motor instanceof LongBodyMotor)) continue;

            // The turn guard moves the jaws through an arc before water travel applies thrust.
            motor = new ClearanceMotor<>(fish, motor, behavior.clearance());
            fish.setLocationAndAngles(t.x(0), t.y(9), t.z(12), 0, 0);
            for (double depth : new double[] { 7, 9 }) {
                double y = t.y(depth), z = fish.posZ + .15;
                Move chase = Move.toward(fish.posX, y, z, 10);
                for (int tick = 0; tick < 60; tick++) {
                    t.check(fish.handleWaterMovement(), name + " left the water");
                    if (Math.abs(fish.motionY) < .005) fish.motionY = 0;
                    double before = fish.posY;
                    float pitch = fish.rotationPitch;
                    motor.commit(chase);
                    fish.moveEntityWithHeading(0, 0);
                    if (tick == 4) t.check((before - y) * fish.rotationPitch > 0, name + " did not tilt");
                    if (tick < 40) continue;
                    t.check(Math.hypot(fish.posY - y, fish.posZ - z) < .05, name + " missed waypoint");
                    t.check(
                        Math.abs(fish.posY - before) < .01 && Math.abs(fish.rotationPitch - pitch) < .1,
                        name + " rocked at waypoint");
                }
            }
            checked++;
        }
        t.check(checked >= 10, "only found " + checked + " long swimmers");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 135, description = "Megalodon makes a U-turn without snapping or racing past the waypoint")
    public static void megUTurn(TestContext t) {
        t.fill(-16, 0, -16, 16, 18, 16, Blocks.water);
        t.player("Watcher", 18, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityMegalodon shark = t.spawnAt(EntityMegalodon::new, 0, 9, 0, false);
        t.turnOff(shark, "swim");
        double x = t.x(0), y = t.y(9), z = t.z(-10);
        t.always(
            "bounded jaw movement",
            () -> t.tick() < 2 || shark.getDistanceSq(shark.prevPosX, shark.prevPosY, shark.prevPosZ) < .32 * .32);
        t.sequence()
            .waitTicks(1)
            .then(
                () -> t.check(
                    Controls.of(shark)
                        .navigation()
                        .moveTo(x, y, z, 1),
                    "no route"))
            .waitUntil("jaws swing out to the side", () -> Math.abs(shark.posX - x) > 4, 55)
            .waitUntil("reaches the destination behind it", () -> shark.getDistanceSq(x, y, z) < 5, 70)
            .succeed();
    }

    @GameTest(timeout = 105, description = "A level waypoint under the shark does not send it into a dive or a circle")
    public static void megCloseTurn(TestContext t) {
        t.fill(-16, 0, -16, 16, 18, 16, Blocks.water);
        t.player("Watcher", 18, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityMegalodon shark = t.spawnAt(EntityMegalodon::new, 0, 9, 0, false);
        t.turnOff(shark, "swim");
        double x = t.x(0), y = t.y(9), z = t.z(-5);
        t.always("stays level", () -> Math.abs(shark.rotationPitch) < 10 && Math.abs(shark.posY - y) < 1);
        t.sequence()
            .waitTicks(1)
            .then(
                () -> t.check(
                    Controls.of(shark)
                        .navigation()
                        .moveTo(x, y, z, 1),
                    "no route"))
            .waitUntil("reaches waypoint", () -> shark.getDistanceSq(x, y, z) < 5, 95)
            .succeed();
    }

    @GameTest(timeout = 120, description = "A steep dive ends by easing clear of a ledge and leveling out")
    public static void megLevelOut(TestContext t) {
        t.fill(-16, 0, -16, 16, 22, 16, Blocks.water);
        t.fill(-4, 5, 3, 4, 14, 3, Blocks.stone);
        t.player("Watcher", 18, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityMegalodon shark = t.spawnAt(EntityMegalodon::new, 0, 6, 0, false);
        t.turnOff(shark, "swim");
        BodyClearance<EntityMegalodon> clearance = EntityMegalodon.BEHAVIOR.clearance();
        t.always(
            "no clipping or snapping",
            () -> t.tick() < 3
                || (clearance.fitsAt(shark, clearance.pose(shark)) && shark.boundingBox.maxZ <= t.z(2.5) + .001
                    && shark.getDistanceSq(shark.prevPosX, shark.prevPosY, shark.prevPosZ) < .32 * .32));
        t.sequence()
            .waitTicks(1)
            .then(() -> {
                shark.rotationYaw = shark.rotationYawHead = shark.renderYawOffset = 0;
                shark.rotationPitch = 78;
            })
            .waitUntil("levels out after the route ends", () -> Math.abs(shark.rotationPitch) < 1, 110)
            .succeed();
    }

    private static void tank(TestContext t) {
        t.fill(-16, 0, -16, 16, 10, 16, Blocks.glass);
        t.fill(-15, 0, -15, 15, 10, 15, Blocks.water);
        t.player("Watcher", 18, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
    }

    @GameTest(timeout = 650, description = "both fish leave their starting point under their own AI and stay submerged")
    public static void swimmers(TestContext t) {
        tank(t);
        EntityBaskingShark shark = t.spawnAt(EntityBaskingShark::new, -6, 4, 0, false);
        EntitySunfish sunfish = t.spawnAt(EntitySunfish::new, 6, 4, 0, false);
        shark.getRNG()
            .setSeed(528);
        sunfish.getRNG()
            .setSeed(308);
        t.check(shark.getHealth() == 60 && sunfish.getHealth() == 30, "wrong starting health");
        t.check(shark.width == 2 && shark.height == 2.2F, "wrong shark box");
        t.check(sunfish.width == 1.2F && sunfish.height == 1.8F, "wrong sunfish box");
        t.always(
            "both brains run",
            () -> !t.brain(shark)
                .hasFailed()
                && !t.brain(sunfish)
                    .hasFailed());
        t.always("neither strands itself", () -> t.tick() < 3 || shark.isInWater() && sunfish.isInWater());
        t.sequence()
            .waitUntil("the shark swims", () -> shark.getDistanceSq(t.x(-6), t.y(4), t.z(0)) > 9, 300)
            .waitUntil("the sunfish swims", () -> sunfish.getDistanceSq(t.x(6), t.y(4), t.z(0)) > 9, 300)
            .succeed();
    }

    @GameTest(timeout = 250, description = "a hit triggers flight without a speed spike, forced gait or retaliation")
    public static void startledShark(TestContext t) {
        tank(t);
        EntityBaskingShark fish = t.spawnAt(EntityBaskingShark::new, 0, 4, 0, false);
        EntityPlayer attacker = t.player("Diver", 0, -4)
            .entity();
        fish.getRNG()
            .setSeed(42);
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                fish.prevLimbSwingAmount = .1F;
                fish.limbSwingAmount = .2F;
                t.check(fish.attackEntityFrom(DamageSource.causePlayerDamage(attacker), 4), "hit rejected");
                t.check(fish.hurtTime > 0 && fish.getHealth() < 60, "no damage");
                t.check(fish.limbSwingAmount == .2F && fish.prevLimbSwingAmount == .1F, "damage set the swimming gait");
            })
            .waitUntil(
                "the panic dash starts away from the attacker",
                () -> "panic".equals(t.activity(fish)) && fish.posZ > t.z(.05),
                10)
            .waitUntil("the body tilts during the dive", () -> fish.rotationPitch > 10 && fish.posY < t.y(3.5), 30)
            .waitTicks(80)
            .succeed();
        t.always(
            "a panic request stays within the water speed limit",
            () -> t.tick() < 4 || fish.getDistanceSq(fish.prevPosX, fish.prevPosY, fish.prevPosZ) < .32 * .32);
        t.always("it remains passive", () -> fish.getAttackTarget() == null);
    }

    @GameTest(
        timeout = 300,
        description = "stranding has a ten-second grace period and returning to water clears wither")
    public static void rescue(TestContext t) {
        t.player("Watcher", 9, 0);
        EntitySunfish fish = t.spawn(EntitySunfish::new, 0, 0);
        t.sequence()
            .waitTicks(190)
            .then(() -> {
                t.check(fish.getHealth() == 30, "took damage before the grace period ended");
                t.check(fish.isPotionActive(Potion.moveSlowdown), "no slowness while dry");
            })
            .waitUntil("withers on land", () -> fish.getHealth() < 30 && fish.isPotionActive(Potion.wither), 25)
            .then(() -> t.fill(-4, 0, -4, 4, 5, 4, Blocks.water))
            .waitUntil(
                "recovers in water",
                () -> fish.isInWater() && !fish.isPotionActive(Potion.wither)
                    && !fish.isPotionActive(Potion.moveSlowdown),
                10)
            .succeed();
    }

    @GameTest(timeout = 250, description = "chunk reload keeps the name and the remaining time before stranding damage")
    public static void reload(TestContext t) {
        t.player("Watcher", 10, 0);
        EntityBaskingShark[] shark = { t.spawn(EntityBaskingShark::new, 0, 0) };
        shark[0].setCustomNameTag("Filter");
        t.sequence()
            .waitTicks(150)
            .then(() -> {
                shark[0] = Reload.of(t, shark[0]);
                t.check("Filter".equals(shark[0].getCustomNameTag()), "lost name on reload");
            })
            .waitTicks(42)
            .then(() -> t.check(shark[0].getHealth() == 60, "grace period ended early"))
            .waitUntil("stranding damage resumes", () -> shark[0].getHealth() < 60, 24)
            .succeed();
    }

    @GameTest(timeout = 380, description = "Tuna cruises after a hit while Oarfish can panic")
    public static void pelagicHit(TestContext t) {
        tank(t);
        EntityTuna tuna = t.spawnAt(EntityTuna::new, -6, 4, 0, false);
        EntityOarfish oar = t.spawnAt(EntityOarfish::new, 6, 4, 0, false);
        EntityPlayer diver = t.player("Diver", 0, -4)
            .entity();
        t.check(
            tuna.width == 1.2F && tuna.height == .8F && tuna.getHealth() == 20 && tuna.getTotalArmorValue() == 3,
            "Tuna attributes");
        t.check(
            oar.width == 2.6F && oar.height == 1.2F && oar.getHealth() == 50 && oar.getTotalArmorValue() == 2,
            "Oarfish attributes");
        tuna.getRNG()
            .setSeed(17);
        oar.getRNG()
            .setSeed(42);
        t.always("Tuna has no panic goal", () -> !"panic".equals(t.activity(tuna)));
        t.always("neither retaliates", () -> tuna.getAttackTarget() == null && oar.getAttackTarget() == null);
        t.always(
            "no speed spike after knockback",
            () -> t.tick() < 25 || tuna.getDistanceSq(tuna.prevPosX, tuna.prevPosY, tuna.prevPosZ) < .32 * .32
                && oar.getDistanceSq(oar.prevPosX, oar.prevPosY, oar.prevPosZ) < .13 * .13);
        t.sequence()
            .waitTicks(3)
            .then(() -> {
                t.check(tuna.attackEntityFrom(DamageSource.causePlayerDamage(diver), 4), "Tuna hit rejected");
                t.check(oar.attackEntityFrom(DamageSource.causePlayerDamage(diver), 4), "Oarfish hit rejected");
            })
            .waitUntil("Oarfish panics", () -> "panic".equals(t.activity(oar)), 15)
            .waitUntil(
                "Tuna swims away under its own power",
                () -> "swim".equals(t.activity(tuna)) && tuna.getDistanceSq(t.x(-6), t.y(4), t.z(0)) > 16,
                250)
            .waitTicks(100)
            .succeed();
    }

    @GameTest(
        timeout = 1100,
        description = "Oarfish can turn in a glass tank without sweeping its tail through the sides")
    public static void oarfishTurns(TestContext t) {
        tank(t);
        // Continue the glass above the waterline, as in the comparison tanks.
        for (int wall : new int[] { -16, 16 }) {
            t.fill(wall, 11, -16, wall, 20, 16, Blocks.glass);
            t.fill(-16, 11, wall, 16, 20, wall, Blocks.glass);
        }
        EntityOarfish fish = t.spawnAt(EntityOarfish::new, 0, 4, 0, false);
        fish.getRNG()
            .setSeed(528);
        ModelOceanFish model = new ModelOceanFish("oarfish");
        BakedGeoModel geo = model.getBakedModel(fish);
        Animation swim = model.getBakedAnimation(fish, "animation.oarfish.swim");
        double[] max = { 0, 0 };
        t.always("swims inside glass", () -> {
            if (t.tick() % 4 != 0) return true;
            ModelPose pose = ModelPose.create(geo);
            pose.apply(AnimationProcessor.evaluate(swim, (t.tick() / 20.) % swim.length(), MolangContext.EMPTY), false);
            model.setCustomAnimations(fish, 1, pose, 1);
            double angle = Math.toRadians(fish.renderYawOffset), sin = Math.sin(angle), cos = Math.cos(angle);
            GeoModelRenderer.render(geo, pose, bone -> true, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
                double wx = fish.posX - t.x(0) + 2 * (-cos * x + sin * z),
                    wz = fish.posZ - t.z(0) + 2 * (-sin * x - cos * z);
                max[0] = Math.max(max[0], Math.max(Math.abs(wx), Math.abs(wz)));
            }, 1, 1, 1, 1);
            max[1] = Math.max(max[1], fish.getDistanceSq(t.x(0), t.y(4), t.z(0)));
            return fish.isInWater();
        });
        t.sequence()
            .waitTicks(1000)
            .then(() -> {
                t.check(max[1] > 36, "Oarfish stayed near spawn");
                t.check(max[0] < 15.5, "Oarfish swept through glass at " + max[0]);
            })
            .succeed();
    }

    @GameTest(description = "player kills give the species' catch and a non-player kill gives none")
    public static void catchDrops(TestContext t) {
        EntityPlayer player = t.player("Angler", 10, 0)
            .entity();
        EntityBaskingShark shark = t.spawn(EntityBaskingShark::new, 0, -4);
        EntitySunfish sunfish = t.spawn(EntitySunfish::new, 0, 4);
        EntitySunfish other = t.spawn(EntitySunfish::new, 0, 0);
        shark.attackEntityFrom(DamageSource.causePlayerDamage(player), 200);
        sunfish.attackEntityFrom(DamageSource.causePlayerDamage(player), 200);
        other.attackEntityFrom(DamageSource.generic, 200);
        int meat = count(shark, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        int scales = count(shark, SeaMonstersItems.FISH_SCALE);
        t.check(meat == 3 || meat == 6, "wrong shark meat count " + meat);
        t.check(scales == 2 || scales == 5, "wrong shark scale count " + scales);
        t.check(count(shark, SeaMonstersItems.FIN) <= 1, "too many fins");
        int fillets = count(sunfish, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        t.check(fillets >= 1 && fillets <= 5, "wrong sunfish meat count " + fillets);
        t.check(count(sunfish, SeaMonstersItems.FISH_SCALE) <= 3, "too many sunfish scales");
        t.check(other.getHealth() <= 0 && other.capturedDrops.isEmpty(), "unexpected environmental drops");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "named Tuna and Oarfish survive a reload and keep their distinct catches")
    public static void pelagicCatch(TestContext t) {
        EntityPlayer angler = t.player("Angler", 10, 0)
            .entity();
        EntityTuna tuna = t.spawn(EntityTuna::new, 0, -4);
        EntityOarfish oar = t.spawn(EntityOarfish::new, 0, 4);
        tuna.setCustomNameTag("Bluefin");
        oar.setCustomNameTag("Ribbon");
        tuna = Reload.of(t, tuna);
        oar = Reload.of(t, oar);
        t.check("Bluefin".equals(tuna.getCustomNameTag()) && "Ribbon".equals(oar.getCustomNameTag()), "lost names");
        tuna.getRNG()
            .setSeed(42);
        tuna.attackEntityFrom(DamageSource.causePlayerDamage(angler), 200);
        oar.attackEntityFrom(DamageSource.causePlayerDamage(angler), 200);
        int meat = count(tuna, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        t.check(
            meat > 0 && meat <= 8 && tuna.capturedDrops.size() == 1,
            "expected only meat for seeded Tuna, got " + meat);
        int fillets = count(oar, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        t.check(fillets >= 1 && fillets <= 5 && count(oar, SeaMonstersItems.FISH_SCALE) <= 3, "wrong Oarfish catch");
        t.sequence()
            .succeed();
    }

    private static int count(Entity fish, Item item) {
        int total = 0;
        for (EntityItem drop : fish.capturedDrops) {
            if (drop.getEntityItem()
                .getItem() == item) total += drop.getEntityItem().stackSize;
            drop.setDead();
        }
        return total;
    }

    @GameTest(
        timeout = 210,
        description = "Manta pursues a survival player, bites in reach and drops a creative target")
    public static void mantaHunt(TestContext t) {
        tank(t);
        EntityManta mob = t.spawnAt(EntityManta::new, 0, 1, -8, false);
        mob.getRNG()
            .setSeed(42);
        TestPlayer diver = t.player("Diver", 0, 0);
        EntityPlayer player = diver.entity();
        t.check(
            mob.width == 1.69F && mob.height == .39F && mob.getHealth() == 25 && mob.getTotalArmorValue() == 3,
            "wrong Manta attributes");
        t.always(
            "no chase speed spike",
            () -> t.tick() < 2 || mob.getDistanceSq(mob.prevPosX, mob.prevPosY, mob.prevPosZ) < .27 * .27);
        t.always("stays wet", () -> t.tick() < 2 || mob.isInWater());
        t.sequence()
            .waitUntil("targets the diver", () -> mob.getAttackTarget() == player, 60)
            .waitUntil("lands a bite", () -> player.getHealth() < 20, 120)
            .then(() -> {
                t.check(mob.getDistanceSqToEntity(player) < 5, "hit out of reach");
                EnumDifficulty difficulty = t.world().difficultySetting;
                int damage = difficulty == EnumDifficulty.EASY ? 4 : difficulty == EnumDifficulty.HARD ? 9 : 6;
                t.check(
                    player.getHealth() == 20 - damage,
                    "wrong bite on " + difficulty + ", health " + player.getHealth());
                diver.gameMode(WorldSettings.GameType.CREATIVE);
            })
            .waitUntil("lets go", () -> mob.getAttackTarget() == null, 10)
            .waitTicks(10)
            .succeed();
    }

    @GameTest(
        description = "Manta contact poison is separate from attacks and respects blocking, creative and dry land")
    public static void mantaContact(TestContext t) {
        tank(t);
        EntityManta mob = t.spawnAt(EntityManta::new, 0, 1, 0, false);
        TestPlayer diver = t.player("Diver", 0, 0);
        EntityPlayer player = diver.entity();
        for (double y : new double[] { 0, .1, .75, 1, 1.99 }) {
            mob.setPosition(t.x(0), t.y(y), t.z(0));
            t.check(mob.handleWaterMovement(), "water missed at " + y);
        }
        diver.gameMode(WorldSettings.GameType.CREATIVE);
        contact(mob, player);
        t.check(!player.isPotionActive(Potion.poison), "creative stung");
        diver.gameMode(WorldSettings.GameType.SURVIVAL);
        player.setItemInUse(new ItemStack(Items.iron_sword), 100);
        t.check(player.isBlocking(), "sword did not block");
        contact(mob, player);
        t.check(!player.isPotionActive(Potion.poison), "blocked sting");
        player.clearItemInUse();
        // The game test arena clears only ten layers between tests.
        t.setBlock(0, 12, 0, Blocks.air);
        mob.setPosition(t.x(0), t.y(12), t.z(0));
        t.check(!mob.handleWaterMovement(), "dry control is still in water");
        contact(mob, player);
        t.check(!player.isPotionActive(Potion.poison) && player.getHealth() == 20, "dry sting");
        mob.setPosition(t.x(0), t.y(0), t.z(0));
        contact(mob, player);
        t.check(
            player.getHealth() == 17 && player.isPotionActive(Potion.poison)
                && player.getActivePotionEffect(Potion.poison)
                    .getDuration() == 100,
            "missing three damage or five seconds of poison");
        t.sequence()
            .succeed();
    }

    private static void contact(EntityOceanPredator mob, EntityPlayer player) {
        mob.getRNG()
            .setSeed(4640); // First float is .04916, just below the contact threshold.
        mob.onCollideWithPlayer(player);
    }

    @GameTest(timeout = 60, description = "A hurt Manta alerts a nearby idle Manta to its attacker")
    public static void mantaAlert(TestContext t) {
        tank(t);
        EntityManta first = t.spawnAt(EntityManta::new, 0, 4, 0, false);
        EntityManta other = t.spawnAt(EntityManta::new, 8, 4, 0, false);
        EntitySquid squid = t.spawnAt(EntitySquid::new, -4, 4, 0, true);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(
                    first.getAttackTarget() == null && other.getAttackTarget() == null,
                    "attacked before provocation");
                t.check(first.attackEntityFrom(DamageSource.causeMobDamage(squid), 2), "hit rejected");
            })
            .waitUntil("both retaliate", () -> first.getAttackTarget() == squid && other.getAttackTarget() == squid, 15)
            .succeed();
    }

    @GameTest(
        description = "Manta variant persists, attack clip loads and player kills can drop meat, scales and a fin")
    public static void mantaVariant(TestContext t) {
        EntityPlayer angler = t.player("Angler", 9, 0)
            .entity();
        EntityManta mob = t.spawn(EntityManta::new, 0, 0);
        mob.getRNG()
            .setSeed(4640);
        mob.onSpawnWithEgg(null);
        t.check(mob.alternateTexture(), "no second skin");
        mob = Reload.of(t, mob);
        t.check(mob.alternateTexture(), "skin lost on reload");
        ModelOceanFish model = new ModelOceanFish("manta");
        t.check(
            model.getTextureResource(mob)
                .getResourcePath()
                .endsWith("/manta1.png"),
            "wrong second texture");
        t.check(
            model.getBakedAnimation(mob, "animation.manta.attack")
                .length() == .5,
            "attack duration");
        assets(t, "manta", mob);
        mob.getRNG()
            .setSeed(17);
        mob.attackEntityFrom(DamageSource.causePlayerDamage(angler), 200);
        int meat = count(mob, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH),
            scales = count(mob, SeaMonstersItems.FISH_SCALE), fin = count(mob, SeaMonstersItems.FIN);
        t.check(
            meat <= 2 && scales <= 2 && fin <= 1 && meat + scales + fin > 0,
            "wrong seeded catch " + meat + " " + scales + " " + fin);
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 210, description = "Both sharks pursue divers at swimming speed and land distinct melee bites")
    public static void bullHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityBullShark::new, 0, 2, -4, false), 8);
    }

    @GameTest(timeout = 210, description = "Megalodon turns toward a diver and bites only within 2.5 blocks")
    public static void megHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityMegalodon::new, 0, 2, -4, false), 14);
    }

    @GameTest(timeout = 210, description = "Helicoprion pursues a healthy diver and bites for eleven")
    public static void helicoprionHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityHelicoprion::new, 0, 2, -4, false), 11);
    }

    @GameTest(timeout = 210, description = "Xiphactinus pursues a healthy diver and bites for eight")
    public static void xiphactinusHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityXiphactinus::new, 0, 2, -4, false), 8);
    }

    // The next tick already includes the diver's knockback.
    public static final class BiteProbe {

        private final EntityOceanPredator predator;
        private final EntityPlayer diver;
        private double distanceSq = Double.POSITIVE_INFINITY;

        BiteProbe(EntityOceanPredator predator, EntityPlayer diver) {
            this.diver = diver;
            this.predator = predator;
        }

        @SubscribeEvent
        public void onAttack(LivingAttackEvent event) {
            if (event.entityLiving != diver) return;
            // The player's expanded pickup box can trigger a separate contact roll before melee range.
            // Keep that damage and its invulnerability frames out of this bite measurement.
            if (event.source == DamageSource.generic) event.setCanceled(true);
            if (event.source.getEntity() != predator) return;
            Entity target = event.entityLiving;
            distanceSq = predator.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        }
    }

    private static void sharkHunt(TestContext t, EntityOceanPredator shark, int base) {
        shark.getRNG()
            .setSeed(42);
        TestPlayer diver = t.player("Diver", 5, 4);
        EntityPlayer target = diver.entity();
        BiteProbe bite = new BiteProbe(shark, target);
        MinecraftForge.EVENT_BUS.register(bite);
        t.onEnd(() -> MinecraftForge.EVENT_BUS.unregister(bite));
        t.always(
            "bounded swimming",
            () -> t.tick() < 2 || shark.getDistanceSq(shark.prevPosX, shark.prevPosY, shark.prevPosZ) < .32 * .32);
        t.sequence()
            .waitUntil("acquires diver", () -> shark.getAttackTarget() == target, 60)
            .waitUntil(
                "bites diver",
                () -> bite.distanceSq < Double.POSITIVE_INFINITY,
                shark instanceof EntityOctus || shark instanceof EntityAmmonita
                    || shark instanceof EntityOrthoceras
                    || shark instanceof EntityCnidaria
                    || shark instanceof EntitySeaPhantom ? 220 : shark instanceof EntityAnglerfish ? 185 : 120)
            .then(() -> {
                EnumDifficulty mode = t.world().difficultySetting;
                float damage = mode == EnumDifficulty.EASY ? base / 2F + 1
                    : mode == EnumDifficulty.HARD ? base * 1.5F : base;
                t.check(target.getHealth() == Math.max(0, 20 - damage), "bite damage " + (20 - target.getHealth()));
                double reachSq = shark instanceof EntityMegalodon || shark instanceof EntityDunkleosteus ? 6.25
                    : shark instanceof EntityTusoteuthis ? 16 : shark.width * shark.width + target.width;
                t.check(bite.distanceSq <= reachSq, "bite out of range " + bite.distanceSq);
                diver.gameMode(WorldSettings.GameType.CREATIVE);
            })
            .waitUntil("drops creative target", () -> shark.getAttackTarget() == null, 10)
            .succeed();
    }

    @GameTest(timeout = 175, description = "Shark checks the nearest swimmer before checking their health")
    public static void woundedSwimmer(TestContext t) {
        tank(t);
        EntityShark shark = t.spawnAt(EntityShark::new, 0, 2, -5, false);
        t.turnOff(shark, "swim");
        EntityPlayer near = t.player("Near", 0, 2)
            .entity();
        EntityPlayer far = t.player("Far", 0, 8)
            .entity();
        far.setHealth(12);
        near.setHealth(16);
        t.sequence()
            .waitTicks(12)
            .then(() -> {
                t.check(shark.getAttackTarget() == null, "skipped the nearer healthy player");
                t.check(near.isInWater() && far.isInWater(), "test divers left water");
                near.setHealth(15);
            })
            .waitUntil("chooses the swimmer at fifteen health", () -> shark.getAttackTarget() == near, 5)
            .waitUntil("catches the wounded swimmer", () -> near.getHealth() < 15, 120)
            .succeed();
    }

    @GameTest(description = "Shark contact requires a target. Blocking stops all three contact attacks.")
    public static void predatorContact(TestContext t) {
        tank(t);
        EntityShark shark = t.spawnAt(EntityShark::new, 0, 1, 0, false);
        EntityHelicoprion heli = t.spawnAt(EntityHelicoprion::new, -4, 1, 0, false);
        EntityXiphactinus xiph = t.spawnAt(EntityXiphactinus::new, 4, 1, 0, false);
        EntityPlayer player = t.player("Diver", 0, 0)
            .entity();
        contact(shark, player);
        t.check(player.getHealth() == 20, "unprovoked shark contact");
        shark.setAttackTarget(player);
        player.setItemInUse(new ItemStack(Items.iron_sword), 100);
        for (EntityOceanPredator fish : new EntityOceanPredator[] { shark, heli, xiph }) contact(fish, player);
        t.check(player.getHealth() == 20, "contact ignored blocking");
        player.clearItemInUse();
        contact(shark, player);
        t.check(player.getHealth() == 14, "shark contact");
        player.hurtResistantTime = 0;
        contact(heli, player);
        t.check(player.getHealth() == 8, "Helicoprion contact");
        player.hurtResistantTime = 0;
        contact(xiph, player);
        t.check(player.getHealth() == 3, "Xiphactinus contact");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 230, description = "Helicoprion and Megalodon both recognize Xiphactinus as prey")
    public static void xiphactinusPrey(TestContext t) {
        tank(t);
        EntityHelicoprion heli = t.spawnAt(EntityHelicoprion::new, -6, 4, -5, false);
        EntityMegalodon meg = t.spawnAt(EntityMegalodon::new, 6, 4, -5, false);
        EntityXiphactinus prey = t.spawnAt(EntityXiphactinus::new, 0, 4, 5, true);
        heli.getRNG()
            .setSeed(42);
        meg.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("both lock on", () -> heli.getAttackTarget() == prey && meg.getAttackTarget() == prey, 80)
            .waitUntil("one catches it", () -> prey.getHealth() < prey.getMaxHealth(), 140)
            .succeed();
    }

    @GameTest(description = "All nine predator skins survive saves and only select original textures")
    public static void predatorSkins(TestContext t) {
        skins(
            t,
            new EntityPanderodus(t.world()),
            "panderodus",
            "panderodus1",
            "panderodus2",
            "panderodus3",
            "panderodus4");
        skins(t, new EntityVertebrat(t.world()), "vertebrat", "vertebrat_brown", "vertebrat_blue", "vertebrat_orange");
        skins(t, new EntityMegapiranha(t.world()), "megapiranha", "megapiranha1", "megapiranha2", "megapiranha3");
        skins(
            t,
            new EntitySeaHorse(t.world()),
            "sea_horse",
            "sea_horse1",
            "sea_horse5",
            "sea_horse4",
            "sea_horse3",
            "sea_horse2");
        skins(t, new EntityAlligatorGar(t.world()), "gar", "gar", "gar4", "gar2", "gar3");
        skins(
            t,
            new EntityJellyfish(t.world()),
            "jellyfish",
            "jellyfish6",
            "jellyfish1",
            "jellyfish4",
            "jellyfish5",
            "jellyfish2",
            "jellyfish3");
        skins(
            t,
            new EntityAmmonita(t.world()),
            "ammonita",
            "ammonita1",
            "ammonita4",
            "ammonita6",
            "ammonita2",
            "ammonita3",
            "ammonita5");
        skins(t, new EntityReaverfish(t.world()), "reaverfish", "reaverfish_blue", "reaverfish_purple");
        skins(t, new EntityZapfin(t.world()), "zapfin", "zapfin1", "zapfin2", "zapfin3", "zapfin4");
        skins(t, new EntityCnidaria(t.world()), "cnidaria", "cnidaria2", "cnidaria", "cnidaria1");
        skins(
            t,
            new EntityElectrophorus(t.world()),
            "electrophorus",
            "electrophorus",
            "electrophorus2",
            "electrophorus3",
            "electrophorus4",
            "electrophorus5",
            "electrophorus6");
        skins(
            t,
            new EntitySeaPickle(t.world()),
            "sea_pickle",
            "sea_pickle2",
            "sea_pickle4",
            "sea_pickle6",
            "sea_pickle7",
            "sea_pickle3",
            "sea_pickle1",
            "sea_pickle5");
        skins(
            t,
            new EntitySeaSludge(t.world()),
            "sea_sludge",
            "sea_sludge1",
            "sea_sludge2",
            "sea_sludge3",
            "sea_sludge4",
            "sea_sludge5");
        skins(
            t,
            new EntityGiantClam(t.world()),
            "giant_clam",
            "giant_clam",
            "giant_clam8",
            "giant_clam10",
            "giant_clam6",
            "giant_clam5",
            "giant_clam4",
            "giant_clam7",
            "giant_clam2",
            "giant_clam3",
            "giant_clam9");
        skins(
            t,
            new EntityMegastar(t.world()),
            "megastar",
            "megastar1",
            "megastar2",
            "megastar3",
            "megastar4",
            "megastar5",
            "megastar6");
        skins(t, new EntityShark(t.world()), "shark", "shark", "shark2", "shark3");
        skins(t, new EntityHelicoprion(t.world()), "helicoprion", "helicoprion", "helicoprion2");
        skins(
            t,
            new EntityXiphactinus(t.world()),
            "xiphactinus",
            "xiphactinus1",
            "xiphactinus2",
            "xiphactinus3",
            "xiphactinus4");
        t.sequence()
            .succeed();
    }

    private static void skins(TestContext t, EntityVariantFish fish, String id, String... names) {
        ModelOceanFish model = new ModelOceanFish(id);
        java.util.Set<String> seen = new java.util.HashSet<>();
        fish.getRNG()
            .setSeed(42);
        for (int i = 0; i < 100; i++) {
            fish.onSpawnWithEgg(null);
            seen.add(fish.textureName());
        }
        for (String name : names) {
            t.check(seen.contains(name), "never rolled " + name);
            net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
            fish.writeEntityToNBT(tag);
            tag.setString("Texture", name);
            fish.readEntityFromNBT(tag);
            fish.writeEntityToNBT(tag);
            String path = model.getTextureResource(fish)
                .getResourcePath();
            t.check(
                name.equals(tag.getString("Texture")) && path.equals("textures/entities/" + name + ".png"),
                "lost " + name);
        }
    }

    @GameTest(description = "Blocking stops Bull Shark contact but Megalodon deals eight even through a block")
    public static void sharkContact(TestContext t) {
        tank(t);
        EntityBullShark bull = t.spawnAt(EntityBullShark::new, 0, 1, 0, false);
        EntityMegalodon meg = t.spawnAt(EntityMegalodon::new, 5, 1, 0, false);
        EntityPlayer player = t.player("Diver", 0, 0)
            .entity();
        player.setItemInUse(new ItemStack(Items.iron_sword), 100);
        contact(bull, player);
        t.check(player.getHealth() == 20, "blocked contact");
        contact(meg, player);
        t.check(player.getHealth() == 12, "jaw contact");
        player.clearItemInUse();
        player.hurtResistantTime = 0;
        contact(bull, player);
        t.check(player.getHealth() == 9 && !player.isPotionActive(Potion.poison), "unblocked contact");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 70, description = "Bull Sharks alert allies while Megalodon retaliates alone")
    public static void sharkAllies(TestContext t) {
        tank(t);
        EntityBullShark bull = t.spawnAt(EntityBullShark::new, -5, 4, -5, false);
        EntityBullShark ally = t.spawnAt(EntityBullShark::new, 5, 4, -5, false);
        EntityMegalodon meg = t.spawnAt(EntityMegalodon::new, -5, 4, 4, false);
        EntityMegalodon other = t.spawnAt(EntityMegalodon::new, 5, 4, 4, false);
        EntitySquid squid = t.spawnAt(EntitySquid::new, 0, 4, 0, true);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(bull.getAttackTarget() == null && meg.getAttackTarget() == null, "unprovoked attack");
                bull.attackEntityFrom(DamageSource.causeMobDamage(squid), 2);
                meg.attackEntityFrom(DamageSource.causeMobDamage(squid), 2);
            })
            .waitUntil(
                "retaliation",
                () -> bull.getAttackTarget() == squid && ally.getAttackTarget() == squid
                    && meg.getAttackTarget() == squid,
                20)
            .then(() -> t.check(other.getAttackTarget() == null, "Megalodon alerted ally"))
            .succeed();
    }

    @GameTest(timeout = 160, description = "Megalodon hunts Tuna, Bull Shark leaves it alone")
    public static void sharkDiet(TestContext t) {
        tank(t);
        EntityBullShark bull = t.spawnAt(EntityBullShark::new, -4, 4, -4, false);
        EntityMegalodon meg = t.spawnAt(EntityMegalodon::new, 4, 4, -4, false);
        EntityTuna tuna = t.spawnAt(EntityTuna::new, 0, 4, 5, true);
        meg.getRNG()
            .setSeed(42);
        t.always("Bull Shark ignores tuna", () -> bull.getAttackTarget() == null);
        t.sequence()
            .waitUntil("targets Tuna", () -> meg.getAttackTarget() == tuna, 80)
            .waitUntil("bites Tuna", () -> tuna.getHealth() < tuna.getMaxHealth(), 70)
            .succeed();
    }

    @GameTest(timeout = 50, description = "Megalodon follows a rowing creative player and stops when rowing stops")
    public static void sharkBoat(TestContext t) {
        tank(t);
        rowing(t, t.spawnAt(EntityMegalodon::new, 0, 7, -4, false));
    }

    @GameTest(timeout = 50, description = "Shark follows a rowing boat")
    public static void sharkRowing(TestContext t) {
        tank(t);
        rowing(t, t.spawnAt(EntityShark::new, 0, 7, -4, false));
    }

    @GameTest(timeout = 50, description = "Helicoprion follows a rowing boat")
    public static void helicoprionRowing(TestContext t) {
        tank(t);
        rowing(t, t.spawnAt(EntityHelicoprion::new, 0, 7, -4, false));
    }

    @GameTest(timeout = 50, description = "Xiphactinus follows a rowing boat")
    public static void xiphactinusRowing(TestContext t) {
        tank(t);
        rowing(t, t.spawnAt(EntityXiphactinus::new, 0, 7, -4, false));
    }

    private static void rowing(TestContext t, EntityOceanPredator shark) {
        t.turnOff(shark, "swim");
        // Et Futurum can replace the vanilla boat during the join event. Ride the actual boat.
        t.world()
            .spawnEntityInWorld(new EntityBoat(t.world(), t.x(0), t.y(10.6), t.z(0)));
        Entity boat = null;
        for (Object e : t.world()
            .getEntitiesWithinAABB(Entity.class, shark.boundingBox.expand(5, 5, 5))) {
            if (BoatRegistry.isBoat((Entity) e)) boat = (Entity) e;
        }
        t.check(boat != null, "no boat in the water");
        t.onEnd(boat::setDead);
        TestPlayer rower = t.player("Rower", 0, 0)
            .gameMode(WorldSettings.GameType.CREATIVE)
            .ride(boat);
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                t.check(!"boat".equals(t.activity(shark)), "follows stationary boat");
                rower.steer(1, 0);
            })
            .waitUntil("follows rower", () -> "boat".equals(t.activity(shark)), 20)
            .then(() -> rower.steer(0, 0))
            .waitUntil("stops following", () -> !"boat".equals(t.activity(shark)), 15)
            .succeed();
    }

    @GameTest(timeout = 155, description = "A Megalodon can turn and dive past a reef without clipping the bank")
    public static void reefTurn(TestContext t) {
        reefEscape(t, 2, false);
    }

    @GameTest(timeout = 155, description = "A Megalodon with no room to turn backs away from a reef and levels out")
    public static void reefBackup(TestContext t) {
        // A level destination keeps the shark pinned until it reverses. A deeper one allows a diving turn.
        reefEscape(t, 6, true);
    }

    private static void reefEscape(TestContext t, int goalY, boolean expectBackup) {
        t.fill(-16, 0, -16, 16, 18, 16, Blocks.water);
        // Full blocks stand in for the sand bank, the ledge under its nose and one coral block.
        t.fill(2, 0, -4, 4, 7, 4, Blocks.stone);
        t.fill(1, 0, -2, 1, 5, -1, Blocks.stone);
        t.setBlock(1, 6, -3, Blocks.stone);
        t.player("Watcher", 18, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityMegalodon shark = t.spawnAt(EntityMegalodon::new, 0, 6, -.55, false);
        t.turnOff(shark, "swim");
        double gx = t.x(-9.5), gy = t.y(goalY), gz = t.z(.5);
        shark.rotationYaw = shark.rotationYawHead = shark.renderYawOffset = 234.22668F;
        shark.rotationPitch = 21.797276F;
        double heading = Math.toRadians(shark.rotationYaw);
        BodyClearance<EntityMegalodon> clearance = EntityMegalodon.BEHAVIOR.clearance();
        t.always(
            "body and tail stay clear during the turn and dive",
            () -> t.tick() < 3 || clearance.fitsAt(shark, clearance.pose(shark)));
        t.always(
            "no recovery speed spike",
            () -> t.tick() < 3 || shark.getDistanceSq(shark.prevPosX, shark.prevPosY, shark.prevPosZ) < .32 * .32);
        t.sequence()
            .waitTicks(1)
            .then(() -> {
                // Start against the bank with the residual sideways velocity of the stalled swim.
                shark.setPosition(t.x(-.000001), t.y(6), t.z(-.55119742));
                shark.motionX = 0;
                shark.motionY = -.005;
                shark.motionZ = -.117019;
                t.check(
                    Controls.of(shark)
                        .navigation()
                        .moveTo(gx, gy, gz, 1),
                    "route unavailable");
            })
            .waitUntil("leaves the bank", () -> shark.posX < t.x(-3), 70)
            .then(() -> {
                if (expectBackup) {
                    // Project displacement onto the original tail direction.
                    double retreat = (shark.posX - t.x(0)) * Math.sin(heading)
                        - (shark.posZ - t.z(-.55)) * Math.cos(heading);
                    t.check(retreat > 1, "did not back away from the reef");
                    t.check(Math.abs(shark.rotationPitch) < 15, "kept its diving angle through recovery");
                }
            })
            .waitUntil("reaches open water", () -> shark.getDistanceSq(gx, gy, gz) < 4, 65)
            .waitTicks(12)
            .succeed();
    }

    @GameTest(description = "Shark skins persist and both player catches include the guaranteed drops")
    public static void sharkCatch(TestContext t) {
        EntityPlayer player = t.player("Angler", 9, 0)
            .entity();
        EntityBullShark bull = t.spawn(EntityBullShark::new, 0, 0);
        bull.getRNG()
            .setSeed(4640);
        bull.onSpawnWithEgg(null);
        bull = Reload.of(t, bull);
        t.check(
            bull.alternateTexture() && new ModelOceanFish("bullshark").getTextureResource(bull)
                .getResourcePath()
                .endsWith("/bullshark2.png"),
            "variant lost");
        t.check(bull.getHealth() == 30 && bull.getTotalArmorValue() == 5, "Bull Shark stats");
        bull.attackEntityFrom(DamageSource.causePlayerDamage(player), 400);
        int teeth = count(bull, SeaMonstersItems.TOOTH);
        t.check(
            (teeth == 1 || teeth == 3 || teeth == 5) && count(bull, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH) >= 3
                && count(bull, SeaMonstersItems.FISH_SCALE) >= 2,
            "Bull Shark loot");
        EntityMegalodon meg = t.spawn(EntityMegalodon::new, 5, 0);
        t.check(meg.getHealth() == 150 && meg.getTotalArmorValue() == 10, "Megalodon stats");
        meg.getRNG()
            .setSeed(42);
        meg.attackEntityFrom(DamageSource.causePlayerDamage(player), 400);
        int meat = count(meg, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        t.check(
            (meat == 9 || meat == 11) && count(meg, Item.getItemFromBlock(SeaMonstersItems.MEGALODON_JAW)) == 1,
            "Megalodon loot meat=" + meat
                + " jaw="
                + count(meg, Item.getItemFromBlock(SeaMonstersItems.MEGALODON_JAW))
                + " health="
                + meg.getHealth());
        t.sequence()
            .succeed();
    }

    @GameTest(description = "The original trophy bakes and the jaw opening and four colliders rotate with placement")
    public static void jaw(TestContext t) {
        BlockOceanTrophy jaw = SeaMonstersItems.MEGALODON_JAW;
        TrophyGeometry.Vertex[][] mesh = TrophyGeometry.load("megalodon_jaw", 4);
        EntityPlayer player = t.player("Builder", 4, 0)
            .entity();
        int x = (int) Math.floor(t.x(0)), y = (int) t.y(0), z = (int) Math.floor(t.z(0));
        t.fill(0, 0, 0, 0, 0, 0, jaw);
        for (int i = 0; i < 4; i++) {
            player.rotationYaw = i * 90;
            jaw.onBlockPlacedBy(t.world(), x, y, z, player, new ItemStack(jaw));
            t.check(
                t.world()
                    .getBlockMetadata(x, y, z) == i && mesh[i].length == 1200,
                "jaw facing " + i
                    + " got "
                    + t.world()
                        .getBlockMetadata(x, y, z)
                    + " vertices "
                    + mesh[i].length);
            java.util.List<AxisAlignedBB> boxes = new java.util.ArrayList<>();
            jaw.addCollisionBoxesToList(
                t.world(),
                x,
                y,
                z,
                AxisAlignedBB.getBoundingBox(x - 2, y, z - 2, x + 3, y + 2, z + 3),
                boxes,
                player);
            t.check(boxes.size() == 4, "missing colliders");
            for (AxisAlignedBB box : boxes)
                t.check(!box.isVecInside(Vec3.createVectorHelper(x + .5, y + 1, z + .5)), "blocked mouth");
            if (i > 0) {
                AxisAlignedBB top = boxes.get(3);
                t.check(
                    i == 1 ? top.minX > x + .5 : i == 2 ? top.minZ > z + .5 : top.maxX < x + .5,
                    "wrong jaw rotation");
                for (int j = 0; j < mesh[i].length; j++) {
                    TrophyGeometry.Vertex a = mesh[i - 1][j], b = mesh[i][j];
                    t.check(
                        Math.abs(a.x - b.z) + Math.abs(a.z + b.x - 1) + Math.abs(a.y - b.y) < .0001,
                        "misaligned mesh");
                }
            }
        }
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 300, description = "Octus pursues, bites and releases a diver")
    public static void octusHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityOctus::new, 0, 2, -4, false), 2);
    }

    @GameTest(timeout = 300, description = "Anomalocaris pursues, bites and releases a diver")
    public static void anomalocarisHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityAnomalocaris::new, 0, 2, -4, false), 6);
    }

    @GameTest(timeout = 300, description = "Panderodus pursues, bites and releases a diver")
    public static void panderodusHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityPanderodus::new, 0, 2, -4, false), 3);
    }

    @GameTest(timeout = 300, description = "Vertebrat pursues, bites and releases a diver")
    public static void vertebratHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityVertebrat::new, 0, 2, -4, false), 3);
    }

    @GameTest(timeout = 300, description = "Cookie Cutter Shark pursues, bites and releases a diver")
    public static void cookieCutterSharkHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityCookieCutterShark::new, 0, 2, -4, false), 8);
    }

    @GameTest(timeout = 300, description = "Megapiranha pursues, bites and releases a diver")
    public static void megapiranhaHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityMegapiranha::new, 0, 2, -4, false), 4);
    }

    @GameTest(timeout = 300, description = "Puffer pursues, bites and releases a diver")
    public static void pufferHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityPuffer::new, 0, 2, -4, false), 5);
    }

    @GameTest(timeout = 250, description = "Panderodus kills a Goldfish without an attack clip")
    public static void goldfishHunt(TestContext t) {
        tank(t);
        EntityGoldfish prey = t.spawnAt(EntityGoldfish::new, 0, 4, 4, false);
        t.turnOff(prey, "swim");
        EntityPanderodus hunter = t.spawnAt(EntityPanderodus::new, 0, 4, -4, false);
        hunter.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("tracks goldfish", () -> hunter.getAttackTarget() == prey, 65)
            .waitUntil("lethal bite", () -> prey.getHealth() == 0, 160)
            .succeed();
    }

    @GameTest(timeout = 250, description = "Cookie Cutter Shark hunts Puffer, which initially ignores the shark")
    public static void pufferPrey(TestContext t) {
        tank(t);
        EntityPuffer prey = t.spawnAt(EntityPuffer::new, 0, 4, 4, false);
        t.turnOff(prey, "swim");
        EntityCookieCutterShark hunter = t.spawnAt(EntityCookieCutterShark::new, 0, 4, -4, false);
        hunter.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("tracks puffer", () -> hunter.getAttackTarget() == prey, 65)
            .then(() -> t.check(prey.getAttackTarget() == null, "unprovoked Puffer"))
            .waitUntil("bite", () -> prey.getHealth() < prey.getMaxHealth(), 155)
            .waitUntil("retaliation", () -> prey.getAttackTarget() == hunter, 15)
            .succeed();
    }

    @GameTest(description = "Diagonal pursuit cannot push a target away before contact")
    public static void diagonalPush(TestContext t) {
        tank(t);
        EntityCookieCutterShark hunter = t.spawnAt(EntityCookieCutterShark::new, 0, 3, 0, false);
        EntityPlayer target = t.player("Diver", 5, 5)
            .entity();
        hunter.setAttackTarget(target);
        target.setPosition(hunter.posX + 1.05, hunter.posY, hunter.posZ + 1.05);
        hunter.applyEntityCollision(target);
        t.check(hunter.motionX == 0 && hunter.motionZ == 0, "repelled outside bite range");
        target.setPosition(hunter.posX + .8, hunter.posY, hunter.posZ + .8);
        hunter.applyEntityCollision(target);
        t.check(hunter.motionX < 0 && hunter.motionZ < 0, "no push on overlap");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 300, description = "Sea Snake pursues, bites and releases a diver")
    public static void seaSnakeHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntitySeaSnake::new, 0, 2, -4, false), 5);
    }

    @GameTest(timeout = 300, description = "Eurypterid pursues, bites and releases a diver")
    public static void eurypteridHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityEurypterid::new, 0, 2, -4, false), 5);
    }

    @GameTest(timeout = 300, description = "Ammonite pursues, bites and releases a diver")
    public static void ammonitaHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityAmmonita::new, 0, 2, -4, false), 5);
    }

    @GameTest(timeout = 300, description = "Orthoceras pursues, bites and releases a diver")
    public static void orthocerasHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityOrthoceras::new, 0, 2, -4, false), 7);
    }

    @GameTest(timeout = 300, description = "Reaverfish pursues, bites and releases a diver")
    public static void reaverfishHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityReaverfish::new, 0, 2, -4, false), 6);
    }

    @GameTest(description = "Five swimmers can be captured and released without trapping them in the wall")
    public static void coastalBuckets(TestContext t) {
        tank(t);
        EntityPlayerMP p = t.player("Collector", 5, 5)
            .entity();
        bucket(t, p, t.spawnAt(EntitySeaHorse::new, -8, 2, 3, false), SeaMonstersItems.SEA_HORSE_BUCKET, -8);
        bucket(t, p, t.spawnAt(EntityAlligatorGar::new, -4, 2, 3, false), SeaMonstersItems.ALLIGATOR_GAR_BUCKET, -4);
        bucket(t, p, t.spawnAt(EntityJellyfish::new, 0, 2, 3, false), SeaMonstersItems.JELLYFISH_BUCKET, 0);
        bucket(t, p, t.spawnAt(EntitySeaSnake::new, 4, 2, 3, false), SeaMonstersItems.SEA_SNAKE_BUCKET, 4);
        bucket(t, p, t.spawnAt(EntityEurypterid::new, 8, 2, 3, false), SeaMonstersItems.EURYPTERID_BUCKET, 8);
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 275, description = "Alligator Gar ignores a diver who hits it and hunts a Glow Fish instead")
    public static void garHunt(TestContext t) {
        tank(t);
        EntityAlligatorGar gar = t.spawnAt(EntityAlligatorGar::new, 0, 3, -4, false);
        EntityPlayer diver = t.player("Diver", 2, -4)
            .entity();
        contact(gar, diver);
        t.check(diver.getHealth() == 20, "gar contact");
        gar.attackEntityFrom(DamageSource.causePlayerDamage(diver), 2);
        t.always("no retaliation", () -> gar.getAttackTarget() != diver);
        huntGlowFish(t, gar);
    }

    @GameTest(timeout = 90, description = "Reaverfish follows the input of a rowing player")
    public static void reaverRowing(TestContext t) {
        tank(t);
        rowing(t, t.spawnAt(EntityReaverfish::new, 0, 7, -4, false));
    }

    @GameTest(timeout = 300, description = "Zapfin pursues, bites and releases a diver")
    public static void zapfinHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityZapfin::new, 0, 2, -4, false), 3);
    }

    @GameTest(timeout = 300, description = "Cnidaria pursues, bites and releases a diver")
    public static void cnidariaHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityCnidaria::new, 0, 2, -4, false), 4);
    }

    @GameTest(timeout = 300, description = "Sea Phantom pursues, bites and releases a diver")
    public static void seaPhantomHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntitySeaPhantom::new, 0, 2, -4, false), 5);
    }

    @GameTest(timeout = 300, description = "Electrophorus pursues, bites and releases a diver")
    public static void electrophorusHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityElectrophorus::new, 0, 2, -4, false), 5);
    }

    @GameTest(description = "Free Maka Maka dives and turns about its center with the attack pivot untouched")
    public static void makaTurn(TestContext t) {
        EntityMakaMakaSwim fish = new EntityMakaMakaSwim(t.world());
        ModelOceanFish model = new ModelOceanFish("maka_maka_swim");
        BakedGeoModel geometry = model.getBakedModel(fish);
        for (int pitch : new int[] { -45, 45 }) {
            ModelPose pose = ModelPose.create(geometry);
            fish.prevRotationPitch = fish.rotationPitch = pitch;
            fish.prevRotationYawHead = fish.rotationYawHead = 30;
            fish.prevRenderYawOffset = fish.renderYawOffset = 0;
            model.setCustomAnimations(fish, 1, pose, 1);
            org.joml.Matrix4f matrix = GeoModelRenderer.captureTransforms(geometry, pose)
                .getBone("bone")
                .get()
                .geometryMatrix();
            Vector3f center = matrix.transformPosition(new Vector3f(0, .25F, 0));
            Vector3f nose = matrix.transformDirection(new Vector3f(0, 0, -1));
            t.check(center.distance(0, .25F, 0) < .001F, "orbit " + center);
            t.check(nose.y * pitch < -25 && nose.x > .3F, "wrong turn " + nose);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Seafloor models, textures and all their controller clips resolve from the original jar")
    public static void bottomAssets(TestContext t) {
        bottomModel(t, new EntityCrab(t.world()), "crab", "idle", "walk", "aggressive", "attack");
        bottomModel(t, new EntityYetiCrab(t.world()), "yeti_crab", "idle", "walk", "aggressive", "attack");
        bottomModel(t, new EntitySeaPickle(t.world()), "sea_pickle", "idle", "walk");
        bottomModel(t, new EntitySeaSludge(t.world()), "sea_sludge", "idle", "walk");
        bottomModel(t, new EntitySeaUrchin(t.world()), "sea_urchin", "idle");
        bottomModel(t, new EntityGiantClam(t.world()), "giant_clam", "idle", "open");
        bottomModel(t, new EntityMegastar(t.world()), "megastar", "idle", "walk", "attack");
        bottomModel(t, new EntityBathotrap(t.world()), "bathotrap", "idle", "attack", "death");
        bottomModel(t, new EntityMakaMakaInGround(t.world()), "maka_maka_digin", "idle", "spawn");
        bottomModel(t, new EntityMakaMaka(t.world()), "maka_maka", "spawn", "idle", "attack");
        bottomModel(t, new EntityMakaMakaSwim(t.world()), "maka_maka_swim", "idle", "swim", "attack");
        t.sequence()
            .succeed();
    }

    private static void bottomModel(TestContext t, EntityVariantFish fish, String id, String... clips) {
        ModelOceanFish model = new ModelOceanFish(id);
        t.check(model.getBakedModel(fish) != null, id + " model");
        for (String clip : clips)
            t.check(model.getBakedAnimation(fish, "animation." + id + "." + clip) != null, id + " " + clip);
        t.check(
            fish.getAnimatableInstanceCache()
                .getManagerForId(fish.getEntityId())
                .getAnimationControllers()
                .containsKey("movement"),
            id + " movement");
        try (java.io.InputStream texture = industries.angelic.depensurer.api.DepEnsurerAPI.open(
            "mobrewindseamonsters",
            "thalassophobia",
            "assets/thalassophobia/" + model.getTextureResource(fish)
                .getResourcePath())) {
            t.check(texture != null && texture.read() == 137, id + " texture");
        } catch (java.io.IOException e) {
            t.fail(e.toString());
        }
    }

    @GameTest(description = "A player can cook the raw crab dropped by either species")
    public static void crabDinner(TestContext t) {
        EntityPlayer player = t.player("Cook", 8, 0)
            .entity();
        for (EntitySeafloor crab : new EntitySeafloor[] { t.spawn(EntityCrab::new, -3, 0),
            t.spawn(EntityYetiCrab::new, 3, 0) }) {
            crab.attackEntityFrom(DamageSource.causePlayerDamage(player), 200);
            t.check(count(crab, SeaMonstersItems.RAW_CRAB) == 1, "raw crab");
        }
        ItemStack cooked = FurnaceRecipes.smelting()
            .getSmeltingResult(new ItemStack(SeaMonstersItems.RAW_CRAB));
        t.check(cooked != null && cooked.getItem() == SeaMonstersItems.COOKED_CRAB, "cooked crab");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 350, description = "Crab climbs one submerged step without swimming over the seabed")
    public static void crabStep(TestContext t) {
        tank(t);
        t.fill(-14, 0, 0, 14, 0, 14, Blocks.sandstone);
        EntityCrab crab = t.spawn(EntityCrab::new, 0, -4);
        EntitySeaPickle prey = t.spawnAt(EntitySeaPickle::new, 0, 1, 4, false);
        t.turnOff(prey, "stroll");
        crab.getRNG()
            .setSeed(42);
        t.always("stays near floor", () -> crab.posY < t.y(2));
        t.sequence()
            .waitUntil("climbs", () -> crab.posZ > t.z(0) && crab.posY >= t.y(1), 245)
            .waitUntil("catches prey", () -> prey.getHealth() < 10, 95)
            .succeed();
    }

    @GameTest(timeout = 300, description = "A free Maka Maka hunts a diver without a seafloor path")
    public static void makaHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityMakaMakaSwim::new, 0, 2, -4, false), 7);
    }

    @GameTest(description = "Five seafloor animals survive bucket capture and release")
    public static void bottomBuckets(TestContext t) {
        tank(t);
        EntityPlayerMP p = t.player("Collector", 5, 5)
            .entity();
        bucket(t, p, t.spawnAt(EntityCrab::new, -8, 2, 3, false), SeaMonstersItems.CRAB_BUCKET, -8);
        bucket(t, p, t.spawnAt(EntityYetiCrab::new, -4, 2, 3, false), SeaMonstersItems.YETI_CRAB_BUCKET, -4);
        bucket(t, p, t.spawnAt(EntitySeaPickle::new, 0, 2, 3, false), SeaMonstersItems.SEA_PICKLE_BUCKET, 0);
        bucket(t, p, t.spawnAt(EntitySeaSludge::new, 4, 2, 3, false), SeaMonstersItems.SEA_SLUDGE_BUCKET, 4);
        bucket(t, p, t.spawnAt(EntitySeaUrchin::new, 8, 2, 3, false), SeaMonstersItems.SEA_URCHIN_BUCKET, 8);
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 330, description = "Both crabs walk the bottom and catch a Sea Pickle")
    public static void crabHunt(TestContext t) {
        tank(t);
        EntityCrab crab = t.spawn(EntityCrab::new, -6, -3);
        EntityYetiCrab yeti = t.spawn(EntityYetiCrab::new, 6, -3);
        EntitySeaPickle left = t.spawn(EntitySeaPickle::new, -6, 3);
        EntitySeaPickle right = t.spawn(EntitySeaPickle::new, 6, 3);
        t.turnOff(left, "stroll");
        t.turnOff(right, "stroll");
        t.always("no floating", () -> crab.posY < t.y(.2) && yeti.posY < t.y(.2));
        t.sequence()
            .waitUntil("both hunt", () -> crab.getAttackTarget() == left && yeti.getAttackTarget() == right, 80)
            .waitUntil("both bite", () -> left.getHealth() < 10 && right.getHealth() < 10, 230)
            .succeed();
    }

    @GameTest(timeout = 200, description = "Megastar stalks a diver along the bottom")
    public static void megastarHunt(TestContext t) {
        tank(t);
        EntityMegastar star = t.spawn(EntityMegastar::new, 0, -4);
        EntityPlayer diver = t.player("Diver", 0, 3)
            .entity();
        t.sequence()
            .waitUntil("targets diver", () -> star.getAttackTarget() == diver, 55)
            .waitUntil("catches diver", () -> diver.getHealth() < 20, 140)
            .succeed();
    }

    @GameTest(timeout = 230, description = "Clam and urchin settle without wandering or chasing")
    public static void sessile(TestContext t) {
        tank(t);
        EntityGiantClam clam = t.spawnAt(EntityGiantClam::new, 3, 3, 0, false);
        EntitySeaUrchin urchin = t.spawnAt(EntitySeaUrchin::new, -3, 3, 0, false);
        t.sequence()
            .waitUntil("on seabed", () -> clam.onGround && urchin.onGround, 175)
            .waitTicks(30)
            .then(
                () -> t.check(
                    Math.abs(clam.posX - t.x(3)) < .01 && Math.abs(urchin.posX - t.x(-3)) < .01
                        && clam.getBoundingBox() != null
                        && clam.getAttackTarget() == null,
                    "drifted or clam lost solid shell"))
            .succeed();
    }

    @GameTest(description = "Clam gives one pearl and saves its ten minute cooldown")
    public static void clamHarvest(TestContext t) {
        tank(t);
        EntityGiantClam clam = t.spawn(EntityGiantClam::new, 0, 0);
        EntityPlayer p = t.player("Pearl", 2, 0)
            .entity();
        clam.captureDrops = true;
        p.interactWith(clam);
        p.interactWith(clam);
        t.check(
            count(clam, SeaMonstersItems.PEARL) + count(clam, SeaMonstersItems.BLACK_PEARL) == 1,
            "wrong pearl count");
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        clam.writeEntityToNBT(tag);
        t.check(tag.getInteger("PearlTicks") == 12000, "cooldown length");
        EntityGiantClam reload = new EntityGiantClam(t.world());
        reload.readEntityFromNBT(tag);
        reload.captureDrops = true;
        p.interactWith(reload);
        t.check(reload.capturedDrops.isEmpty(), "second pearl on reload");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Sludge trades aquatic grass and lily pads for slimeballs")
    public static void sludgeMeal(TestContext t) {
        tank(t);
        EntitySeaSludge sludge = t.spawn(EntitySeaSludge::new, 0, 0);
        EntityPlayer p = t.player("Feed", 2, 0)
            .entity();
        sludge.captureDrops = true;
        p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(Blocks.waterlily, 2));
        t.check(
            p.interactWith(sludge) && p.getHeldItem().stackSize == 1 && count(sludge, Items.slime_ball) == 1,
            "meal");
        sludge.capturedDrops.clear();
        p.capabilities.isCreativeMode = true;
        t.check(
            p.interactWith(sludge) && p.getHeldItem().stackSize == 1 && count(sludge, Items.slime_ball) == 1,
            "creative meal");
        p.capabilities.isCreativeMode = false;
        sludge.capturedDrops.clear();
        p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(Blocks.tallgrass, 1, 1));
        t.check(!p.interactWith(sludge) && p.getHeldItem() != null && sludge.capturedDrops.isEmpty(), "ate land grass");

        sludgeFood(t, sludge, p, "etfuturum", "seagrass", 0);
        sludgeFood(t, sludge, p, "biomic", "seagrass", 0, 1, 2);
        sludgeFood(t, sludge, p, "biomic", "port_seagrass", 0, 4, 8, 9);
        sludgeFood(t, sludge, p, "biomic", "port_matted_seagrass", 0);
        sludgeFood(t, sludge, p, "biomic", "flowering_lily_pad", 0);
        sludgeFood(t, sludge, p, "biomic", "giant_lily_pad", 0);
        sludgeFood(t, sludge, p, "plantmegapack", "oceanCommonEelgrass", 0);
        sludgeFood(t, sludge, p, "plantmegapack", "riverEelgrass", 0);
        sludgeFood(t, sludge, p, "plantmegapack", "waterDwarfHairGrass", 0);
        sludgeFood(t, sludge, p, "plantmegapack", "waterMondoGrass", 0);
        sludgeFood(t, sludge, p, "plantmegapack", "floatingWaterLily", 0, 1);
        t.sequence()
            .succeed();
    }

    private static void sludgeFood(TestContext t, EntitySeaSludge sludge, EntityPlayer p, String mod, String name,
        int... variants) {
        Item food = GameRegistry.findItem(mod, name);
        if (food == null) return;
        for (int meta : variants) {
            sludge.capturedDrops.clear();
            p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(food, 1, meta));
            t.check(
                p.interactWith(sludge) && p.getHeldItem() == null && count(sludge, Items.slime_ball) == 1,
                mod + ":" + name + " metadata " + meta);
        }
    }

    @GameTest(description = "Urchins sting unguarded divers, crabs only pinch their target")
    public static void seafloorContact(TestContext t) {
        tank(t);
        EntitySeaUrchin urchin = t.spawn(EntitySeaUrchin::new, 0, 0);
        EntityCrab crab = t.spawn(EntityCrab::new, 4, 0);
        EntityPlayer p = t.player("Diver", 1, 0)
            .entity();
        contact(crab, p);
        t.check(p.getHealth() == 20, "neutral crab pinched");
        crab.setAttackTarget(p);
        contact(crab, p);
        t.check(p.getHealth() == 18, "crab contact");
        p.hurtResistantTime = 0;
        p.setItemInUse(new ItemStack(Items.iron_sword), 100);
        contact(urchin, p);
        t.check(p.getHealth() == 18, "blocked sting");
        p.clearItemInUse();
        contact(urchin, p);
        t.check(p.getHealth() < 18, "no sting");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 80, description = "Bathotrap draws in wet prey and survival divers, sparing creative divers")
    public static void trapPull(TestContext t) {
        tank(t);
        EntityBathotrap trap = t.spawn(EntityBathotrap::new, 0, 0);
        EntityPlayer p = t.player("Diver", 7, 0)
            .entity();
        TestPlayer creative = t.player("Observer", -7, 0);
        creative.gameMode(WorldSettings.GameType.CREATIVE);
        EntityGlowFish fish = t.spawn(EntityGlowFish::new, 0, 4);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(fish.posZ < t.z(3.7), "fish not pulled");
                t.check(p.motionX < -.05 || p.posX < t.x(6.9), "diver not pulled");
                t.check(creative.entity().motionX == 0 && creative.entity().posX == t.x(-7), "creative pulled");
                t.check(trap.posX == t.x(0) && trap.posZ == t.z(0), "trap moved");
            })
            .succeed();
    }

    @GameTest(description = "Maka Maka emerges on damage, reburies on a kill and swims when defeated")
    public static void makaCycle(TestContext t) {
        tank(t);
        EntityMakaMakaInGround buried = t.spawn(EntityMakaMakaInGround::new, 0, 0);
        buried.setCustomNameTag("Hunter");
        EntityPlayer p = t.player("Diver", 4, 0)
            .entity();
        DamageSource strike = DamageSource.causePlayerDamage(p);
        buried.attackEntityFrom(strike, 2);
        EntityMakaMaka raised = nextForm(t, buried, EntityMakaMaka.class);
        EntitySeaPickle prey = t.spawn(EntitySeaPickle::new, 1, 0);
        prey.setHealth(1);
        raised.attackEntityAsMob(prey);
        EntityMakaMakaInGround hidden = nextForm(t, raised, EntityMakaMakaInGround.class);
        hidden.attackEntityFrom(strike, 1);
        EntityMakaMaka second = nextForm(t, hidden, EntityMakaMaka.class);
        second.attackEntityFrom(strike, 100);
        EntityMakaMakaSwim swimmer = nextForm(t, second, EntityMakaMakaSwim.class);
        t.check(swimmer.getHealth() == 40 && swimmer.posY == t.y(1.5), "wrong final form");
        swimmer.setDead();
        t.sequence()
            .succeed();
    }

    private static <E extends EntityOceanFish> E nextForm(TestContext t, EntityOceanFish previous, Class<E> type) {
        t.check(previous.isDead, "old form still present " + previous);
        java.util.List<?> found = t.world()
            .getEntitiesWithinAABB(type, previous.boundingBox.expand(3, 3, 3));
        // The chunk retains discarded forms until the end of the tick.
        found.removeIf(entity -> ((Entity) entity).isDead);
        t.check(found.size() == 1, "expected one " + type + " got " + found.size());
        E next = type.cast(found.get(0));
        t.check("Hunter".equals(next.getCustomNameTag()) && next.isNoDespawnRequired(), "lost name or persistence");
        return next;
    }

    @GameTest(description = "Zapfin survives a bucket round trip")
    public static void zapfinBucket(TestContext t) {
        tank(t);
        bucket(
            t,
            t.player("Collector", 5, 5)
                .entity(),
            t.spawnAt(EntityZapfin::new, 0, 2, 3, false),
            SeaMonstersItems.ZAPFIN_BUCKET,
            0);
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Electric contact respects blocking, immunity, both strengths and milk")
    public static void shockContact(TestContext t) {
        tank(t);
        EntityPlayer p = t.player("Diver", 2, 0)
            .entity();
        Potion shock = PotionElectricShock.instance;
        for (EntityElectricFish mob : new EntityElectricFish[] { t.spawnAt(EntityZapfin::new, -6, 2, 0, false),
            t.spawnAt(EntityCnidaria::new, -2, 2, 0, false), t.spawnAt(EntitySeaPhantom::new, 2, 2, 0, false),
            t.spawnAt(EntityElectrophorus::new, 6, 2, 0, false) }) {
            mob.addPotionEffect(new PotionEffect(shock.id, 60, 0));
            t.check(!mob.isPotionActive(shock), "electric swimmer shocked");
            p.setItemInUse(new ItemStack(Items.iron_sword), 100);
            contact(mob, p);
            t.check(!p.isPotionActive(shock) && p.getHealth() == 20, "shock through sword");
            p.clearItemInUse();
            contact(mob, p);
            boolean strong = mob instanceof EntitySeaPhantom || mob instanceof EntityElectrophorus;
            PotionEffect active = p.getActivePotionEffect(shock);
            t.check(
                active != null && active.getDuration() == (strong ? 100 : 60)
                    && active.getAmplifier() == (strong ? 1 : 0)
                    && p.getHealth() == (strong ? 17 : 18),
                "wrong contact for " + mob.getClass()
                    .getSimpleName());
            p.hurtResistantTime = 0;
            p.getRNG()
                .setSeed(4640);
            active.onUpdate(p);
            t.check(p.getHealth() == (strong ? 15 : 17), "shock tick");
            Items.milk_bucket.onEaten(new ItemStack(Items.milk_bucket), t.world(), p);
            t.check(!p.isPotionActive(shock), "milk failed");
            p.hurtResistantTime = 0;
            p.setHealth(20);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Natural Toxin can be eaten at full hunger and kills a survival player")
    public static void naturalToxin(TestContext t) {
        EntityPlayer p = t.player("Taster", 0, 0)
            .entity();
        ItemStack toxin = new ItemStack(SeaMonstersItems.NATURAL_TOXIN);
        toxin.useItemRightClick(t.world(), p);
        t.check(p.isUsingItem(), "refused toxin");
        toxin.onFoodEaten(t.world(), p);
        t.check(!p.isEntityAlive(), "survived toxin");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Sea Snake and Eurypterid poison for different durations, blocking prevents both")
    public static void coastalPoison(TestContext t) {
        tank(t);
        EntityPlayer p = t.player("Diver", 2, 0)
            .entity();
        for (EntityOceanPredator mob : new EntityOceanPredator[] { t.spawnAt(EntitySeaSnake::new, -4, 2, 0, false),
            t.spawnAt(EntityEurypterid::new, 4, 2, 0, false) }) {
            p.setItemInUse(new ItemStack(Items.iron_sword), 100);
            contact(mob, p);
            t.check(p.getHealth() == 20 && !p.isPotionActive(Potion.poison), "blocked");
            p.clearItemInUse();
            contact(mob, p);
            boolean snake = mob instanceof EntitySeaSnake;
            t.check(
                p.getHealth() == (snake ? 17 : 16) && p.isPotionActive(Potion.poison)
                    && p.getActivePotionEffect(Potion.poison)
                        .getDuration() == (snake ? 200 : 40)
                    && p.getActivePotionEffect(Potion.poison)
                        .getAmplifier() == 0,
                "poison and contact");
            p.hurtResistantTime = 0;
            p.setHealth(20);
            p.removePotionEffect(Potion.poison.id);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Ammonite ink blinds the Ammonite while the diver takes contact damage")
    public static void ink(TestContext t) {
        tank(t);
        EntityPlayer p = t.player("Diver", 2, 0)
            .entity();
        EntityAmmonita mob = t.spawnAt(EntityAmmonita::new, -4, 2, 0, false);
        for (int i = 4640; i < 4700 && !mob.isPotionActive(Potion.blindness); i++) {
            mob.getRNG()
                .setSeed(i);
            mob.onCollideWithPlayer(p);
        }
        t.check(
            mob.isPotionActive(Potion.blindness) && mob.getActivePotionEffect(Potion.blindness)
                .getDuration() == 100,
            "ink");
        t.check(p.getHealth() == 17 && !p.isPotionActive(Potion.blindness), "diver");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 280, description = "Sea Snake and Eurypterid survive on land while Sea Horse withers")
    public static void coastalStranding(TestContext t) {
        t.player("Watcher", 10, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntitySeaSnake snake = t.spawn(EntitySeaSnake::new, -4, 0);
        EntityEurypterid bug = t.spawn(EntityEurypterid::new, 0, 0);
        EntitySeaHorse horse = t.spawn(EntitySeaHorse::new, 4, 0);
        t.sequence()
            .waitTicks(225)
            .then(() -> {
                t.check(snake.getHealth() == 20 && bug.getHealth() == 15, "unexpected stranding damage");
                t.check(horse.getHealth() < 5, "horse did not wither");
            })
            .succeed();
    }

    @GameTest(description = "Jellyfish jelly and a loaf craft one jelly bread in either order")
    public static void jellyBread(TestContext t) {
        EntityPlayer player = t.player("Cook", 3, 0)
            .entity();
        InventoryCrafting grid = new InventoryCrafting(player.inventoryContainer, 2, 2);
        for (int i = 0; i < 2; i++) {
            grid.setInventorySlotContents(i, new ItemStack(Items.bread));
            grid.setInventorySlotContents(1 - i, new ItemStack(SeaMonstersItems.JELLYFISH_JELLY));
            ItemStack result = CraftingManager.getInstance()
                .findMatchingRecipe(grid, t.world());
            t.check(
                result != null && result.getItem() == SeaMonstersItems.JELLYFISH_JELLY_BREAD && result.stackSize == 1,
                "jelly bread");
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Cave Jellyfish need darkness and the same depth under low and high terrain")
    public static void jellyHabitat(TestContext t) {
        int depth = SeaMonstersConfig.jellyfishMinimumDepth;
        t.onEnd(() -> SeaMonstersConfig.jellyfishMinimumDepth = depth);
        SeaMonstersConfig.jellyfishMinimumDepth = 34;
        GameRules rules = t.world()
            .getGameRules();
        boolean spawn = rules.getGameRuleBooleanValue("doMobSpawning");
        int x = (int) Math.floor(t.x(0)), z = (int) Math.floor(t.z(0));
        byte[] biomes = t.world()
            .getChunkFromBlockCoords(x, z)
            .getBiomeArray();
        int column = (z & 15) * 16 + (x & 15);
        byte original = biomes[column];
        try {
            EntityJellyfish fish = new EntityJellyfish(t.world());
            biomes[column] = (byte) BiomeGenBase.plains.biomeID;
            // The flat arena starts at Y 4. Put the surfaces at Y 63 and 190.
            for (int y : new int[] { 25, 152 }) {
                t.onEnd(() -> t.fill(-1, y - 1, -1, 1, y + 33, 1, Blocks.air));
                t.fill(-1, y - 1, -1, 1, y + 3, 1, Blocks.stone);
                t.fill(0, y + 4, 0, 0, y + 33, 0, Blocks.stone);
                t.fill(0, y, 0, 0, y + 2, 0, Blocks.water);
                fish.setPosition(t.x(0), t.y(y), t.z(0));
                rules.setOrCreateGameRule("doMobSpawning", "false");
                t.check(!fish.getCanSpawnHere(), "ignored doMobSpawning");
                rules.setOrCreateGameRule("doMobSpawning", "true");
                t.check(fish.getCanSpawnHere(), "dark water rejected at Y " + fish.posY);
                fish.setPosition(t.x(0), t.y(y + 1), t.z(0));
                t.check(!fish.getCanSpawnHere(), "shallow cave accepted at Y " + fish.posY);
                SeaMonstersConfig.jellyfishMinimumDepth = 33;
                t.check(fish.getCanSpawnHere(), "configured cave depth ignored");
                SeaMonstersConfig.jellyfishMinimumDepth = 34;
                fish.setPosition(t.x(0), t.y(y), t.z(0));
                t.setBlock(1, y, 0, Blocks.glowstone);
                t.check(!fish.getCanSpawnHere(), "lit cave accepted at Y " + fish.posY);
            }
            biomes[column] = (byte) BiomeGenBase.ocean.biomeID;
            fish.setPosition(t.x(0), fish.posY + 1, t.z(0));
            t.check(fish.getCanSpawnHere(), "lit ocean water rejected");
            t.check(
                fish.isCreatureType(EnumCreatureType.waterCreature, true)
                    && !fish.isCreatureType(EnumCreatureType.monster, true),
                "double-counted Jellyfish");
        } finally {
            biomes[column] = original;
            rules.setOrCreateGameRule("doMobSpawning", Boolean.toString(spawn));
        }
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 100, description = "An Orthoceras cone hangs in place, rotates 45 degrees and drops once")
    public static void cone(TestContext t) {
        EntityPlayer p = t.player("Collector", 3, 0)
            .entity();
        t.setBlock(0, 2, 0, Blocks.glass);
        ItemStack stack = new ItemStack(SeaMonstersItems.ORTHOCERAS_CONE, 2);
        int x = (int) Math.floor(t.x(0)), y = (int) t.y(2), z = (int) Math.floor(t.z(0));
        t.check(
            stack.getItem()
                .onItemUse(stack, p, t.world(), x, y, z, 1, 0, 0, 0) && stack.stackSize == 1,
            "place cone");
        java.util.List<?> found = t.world()
            .getEntitiesWithinAABB(
                EntityOrthocerasCone.class,
                AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1));
        t.check(found.size() == 1, "one cone");
        EntityOrthocerasCone cone = (EntityOrthocerasCone) found.get(0);
        t.onEnd(cone::setDead);
        t.setBlock(0, 2, 0, Blocks.air);
        p.setSneaking(true);
        t.check(p.interactWith(cone), "turn cone");
        t.sequence()
            .waitTicks(20)
            .then(() -> {
                t.check(
                    Math.abs(cone.rotationYaw - 45) < .01 && Math.abs(cone.posY - y - 1) < .01
                        && cone.isNoDespawnRequired(),
                    "cone moved");
                cone.attackEntityFrom(DamageSource.causePlayerDamage(p), 200);
                t.check(count(cone, SeaMonstersItems.ORTHOCERAS_CONE) == 1, "cone drop");
            })
            .succeed();
    }

    @GameTest(description = "Small swimmers can be picked up and released from their own water buckets")
    public static void smallBuckets(TestContext t) {
        tank(t);
        EntityPlayerMP p = t.player("Collector", 5, 5)
            .entity();
        bucket(t, p, t.spawnAt(EntityGoldfish::new, -10, 2, 3, false), SeaMonstersItems.GOLDFISH_BUCKET, -10);
        bucket(t, p, t.spawnAt(EntityOctus::new, -6, 2, 3, false), SeaMonstersItems.OCTUS_BUCKET, -6);
        bucket(t, p, t.spawnAt(EntityPanderodus::new, -2, 2, 3, false), SeaMonstersItems.PANDERODUS_BUCKET, -2);
        bucket(t, p, t.spawnAt(EntityVertebrat::new, 2, 2, 3, false), SeaMonstersItems.VERTEBRAT_BUCKET, 2);
        bucket(
            t,
            p,
            t.spawnAt(EntityCookieCutterShark::new, 6, 2, 3, false),
            SeaMonstersItems.COOKIE_CUTTER_SHARK_BUCKET,
            6);
        bucket(t, p, t.spawnAt(EntityMegapiranha::new, 10, 2, 3, false), SeaMonstersItems.MEGAPIRANHA_BUCKET, 10);
        t.sequence()
            .succeed();
    }

    @GameTest(
        timeout = 150,
        description = "A blocked Puffer cannot sting. Inflation lasts five seconds across a reload")
    public static void pufferSting(TestContext t) {
        tank(t);
        EntityPuffer[] fish = { t.spawnAt(EntityPuffer::new, -4, 3, 3, false) };
        TestPlayer diver = t.player("Diver", 5, 5);
        EntityPlayer player = diver.entity();
        player.setItemInUse(new ItemStack(Items.iron_sword), 100);
        contact(fish[0], player);
        t.check(
            player.getHealth() == 20 && !player.isPotionActive(Potion.poison)
                && "puffer_normal".equals(fish[0].textureName()),
            "blocked sting");
        player.clearItemInUse();
        contact(fish[0], player);
        t.check(
            player.getHealth() == 17 && player.isPotionActive(Potion.poison)
                && player.getActivePotionEffect(Potion.poison)
                    .getAmplifier() == 1
                && player.getActivePotionEffect(Potion.poison)
                    .getDuration() == 200,
            "sting damage or poison");
        diver.gameMode(WorldSettings.GameType.CREATIVE);
        t.sequence()
            .waitTicks(40)
            .then(() -> fish[0] = Reload.of(t, fish[0]))
            .waitTicks(57)
            .then(() -> t.check("puffer_blown".equals(fish[0].textureName()), "deflated early"))
            .waitUntil("deflates", () -> "puffer_normal".equals(fish[0].textureName()), 6)
            .succeed();
    }

    @GameTest(timeout = 110, description = "Octus has no passive contact damage, and flees after being hit")
    public static void octusPanic(TestContext t) {
        tank(t);
        EntityOctus octus = t.spawnAt(EntityOctus::new, 0, 4, -4, false);
        EntityPlayer diver = t.player("Diver", 5, 5)
            .entity();
        contact(octus, diver);
        t.check(diver.getHealth() == 20, "contact hit");
        octus.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("targets swimmer", () -> octus.getAttackTarget() == diver, 70)
            .then(() -> octus.attackEntityFrom(DamageSource.causePlayerDamage(diver), 2))
            .waitUntil("flees", () -> "panic".equals(t.activity(octus)), 25)
            .succeed();
    }

    @GameTest(description = "Goldfish yields raw meat that cooks in a furnace")
    public static void goldfishCatch(TestContext t) {
        EntityPlayer player = t.player("Fisher", 10, 0)
            .entity();
        EntityGoldfish goldfish = t.spawn(EntityGoldfish::new, 0, 0);
        goldfish.attackEntityFrom(DamageSource.causePlayerDamage(player), 200);
        t.check(count(goldfish, SeaMonstersItems.RAW_GOLDFISH) == 1, "goldfish meat");
        ItemStack cooked = FurnaceRecipes.smelting()
            .getSmeltingResult(new ItemStack(SeaMonstersItems.RAW_GOLDFISH));
        t.check(cooked != null && cooked.getItem() == SeaMonstersItems.COOKED_GOLDFISH, "goldfish recipe");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 260, description = "Anglerfish acquires and bites a swimmer")
    public static void anglerHunt(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityAnglerfish::new, 0, 2, -4, false), 6);
    }

    @GameTest(description = "Anglerfish contact hits any unblocked swimmer, Gulper Eel only its target")
    public static void deepContact(TestContext t) {
        tank(t);
        EntityGulperEel eel = t.spawnAt(EntityGulperEel::new, -3, 1, 0, false);
        EntityAnglerfish angler = t.spawnAt(EntityAnglerfish::new, 3, 1, 0, false);
        EntityPlayer diver = t.player("Diver", 0, 0)
            .entity();
        contact(eel, diver);
        t.check(diver.getHealth() == 20, "unprovoked eel");
        eel.setAttackTarget(diver);
        diver.setItemInUse(new ItemStack(Items.iron_sword), 100);
        contact(eel, diver);
        contact(angler, diver);
        t.check(diver.getHealth() == 20, "blocking ignored");
        diver.clearItemInUse();
        contact(eel, diver);
        t.check(diver.getHealth() == 18, "retaliating eel");
        diver.hurtResistantTime = 0;
        contact(angler, diver);
        t.check(diver.getHealth() == 14, "angler contact");
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = 200, description = "Gulper Eel leaves a swimmer alone until provoked")
    public static void gulperRetaliation(TestContext t) {
        tank(t);
        EntityGulperEel eel = t.spawnAt(EntityGulperEel::new, 0, 2, -4, false);
        t.turnOff(eel, "swim");
        EntityPlayer diver = t.player("Diver", 0, 1)
            .entity();
        contact(eel, diver);
        t.sequence()
            .waitTicks(35)
            .then(() -> {
                t.check(eel.getAttackTarget() == null && diver.getHealth() == 20, "unprovoked bite");
                t.check(eel.attackEntityFrom(DamageSource.causePlayerDamage(diver), 1), "hit rejected");
            })
            .waitUntil("retaliation", () -> eel.getAttackTarget() == diver, 15)
            .waitUntil("eel bites back", () -> diver.getHealth() < 20, 120)
            .succeed();
    }

    @GameTest(timeout = 270, description = "Anglerfish catches a Glow Fish across the tank")
    public static void anglerPrey(TestContext t) {
        tank(t);
        huntGlowFish(t, t.spawnAt(EntityAnglerfish::new, 0, 3, -4, false));
    }

    @GameTest(timeout = 270, description = "Gulper Eel catches a Glow Fish across the tank")
    public static void eelPrey(TestContext t) {
        tank(t);
        huntGlowFish(t, t.spawnAt(EntityGulperEel::new, 0, 3, -4, false));
    }

    private static void huntGlowFish(TestContext t, EntityOceanPredator hunter) {
        EntityGlowFish prey = t.spawnAt(EntityGlowFish::new, 0, 3, 4, false);
        t.turnOff(prey, "swim");
        hunter.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("tracks Glow Fish", () -> hunter.getAttackTarget() == prey, 60)
            .waitUntil("lethal bite", () -> prey.getHealth() == 0, 200)
            .succeed();
    }

    @GameTest(description = "Glow Fish and Octus require night in the overworld and two water blocks")
    public static void glowHabitat(TestContext t) {
        for (EntityOceanFish fish : new EntityOceanFish[] { new EntityGlowFish(t.world()),
            new EntitySeaPhantom(t.world()), new EntityOctus(t.world()) }) {
            t.fill(-2, 0, -2, 2, 2, 2, Blocks.water);
            fish.setPosition(t.x(0), t.y(0), t.z(0));
            int original = t.world().skylightSubtracted;
            try {
                t.world().skylightSubtracted = 0;
                t.check(!fish.getCanSpawnHere(), "spawned during day");
                t.world().skylightSubtracted = 11;
                t.check(fish.getCanSpawnHere(), "night spawn rejected");
                t.fill(-2, 1, -2, 2, 2, 2, Blocks.air);
                t.check(!fish.getCanSpawnHere(), "shallow spawn");
            } finally {
                t.world().skylightSubtracted = original;
            }
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "The three deep swimmers give their own catch and raw Glow Fish cooks")
    public static void deepCatch(TestContext t) {
        EntityPlayer player = t.player("Fisher", 10, 0)
            .entity();
        EntityGlowFish glow = t.spawn(EntityGlowFish::new, 0, -4);
        EntityGulperEel eel = t.spawn(EntityGulperEel::new, 0, 0);
        EntityAnglerfish angler = t.spawn(EntityAnglerfish::new, 0, 4);
        for (EntityOceanFish fish : new EntityOceanFish[] { glow, eel, angler })
            fish.attackEntityFrom(DamageSource.causePlayerDamage(player), 200);
        t.check(count(glow, SeaMonstersItems.RAW_GLOW_FISH) == 1, "raw glow fish");
        t.check(count(eel, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH) == 1, "eel meat");
        int meat = count(angler, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
        t.check(meat == 1 || meat == 2, "anglerfish meat");
        ItemStack cooked = FurnaceRecipes.smelting()
            .getSmeltingResult(new ItemStack(SeaMonstersItems.RAW_GLOW_FISH));
        t.check(cooked != null && cooked.getItem() == SeaMonstersItems.COOKED_GLOW_FISH, "smelting recipe");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Water buckets pick up all three fish and release fresh persistent animals")
    public static void oceanBuckets(TestContext t) {
        tank(t);
        EntityPlayerMP p = t.player("Collector", 5, 5)
            .entity();
        bucket(t, p, t.spawnAt(EntityGlowFish::new, -4, 2, 3, false), SeaMonstersItems.GLOW_FISH_BUCKET, -4);
        bucket(t, p, t.spawnAt(EntityGulperEel::new, 0, 2, 3, false), SeaMonstersItems.GULPER_EEL_BUCKET, 0);
        bucket(t, p, t.spawnAt(EntityAnglerfish::new, 4, 2, 3, false), SeaMonstersItems.ANGLERFISH_BUCKET, 4);
        t.sequence()
            .succeed();
    }

    private static void bucket(TestContext t, EntityPlayerMP player, EntityOceanFish fish, ItemOceanBucket bucket,
        int dx) {
        fish.setCustomNameTag("First");
        fish.setHealth(1);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
        t.check(!player.interactWith(fish) && !fish.isDead, "empty bucket captured a fish");
        player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.water_bucket));
        t.check(player.interactWith(fish) && fish.isDead, "water bucket did not capture");
        ItemStack stack = player.getHeldItem();
        t.check(stack.getItem() == bucket && stack.stackSize == 1, "wrong filled bucket");
        int x = (int) Math.floor(t.x(dx)), y = (int) t.y(3), z = (int) Math.floor(t.z(0));
        t.setBlock(dx - 1, 3, 0, Blocks.glass);
        // Exercise the same ray trace and inventory swap as a right click on the tank wall.
        player.setPosition(x + 2.5, y + .5 - player.getEyeHeight(), z + .5);
        player.rotationYaw = 90;
        player.rotationPitch = 0;
        if (fish instanceof EntityGulperEel) t.setBlock(dx, 3, 0, Blocks.air);
        player.theItemInWorldManager.tryUseItem(player, t.world(), stack);
        t.check(
            player.getHeldItem()
                .getItem() == Items.bucket,
            "release did not return empty bucket");
        t.check(
            t.world()
                .getBlock(x - 1, y, z) == Blocks.glass,
            "replaced glass");
        t.check(
            t.world()
                .getBlock(x, y, z)
                .getMaterial() == net.minecraft.block.material.Material.water
                && t.world()
                    .getBlockMetadata(x, y, z) == 0,
            "missing water source");
        java.util.List<?> found = t.world()
            .getEntitiesWithinAABB(fish.getClass(), AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
        t.check(found.size() == 1, "released count " + found.size());
        EntityOceanFish released = (EntityOceanFish) found.get(0);
        t.onEnd(released::setDead);
        t.check(
            released.isNoDespawnRequired() && !released.hasCustomNameTag()
                && released.getHealth() == released.getMaxHealth(),
            "release state");
        t.check(
            t.world()
                .getCollidingBoundingBoxes(released, released.boundingBox)
                .isEmpty(),
            "released inside wall");
    }

    @GameTest(description = "natural spawn checks require water in both blocks and use the water cap")
    public static void habitat(TestContext t) {
        for (EntityOceanFish fish : new EntityOceanFish[] { new EntitySunfish(t.world()),
            new EntityBaskingShark(t.world()), new EntityTuna(t.world()), new EntityOarfish(t.world()),
            new EntityManta(t.world()), new EntityBullShark(t.world()), new EntityMegalodon(t.world()),
            new EntityShark(t.world()), new EntityHelicoprion(t.world()), new EntityXiphactinus(t.world()),
            new EntitySeaHorse(t.world()), new EntityAlligatorGar(t.world()), new EntitySeaSnake(t.world()),
            new EntityEurypterid(t.world()), new EntityAmmonita(t.world()), new EntityOrthoceras(t.world()),
            new EntityReaverfish(t.world()), new EntityZapfin(t.world()), new EntityCnidaria(t.world()),
            new EntityElectrophorus(t.world()), new EntityGoldfish(t.world()), new EntityAnomalocaris(t.world()),
            new EntityPanderodus(t.world()), new EntityVertebrat(t.world()), new EntityCookieCutterShark(t.world()),
            new EntityMegapiranha(t.world()), new EntityPuffer(t.world()), new EntityAnglerfish(t.world()),
            new EntityGulperEel(t.world()) }) {
            fish.setPosition(t.x(0), t.y(0), t.z(0));
            t.fill(-3, 0, -3, 3, 3, 3, Blocks.water);
            t.check(fish.getCanSpawnHere(), "open water rejected");
            t.check(!fish.isPushedByWater(), "current changes swimming velocity");
            t.check(!fish.isCreatureType(EnumCreatureType.monster, true), "double counted against hostile cap");
            t.check(fish.isCreatureType(EnumCreatureType.waterCreature, true), "not in water cap");
            t.fill(-3, 1, -3, 3, 3, 3, Blocks.air);
            t.check(!fish.getCanSpawnHere(), "shallow spawn");
            t.fill(-3, 0, -3, 3, 3, 3, Blocks.air);
            t.check(!fish.getCanSpawnHere(), "land spawn");
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Ocean fish rest between swims and animate vertical travel even without horizontal gait")
    public static void swimClips(TestContext t) {
        t.fill(-4, 0, -4, 4, 8, 4, Blocks.water);
        swimClips(t, "basking_shark", new EntityBaskingShark(t.world()));
        swimClips(t, "sunfish", new EntitySunfish(t.world()));
        swimClips(t, "tuna", new EntityTuna(t.world()));
        swimClips(t, "glow_fish", new EntityGlowFish(t.world()));
        swimClips(t, "gulper_eel", new EntityGulperEel(t.world()));
        swimClips(t, "anglerfish", new EntityAnglerfish(t.world()));
        swimClips(t, "goldfish", new EntityGoldfish(t.world()));
        swimClips(t, "octus", new EntityOctus(t.world()));
        swimClips(t, "anomalocaris", new EntityAnomalocaris(t.world()));
        swimClips(t, "basilosaurus", new EntityBasilosaurus(t.world()));
        swimClips(t, "colossoteus_baby", new EntityBabyColossoteus(t.world()));
        swimClips(t, "reaverfish_alpha", new EntityAlphaReaverfish(t.world()));
        swimClips(t, "whale", new EntityWhale(t.world()));
        swimClips(t, "panderodus", new EntityPanderodus(t.world()));
        swimClips(t, "vertebrat", new EntityVertebrat(t.world()));
        swimClips(t, "cookie_cutter_shark", new EntityCookieCutterShark(t.world()));
        swimClips(t, "megapiranha", new EntityMegapiranha(t.world()));
        swimClips(t, "puffer", new EntityPuffer(t.world()));
        swimClips(t, "sea_horse", new EntitySeaHorse(t.world()));
        swimClips(t, "gar", new EntityAlligatorGar(t.world()));
        swimClips(t, "jellyfish", new EntityJellyfish(t.world()));
        swimClips(t, "sea_snake", new EntitySeaSnake(t.world()));
        swimClips(t, "eurypterid", new EntityEurypterid(t.world()));
        swimClips(t, "ammonita", new EntityAmmonita(t.world()));
        swimClips(t, "orthoceras", new EntityOrthoceras(t.world()));
        swimClips(t, "reaverfish", new EntityReaverfish(t.world()));
        swimClips(t, "zapfin", new EntityZapfin(t.world()));
        swimClips(t, "cnidaria", new EntityCnidaria(t.world()));
        swimClips(t, "sea_phantom", new EntitySeaPhantom(t.world()));
        swimClips(t, "electrophorus", new EntityElectrophorus(t.world()));
        swimClips(t, "xiphactinus", new EntityXiphactinus(t.world()));
        swimClips(t, "helicoprion", new EntityHelicoprion(t.world()));
        swimClips(t, "shark", new EntityShark(t.world()));
        swimClips(t, "oarfish", new EntityOarfish(t.world()));
        swimClips(t, "manta", new EntityManta(t.world()));
        swimClips(t, "bullshark", new EntityBullShark(t.world()));
        swimClips(t, "megalodon", new EntityMegalodon(t.world()));
        t.sequence()
            .succeed();
    }

    private static void swimClips(TestContext t, String id, EntityOceanFish fish) {
        ModelOceanFish model = new ModelOceanFish(id);
        String clipId = fish instanceof EntityAmmonita ? "nautilus" : id;
        AnimatableManager<EntityOceanFish> manager = fish.getAnimatableInstanceCache()
            .getManagerForId(fish.getEntityId());
        fish.setPosition(t.x(0), t.y(4), t.z(0));
        t.check(fish.handleWaterMovement(), id + " outside water");
        for (int tick = 0; tick < 50; tick++) {
            // Mimic tracker interpolation before travel. The client has no velocity to animate from.
            fish.prevPosX = fish.posX;
            fish.prevPosY = fish.posY;
            fish.prevPosZ = fish.posZ;
            boolean cruise = tick >= 10 && tick < 20, dive = tick >= 30 && tick < 40;
            fish.setPosition(fish.posX + (cruise ? .1 : 0), fish.posY + (dive ? -.1 : .005), fish.posZ);
            fish.motionX = fish.motionY = fish.motionZ = 0;
            fish.moveEntityWithHeading(0, 0);
            ModelPose pose = AnimationProcessor.createModelPose(
                fish,
                manager,
                model.getBakedAnimations(fish),
                model.getBakedModel(fish),
                tick,
                MolangContext.EMPTY);
            if (fish instanceof EntityOrthoceras) {
                fish.prevRotationPitch = fish.rotationPitch = dive ? 30 : 0;
                model.setCustomAnimations(fish, 1, pose, 1);
                Vector3f forward = GeoModelRenderer.captureTransforms(model.getBakedModel(fish), pose)
                    .getBone("all")
                    .get()
                    .geometryMatrix()
                    .transformDirection(new Vector3f(0, 0, -1));
                t.check(
                    forward.z < -.8 && (dive ? forward.y < -.45 : Math.abs(forward.y) < .01),
                    "Orthoceras reversed during blend at " + tick + " " + forward);
            }
            if (tick % 10 != 9) continue;
            RawAnimation clip = manager.getAnimationControllers()
                .get("movement")
                .getCurrentRawAnimation();
            String expected = cruise || dive ? "swim" : "idle";
            t.check(
                RawAnimation.begin()
                    .thenLoop("animation." + clipId + "." + expected)
                    .equals(clip),
                id + " expected " + expected + " at tick " + tick);
            if (fish instanceof EntityMegalodon) {
                model.setCustomAnimations(fish, 1, pose, 1);
                t.check(
                    pose.get("all")
                        .get()
                        .getScaleX() == 3,
                    "Megalodon changed size");
            }
        }
    }

    @GameTest(description = "original jar provides the articulated root, both clips and textures")
    public static void assets(TestContext t) {
        assets(t, "bullshark", new EntityBullShark(t.world()));
        assets(t, "megalodon", new EntityMegalodon(t.world()));
        assets(t, "basking_shark", new EntityBaskingShark(t.world()));
        assets(t, "sunfish", new EntitySunfish(t.world()));
        assets(t, "manta", new EntityManta(t.world()));
        assets(t, "tuna", new EntityTuna(t.world()));
        assets(t, "glow_fish", new EntityGlowFish(t.world()));
        assets(t, "gulper_eel", new EntityGulperEel(t.world()));
        assets(t, "anglerfish", new EntityAnglerfish(t.world()));
        assets(t, "goldfish", new EntityGoldfish(t.world()));
        assets(t, "octus", new EntityOctus(t.world()));
        assets(t, "anomalocaris", new EntityAnomalocaris(t.world()));
        assets(t, "panderodus", new EntityPanderodus(t.world()));
        assets(t, "vertebrat", new EntityVertebrat(t.world()));
        assets(t, "cookie_cutter_shark", new EntityCookieCutterShark(t.world()));
        assets(t, "megapiranha", new EntityMegapiranha(t.world()));
        assets(t, "puffer", new EntityPuffer(t.world()));
        assets(t, "sea_horse", new EntitySeaHorse(t.world()));
        assets(t, "gar", new EntityAlligatorGar(t.world()));
        assets(t, "jellyfish", new EntityJellyfish(t.world()));
        assets(t, "sea_snake", new EntitySeaSnake(t.world()));
        assets(t, "eurypterid", new EntityEurypterid(t.world()));
        assets(t, "ammonita", new EntityAmmonita(t.world()));
        assets(t, "orthoceras", new EntityOrthoceras(t.world()));
        assets(t, "reaverfish", new EntityReaverfish(t.world()));
        assets(t, "zapfin", new EntityZapfin(t.world()));
        assets(t, "cnidaria", new EntityCnidaria(t.world()));
        assets(t, "sea_phantom", new EntitySeaPhantom(t.world()));
        assets(t, "electrophorus", new EntityElectrophorus(t.world()));
        assets(t, "xiphactinus", new EntityXiphactinus(t.world()));
        assets(t, "helicoprion", new EntityHelicoprion(t.world()));
        assets(t, "shark", new EntityShark(t.world()));
        assets(t, "oarfish", new EntityOarfish(t.world()));
        t.sequence()
            .succeed();
    }

    private static void assets(TestContext t, String id, EntityOceanFish fish) {
        ModelOceanFish model = new ModelOceanFish(id);
        String clipId = fish instanceof EntityAmmonita ? "nautilus" : id;
        t.check(
            model.getBakedModel(fish)
                .getBone(
                    fish instanceof EntityGlowFish || fish instanceof EntityGoldfish || fish instanceof EntitySeaPhantom
                        ? "body"
                        : "all")
                .isPresent(),
            id + " has no root");
        for (String clip : new String[] { "idle", "swim" }) {
            t.check(model.getBakedAnimation(fish, "animation." + clipId + "." + clip) != null, id + " missing " + clip);
        }
        if (fish instanceof EntityPanderodus || fish instanceof EntityAmmonita
            || fish instanceof EntityCnidaria
            || fish instanceof EntitySeaPhantom) {
            t.check(
                !fish.getAnimatableInstanceCache()
                    .getManagerForId(fish.getEntityId())
                    .getAnimationControllers()
                    .containsKey("attacking"),
                id + " has no attack clip");
        } else if (fish instanceof EntityOceanPredator) {
            double length = fish instanceof EntityOctus || fish instanceof EntityOrthoceras ? .6667
                : fish instanceof EntityZapfin ? .7083 : fish instanceof EntityAnomalocaris ? .75 : .5;
            t.check(
                Math.abs(
                    model.getBakedAnimation(fish, "animation." + id + ".attack")
                        .length() - length)
                    < .0001,
                id + " bite clip");
            String bone = fish instanceof EntityOctus || fish instanceof EntityOrthoceras ? "ten1"
                : fish instanceof EntityAlligatorGar ? "all"
                    : fish instanceof EntityEurypterid ? "tail"
                        : fish instanceof EntityCookieCutterShark ? "head"
                            : fish instanceof EntityZapfin || fish instanceof EntityMegapiranha ? "body_front"
                                : fish instanceof EntityManta || fish instanceof EntityPuffer
                                    || fish instanceof EntityAnomalocaris ? "body" : "jaw";
            com.geckolib.animatable.manager.AnimatableManager<EntityOceanFish> manager = fish
                .getAnimatableInstanceCache()
                .getManagerForId(fish.getEntityId());
            t.check(manager.tryTriggerAnimation("attacking", "attack"), id + " did not register attack");
            float peak = 0, low = Float.MAX_VALUE;
            for (int tick = 0; tick < 24; tick++) {
                ModelPose strike = AnimationProcessor.createModelPose(
                    fish,
                    manager,
                    model.getBakedAnimations(fish),
                    model.getBakedModel(fish),
                    tick,
                    MolangContext.EMPTY);
                float angle = Math.abs(
                    fish instanceof EntityZapfin ? strike.get(bone)
                        .get()
                        .getRotY()
                        : strike.get(bone)
                            .get()
                            .getRotX());
                peak = Math.max(peak, angle);
                low = Math.min(low, angle);
                if (tick == 23) t.check(angle < .24, id + " attack stuck " + angle);
            }
            float minimum = fish instanceof EntityAlligatorGar || fish instanceof EntityEurypterid
                || fish instanceof EntityOrthoceras
                || fish instanceof EntityOctus
                || fish instanceof EntityPuffer
                || fish instanceof EntityZapfin
                || fish instanceof EntityMegapiranha ? .07F : fish instanceof EntityCookieCutterShark ? .3F : .4F;
            t.check(peak > minimum && peak - low > .06, id + " missing attack motion " + low + " - " + peak);
        }
        BakedGeoModel geo = model.getBakedModel(fish);
        for (int pitch : new int[] { 25, -25 }) {
            ModelPose pose = ModelPose.create(geo);
            fish.prevRotationPitch = fish.rotationPitch = pitch;
            fish.prevRotationYawHead = fish.rotationYawHead = 20;
            fish.prevRenderYawOffset = fish.renderYawOffset = 0;
            model.setCustomAnimations(fish, 1, pose, 0);
            Vector3f nose = GeoModelRenderer.captureTransforms(geo, pose)
                .getBone(
                    fish instanceof EntityGlowFish || fish instanceof EntityGoldfish || fish instanceof EntitySeaPhantom
                        ? "body"
                        : "all")
                .get()
                .geometryMatrix()
                .transformDirection(new Vector3f(0, 0, -1));
            t.check(nose.y * pitch < -9, id + " wrong pitch " + pitch + " nose " + nose);
            t.check(nose.x > .25, id + " faces away from turn " + nose);
        }
        try (java.io.InputStream texture = industries.angelic.depensurer.api.DepEnsurerAPI.open(
            "mobrewindseamonsters",
            "thalassophobia",
            "assets/thalassophobia/" + model.getTextureResource(fish)
                .getResourcePath())) {
            t.check(texture != null && texture.read() == 137, id + " missing texture");
        } catch (java.io.IOException e) {
            t.fail(e.toString());
        }
    }

    @GameTest(description = "Giant models, animation channels, textures and turn centers match the source geometry")
    public static void giantModels(TestContext t) {
        bottomModel(t, new EntityRiffhead(t.world()), "riffhead", "idle", "swim");
        giantModel(t, new EntityWhale(t.world()), "whale", 1, EntityWhale.BEHAVIOR.clearance());
        giantModel(t, new EntityLeedsichthys(t.world()), "leedsichthys", 1.2, EntityLeedsichthys.BEHAVIOR.clearance());
        giantModel(t, new EntityTusoteuthis(t.world()), "tusoteuthis", 2.5, EntityTusoteuthis.BEHAVIOR.clearance());
        giantModel(t, new EntityDunkleosteus(t.world()), "dunkleosteus", 2, EntityDunkleosteus.BEHAVIOR.clearance());
        t.sequence()
            .succeed();
    }

    private static <E extends EntityVariantFish> void giantModel(TestContext t, E fish, String id, double scale,
        BodyClearance<E> guard) {
        bottomModel(t, fish, id, "idle", "swim", "attack");
        ModelOceanFish model = new ModelOceanFish(id);
        BakedGeoModel geo = model.getBakedModel(fish);
        ModelPose pose = ModelPose.create(geo);
        fish.rotationYaw = fish.rotationPitch = 0;
        model.setCustomAnimations(fish, 1, pose, 0);
        double[] ends = { Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY };
        GeoModelRenderer.render(geo, pose, bone -> true, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
            ends[0] = Math.min(ends[0], z * scale);
            ends[1] = Math.max(ends[1], z * scale);
        }, 1, 1, 1, 1);
        double center = (ends[0] + ends[1]) / 2;
        BodyPose start = guard.pose(fish);
        BodyPose turned = guard.turned(fish, start, 90, 0);
        t.check(
            Math.abs(start.x - turned.x - center) < .05,
            id + " pivot " + center + " ends " + java.util.Arrays.toString(ends));
    }

    @GameTest(timeout = 210, description = "Dunkleosteus pursues a diver and bites within 2.5 blocks")
    public static void giantDunkleosteus(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityDunkleosteus::new, 0, 2, -4, false), 18);
    }

    @GameTest(timeout = 210, description = "Tusoteuthis follows a diver and strikes within four blocks")
    public static void giantTusoteuthis(TestContext t) {
        tank(t);
        sharkHunt(t, t.spawnAt(EntityTusoteuthis::new, 0, 2, -4, false), 15);
    }

    @GameTest(description = "Tusoteuthis ink spares creative players and divers beyond ten blocks")
    public static void giantInk(TestContext t) {
        tank(t);
        EntityTusoteuthis squid = t.spawn(EntityTusoteuthis::new, 0, 0);
        EntityPlayer near = t.player("Diver", 4, 0)
            .entity();
        EntityPlayer far = t.player("Far", 11, 0)
            .entity();
        EntityPlayer creative = t.player("Builder", 3, 0)
            .gameMode(WorldSettings.GameType.CREATIVE)
            .entity();
        squid.getRNG()
            .setSeed(4640);
        squid.attackEntityFrom(DamageSource.causePlayerDamage(creative), 2);
        t.check(!near.isPotionActive(Potion.blindness), "ink from creative");
        squid.getRNG()
            .setSeed(4640);
        squid.attackEntityFrom(DamageSource.causePlayerDamage(near), 4);
        t.check(
            near.isPotionActive(Potion.blindness) && near.getActivePotionEffect(Potion.blindness)
                .getDuration() == 300,
            "missing ink");
        t.check(
            !far.isPotionActive(Potion.blindness) && !creative.isPotionActive(Potion.blindness),
            "ink out of range");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Armor 25 still takes damage and every skull facing has a mesh and collider")
    public static void giantSkull(TestContext t) {
        EntityDunkleosteus fish = t.spawn(EntityDunkleosteus::new, 0, 0);
        EntityPlayer player = t.player("Builder", 6, 0)
            .entity();
        fish.attackEntityFrom(DamageSource.causePlayerDamage(player), 10);
        t.check(fish.getHealth() == 118, "armor loss " + fish.getHealth());
        BlockOceanTrophy skull = SeaMonstersItems.DUNKLEOSTEUS_SKULL;
        TrophyGeometry.Vertex[][] mesh = TrophyGeometry.load("dunkleosteus_skull", 6);
        int x = (int) Math.floor(t.x(4)), y = (int) t.y(0), z = (int) Math.floor(t.z(0));
        t.fill(4, 0, 0, 4, 0, 0, skull);
        for (int i = 0; i < 6; i++) {
            player.rotationPitch = i < 4 ? 0 : i == 4 ? 90 : -90;
            player.rotationYaw = i * 90;
            skull.onBlockPlacedBy(t.world(), x, y, z, player, new ItemStack(skull));
            t.check(
                t.world()
                    .getBlockMetadata(x, y, z) == i && mesh[i].length == 504,
                "skull facing " + i);
            java.util.List<AxisAlignedBB> boxes = new java.util.ArrayList<>();
            skull.addCollisionBoxesToList(
                t.world(),
                x,
                y,
                z,
                AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1),
                boxes,
                player);
            t.check(boxes.size() == 1, "skull collision " + i);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(
        timeout = 90,
        description = "Harvest locks immediately, costs health next tick and triggers delayed retaliation")
    public static void giantHarvest(TestContext t) {
        tank(t);
        EntityLeedsichthys fish = t.spawnAt(EntityLeedsichthys::new, 0, 2, 0, false);
        EntityPlayer player = t.player("Fisher", 6, 0)
            .entity();
        ItemStack tagItem = new ItemStack(Items.name_tag);
        tagItem.setStackDisplayName("Leeds");
        player.inventory.setInventorySlotContents(player.inventory.currentItem, tagItem);
        fish.setLocationAndAngles(fish.posX, fish.posY, fish.posZ, 0, 0);
        Entity body = bodyAt(fish, 0, 2.5, -12);
        t.check(player.interactWith(body) && "Leeds".equals(fish.getCustomNameTag()), "tag caused harvest");
        t.check(player.interactWith(body), "no harvest");
        t.check(!player.interactWith(fish), "duplicate harvest");
        t.check(
            player.getHeldItem() != null && player.getHeldItem()
                .getItem() == SeaMonstersItems.THALASSOPHOBIA_RAW_FISH && player.getHeldItem().stackSize == 20,
            "meat count");
        ItemStack cooked = FurnaceRecipes.smelting()
            .getSmeltingResult(player.getHeldItem());
        t.check(cooked != null && cooked.getItem() == SeaMonstersItems.THALASSOPHOBIA_COOKED_FISH, "harvest smelting");
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        fish.writeEntityToNBT(tag);
        fish.readEntityFromNBT(tag);
        t.check(!player.interactWith(fish) && fish.getHealth() == 300, "reload bypass");
        t.sequence()
            .waitTicks(3)
            .then(() -> t.check(fish.getHealth() == 250, "harvest damage " + fish.getHealth()))
            .waitTicks(14)
            .then(() -> t.check(fish.getAttackTarget() == null, "early retaliation"))
            .waitUntil("retaliates", () -> fish.getAttackTarget() == player, 12)
            .then(() -> {
                fish.writeEntityToNBT(tag);
                tag.setInteger("HarvestCooldown", 1);
                fish.readEntityFromNBT(tag);
                t.check(!player.interactWith(fish), "last tick of cooldown");
            })
            .waitTicks(2)
            .then(() -> t.check(player.interactWith(fish) && player.getHeldItem().stackSize == 40, "second harvest"))
            .succeed();
    }

    @GameTest(timeout = 75, description = "Whale ignores passing players and retaliates only against its attacker")
    public static void giantWhale(TestContext t) {
        tank(t);
        EntityWhale whale = t.spawnAt(EntityWhale::new, 0, 2, 0, false);
        EntityPlayer diver = t.player("Diver", 6, 0)
            .entity();
        t.sequence()
            .waitTicks(6)
            .then(() -> {
                contact(whale, diver);
                t.check(whale.getAttackTarget() == null && diver.getHealth() == 20, "unprovoked attack");
                whale.attackEntityFrom(DamageSource.causePlayerDamage(diver), 5);
            })
            .waitUntil("whale retaliation", () -> whale.getAttackTarget() == diver, 15)
            .succeed();
    }

    @GameTest(
        timeout = 150,
        description = "A giant can leave a wall it spawned through and gets its full tail guard back")
    public static void giantClearance(TestContext t) {
        tank(t);
        EntityTusoteuthis squid = t.spawnAt(EntityTusoteuthis::new, 0, 2, -4, false);
        t.turnOff(squid, "swim");
        BodyClearance<EntityTusoteuthis> guard = EntityTusoteuthis.BEHAVIOR.clearance();
        squid.rotationYaw = squid.renderYawOffset = squid.rotationYawHead = 0;
        t.check(!guard.fitsAt(squid, guard.pose(squid)), "tail should start through glass");
        t.sequence()
            .waitTicks(2)
            .then(() -> {
                t.check(guard.fitsAt(squid, guard.pose(squid)), "pinned at spawn");
                squid.setPosition(t.x(0), t.y(2), t.z(9));
            })
            .waitTicks(6)
            .then(() -> {
                BodyPose pose = guard.pose(squid);
                t.check(
                    guard.fitsAt(squid, pose) && !guard.fitsAt(squid, pose.moved(0, 0, -12)),
                    "missing restored tail");
            })
            .succeed();
    }

    @GameTest(timeout = 110, description = "Megalodon recognizes a whale as prey")
    public static void giantPrey(TestContext t) {
        tank(t);
        EntityMegalodon shark = t.spawnAt(EntityMegalodon::new, 0, 3, -3, false);
        EntityWhale whale = t.spawnAt(EntityWhale::new, 0, 3, 6, true);
        shark.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("hunts whale", () -> shark.getAttackTarget() == whale, 100)
            .succeed();
    }

    @GameTest(timeout = 400, description = "Riffhead swims as a solid reef, stays passive and drops meat and scales")
    public static void giantReef(TestContext t) {
        tank(t);
        EntityRiffhead reef = t.spawnAt(EntityRiffhead::new, 0, 3, 0, false);
        EntityPlayer player = t.player("Reef", 10, 0)
            .entity();
        reef.getRNG()
            .setSeed(528);
        t.check(
            reef.getBoundingBox() == reef.boundingBox && reef.getCollisionBox(player) == player.boundingBox,
            "reef collision");
        t.sequence()
            .waitUntil("swims", () -> reef.getDistanceSq(t.x(0), t.y(3), t.z(0)) > 4, 370)
            .then(() -> {
                t.check(reef.getAttackTarget() == null && reef.isInWater(), "passive reef");
                reef.captureDrops = true;
                reef.attackEntityFrom(DamageSource.causePlayerDamage(player), 1000);
                int meat = count(reef, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
                t.check(
                    meat >= 13 && meat <= 37 && (meat - 13) % 8 == 0 && count(reef, SeaMonstersItems.FISH_SCALE) == 7,
                    "reef loot");
            })
            .succeed();
    }

    private static void surfacePool(TestContext t) {
        // Leave space for a full Leedsichthys facing +Z inside the arena.
        t.fill(-24, 10, -24, 24, 16, 24, Blocks.air);
        t.fill(-24, 0, -24, 24, 9, 24, Blocks.water);
    }

    @GameTest(timeout = 270, description = "Giants enter deep water from the surface even beside a player")
    public static void giantSurface(TestContext t) {
        surfacePool(t);
        t.player("Watcher", 0, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityVariantFish[] fish = { t.spawnAt(EntityWhale::new, -16, 9, 4, false),
            t.spawnAt(EntityLeedsichthys::new, -5, 9, 4, false), t.spawnAt(EntityDunkleosteus::new, 5, 9, 4, false),
            t.spawnAt(EntityTusoteuthis::new, 16, 9, 4, false) };
        for (EntityVariantFish f : fish) t.turnOff(f, "swim");
        t.turnOff(fish[3], "whale");
        t.sequence()
            .waitTicks(65)
            .then(() -> {
                for (EntityVariantFish f : fish) {
                    t.check(f.boundingBox.maxY <= t.y(10), f.getClass() + " still exposed");
                    t.check(
                        Controls.of(f)
                            .navigation()
                            .moveTo(f.posX, t.y(4), f.posZ + 9, 1),
                        f.getClass() + " no route");
                }
            })
            .waitTicks(90)
            .then(() -> {
                for (EntityVariantFish f : fish) {
                    double startZ = t.z(4);
                    t.check(
                        f.isInWater() && f.posZ > startZ + 2,
                        f.getClass() + " still stuck at " + (f.posZ - startZ));
                }
            })
            .succeed();
    }

    @GameTest(description = "Every registered open-water swimmer can submerge from the top water block without a route")
    public static void swimmerSurface(TestContext t) {
        surfacePool(t);
        t.player("Watcher", 5, 5)
            .gameMode(WorldSettings.GameType.CREATIVE);
        int checked = 0;
        for (String name : EntityList.stringToClassMapping.keySet()) {
            Class<?> type = EntityList.stringToClassMapping.get(name);
            if (!EntityOceanFish.class.isAssignableFrom(type) || EntitySeafloor.class.isAssignableFrom(type)
                || type == EntityDeadArchelon.class) continue;
            EntityOceanFish fish = (EntityOceanFish) EntityList.createEntityByName(name, t.world());
            OceanFishMotor motor = new OceanFishMotor(fish);
            for (double y : new double[] { 9, 9.5, 9.59 }) {
                fish.setLocationAndAngles(t.x(0), t.y(y), t.z(4), 0, 0);
                fish.motionY = 0;
                for (int tick = 0; tick < 80; tick++) {
                    t.check(fish.handleWaterMovement(), name + " missed the water at " + fish.posY);
                    motor.commit(null);
                    fish.moveEntityWithHeading(0, 0);
                }
                t.check(fish.boundingBox.maxY <= t.y(10), name + " stranded above water at " + fish.posY);
                t.check(fish.posY > t.y(7) - fish.height, name + " sank past swimming depth");
            }
            checked++;
        }
        t.check(checked >= 50, "only found " + checked + " swimmers");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Leedsichthys body takes hits outside the head query and follows a pitched turn")
    public static void giantParts(TestContext t) {
        tank(t);
        EntityLeedsichthys fish = t.spawnAt(EntityLeedsichthys::new, 0, 2, 0, false);
        fish.setLocationAndAngles(fish.posX, fish.posY, fish.posZ, 0, 0);
        Entity body = bodyAt(fish, 0, 2.5, -12);
        t.check(
            t.world()
                .getEntityByID(body.getEntityId()) == body,
            "missing server part id");
        Entity arrow = new EntityArrow(t.world());
        t.check(
            t.world()
                .getEntitiesWithinAABBExcludingEntity(arrow, body.boundingBox)
                .contains(body),
            "arrow missed the torso");
        t.check(body.attackEntityFrom(DamageSource.generic, 10) && fish.getHealth() < 300, "part damage");
        fish.setLocationAndAngles(fish.posX + 1, fish.posY, fish.posZ, 90, 30);
        t.check(
            body.boundingBox.isVecInside(Vec3.createVectorHelper(fish.posX + 10.4, fish.posY + 8.5, fish.posZ)),
            "stale torso");
        fish.setDead();
        t.check(!body.canBeCollidedWith(), "dead body remained targetable");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Every placed fossil covers the scaled bones in each placement direction")
    public static void fossilCoverage(TestContext t) {
        fossilCoverage(t, new EntityColossoteusFossil(t.world()), "colossoteus_fossil", 1);
        fossilCoverage(t, new EntityLiopleurodonFossil(t.world()), "liopleurodon_fossil", 1.5F);
        fossilCoverage(t, new EntityMosasaurusFossil(t.world()), "mosasaur_fossil", 1.8F);
        fossilCoverage(t, new EntityPlesiosaurFossil(t.world()), "plesiosaur_fossil", 1);
        fossilCoverage(t, new EntityAlphaReaverfishSkull(t.world()), "reaverfish_alpha_skull", 1);
        fossilCoverage(t, new EntityOrthocerasCone(t.world()), "orthoceras_cone", 1);
        t.sequence()
            .succeed();
    }

    private static void fossilCoverage(TestContext t, EntityDisplayFossil fossil, String id, float scale) {
        ModelOceanFish model = new ModelOceanFish(id);
        BakedGeoModel geo = model.getBakedModel(new net.minecraft.util.ResourceLocation("thalassophobia", id));
        Animation idle = model.getBakedAnimation(null, "animation." + id + ".idle");
        ModelPose pose = ModelPose.create(geo);
        pose.apply(AnimationProcessor.evaluate(idle, 0, MolangContext.EMPTY), false);
        for (int yaw = 0; yaw < 360; yaw += fossil instanceof EntityOrthocerasCone ? 45 : 90) {
            fossil.setLocationAndAngles(t.x(1), t.y(2), t.z(3), yaw, 0);
            double angle = Math.toRadians(180 - yaw);
            double cos = Math.cos(angle) * scale, sin = Math.sin(angle) * scale;
            java.util.List<AxisAlignedBB> boxes = new java.util.ArrayList<>();
            for (Entity part : fossil.getParts())
                if (part.canBeCollidedWith()) boxes.add(part.boundingBox.expand(.01, .01, .01));
            int[] vertices = { 0 };
            GeoModelRenderer.render(geo, pose, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
                Vec3 point = Vec3.createVectorHelper(
                    fossil.posX + x * cos + z * sin,
                    fossil.posY + y * scale,
                    fossil.posZ + z * cos - x * sin);
                for (AxisAlignedBB box : boxes) {
                    if (box.isVecInside(point)) {
                        vertices[0]++;
                        return;
                    }
                }
                throw new AssertionError(id + " misses " + point + " at yaw " + fossil.rotationYaw);
            }, 1, 1, 1, 1);
            t.check(vertices[0] > 0, "empty " + id);
        }
    }

    @GameTest(description = "A side shot and a player hit at the tail break one fossil and return one item")
    public static void fossilHits(TestContext t) {
        EntityMosasaurusFossil fossil = t.spawnAt(EntityMosasaurusFossil::new, 0, 3, 0, false);
        fossil.setLocationAndAngles(t.x(0), t.y(3), t.z(0), 0, 0);
        Entity tail = bodyAt(fossil, 3.5, 2, -9.5);
        t.check(
            t.world()
                .getEntityByID(tail.getEntityId()) == tail,
            "missing fossil part id");
        EntityArrow arrow = new EntityArrow(t.world());
        arrow.setPosition(fossil.posX + 6, fossil.posY + 2, fossil.posZ - 9.5);
        arrow.setThrowableHeading(-1, 0, 0, 2, 0);
        arrow.setDamage(1);
        arrow.onUpdate();
        t.check(arrow.isDead && fossil.getHealth() == 3, "arrow missed the tail");
        fossil.captureDrops = true;
        EntityPlayer player = t.player("Collector", 6, -10)
            .entity();
        fossil.hurtResistantTime = 0;
        t.check(tail.attackEntityFrom(DamageSource.causePlayerDamage(player), 5), "tail took no melee damage");
        for (Entity part : fossil.getParts()) t.check(!part.canBeCollidedWith(), "dead fossil still selectable");
        t.check(count(fossil, SeaMonstersItems.MOSASAURUS_FOSSIL) == 1, "wrong fossil drop");
        t.sequence()
            .succeed();
    }

    private static Entity bodyAt(Entity fish, double x, double y, double z) {
        Vec3 point = Vec3.createVectorHelper(fish.posX + x, fish.posY + y, fish.posZ + z);
        for (Entity part : fish.getParts()) if (part.boundingBox.isVecInside(point)) return part;
        throw new AssertionError("uncovered body at " + point);
    }

    @GameTest(description = "Final ocean roster has models, textures, movement and attack clips")
    public static void marineModels(TestContext t) {
        giantModel(
            t,
            new EntityAlphaReaverfish(t.world()),
            "reaverfish_alpha",
            1,
            EntityAlphaReaverfish.BEHAVIOR.clearance());
        bottomModel(t, new EntityAlphaReaverfish(t.world()), "reaverfish_alpha", "roar");
        bottomModel(t, new EntityArchelon(t.world()), "archelon", "idle", "swim", "attack");
        bottomModel(t, new EntityBabyColossoteus(t.world()), "colossoteus_baby", "idle", "swim", "attack");
        bottomModel(t, new EntityBasilosaurus(t.world()), "basilosaurus", "idle", "swim", "attack");
        bottomModel(t, new EntityDeadArchelon(t.world()), "archelon_dead", "idle");
        bottomModel(t, new EntityHesperornis(t.world()), "hesperornis", "idle", "swim", "attack", "walk", "aggressive");
        bottomModel(t, new EntityIchthyosaurus(t.world()), "ichthyosaurus", "idle", "swim", "attack");
        bottomModel(t, new EntityIchthyosaurusTamed(t.world()), "ichthyosaurus", "idle", "swim", "attack");
        bottomModel(t, new EntityLeech(t.world()), "leech", "idle", "swim", "walk");
        bottomModel(t, new EntityLiopleurodon(t.world()), "liopleurodon", "idle", "swim", "attack");
        bottomModel(t, new EntityMosasaur(t.world()), "mosasaur", "idle", "swim", "attack");
        bottomModel(t, new EntityPlesiosaur(t.world()), "plesiosaur", "idle", "swim", "attack");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Saddling requires fresh feeding and the mount moves under rider control after reload")
    public static void marineMount(TestContext t) {
        tank(t);
        EntityIchthyosaurus fish = t.spawnAt(EntityIchthyosaurus::new, 0, 4, 0, false);
        fish.setCustomNameTag("Strait");
        EntityPlayer rider = t.player("Rider", 2, 0)
            .entity();
        int slot = rider.inventory.currentItem;
        rider.inventory.setInventorySlotContents(slot, new ItemStack(Items.saddle));
        t.check(!rider.interactWith(fish) && !fish.isDead, "saddled before feeding");
        rider.inventory.setInventorySlotContents(slot, new ItemStack(SeaMonstersItems.RAW_GLOW_FISH, 2));
        t.check(
            rider.interactWith(fish) && fish.isPotionActive(Potion.regeneration) && rider.getHeldItem().stackSize == 1,
            "feed");
        rider.inventory.setInventorySlotContents(slot, new ItemStack(Items.saddle));
        t.check(rider.interactWith(fish) && fish.isDead && rider.getHeldItem() == null, "saddle");
        EntityIchthyosaurusTamed mount = Reload.of(
            t,
            (EntityIchthyosaurusTamed) t.world()
                .getEntitiesWithinAABB(EntityIchthyosaurusTamed.class, fish.boundingBox)
                .get(0));
        t.check("Strait".equals(mount.getCustomNameTag()) && mount.handleWaterMovement(), "reload");
        t.check(rider.interactWith(mount) && rider.ridingEntity == mount, "mount");
        mount.updateRiderPosition();
        rider.onEntityUpdate();
        t.check(rider.ridingEntity == mount && rider.isInsideOfMaterial(Material.water), "underwater dismount");
        rider.rotationYaw = 0;
        rider.rotationPitch = 45;
        rider.moveForward = 1;
        mount.moveEntityWithHeading(0, 0);
        t.check(mount.posZ > t.z(.2) && mount.posY < t.y(3.8), "cannot dive");
        rider.rotationPitch = -45;
        mount.moveEntityWithHeading(0, 0);
        t.check(mount.posY > t.y(3.99), "cannot surface");
        rider.mountEntity(null);
        mount.captureDrops = true;
        mount.attackEntityFrom(DamageSource.causePlayerDamage(rider), 500);
        t.check(count(mount, Items.saddle) == 1, "lost saddle");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "A killed Archelon leaves floating remains that sicken nearby survival players")
    public static void marineArchelon(TestContext t) {
        tank(t);
        EntityArchelon turtle = t.spawnAt(EntityArchelon::new, 0, 1, 0, false);
        EntityMosasaur predator = new EntityMosasaur(t.world());
        turtle.attackEntityFrom(DamageSource.causeMobDamage(predator), 200);
        EntityDeadArchelon shell = (EntityDeadArchelon) t.world()
            .getEntitiesWithinAABB(EntityDeadArchelon.class, turtle.boundingBox)
            .get(0);
        EntityPlayer p = t.player("Diver", 3, 0)
            .entity();
        t.sequence()
            .waitTicks(15)
            .then(() -> {
                t.check(shell.posY > t.y(2) && shell.getBoundingBox() != null, "sunken remains");
                t.check(p.isPotionActive(Potion.confusion), "no nausea");
            })
            .succeed();
    }

    @GameTest(description = "An Alpha strengthens its school, refuses a second natural spawn and drops both trophies")
    public static void marineAlpha(TestContext t) {
        tank(t);
        EntityAlphaReaverfish alpha = t.spawnAt(EntityAlphaReaverfish::new, 0, 2, 0, false);
        EntityReaverfish school = t.spawnAt(EntityReaverfish::new, 7, 2, 0, false);
        EntityAlphaReaverfish second = new EntityAlphaReaverfish(t.world());
        second.setPosition(t.x(-8), t.y(2), t.z(0));
        t.check(!second.getCanSpawnHere(), "duplicate alpha");
        t.sequence()
            .waitTicks(12)
            .then(() -> {
                t.check(
                    school.isPotionActive(Potion.regeneration) && school.isPotionActive(Potion.damageBoost)
                        && school.isPotionActive(Potion.resistance),
                    "missing aura");
                alpha.captureDrops = true;
                alpha.attackEntityFrom(
                    DamageSource.causePlayerDamage(
                        t.player("Hunter", 0, 0)
                            .entity()),
                    2000);
                t.check(
                    count(alpha, SeaMonstersItems.ALPHA_SKULL) == 1 && count(alpha, SeaMonstersItems.ALPHA_FANG) == 1,
                    "missing trophy");
            })
            .succeed();
    }

    @GameTest(description = "Leeches can be bucketed or attach to a host, then detach on expiry")
    public static void marineLeech(TestContext t) {
        tank(t);
        EntityPlayer player = t.player("Diver", 2, 0)
            .entity();
        EntityLeech leech = t.spawnAt(EntityLeech::new, 0, 1, 0, false);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.water_bucket));
        t.check(
            player.interactWith(leech) && leech.isDead
                && player.getHeldItem()
                    .getItem() == SeaMonstersItems.LEECH_BUCKET,
            "bucket");
        EntityLeech parasite = t.spawnAt(EntityLeech::new, 1, 1, 0, false);
        parasite.getRNG()
            .setSeed(42);
        t.check(
            parasite.attackEntityAsMob(player) && parasite.isDead && player.isPotionActive(OceanEffects.infection),
            "infection");
        player.removePotionEffect(OceanEffects.infection.id);
        player.addPotionEffect(new PotionEffect(OceanEffects.infection.id, 2, 0));
        t.sequence()
            .waitTicks(4)
            .then(
                () -> t.check(
                    !t.world()
                        .getEntitiesWithinAABB(EntityLeech.class, player.boundingBox.expand(3, 3, 3))
                        .isEmpty(),
                    "no leech"))
            .succeed();
    }

    @GameTest(description = "A hurt baby marks its attacker and adults can hear the call beyond normal hunt range")
    public static void marineCall(TestContext t) {
        tank(t);
        EntityPlayer p = t.player("Diver", 0, 0)
            .entity();
        EntityBabyColossoteus baby = t.spawnAt(EntityBabyColossoteus::new, 2, 3, 0, false);
        baby.attackEntityFrom(DamageSource.causePlayerDamage(p), 3);
        t.check(
            p.isPotionActive(OceanEffects.mothersCall) && p.getActivePotionEffect(OceanEffects.mothersCall)
                .getDuration() == 200,
            "no call");
        EntityColossoteus adult = t.spawnAt(EntityColossoteus::new, 48, 2, 0, false);
        t.sequence()
            .waitUntil("adult notices", () -> adult.getAttackTarget() == p, 25)
            .succeed();
    }

    @GameTest(description = "Hesperornis drives into the water for small fish and its meat cooks")
    public static void marineBird(TestContext t) {
        tank(t);
        EntityHesperornis bird = t.spawnAt(EntityHesperornis::new, 0, 5, 0, false);
        EntityGlowFish fish = t.spawnAt(EntityGlowFish::new, 0, 3, 2, false);
        t.turnOff(fish, "swim");
        t.check(
            FurnaceRecipes.smelting()
                .getSmeltingResult(new ItemStack(SeaMonstersItems.RAW_HESPERORNIS))
                .getItem() == SeaMonstersItems.COOKED_HESPERORNIS,
            "cooking");
        bird.getRNG()
            .setSeed(42);
        t.sequence()
            .waitUntil("bird hunts", () -> fish.getHealth() < fish.getMaxHealth(), 170)
            .succeed();
    }

    @GameTest(timeout = 260, description = "AlphaReaverfish dives from a surface spawn and bites a diver")
    public static void marineAlphaReaverfish(TestContext t) {
        surfacePool(t);
        EntityAlphaReaverfish fish = t.spawnAt(EntityAlphaReaverfish::new, 0, 9, 0, false);
        fish.getRNG()
            .setSeed(42);
        EntityPlayer p = t.player("Diver", 0, 9)
            .entity();
        p.setPosition(t.x(0), t.y(6), t.z(9));
        t.sequence()
            .waitUntil("hunts", () -> fish.getAttackTarget() == p, 70)
            .waitUntil("bites", () -> p.getHealth() < 20, 160)
            .then(() -> t.check(fish.isInWater() && fish.posZ > t.z(1), "surface stall"))
            .succeed();
    }

    @GameTest(timeout = 260, description = "Basilosaurus dives from a surface spawn and bites a diver")
    public static void marineBasilosaurus(TestContext t) {
        surfacePool(t);
        EntityBasilosaurus fish = t.spawnAt(EntityBasilosaurus::new, 0, 9, 0, false);
        fish.getRNG()
            .setSeed(42);
        EntityPlayer p = t.player("Diver", 0, 9)
            .entity();
        p.setPosition(t.x(0), t.y(6), t.z(9));
        t.sequence()
            .waitUntil("hunts", () -> fish.getAttackTarget() == p, 70)
            .waitUntil("bites", () -> p.getHealth() < 20, 160)
            .then(() -> t.check(fish.isInWater() && fish.posZ > t.z(1), "surface stall"))
            .succeed();
    }

    @GameTest(timeout = 260, description = "Liopleurodon dives from a surface spawn and bites a diver")
    public static void marineLiopleurodon(TestContext t) {
        surfacePool(t);
        EntityLiopleurodon fish = t.spawnAt(EntityLiopleurodon::new, 0, 9, 0, false);
        fish.getRNG()
            .setSeed(42);
        EntityPlayer p = t.player("Diver", 0, 9)
            .entity();
        p.setPosition(t.x(0), t.y(6), t.z(9));
        t.sequence()
            .waitUntil("hunts", () -> fish.getAttackTarget() == p, 70)
            .waitUntil("bites", () -> p.getHealth() < 20, 160)
            .then(() -> t.check(fish.isInWater() && fish.posZ > t.z(1), "surface stall"))
            .succeed();
    }

    @GameTest(timeout = 260, description = "Mosasaur dives from a surface spawn and bites a diver")
    public static void marineMosasaur(TestContext t) {
        surfacePool(t);
        EntityMosasaur fish = t.spawnAt(EntityMosasaur::new, 0, 9, 0, false);
        fish.getRNG()
            .setSeed(42);
        EntityPlayer p = t.player("Diver", 0, 9)
            .entity();
        p.setPosition(t.x(0), t.y(6), t.z(9));
        t.sequence()
            .waitUntil("hunts", () -> fish.getAttackTarget() == p, 70)
            .waitUntil("bites", () -> p.getHealth() < 20, 160)
            .then(() -> t.check(fish.isInWater() && fish.posZ > t.z(1), "surface stall"))
            .succeed();
    }

    @GameTest(timeout = 260, description = "Plesiosaur dives from a surface spawn and bites a diver")
    public static void marinePlesiosaur(TestContext t) {
        surfacePool(t);
        EntityPlesiosaur fish = t.spawnAt(EntityPlesiosaur::new, 0, 9, 0, false);
        fish.getRNG()
            .setSeed(42);
        EntityPlayer p = t.player("Diver", 0, 9)
            .entity();
        p.setPosition(t.x(0), t.y(6), t.z(9));
        t.sequence()
            .waitUntil("hunts", () -> fish.getAttackTarget() == p, 70)
            .waitUntil("bites", () -> p.getHealth() < 20, 160)
            .then(() -> t.check(fish.isInWater() && fish.posZ > t.z(1), "surface stall"))
            .succeed();
    }
}
