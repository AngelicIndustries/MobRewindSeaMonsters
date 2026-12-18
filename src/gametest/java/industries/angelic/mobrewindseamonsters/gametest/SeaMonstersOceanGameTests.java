package industries.angelic.mobrewindseamonsters.gametest;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldSettings;

import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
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

    private static int count(EntityOceanFish fish, Item item) {
        int total = 0;
        for (EntityItem drop : fish.capturedDrops) {
            if (drop.getEntityItem()
                .getItem() == item) total += drop.getEntityItem().stackSize;
            drop.setDead();
        }
        return total;
    }

    @GameTest(description = "natural spawn checks require water in both blocks and use the water cap")
    public static void habitat(TestContext t) {
        for (EntityOceanFish fish : new EntityOceanFish[] { new EntitySunfish(t.world()),
            new EntityBaskingShark(t.world()) }) {
            fish.setPosition(t.x(0), t.y(0), t.z(0));
            t.fill(-3, 0, -3, 3, 3, 3, Blocks.water);
            t.check(fish.getCanSpawnHere(), "open water rejected");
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
