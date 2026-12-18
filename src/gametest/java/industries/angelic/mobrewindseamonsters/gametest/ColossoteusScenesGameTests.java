package industries.angelic.mobrewindseamonsters.gametest;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.zip.GZIPInputStream;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

import industries.angelic.behavioral.entity.Brain;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusPart;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusCombatRules;

/**
 * The colossoteus' acceptance scenes, from its brief (docs/COLOSSOTEUS.md): the steep bank and the shelving beach are
 * jack's own, from his ocean save; the rest are built here, as his river world isn't to hand. Every scene checks the
 * brief's never rules every tick.
 */
public final class ColossoteusScenesGameTests {

    /** Where the extract of jack's ocean save sits: its block at the test's origin. */
    private static final int BEACH_X = -529, BEACH_Y = 146, BEACH_Z = 92;

    /**
     * jack's beach, from his ocean save: a steep bank where his villagers stood, deep water off it, and a shelving
     * beach to the east. It clears itself after the test.
     */
    private static void beach(TestContext t) {
        World world = t.world();
        int ox = MathHelper.floor_double(t.x(0)), oy = MathHelper.floor_double(t.y(0)),
            oz = MathHelper.floor_double(t.z(0));
        int[] box = new int[6];
        try (InputStream raw = ColossoteusScenesGameTests.class.getResourceAsStream("/scenes/ocean-beach.bin.gz");
            DataInputStream in = new DataInputStream(new GZIPInputStream(raw))) {
            for (int i = 0; i < 6; i++) box[i] = in.readInt();
            for (int y = box[2]; y <= box[3]; y++)
                for (int z = box[4]; z <= box[5]; z++) for (int x = box[0]; x <= box[1]; x++) {
                    int id = in.readUnsignedByte();
                    Block block = id == 9 ? Blocks.water : Block.getBlockById(id);
                    world.setBlock(
                        ox + x - BEACH_X,
                        oy + y - BEACH_Y,
                        oz + z - BEACH_Z,
                        block == null ? Blocks.stone : block,
                        0,
                        2);
                }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // Where the extract ends his world goes on: its edge goes on 6 blocks out as it is there, then a wall, so
        // nothing leaves it for the air of the test's flat world.
        int ex0 = ox + box[0] - BEACH_X, ex1 = ox + box[1] - BEACH_X, ez0 = oz + box[4] - BEACH_Z,
            ez1 = oz + box[5] - BEACH_Z;
        int x0 = ex0 - 7, x1 = ex1 + 7, z0 = ez0 - 7, z1 = ez1 + 7, y0 = oy, y1 = oy + box[3] - BEACH_Y;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean wall = x == x0 || x == x1 || z == z0 || z == z1;
            if (!wall && x >= ex0 && x <= ex1 && z >= ez0 && z <= ez1) continue;
            int fx = Math.max(ex0, Math.min(ex1, x)), fz = Math.max(ez0, Math.min(ez1, z));
            for (int y = y0; y <= y1; y++)
                world.setBlock(x, y, z, wall ? Blocks.stone : world.getBlock(fx, y, fz), 0, 2);
        }
        t.onEnd(() -> {
            for (int y = y1; y >= y0; y--)
                for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) world.setBlock(x, y, z, Blocks.air, 0, 2);
        });
        t.player("Watcher", -10, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
    }

    /** Spawns at a point in jack's save, on the beach placed by {@link #beach}. */
    private static <E extends net.minecraft.entity.EntityLiving> E onBeach(TestContext t,
        java.util.function.Function<World, E> factory, double x, double y, double z, boolean still) {
        return t.spawnAt(factory, x - BEACH_X - .5, y - BEACH_Y, z - BEACH_Z - .5, still);
    }

    /**
     * Deep water, {@code depth} blocks, over stone from x -24 to {@code east} and z -30 to 30, walled; a flat stone
     * shore east of it up to x {@code east + 15}, a block above the water.
     */
    private static void sea(TestContext t, int depth, int east) {
        t.fill(-25, -1, -31, east + 16, depth, 31, Blocks.stone);
        t.fill(-24, 0, -30, east, depth - 1, 30, Blocks.water);
        t.fill(-24, depth, -30, east, depth, 30, Blocks.air);
        t.fill(-25, depth + 1, -31, east + 16, depth + 12, 31, Blocks.air);
        t.onEnd(() -> t.fill(-25, -1, -31, east + 16, depth + 12, 31, Blocks.air));
        t.player("Watcher", 0, -40)
            .gameMode(WorldSettings.GameType.CREATIVE);
    }

    private static EntityVillager villager(TestContext t, EntityVillager villager) {
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        return villager;
    }

    /**
     * The brief's never rules, every tick: its brain runs; its tail and its middle never leave the water, though its
     * head, jaws, body and fins may in a lunge; it doesn't rock back and forth or twitch its heading at rest; it hurts
     * the prey only with its jaws.
     */
    private static HurtRecorder nevers(TestContext t, EntityColossoteus mob, EntityLivingBase... prey) {
        t.always(
            "its brain runs",
            () -> !t.brain(mob)
                .hasFailed());
        // Its last 40 ticks, logged when a rule breaks.
        String[] recent = new String[40];
        t.always("its ticks are recorded", () -> {
            double yaw = Math.toRadians(mob.rotationYaw);
            recent[(int) (t.tick() % recent.length)] = String.format(
                "t%d pos %.2f %.2f %.2f yaw %.1f pitch %.1f forward %.3f depth %s activity %s target %.1f opening %s",
                t.tick(),
                mob.posX - t.x(0),
                mob.posY - t.y(0),
                mob.posZ - t.z(0),
                mob.rotationYaw,
                mob.rotationPitch,
                -Math.sin(yaw) * mob.motionX + Math.cos(yaw) * mob.motionZ,
                mob.swimDepth(),
                t.activity(mob),
                mob.getAttackTarget() == null ? -1 : mob.getDistanceToEntity(mob.getAttackTarget()),
                mob.opensWithSonar());
            return true;
        });
        Runnable dump = () -> {
            for (int i = 1; i <= recent.length; i++) {
                String line = recent[(int) ((t.tick() + i) % recent.length)];
                if (line != null) MobRewindSeaMonsters.LOG.info("[gametest]   {}", line);
            }
        };
        t.always("its tail and its middle stay in the water", () -> {
            // Its parts are placed from its first move on.
            if (mob.ticksExisted < 5) return true;
            if (!mob.worldObj.isMaterialInBB(mob.boundingBox, Material.water)) {
                MobRewindSeaMonsters.LOG.info("[gametest] its middle is out of the water: {}", mob.boundingBox);
                dump.run();
                return false;
            }
            for (EntityColossoteusPart part : mob.getBodyParts()) {
                if (!part.canBeCollidedWith() || !part.field_146032_b.startsWith("bone")) continue;
                if (!mob.worldObj.isMaterialInBB(part.boundingBox, Material.water)) {
                    MobRewindSeaMonsters.LOG.info(
                        "[gametest] its {} is out of the water, in the scene at {}",
                        part.field_146032_b,
                        part.boundingBox.getOffsetBoundingBox(-t.x(0), -t.y(0), -t.z(0)));
                    dump.run();
                    return false;
                }
            }
            return true;
        });
        // Reversals of its way along its heading, and of its turn, in the last 100 and 40 ticks.
        int[] along = new int[100], turn = new int[40];
        float[] last = { 0, 0 };
        t.always("it doesn't rock back and forth", () -> {
            double yaw = Math.toRadians(mob.rotationYaw);
            double forward = -Math.sin(yaw) * mob.motionX + Math.cos(yaw) * mob.motionZ;
            int i = (int) (t.tick() % along.length);
            along[i] = 0;
            if (Math.abs(forward) > .03) {
                float sign = Math.signum((float) forward);
                if (last[0] != 0 && sign != last[0]) along[i] = 1;
                last[0] = sign;
            }
            if (sum(along) <= 4) return true;
            dump.run();
            return false;
        });
        // Held still or all but, as its rule is for its rest; on its way it steers this way and that a little.
        t.always("its heading doesn't twitch", () -> {
            float delta = MathHelper.wrapAngleTo180_float(mob.rotationYaw - mob.prevRotationYaw);
            int i = (int) (t.tick() % turn.length);
            turn[i] = 0;
            if (Math.abs(delta) > .5F && mob.motionX * mob.motionX + mob.motionZ * mob.motionZ < .15 * .15) {
                float sign = Math.signum(delta);
                if (last[1] != 0 && sign != last[1]) turn[i] = 1;
                last[1] = sign;
            }
            if (sum(turn) <= 6) return true;
            dump.run();
            return false;
        });
        HurtRecorder hurts = new HurtRecorder(mob, prey);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(hurts);
        t.onEnd(() -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(hurts));
        t.always("it hurts prey only with its jaws or sonar", () -> {
            if (!hurts.missed) return true;
            dump.run();
            return false;
        });
        return hurts;
    }

    /** Check contact at the damage event, before knockback. A sonar hit or drowning cannot pass a bite test. */
    public static final class HurtRecorder {

        private final EntityColossoteus mob;
        private final java.util.List<EntityLivingBase> prey;
        private final java.util.Map<EntityLivingBase, String> last = new java.util.IdentityHashMap<>();
        private boolean missed;
        private int snarls;

        HurtRecorder(EntityColossoteus mob, EntityLivingBase[] prey) {
            this.mob = mob;
            this.prey = java.util.Arrays.asList(prey);
        }

        boolean bitten(EntityLivingBase target) {
            return "mob".equals(last.get(target)) && hurt(target);
        }

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onSound(net.minecraftforge.event.entity.PlaySoundAtEntityEvent event) {
            if (event.entity == mob && EntityColossoteus.BITE_SOUND.equals(event.name) && event.pitch < .9F) snarls++;
        }

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
            if (event.source.getEntity() != mob || !prey.contains(event.entityLiving) || event.ammount <= 0) return;
            String type = event.source.getDamageType();
            last.put(event.entityLiving, type);
            if (!"colossoteus_sonar".equals(type) && !mob.jawsOn(event.entityLiving)) missed = true;
        }
    }

    private static int sum(int[] flags) {
        int n = 0;
        for (int f : flags) n += f;
        return n;
    }

    /**
     * What its brain costs a tick, smoothed, summed from tick {@code from} on: total nanoseconds, ticks, and the most.
     */
    private static double[] cost(TestContext t, EntityColossoteus mob, int from) {
        double[] cost = new double[3];
        t.always("its cost is measured", () -> {
            Brain<?> brain = t.brain(mob);
            if (brain != null && mob.ticksExisted >= from) {
                cost[0] += brain.costNanos();
                cost[1]++;
                cost[2] = Math.max(cost[2], brain.peakNanos());
            }
            return true;
        });
        return cost;
    }

    private static double meanMicros(double[] cost) {
        return cost[1] == 0 ? 0 : cost[0] / cost[1] / 1000;
    }

    private static boolean hurt(EntityLivingBase prey) {
        return prey.getHealth() < prey.getMaxHealth() || !prey.isEntityAlive();
    }

    @GameTest(
        timeout = 900,
        description = "open sea: a colossoteus 10 blocks off a flat shore that drops into deep water lunges at a villager at its edge and bites it")
    public static void bitesAVillagerAtTheEdgeOfAFlatShore(TestContext t) {
        sea(t, 20, 30);
        EntityVillager prey = villager(t, t.spawnAt(EntityVillager::new, 31, 21, 0, true));
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 20, 3.5, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        HurtRecorder hurts = nevers(t, mob, prey);
        t.sequence()
            .waitUntil("the villager is bitten", () -> hurts.bitten(prey), 800)
            .succeed();
    }

    @GameTest(
        timeout = 1500,
        description = "jack's steep bank: a villager on top of the bank is out of reach, as only its jaw in the bank would reach; a colossoteus where he saw one never lunges at it and gives it up")
    public static void leavesAVillagerOnJacksSteepBankAlone(TestContext t) {
        beach(t);
        // On the grass at the bank's edge, a block above the water; the bed drops 3, 7, 10, 21 blocks a block out.
        // Jack ruled it safe, as the corner at his drop, 2026-12-09.
        EntityVillager prey = villager(t, onBeach(t, EntityVillager::new, -528.5, 192, 85.5, true));
        // Facing the bank, as he saw it, its tail out over deep water.
        EntityColossoteus mob = onBeach(t, EntityColossoteus::new, -529.5, 176.4, 95.7, false);
        mob.rotationYaw = mob.prevRotationYaw = 180;
        nevers(t, mob, prey);
        t.always("it never lunges", () -> !mob.isLunging());
        t.always("the villager is never bitten", () -> !hurt(prey));
        t.sequence()
            .waitUntil("it gives the villager up", () -> mob.gaveUpOn(prey), 1400)
            .succeed();
    }

    @GameTest(
        timeout = 1500,
        description = "jack's report, 2026-12-09: a villager in the corner at the top of his steep diagonal bank is out of reach, as only its head in the bank would reach; a colossoteus 11 blocks off never lunges at it and gives it up")
    public static void leavesAVillagerInTheCornerOfJacksDropAlone(TestContext t) {
        beach(t);
        // On the grass in the corner, level with the water, which is 3, 6, 8, then 18 deep a block out each way; where
        // and as his colossoteus was. Jack posed it there and judged the corner safe.
        EntityVillager prey = villager(t, onBeach(t, EntityVillager::new, -536.5, 191, 78.5, true));
        EntityColossoteus mob = onBeach(t, EntityColossoteus::new, -541.5, 176.5, 88.3, false);
        mob.rotationYaw = mob.prevRotationYaw = 207.3F;
        nevers(t, mob, prey);
        t.always("it never lunges", () -> !mob.isLunging());
        t.always("the villager is never bitten", () -> !hurt(prey));
        t.sequence()
            .waitUntil("it gives the villager up", () -> mob.gaveUpOn(prey), 1400)
            .succeed();
    }

    @GameTest(
        timeout = 1500,
        description = "jack's shelving beach: a villager standing ankle-deep at the water's edge is out of reach, as a colossoteus has nowhere within reach to wait; it never lunges at it and gives it up")
    public static void leavesAVillagerAnkleDeepOnJacksBeachAlone(TestContext t) {
        beach(t);
        // In the last block of water, on the sand under it; the bed shelves a block deeper a block out. Jack ruled it
        // safe, 2026-12-09: within 16 blocks the water is too shallow for its body to wait in.
        EntityVillager prey = villager(t, onBeach(t, EntityVillager::new, -497.5, 190, 100.5, true));
        EntityColossoteus mob = onBeach(t, EntityColossoteus::new, -520.5, 172.5, 100.5, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        nevers(t, mob, prey);
        t.always("it never lunges", () -> !mob.isLunging());
        t.always("the villager is never bitten", () -> !hurt(prey));
        t.sequence()
            .waitUntil("it gives the villager up", () -> mob.gaveUpOn(prey), 1400)
            .succeed();
    }

    @GameTest(
        timeout = 1500,
        description = "jack's shelving beach: a villager 6 blocks up the beach is out of reach; a colossoteus never lunges at it and gives it up")
    public static void leavesAVillagerUpJacksBeachAlone(TestContext t) {
        beach(t);
        EntityVillager prey = villager(t, onBeach(t, EntityVillager::new, -492.5, 191, 100.5, true));
        EntityColossoteus mob = onBeach(t, EntityColossoteus::new, -520.5, 172.5, 100.5, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        nevers(t, mob, prey);
        t.always("it never lunges", () -> !mob.isLunging());
        t.always("the villager is never bitten", () -> !hurt(prey));
        t.sequence()
            .waitUntil("it gives the villager up", () -> mob.gaveUpOn(prey), 1400)
            .succeed();
    }

    @GameTest(
        timeout = 1500,
        description = "a river 12 wide and 10 deep: a colossoteus swims up it from a lake, its fins folded, and bites a villager on the bank at its end")
    public static void bitesAVillagerAtTheEndOfANarrowRiver(TestContext t) {
        // A lake 56 long, 40 across and 20 deep, room for its body, and a river from it 12 wide, 10 deep and 30 long,
        // ending at a bank a block above the water.
        t.fill(-41, -1, -21, 66, 20, 20, Blocks.stone);
        t.fill(-40, 0, -20, 15, 19, 19, Blocks.water);
        t.fill(16, 10, -6, 45, 19, 5, Blocks.water);
        t.fill(-40, 20, -20, 15, 20, 19, Blocks.air);
        t.fill(16, 20, -6, 45, 20, 5, Blocks.air);
        t.fill(-41, 21, -21, 66, 32, 20, Blocks.air);
        t.onEnd(() -> t.fill(-41, -1, -21, 66, 32, 20, Blocks.air));
        t.player("Watcher", 0, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityVillager prey = villager(t, t.spawnAt(EntityVillager::new, 46, 21, 0, true));
        // In the lake at the river's mouth, its fins spread as in open water, 35 blocks from them: within the 40 it
        // notices prey at, so it swims up the river after them.
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 12, 8.5, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        // Held from roaming until it has noticed them, and given them at once: noticing them can take it ten seconds,
        // in which it sinks to its depth at the foot of the step and turns askew to it, and from there it can take
        // minutes to line up with the river again. The river is what this tests, not that start.
        t.turnOff(mob, "wander");
        mob.setAttackTarget(prey);
        HurtRecorder hurts = nevers(t, mob, prey);
        boolean[] folded = { false };
        t.always("its fins fold in the river", () -> {
            if (mob.posX > t.x(24) && mob.finFold(1) > .5F) folded[0] = true;
            return true;
        });
        t.sequence()
            .waitUntil("it takes the villager", () -> mob.getAttackTarget() == prey, 200)
            .then(
                () -> t.brain(mob)
                    .toggleActivity("wander"))
            .waitUntil("the villager is bitten", () -> hurts.bitten(prey), 1200)
            .then(() -> t.check(folded[0], "it swam the river with its fins spread"))
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "the same river from the foot of the step at its mouth: a colossoteus at its depth in the lake, under the river's bed and askew to it, rises up the step, swims up the river and bites the villager")
    public static void bitesAVillagerUpARiverFromTheFootOfItsStep(TestContext t) {
        t.fill(-41, -1, -21, 66, 20, 20, Blocks.stone);
        t.fill(-40, 0, -20, 15, 19, 19, Blocks.water);
        t.fill(16, 10, -6, 45, 19, 5, Blocks.water);
        t.fill(-40, 20, -20, 15, 20, 19, Blocks.air);
        t.fill(16, 20, -6, 45, 20, 5, Blocks.air);
        t.fill(-41, 21, -21, 66, 32, 20, Blocks.air);
        t.onEnd(() -> t.fill(-41, -1, -21, 66, 32, 20, Blocks.air));
        t.player("Watcher", 0, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityVillager prey = villager(t, t.spawnAt(EntityVillager::new, 46, 21, 0, true));
        // As it lies after waiting unnoticed by the river's mouth: sunk to its depth, 4 blocks under the river's bed,
        // 4 from the step, where a turn swings its jaw into the step's face, and turned from the river's line.
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 12, 6, -.5, false);
        mob.rotationYaw = mob.prevRotationYaw = -101;
        // It notices them itself, which can take it ten seconds, in which it shifts about at the foot of the step;
        // held from roaming till then. Backed out of the 40 blocks it notices prey at by then, it is given them: what
        // it does from wherever that left it is what this tests.
        t.turnOff(mob, "wander");
        HurtRecorder hurts = nevers(t, mob, prey);
        int[] noticed = { -1 };
        t.always("it has them within ten seconds", () -> {
            if (noticed[0] < 0 && mob.getAttackTarget() != prey && t.tick() >= 200) mob.setAttackTarget(prey);
            if (noticed[0] < 0 && mob.getAttackTarget() == prey) {
                noticed[0] = (int) t.tick();
                t.brain(mob)
                    .toggleActivity("wander");
            }
            return true;
        });
        // Up the step and the river, and a second lunge if its first misses, which it makes ten seconds after.
        t.sequence()
            .waitUntil("it has the villager", () -> noticed[0] >= 0, 210)
            .waitUntil("the villager is bitten", () -> hurts.bitten(prey), 600)
            .succeed();
    }

    @GameTest(
        timeout = 600,
        description = "a colossoteus just spawned at the surface goes for a villager afloat 15 blocks off and snarls as it bites, and its hunt costs under 2 ms a tick")
    public static void bitesAVillagerFromJustSpawnedAtTheSurface(TestContext t) {
        sea(t, 22, 55);
        EntityVillager prey = villager(t, t.spawnAt(EntityVillager::new, 15, 21, 0, true));
        // Its box's top just under the surface.
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 12.5, 0, false);
        HurtRecorder hurts = nevers(t, mob, prey);
        double[] cost = cost(t, mob, 20);
        t.sequence()
            .waitUntil("the villager is bitten", () -> hurts.bitten(prey), 500)
            .then(() -> {
                t.check(hurts.snarls > 0, "it snarls as it bites");
                MobRewindSeaMonsters.LOG.info(
                    "[gametest] its hunt cost {} us a tick on average, {} us at most",
                    meanMicros(cost),
                    cost[2] / 1000);
                t.check(meanMicros(cost) <= 2000, "its hunt cost " + meanMicros(cost) + " us a tick on average");
            })
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "opening on a villager afloat 25 blocks off, a colossoteus holds off and hits it with its sonar before it charges in and bites")
    public static void opensOnAVillagerWithItsSonar(TestContext t) {
        sonarOpening(t, 25);
    }

    @GameTest(timeout = 950, description = "it rises to aim when the opening hunt starts exactly at the hold distance")
    public static void sonarAtHoldDistance(TestContext t) {
        sonarOpening(t, 14);
    }

    @GameTest(timeout = 950, description = "it rises even when the hold point is within a block")
    public static void sonarNearHoldDistance(TestContext t) {
        sonarOpening(t, 15);
    }

    @GameTest(timeout = 950, description = "it makes room to aim at a swimmer too close and high for its pitch")
    public static void sonarUnderSwimmer(TestContext t) {
        sonarOpening(t, 6);
    }

    private static void sonarOpening(TestContext t, int distance) {
        sea(t, 22, 55);
        EntityVillager prey = villager(t, t.spawnAt(EntityVillager::new, distance, 21, 0, true));
        // Held afloat where it is: a villager that doesn't swim sinks, and near the bottom is shore prey, not water
        // prey.
        double px = prey.posX, py = prey.posY, pz = prey.posZ;
        t.always("the villager stays afloat", () -> {
            if (prey.isEntityAlive()) {
                prey.setPosition(px, py, pz);
                prey.motionX = prey.motionY = prey.motionZ = 0;
            }
            return true;
        });
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 3.5, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        // At short range, start the hunt here before wandering can change the angle.
        if (distance <= 15) mob.setAttackTarget(prey);
        // It opens with its sonar three times in four; here always.
        mob.openWithSonar(200);
        HurtRecorder hurts = nevers(t, mob, prey);
        boolean[] sonared = { false };
        t.always("it doesn't bite before its sonar hits", () -> {
            String last = hurts.last.get(prey);
            if ("colossoteus_sonar".equals(last)) sonared[0] = true;
            return sonared[0] || !"mob".equals(last);
        });
        t.sequence()
            .waitUntil("its sonar hits the villager", () -> sonared[0], 600)
            .waitUntil("the villager is bitten", () -> hurts.bitten(prey) && !prey.isEntityAlive(), 300)
            .succeed();
    }

    @GameTest(
        timeout = 1300,
        description = "a colossoteus roaming under a raft afloat on deep water keeps to its depth, as in open water")
    public static void roamsUnderARaftAtItsDepth(TestContext t) {
        sea(t, 24, 55);
        // Planks in place of the water's top layer, over most of the sea, as jack's platform: whatever way it roams
        // it meets an edge of it.
        t.fill(-12, 23, -20, 40, 23, 20, Blocks.planks);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, -18, 3.5, 0, false);
        nevers(t, mob);
        double[] highest = { 0 };
        t.always("it stays at its depth, 14 blocks under the surface", () -> {
            highest[0] = Math.max(highest[0], mob.posY - t.y(0));
            if (highest[0] <= 24 - ColossoteusCombatRules.DEEP_DEPTH + 1) return true;
            MobRewindSeaMonsters.LOG.info("[gametest] it rose to {} at x {}", highest[0], mob.posX - t.x(0));
            return false;
        });
        t.sequence()
            .waitUntil("it swims under the raft", () -> mob.posX - t.x(0) > 0, 1200)
            .waitTicks(60)
            .succeed();
    }

    @GameTest(timeout = 700, description = "a colossoteus breaks the boat of a player afloat 20 blocks off")
    public static void breaksTheBoatOfAPlayerLyingStill(TestContext t) {
        boat(t, 20, 0, 0, 600);
    }

    @GameTest(
        timeout = 1300,
        description = "a colossoteus catches a player rowing away from 25 blocks off at a boat's full speed, and breaks their boat")
    public static void catchesAPlayerRowingAway(TestContext t) {
        boat(t, 25, .4, 0, 1200);
    }

    @GameTest(
        timeout = 1300,
        description = "a colossoteus heading the other way turns and catches a player rowing away from 25 blocks behind it")
    public static void turnsAndCatchesAPlayerRowingAway(TestContext t) {
        boat(t, 25, .4, 90, 1200);
    }

    @GameTest(
        timeout = 1300,
        description = "a colossoteus notices a player rowing away from 55 blocks off, and catches them")
    public static void noticesABoatFarOff(TestContext t) {
        boat(t, 55, .4, 90, 1200);
    }

    /** A player in a boat {@code off} blocks east of it, rowing on east at {@code speed} blocks a tick. */
    private static void boat(TestContext t, int off, double speed, float yaw, int within) {
        sea(t, 24, 420);
        // It breaks a hull only where mobs may break things, which the test world turns off.
        t.world()
            .getGameRules()
            .setOrCreateGameRule("mobGriefing", "true");
        t.onEnd(
            () -> t.world()
                .getGameRules()
                .setOrCreateGameRule("mobGriefing", "false"));
        // Et Futurum's boat, as jack rows: it takes the place of vanilla's, which it keeps out of the world.
        net.minecraft.entity.Entity boat = net.minecraft.entity.EntityList
            .createEntityByName("etfuturum.new_boat", t.world());
        boat.setPosition(t.x(off), t.y(24.2), t.z(0));
        t.check(
            t.world()
                .spawnEntityInWorld(boat),
            "the boat joins the world");
        industries.angelic.behavioral.gametest.TestPlayer rower = t.player("Rower", off, 0)
            .undying()
            .ride(boat);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 3.5, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = mob.renderYawOffset = mob.rotationYawHead = yaw;
        nevers(t, mob);
        t.always("the boat is rowed on", () -> {
            // Rowed by hand: Et Futurum's boat takes its rowing from its rider's client, which a test player lacks.
            if (!boat.isDead && speed > 0) {
                boat.motionX = speed;
                boat.motionZ = 0;
            }
            return true;
        });
        t.sequence()
            .waitUntil("their boat is broken", () -> {
                if (!boat.isDead) return false;
                MobRewindSeaMonsters.LOG
                    .info("[gametest] boat broken {} blocks from where it set off", boat.posX - t.x(off));
                return true;
            }, within)
            .succeed();
    }

    @GameTest(timeout = 200, description = "a colossoteus takes hits all along its body, from its jaws to its tail")
    public static void takesHitsAllAlongItsBody(TestContext t) {
        sea(t, 24, 55);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 20, 8, 0, false);
        industries.angelic.behavioral.gametest.TestPlayer swimmer = t.player("Hitter", 0, -38);
        net.minecraft.entity.player.EntityPlayer hitter = swimmer.entity();
        t.sequence()
            .waitTicks(60)
            .then(() -> {
                MobRewindSeaMonsters.LOG.info("[gametest] box {} yaw {}", mob.boundingBox, mob.rotationYaw);
                for (net.minecraft.entity.Entity part : mob.getParts()) MobRewindSeaMonsters.LOG.info(
                    "[gametest] part {} collides {} box {}",
                    ((net.minecraft.entity.boss.EntityDragonPart) part).field_146032_b,
                    part.canBeCollidedWith(),
                    part.boundingBox);
                double yaw = Math.toRadians(mob.rotationYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw);
                StringBuilder missed = new StringBuilder();
                for (int along = 12; along >= -40; along--) {
                    double x = mob.posX + fx * along, z = mob.posZ + fz * along;
                    StringBuilder line = new StringBuilder();
                    boolean any = false;
                    for (double y = mob.posY + 12; y >= mob.posY - 3; y -= 1) {
                        // From the side, as an arrow flies: the nearest thing it would strike.
                        net.minecraft.util.Vec3 from = net.minecraft.util.Vec3
                            .createVectorHelper(x + fz * 8, y, z - fx * 8),
                            to = net.minecraft.util.Vec3.createVectorHelper(x - fz * 8, y, z + fx * 8);
                        net.minecraft.entity.Entity struck = null;
                        double nearest = Double.MAX_VALUE;
                        for (Object each : mob.worldObj.getEntitiesWithinAABBExcludingEntity(
                            hitter,
                            net.minecraft.util.AxisAlignedBB
                                .getBoundingBox(
                                    Math.min(from.xCoord, to.xCoord),
                                    y,
                                    Math.min(from.zCoord, to.zCoord),
                                    Math.max(from.xCoord, to.xCoord),
                                    y,
                                    Math.max(from.zCoord, to.zCoord))
                                .expand(1, 1, 1))) {
                            net.minecraft.entity.Entity entity = (net.minecraft.entity.Entity) each;
                            if (!entity.canBeCollidedWith()) continue;
                            net.minecraft.util.MovingObjectPosition at = entity.boundingBox.expand(.3, .3, .3)
                                .calculateIntercept(from, to);
                            if (at != null && from.distanceTo(at.hitVec) < nearest) {
                                nearest = from.distanceTo(at.hitVec);
                                struck = entity;
                            }
                        }
                        if (struck == null) {
                            line.append('.');
                            continue;
                        }
                        any = true;
                        mob.hurtResistantTime = 0;
                        float before = mob.getHealth();
                        boolean accepted = struck
                            .attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(hitter), 2);
                        boolean hurt = accepted && mob.getHealth() < before;
                        char mark = struck == mob ? 'M'
                            : struck instanceof net.minecraft.entity.boss.EntityDragonPart
                                ? ((net.minecraft.entity.boss.EntityDragonPart) struck).field_146032_b.charAt(0)
                                : '?';
                        line.append(hurt ? mark : '!');
                        if (!hurt) missed.append(along)
                            .append(' ');
                    }
                    MobRewindSeaMonsters.LOG.info("[gametest] along {} top down: {}", along, line);
                }
                t.check(missed.length() == 0, "hits refused along its body at " + missed);
                // A swimmer a block over each part of it, and over its back, clicks on it as a client would.
                java.util.List<net.minecraft.entity.Entity> targets = new java.util.ArrayList<>(
                    java.util.Arrays.asList(mob.getParts()));
                targets.add(mob);
                StringBuilder refused = new StringBuilder();
                for (net.minecraft.entity.Entity target : targets) {
                    net.minecraft.util.AxisAlignedBB box = target.boundingBox;
                    hitter.setPosition((box.minX + box.maxX) / 2, box.maxY + 1, (box.minZ + box.maxZ) / 2);
                    mob.hurtResistantTime = 0;
                    float before = mob.getHealth();
                    swimmer.strike(target);
                    if (mob.getHealth() >= before) refused
                        .append(
                            target == mob ? "its box"
                                : ((net.minecraft.entity.boss.EntityDragonPart) target).field_146032_b)
                        .append(' ');
                }
                t.check(refused.length() == 0, "a swimmer's hits from a block over it refused on " + refused);
            })
            .succeed();
    }

    @GameTest(timeout = 1300, description = "a colossoteus roaming open water costs under 2 ms a tick on average")
    public static void roamsOpenWaterCheaply(TestContext t) {
        sea(t, 24, 55);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 15, 3.5, 0, false);
        nevers(t, mob);
        // From after its first few searches, which run while the game is still warming up.
        double[] cost = cost(t, mob, 200);
        t.sequence()
            .waitTicks(1200)
            .then(() -> {
                MobRewindSeaMonsters.LOG.info(
                    "[gametest] roaming cost {} us a tick on average, {} us at most",
                    meanMicros(cost),
                    cost[2] / 1000);
                t.check(meanMicros(cost) <= 2000, "roaming cost " + meanMicros(cost) + " us a tick on average");
            })
            .succeed();
    }

    @GameTest(
        timeout = 4500,
        description = "shot by an archer on a ledge 8 blocks up, out of its reach, a colossoteus leaves within 10 seconds and stays out of bow range for 3 minutes")
    public static void leavesAnArcherOnALedge(TestContext t) {
        sea(t, 22, 55);
        // A ledge on the shore, its top 8 blocks above the water.
        t.fill(57, 23, -1, 59, 29, 1, Blocks.stone);
        EntityPlayerMP archer = t.player("Archer", 58, 0)
            .gameMode(WorldSettings.GameType.SURVIVAL)
            .entity();
        archer.setPositionAndUpdate(t.x(58), t.y(30), t.z(0));
        // Facing the archer, so it has to turn round to go.
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 40, 3.5, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = -90;
        nevers(t, mob, archer);
        double[] shot = new double[2];
        t.sequence()
            .waitTicks(40)
            .then(() -> {
                EntityArrow arrow = new EntityArrow(t.world(), archer, 1);
                t.check(mob.attackEntityFrom(DamageSource.causeArrowDamage(arrow, archer), 4), "the arrow didn't hit");
                shot[0] = mob.getDistanceToEntity(archer);
                shot[1] = t.tick();
            })
            .waitUntil(
                "it is on its way, 8 blocks further off",
                () -> mob.retreatRequested() && mob.getDistanceToEntity(archer) >= shot[0] + 8,
                200)
            .waitUntil("it is out of bow range", () -> mob.getDistanceToEntity(archer) >= 48, 400)
            .then(
                () -> t.always(
                    "it stays out of bow range",
                    () -> t.tick() > shot[1] + 4100 || mob.getDistanceToEntity(archer) >= 46))
            .waitTicks(3500)
            .succeed();
    }
}
