package industries.angelic.mobrewindseamonsters.gametest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSettings;

import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.animation.state.ModelPose;

import industries.angelic.behavioral.compat.modern.Controls;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.body.Tail;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.entity.ColossoteusRig;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusMotor;

/**
 * The colossoteus in a tank like the review aquarium: it breaches at prey on a ledge and bites it, and backs its head
 * out of the bank and itself out of corners.
 */
public final class SeaMonstersColossoteusGameTests {

    private SeaMonstersColossoteusGameTests() {}

    /** Its head and jaw, as {@link EntityColossoteus#partsInBlocks} numbers its parts. */
    private static final int FRONT = 1 | 1 << 1;

    /**
     * A glass tank 81 by 65 and 22 deep on the floor, open on top, with a stone ledge 6 wide along its west side at
     * the water's surface, as the review aquarium; a 28-block body needs that room to turn. It clears itself after
     * the test, as the arena's own reset reaches 24 blocks out and 10 up only.
     */
    private static void tank(TestContext t) {
        t.fill(-24, 0, -32, 56, 21, 32, Blocks.glass);
        t.fill(-23, 0, -31, 55, 21, 31, Blocks.water);
        t.fill(-23, 0, -31, -18, 21, 31, Blocks.stone);
        t.onEnd(() -> t.fill(-24, 0, -32, 56, 22, 32, Blocks.air));
        t.player("Watcher", 0, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
    }

    private static void runs(TestContext t, EntityColossoteus colossoteus) {
        t.always(
            "its brain runs",
            () -> !t.brain(colossoteus)
                .hasFailed());
    }

    @GameTest(description = "Both fins fold back and the flukes stay part of the tail through a bite")
    public static void flukesAndFins(TestContext t) {
        ColossoteusRig rig = ColossoteusRig.get();
        t.check(rig != null, "no rig");
        for (int action : new int[] { 0, EntityColossoteus.BITE, EntityColossoteus.SONAR }) {
            ModelPose pose = rig.sample(action, 8, 15, true);
            double[][] open = rig.bounds(pose, 0);
            t.check(open[5][0] < -5 && open[5][3] > 5, "missing flukes " + action);
            ColossoteusRig.applyFold(pose, 1);
            double[][] folded = rig.bounds(pose, 0);
            for (int i = 6; i <= 7; i++) {
                t.check(folded[i][0] > -4.1 && folded[i][3] < 4.1, "fin still spread " + i);
                t.check(folded[i][2] < open[i][2], "fin did not sweep back " + i);
            }
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "stranded travel decays the colossoteus's gait once per tick")
    public static void strandedGait(TestContext t) {
        EntityColossoteus mob = t.spawn(EntityColossoteus::new, 0, 0);
        mob.prevPosX = mob.posX;
        mob.prevPosZ = mob.posZ;
        mob.limbSwingAmount = .5F;
        mob.limbSwing = 0;
        mob.moveEntityWithHeading(0, 0);
        t.check(Math.abs(mob.prevLimbSwingAmount - .5F) < .001, "lost the previous gait");
        t.check(Math.abs(mob.limbSwingAmount - .3F) < .001, "wrong gait decay");
        t.check(Math.abs(mob.limbSwing - .3F) < .001, "wrong gait phase");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "a named colossoteus stays in its tank when the player visits a distant tank")
    public static void keepsItsNameTagAtADistance(TestContext t) {
        t.fill(-14, 0, -14, 14, 10, 14, Blocks.water);
        t.player("Visitor", 0, 180)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 3, 0, false);
        mob.setCustomNameTag("Tank 91");
        t.sequence()
            .waitTicks(5)
            .then(() -> t.check(mob.isEntityAlive() && mob.ticksExisted >= 4, "named mob did not stay active"))
            .succeed();
    }

    @GameTest(description = "a colossoteus counts towards the water spawn cap and stays hostile")
    public static void countsAgainstWaterCap(TestContext t) {
        int before = t.world()
            .countEntities(EnumCreatureType.waterCreature, true);
        EntityColossoteus mob = t.spawn(EntityColossoteus::new, 0, 0);
        t.check(
            t.world()
                .countEntities(EnumCreatureType.waterCreature, true) == before + 1,
            "missing from water cap");
        t.check(mob.isCreatureType(EnumCreatureType.monster, false), "lost its hostile classification");
        t.check(!mob.isCreatureType(EnumCreatureType.monster, true), "counted twice");
        t.sequence()
            .succeed();
    }

    @GameTest(
        timeout = 1700,
        description = "a colossoteus lunges at a villager at a ledge's edge, bites it, and gets its head out of the ledge")
    public static void lungesAtAVillagerAtALedgesEdge(TestContext t) {
        tank(t);
        // Half a block from the ledge's face, where its jaws reach over the edge.
        EntityVillager villager = t.spawnAt(EntityVillager::new, -18, 22, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        // It takes prey within its 40-block follow range only. From 34 blocks off, held from wandering until it has
        // the villager, the breach is what this tests, not whether its wander first brings it in range.
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 10, 6, 0, false);
        t.turnOff(colossoteus, "wander");
        runs(t, colossoteus);
        t.sequence()
            .waitUntil("it takes the villager", () -> colossoteus.getAttackTarget() == villager, 200)
            .then(
                () -> t.brain(colossoteus)
                    .toggleActivity("wander"))
            .waitUntil(
                "the villager is bitten",
                () -> villager.getHealth() < villager.getMaxHealth() || !villager.isEntityAlive(),
                1200)
            .waitUntil(
                "its head is out of the ledge",
                () -> (colossoteus.partsInBlocks(colossoteus.rotationYaw) & FRONT) == 0,
                200)
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "a colossoteus never lunges at a villager two and a half blocks back from a ledge's edge, past its jaws")
    public static void leavesAVillagerBackFromTheEdgeAlone(TestContext t) {
        tank(t);
        EntityVillager villager = t.spawnAt(EntityVillager::new, -20, 22, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 10, 6, 0, false);
        t.turnOff(colossoteus, "wander");
        runs(t, colossoteus);
        t.always("it never lunges", () -> !colossoteus.isLunging());
        t.always("the villager is unhurt", () -> villager.getHealth() >= villager.getMaxHealth());
        t.sequence()
            .waitUntil("it takes the villager", () -> colossoteus.getAttackTarget() == villager, 200)
            .waitTicks(600)
            .succeed();
    }

    @GameTest(
        timeout = 250,
        description = "a colossoteus lined up obliquely at the edge waits through its head sway and lunges")
    public static void lurksThroughHeadSway(TestContext t) {
        tank(t);
        EntityVillager edge = t.spawnAt(EntityVillager::new, -18, 22, 16, true);
        edge.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        // A pose reached during passesOverPreyOutOfReach. The stroke takes its jaws in and out of reach.
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, -8.88, 7.34, 11.57, false);
        mob.rotationYaw = mob.prevRotationYaw = 64.5F;
        mob.getRNG()
            .setSeed(1);
        mob.setAttackTarget(edge);
        runs(t, mob);
        t.sequence()
            .waitUntil("it lunges without losing the prey to its own head movement", mob::isLunging, 200)
            .then(() -> t.check(t.tick() >= 20, "it skipped the lurk"))
            .succeed();
    }

    @GameTest(description = "a rising tail stroke during withdrawal stays in the water")
    public static void tailFoldsBelowSurface(TestContext t) {
        tank(t);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 10, 0, false);
        mob.onUpdate();
        // At a river step the last segment rose clear of the water as the body backed up. Drive that
        // upward pose repeatedly so the same constraint has to hold while easing back to the model.
        double[][] raised = { { t.x(0), t.y(19), t.z(-8) }, { t.x(0), t.y(21), t.z(-13) },
            { t.x(0), t.y(23), t.z(-18) }, { t.x(0), t.y(26), t.z(-24) } };
        Tail tail = mob.tail();
        for (int tick = 0; tick < 20; tick++) {
            tail.update(mob, raised);
            for (int i = 1; i <= tail.segments(); i++)
                t.check(tail.y(i) < t.y(22), "joint " + i + " rose above the surface on tick " + tick);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "a planned course along the bank turns a clear head away from the wall before backing up")
    public static void turnsOntoChannel(TestContext t) {
        tank(t);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, -9, 7, 0, false);
        mob.rotationYaw = mob.prevRotationYaw = 60;
        noAI(mob, true);
        t.sequence()
            .waitTicks(4)
            .then(() -> {
                noAI(mob, false);
                // Find where one more block forward would hit the bank. The jaw moves with the swim cycle.
                for (double x = -9; x >= -14; x -= .1) {
                    mob.setPosition(t.x(x), t.y(7), t.z(0));
                    if (mob.noseBlocked() && !mob.foldsToPass()) break;
                }
                t.check(
                    mob.noseBlocked() && (mob.partsInBlocks(mob.rotationYaw) & FRONT) == 0,
                    "expected a clear head pointing into the bank");
                float yaw = mob.rotationYaw;
                new ColossoteusMotor(mob).commit(
                    Move.toward(mob.posX, mob.posY, mob.posZ + 6, 1)
                        .planned());
                t.check(mob.rotationYaw < yaw && mob.moveForward == 0, "backed up instead of turning along the bank");
            })
            .succeed();
    }

    @GameTest(
        timeout = 2700,
        description = "a colossoteus gives up a villager out of its reach behind the shore, and bites one at the edge")
    public static void passesOverPreyOutOfReach(TestContext t) {
        tank(t);
        // The nearer villager stands on a pillar behind the tank, 11 blocks from the water, beyond any breach; the
        // other at the ledge's edge, clear of the tank's corner, where its body has little room to line up.
        t.fill(-28, 0, 0, -28, 21, 0, Blocks.stone);
        t.onEnd(() -> t.fill(-28, 0, 0, -28, 22, 0, Blocks.air));
        EntityVillager back = t.spawnAt(EntityVillager::new, -28, 22, 0, true);
        EntityVillager edge = t.spawnAt(EntityVillager::new, -18, 22, 16, true);
        for (EntityVillager villager : new EntityVillager[] { back, edge })
            villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .setBaseValue(0);
        // Nearer the one at the back, which it takes first.
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, -6, 6, 0, false);
        runs(t, colossoteus);
        t.sequence()
            .waitUntil(
                "the villager at the edge is bitten",
                () -> edge.getHealth() < edge.getMaxHealth() || !edge.isEntityAlive(),
                2600)
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "a colossoteus lined up off a steep beach lunges up the shelf at a villager at the waterline")
    public static void lungesUpASteepBeach(TestContext t) {
        // A beach as in a player's world: deep water, then two blocks 10 deep and one 6, and sand at the water's level,
        // the villager on it at the waterline.
        int[] depth = { 10, 10, 6 };
        int surface = 40;
        t.fill(-31, 0, -21, 18, surface + 3, 21, Blocks.stone);
        for (int x = -30; x < 18; x++) {
            int d = x < 0 ? 35 : x < depth.length ? depth[x] : 0;
            if (d > 0) t.fill(x, surface - d, -20, x, surface - 1, 20, Blocks.water);
            else t.fill(x, surface - 1, -20, x, surface - 1, 20, Blocks.sand);
            t.fill(x, surface, -20, x, surface + 3, 20, Blocks.air);
        }
        t.onEnd(() -> t.fill(-31, 0, -21, 18, surface + 4, 21, Blocks.air));
        t.player("Watcher", 0, -40)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityVillager villager = t.spawnAt(EntityVillager::new, 3.5, surface, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        // Lined up on them in the deep water off the shelf, where its lunge slides it up to them.
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, -9, surface - 11.5, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        runs(t, colossoteus);
        t.sequence()
            .waitUntil(
                "the villager is bitten",
                () -> villager.getHealth() < villager.getMaxHealth() || !villager.isEntityAlive(),
                800)
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "a colossoteus off a shelving bank leaves a villager too far up the shore for its slide alone")
    public static void leavesAVillagerOnAShelvingBankAlone(TestContext t) {
        // A sea bank as in a player's world: 29 blocks deep where it waits, rising three or four blocks a block to the
        // shore twelve blocks off, the villager three blocks up the shore at the water's level: past its jaws however
        // far its lunge slides it up the shelving bed.
        int[] depth = { 29, 27, 25, 21, 16, 13, 11, 8, 6, 4, 3, 1 };
        int surface = 40;
        t.fill(-31, 0, -21, 18, surface + 3, 21, Blocks.stone);
        for (int x = -30; x < 18; x++) {
            int d = x < 0 ? 35 : x < depth.length ? depth[x] : 0;
            if (d > 0) t.fill(x, surface - d, -20, x, surface - 1, 20, Blocks.water);
            t.fill(x, surface, -20, x, surface + 3, 20, Blocks.air);
        }
        t.onEnd(() -> t.fill(-31, 0, -21, 18, surface + 4, 21, Blocks.air));
        t.player("Watcher", 0, -40)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityVillager villager = t.spawnAt(EntityVillager::new, 15.4, surface, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 0, surface - 11.5, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        runs(t, colossoteus);
        colossoteus.setAttackTarget(villager);
        t.always("it never lunges", () -> !colossoteus.isLunging());
        t.always("the villager is unhurt", () -> villager.getHealth() >= villager.getMaxHealth());
        t.sequence()
            .waitTicks(600)
            .succeed();
    }

    @GameTest(
        timeout = 1200,
        description = "a colossoteus parked with its head in the ledge, as after a breach, backs out and bites the villager on it")
    public static void backsOffTheLedgeAndBites(TestContext t) {
        tank(t);
        EntityVillager villager = t.spawnAt(EntityVillager::new, -18, 22, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        // Its box half a block into the ledge's face, facing it, its top under the ledge's: its head is in the stone.
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, -14.6, 12.9, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = 90;
        // Held still until it has taken the pose it swims in, which reaches further than the one it spawns in.
        noAI(colossoteus, true);
        runs(t, colossoteus);
        t.sequence()
            .waitTicks(3)
            .then(
                () -> t.check(
                    (colossoteus.partsInBlocks(colossoteus.rotationYaw) & FRONT) != 0,
                    "its head doesn't start in the ledge"))
            .then(() -> {
                noAI(colossoteus, false);
                colossoteus.setAttackTarget(villager);
            })
            .waitUntil(
                "its head is out of the ledge",
                () -> (colossoteus.partsInBlocks(colossoteus.rotationYaw) & FRONT) == 0,
                200)
            .waitUntil(
                "the villager is bitten",
                () -> villager.getHealth() < villager.getMaxHealth() || !villager.isEntityAlive(),
                900)
            .succeed();
    }

    @GameTest(
        timeout = 100,
        description = "a colossoteus turned on the spot draws its tail bent along the joints its tail trails through")
    public static void drawsItsTailOnItsJoints(TestContext t) {
        t.fill(-31, 0, -31, 31, 25, 31, Blocks.water);
        t.onEnd(() -> t.fill(-31, 0, -31, 31, 26, 31, Blocks.air));
        t.player("Watcher", 0, -40)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 0, 10, 0, false);
        noAI(colossoteus, true);
        int[] tick = new int[1];
        t.always("turning", () -> {
            if (++tick[0] > 5 && tick[0] <= 45) colossoteus.rotationYaw += 3;
            colossoteus.renderYawOffset = colossoteus.rotationYaw;
            return true;
        });
        t.sequence()
            .waitTicks(60)
            .then(() -> {
                ColossoteusRig rig = ColossoteusRig.get();
                t.check(rig != null, "no rig");
                t.check(colossoteus.beat(1) == 0, "stationary Colossoteus still swimming");
                double[][] drawn = rig.drawnTail(colossoteus, rig.pose(colossoteus, 1));
                Tail tail = colossoteus.tail();
                for (int i = 0; i < drawn.length; i++) {
                    double off = Math.sqrt(
                        Math.pow(drawn[i][0] - tail.x(i), 2) + Math.pow(drawn[i][1] - tail.y(i), 2)
                            + Math.pow(drawn[i][2] - tail.z(i), 2));
                    t.check(off < .1, "its drawn tail joint " + i + " is " + off + " off its tail's");
                }
                // Bent, not straight behind it: the tail trails the way it turned.
                double[][] straight = rig.drawnTail(colossoteus, rig.pose(colossoteus, 1, false));
                t.check(
                    Math.hypot(straight[3][0] - tail.x(3), straight[3][2] - tail.z(3)) > 3,
                    "its tail lies straight behind it");
            })
            .succeed();
    }

    @GameTest(
        timeout = 20,
        description = "a colossoteus beating shallower keeps its size and height: only its beat is damped")
    public static void keepsItsSizeAsItsStrokeDamps(TestContext t) {
        ColossoteusRig rig = ColossoteusRig.get();
        t.check(rig != null, "no rig");
        for (boolean water : new boolean[] { true, false }) for (double loop : new double[] { 0, 13, 29, 41 }) {
            ModelPose full = rig.sample(0, 0, loop, water, 1), damped = rig.sample(0, 0, loop, water, .2F);
            BoneSnapshot a = full.get("all")
                .get(),
                b = damped.get("all")
                    .get();
            t.check(
                Math.abs(a.getScaleY() - b.getScaleY()) < 1e-3
                    && Math.abs(a.getTranslateY() - b.getTranslateY()) < 1e-3,
                "its model is scaled " + b.getScaleY()
                    + " and raised "
                    + b.getTranslateY()
                    + " at a fifth of its stroke, "
                    + a.getScaleY()
                    + " and "
                    + a.getTranslateY()
                    + " at its full one");
            double[][] fullBounds = rig.bounds(full, 0), dampedBounds = rig.bounds(damped, 0);
            // Its head and body barely beat: the same size, and as high.
            for (int part : new int[] { 0, 2 }) for (int k = 0; k < 3; k++) {
                double size = fullBounds[part][k + 3] - fullBounds[part][k],
                    now = dampedBounds[part][k + 3] - dampedBounds[part][k];
                t.check(
                    Math.abs(now - size) < .15 * size,
                    ColossoteusRig.PARTS[part] + " is "
                        + now
                        + " across axis "
                        + k
                        + " beating shallower, "
                        + size
                        + " at full");
            }
            t.check(
                Math.abs(dampedBounds[2][1] - fullBounds[2][1]) < 1,
                "its body's underside moved from " + fullBounds[2][1] + " to " + dampedBounds[2][1]);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(
        timeout = 40,
        description = "a colossoteus bites only what is before its gape, not what its chin or the side of its head touches")
    public static void bitesOnlyWithItsJaws(TestContext t) {
        t.fill(-31, 0, -31, 31, 25, 31, Blocks.water);
        t.onEnd(() -> t.fill(-31, 0, -31, 31, 26, 31, Blocks.air));
        t.player("Watcher", 0, -40)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 0, 10, 0, false);
        noAI(colossoteus, true);
        // Facing south, along +z.
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = 0;
        EntityVillager villager = t.spawnAt(EntityVillager::new, 0, 0, 25, true);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                double x = colossoteus.mouthX(), y = colossoteus.mouthY(), z = colossoteus.mouthZ();
                t.check(z - colossoteus.posZ > 2, "its gape is " + (z - colossoteus.posZ) + " blocks ahead of it");
                villager.setPosition(x, y - villager.height / 2, z + .8);
                t.check(colossoteus.jawsOn(villager), "a villager just before its gape isn't in its jaws");
                villager.setPosition(x, y - 4.5, z - 1);
                t.check(!colossoteus.jawsOn(villager), "a villager under its chin is in its jaws");
                villager.setPosition(x + 4, y - villager.height / 2, z - 2);
                t.check(!colossoteus.jawsOn(villager), "a villager by the side of its head is in its jaws");
            })
            .succeed();
    }

    /** Its own switch for its AI, kept in its saved data only. */
    private static void noAI(EntityColossoteus colossoteus, boolean off) {
        NBTTagCompound tag = new NBTTagCompound();
        colossoteus.writeEntityToNBT(tag);
        tag.setBoolean("NoAI", off);
        colossoteus.readEntityFromNBT(tag);
    }

    /**
     * A river 24 wide and 16 deep in stone, running east 34 blocks and turning a right angle north for 50: room for its
     * fins, 17 across, but not to turn round in. It clears itself after the test.
     */
    private static void river(TestContext t) {
        t.fill(-23, -1, -13, 12, 16, 51, Blocks.stone);
        t.fill(-22, 0, -12, 11, 15, 11, Blocks.water);
        t.fill(-12, 0, -12, 11, 15, 50, Blocks.water);
        t.fill(-23, 16, -13, 12, 16, 51, Blocks.air);
        t.onEnd(() -> t.fill(-23, -1, -13, 12, 17, 51, Blocks.air));
        t.player("Watcher", 0, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
    }

    @GameTest(
        timeout = 1300,
        description = "a colossoteus sent along a river follows it round a bend too tight to turn in")
    public static void followsARiverRoundABend(TestContext t) {
        river(t);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, -8, 2, 0, false);
        // Heading east, up the river, to a spot round the bend within its 40-block range.
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        t.turnOff(colossoteus, "wander");
        runs(t, colossoteus);
        double gx = t.x(0), gy = t.y(2), gz = t.z(30);
        t.always("it heads up the river", () -> {
            Controls controls = Controls.of(colossoteus);
            if (controls != null && colossoteus.ticksExisted % 10 == 0) controls.navigation()
                .moveTo(gx, gy, gz, 1);
            return true;
        });
        t.sequence()
            .waitUntil("it is round the bend", () -> {
                double dx = colossoteus.posX - gx, dz = colossoteus.posZ - gz;
                return dx * dx + dz * dz < 25;
            }, 1200)
            .then(
                () -> MobRewindSeaMonsters.LOG.info(
                    "[gametest] round the bend at tick {}, its brain's dearest tick {} us",
                    t.tick(),
                    t.brain(colossoteus)
                        .peakNanos() / 1000))
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "a colossoteus folds its fins to swim a channel too narrow for them spread, and spreads them after")
    public static void foldsItsFinsThroughANarrowChannel(TestContext t) {
        // A channel 12 wide and 16 deep running east 35 blocks into a pool 38 wide and 32 long: its fins span 17
        // spread, 7 folded, and want a few blocks clear of the pool's sides to spread.
        t.fill(-23, -1, -20, 45, 16, 19, Blocks.stone);
        t.fill(-22, 0, -6, 12, 15, 5, Blocks.water);
        t.fill(13, 0, -19, 44, 15, 18, Blocks.water);
        t.fill(-23, 16, -20, 45, 16, 19, Blocks.air);
        t.onEnd(() -> t.fill(-23, -1, -20, 45, 17, 19, Blocks.air));
        t.player("Watcher", 0, -30)
            .gameMode(WorldSettings.GameType.CREATIVE);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, -2, 2, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        t.turnOff(colossoteus, "wander");
        runs(t, colossoteus);
        // Well out in the pool, its fins clear of the channel's mouth, within its 40-block range.
        double gx = t.x(33), gy = t.y(2), gz = t.z(0);
        boolean[] folded = new boolean[1];
        t.always("it heads down the channel", () -> {
            Controls controls = Controls.of(colossoteus);
            if (controls != null && colossoteus.ticksExisted % 10 == 0) controls.navigation()
                .moveTo(gx, gy, gz, 1);
            folded[0] |= colossoteus.finFold(1) >= 1;
            return true;
        });
        t.sequence()
            .waitUntil("it is out in the pool", () -> {
                double dx = colossoteus.posX - gx, dz = colossoteus.posZ - gz;
                return dx * dx + dz * dz < 25;
            }, 700)
            .then(() -> t.check(folded[0], "it never folded its fins"))
            .waitUntil("its fins are spread again", () -> colossoteus.finFold(1) <= 0, 150)
            .succeed();
    }

    @GameTest(timeout = 700, description = "a colossoteus rises to a villager swimming over deep water and bites it")
    public static void bitesAVillagerSwimmingOverDeepWater(TestContext t) {
        tank(t);
        // Afloat in the middle of the tank, 22 blocks of water under it.
        EntityVillager villager = t.spawnAt(EntityVillager::new, 20, 21, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 5, 6, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        runs(t, colossoteus);
        t.sequence()
            .waitUntil(
                "the villager is bitten",
                () -> villager.getHealth() < villager.getMaxHealth() || !villager.isEntityAlive(),
                600)
            .succeed();
    }

    @GameTest(
        timeout = 900,
        description = "a colossoteus come up near the surface goes for a villager afloat far off, from where it sinks to")
    public static void huntsAVillagerFarOffFromNearTheSurface(TestContext t) {
        tank(t);
        EntityVillager villager = t.spawnAt(EntityVillager::new, 45, 21, 0, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        // Above the depth it keeps out of the way at, as after a sonar call or a breach.
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 0, 15, 0, false);
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -90;
        runs(t, colossoteus);
        t.sequence()
            .waitUntil(
                "the villager is bitten",
                () -> villager.getHealth() < villager.getMaxHealth() || !villager.isEntityAlive(),
                800)
            .succeed();
    }

    @GameTest(
        timeout = 400,
        description = "told by its tuning to hunt squid, a colossoteus goes for a squid and leaves a villager as near alone")
    public static void huntsWhatItsTuningSays(TestContext t) {
        tank(t);
        Map<String, Object> hunts = new HashMap<>();
        hunts.put("hunts", Arrays.asList("Squid"));
        t.check(
            EntityColossoteus.TUNING.apply(hunts)
                .isEmpty(),
            "its tuning didn't take the list");
        t.onEnd(EntityColossoteus.TUNING::reset);
        EntityVillager villager = t.spawnAt(EntityVillager::new, 15, 21, -10, true);
        villager.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0);
        EntitySquid squid = t.spawnAt(EntitySquid::new, 15, 18, 10, true);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 0, 6, 0, false);
        runs(t, colossoteus);
        t.always("it never takes the villager", () -> colossoteus.getAttackTarget() != villager);
        t.sequence()
            .waitUntil("it takes the squid", () -> colossoteus.getAttackTarget() == squid, 300)
            .succeed();
    }

    @GameTest(timeout = 700, description = "a colossoteus nosed into a corner of its tank backs out and swims off")
    public static void backsOutOfACorner(TestContext t) {
        tank(t);
        EntityColossoteus colossoteus = t.spawnAt(EntityColossoteus::new, 51, 8, 27, false);
        // Facing the corner, south-east.
        colossoteus.rotationYaw = colossoteus.prevRotationYaw = -45;
        runs(t, colossoteus);
        double startX = colossoteus.posX, startZ = colossoteus.posZ;
        t.sequence()
            .waitUntil("it is 8 blocks out of the corner", () -> {
                double dx = colossoteus.posX - startX, dz = colossoteus.posZ - startZ;
                return dx * dx + dz * dz > 64;
            }, 600)
            .succeed();
    }

    @GameTest(
        timeout = 700,
        description = "spawns, runs 300 ticks with its brain working and no foreign writes, saves and loads, and runs 300 more")
    public static void soak(TestContext t) {
        // Stone, not glass, which it breaks; as big a pool as the arena holds, for a body 28 blocks long.
        t.player("Watcher", 0, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        t.fill(-24, -3, -24, 24, 9, 24, Blocks.stone);
        t.fill(-23, -3, -23, 23, 8, 23, Blocks.water);
        t.fill(-23, 9, -23, 23, 9, 23, Blocks.air);
        EntityColossoteus[] mob = { t.spawnAt(EntityColossoteus::new, 0, 2, 0, false) };
        t.always(
            "its brain runs",
            () -> !t.brain(mob[0])
                .hasFailed());
        t.always(
            "nothing but its motor turns or moves it",
            () -> t.brain(mob[0])
                .foreignWrites() == 0);
        t.sequence()
            .waitTicks(300)
            .then(() -> mob[0] = Reload.of(t, mob[0]))
            .waitTicks(300)
            .then(() -> t.check(mob[0].isEntityAlive(), "it died"))
            .succeed();
    }

    @GameTest(
        timeout = 100,
        description = "a projectile's search finds its far rear hitboxes, through the multipart search")
    public static void projectilesFindItsRearParts(TestContext t) {
        t.player("Watcher", 0, 0)
            .gameMode(WorldSettings.GameType.CREATIVE);
        t.fill(-24, -3, -24, 24, 9, 24, Blocks.stone);
        t.fill(-23, -3, -23, 23, 8, 23, Blocks.water);
        t.fill(-23, 9, -23, 23, 9, 23, Blocks.air);
        EntityColossoteus mob = t.spawnAt(EntityColossoteus::new, 0, 2, 0, false);
        t.sequence()
            .waitTicks(10)
            .then(() -> {
                industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusPart far = null;
                for (industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusPart part : mob
                    .getBodyParts())
                    if (part.canBeCollidedWith()
                        && (far == null || part.getDistanceSqToEntity(mob) > far.getDistanceSqToEntity(mob)))
                        far = part;
                t.check(far != null, "no part can be hit");
                t.check(!far.boundingBox.intersectsWith(mob.boundingBox), "its farthest part is inside its own box");
                net.minecraft.entity.projectile.EntityArrow arrow = new net.minecraft.entity.projectile.EntityArrow(
                    t.world());
                arrow.setPosition(far.posX, far.posY + 4, far.posZ);
                t.check(
                    t.world()
                        .getEntitiesWithinAABBExcludingEntity(arrow, far.boundingBox.expand(.1, .1, .1))
                        .contains(far),
                    "an arrow's search misses its part " + Math.sqrt(far.getDistanceSqToEntity(mob)) + " blocks back");
            })
            .succeed();
    }
}
