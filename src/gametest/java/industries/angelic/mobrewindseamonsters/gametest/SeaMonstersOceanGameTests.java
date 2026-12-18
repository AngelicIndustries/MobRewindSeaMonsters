package industries.angelic.mobrewindseamonsters.gametest;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldSettings;

import org.joml.Vector3f;

import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.math.MolangContext;
import com.geckolib.renderer.base.GeoModelRenderer;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.behavioral.gametest.TestPlayer;
import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class SeaMonstersOceanGameTests {

    private SeaMonstersOceanGameTests() {}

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

    private static int count(EntityOceanFish fish, Item item) {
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
        mob.setPosition(t.x(0), t.y(12), t.z(0));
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

    private static void contact(EntityManta mob, EntityPlayer player) {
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

    @GameTest(description = "natural spawn checks require water in both blocks and use the water cap")
    public static void habitat(TestContext t) {
        for (EntityOceanFish fish : new EntityOceanFish[] { new EntitySunfish(t.world()),
            new EntityBaskingShark(t.world()), new EntityTuna(t.world()), new EntityOarfish(t.world()),
            new EntityManta(t.world()) }) {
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

    @GameTest(description = "original jar provides the articulated root, both clips and textures")
    public static void assets(TestContext t) {
        assets(t, "basking_shark", new EntityBaskingShark(t.world()));
        assets(t, "sunfish", new EntitySunfish(t.world()));
        assets(t, "manta", new EntityManta(t.world()));
        assets(t, "tuna", new EntityTuna(t.world()));
        assets(t, "oarfish", new EntityOarfish(t.world()));
        t.sequence()
            .succeed();
    }

    private static void assets(TestContext t, String id, EntityOceanFish fish) {
        ModelOceanFish model = new ModelOceanFish(id);
        t.check(
            model.getBakedModel(fish)
                .getBone("all")
                .isPresent(),
            id + " has no root");
        for (String clip : new String[] { "idle", "swim" }) {
            t.check(model.getBakedAnimation(fish, "animation." + id + "." + clip) != null, id + " missing " + clip);
        }
        BakedGeoModel geo = model.getBakedModel(fish);
        for (int pitch : new int[] { 25, -25 }) {
            ModelPose pose = ModelPose.create(geo);
            fish.prevRotationPitch = fish.rotationPitch = pitch;
            fish.prevRotationYawHead = fish.rotationYawHead = 20;
            fish.prevRenderYawOffset = fish.renderYawOffset = 0;
            model.setCustomAnimations(fish, 1, pose, 0);
            Vector3f nose = GeoModelRenderer.captureTransforms(geo, pose)
                .getBone("all")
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
}
