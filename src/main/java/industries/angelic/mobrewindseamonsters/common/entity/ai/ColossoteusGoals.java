package industries.angelic.mobrewindseamonsters.common.entity.ai;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import industries.angelic.behavioral.compat.modern.Flag;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindseamonsters.common.entity.ColossoteusBoatCombat;
import industries.angelic.mobrewindseamonsters.common.entity.ColossoteusRig;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusSonar;

/**
 * The Colossoteus' goals on Behavioral. It keeps deep and hidden, hunts what swims with bites and a charged sonar
 * pulse, breaches at prey on the shore now and then, and swims out of range when shot at from where it can't reach,
 * coming back for the shooter later.
 */
public final class ColossoteusGoals {

    /** Its goals claim its movement and run every tick, as its slow turns and its aim need. */
    abstract static class Goal extends ModernGoal<EntityColossoteus> {

        int pathTicks;

        Goal(String path, NavProfile nav) {
            super(path, nav);
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        void hold() {
            navigation().stop();
            moveControl().stop();
        }

        /**
         * Whether the search it last asked for found no way at all: its searches, which check its whole body at every
         * pose, run over a few ticks, so this comes a tick or more after it asked. The search is dropped.
         */
        boolean pathFailed() {
            if (!navigation().failed()) return false;
            navigation().stop();
            return true;
        }

        /** Ticks it waits after its {@code fails}-th search in a row that found no way, longer each time. */
        static int backOff(int fails) {
            return 10 << Math.min(fails, 3);
        }

        /** The tick before which it starts no new search, after one that found no way. */
        int searchAfter;

        boolean maySearch() {
            return mob.ticksExisted >= searchAfter;
        }

        /** Paths to a point, at the height it would hold there, so it can finish the path. */
        boolean pathTo(double x, double y, double z) {
            return navigation().moveTo(x, ColossoteusMotor.heldY(mob, x, y, z), z, 1);
        }

        /** Paths to a point as {@link #pathTo(double, double, double)}, arriving facing a way. */
        boolean pathTo(double x, double y, double z, float yaw) {
            return navigation().moveTo(x, ColossoteusMotor.heldY(mob, x, y, z), z, 1, yaw);
        }

        static double horizontalTo(EntityColossoteus mob, Entity target) {
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            return Math.sqrt(dx * dx + dz * dz);
        }

        /** Turns to it: level for prey on the shore, so nothing breaks the surface until it strikes. */
        void face(EntityLivingBase target) {
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            if (dx * dx + dz * dz < .001) return;
            float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
            float pitch = ColossoteusBoatCombat.aquatic(target) ? ColossoteusCombatRules.bodyPitch(
                ColossoteusBoatCombat.aimY(target) - mob.posY - ColossoteusCombatRules.SONAR_HEIGHT,
                Math.sqrt(dx * dx + dz * dz),
                false) : 0;
            moveControl().face(yaw, pitch);
        }

        /** Rise and face the prey. If too close to aim up, make room for the shot without turning away. */
        void lineUp(EntityLivingBase target, double horizontal) {
            double rise = ColossoteusBoatCombat.aimY(target) - mob.posY - ColossoteusCombatRules.SONAR_HEIGHT;
            if (mob.sonarCooldown() == 0 && horizontal < Hunt.HOLD_OFF
                && rise > horizontal * Math.tan(Math.toRadians(ColossoteusCombatRules.SWIM_PITCH_LIMIT))) {
                moveControl().strafe(-1, 0, target);
            } else face(target);
        }

        /**
         * Toward a point, or, {@code shorter}, after a search there found no way, as far as 24 blocks toward it. A
         * point
         * near the surface is taken down to where its whole body fits under it, as prey at the surface is no place it
         * fits, and a search for such a place spends its whole budget.
         */
        void swimToward(double x, double y, double z, boolean shorter) {
            double surface = ColossoteusMotor.surface(mob, x, z);
            if (Double.isFinite(surface)) y = Math.min(y, surface - mob.height - .5);
            double dx = x - mob.posX, dy = y - mob.posY, dz = z - mob.posZ;
            double scale = shorter ? Math.min(1, 24 / Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz))) : 1;
            pathTo(mob.posX + dx * scale, mob.posY + dy * scale, mob.posZ + dz * scale);
        }

        /** Water that fits its body at a point, with open water 8 blocks out all round, room for its long body. */
        boolean roomy(int x, int y, int z) {
            return roomy(x, y, z, 8);
        }

        /** Water that fits its body at a point, with open water {@code room} blocks out all round. */
        boolean roomy(int x, int y, int z, int room) {
            if (!clearWater(x, y, z)) return false;
            int d = Math.round(room * .75F);
            for (int[] o : new int[][] { { room, 0 }, { -room, 0 }, { 0, room }, { 0, -room }, { d, d }, { d, -d },
                { -d, d }, { -d, -d } })
                if (mob.worldObj.getBlock(x + o[0], y + 2, z + o[1])
                    .getMaterial() != Material.water) return false;
            return true;
        }

        boolean clearWater(int x, int y, int z) {
            return ColossoteusGoals.clearWater(mob, x, y, z);
        }
    }

    /** Water that fits its body at a point. */
    static boolean clearWater(EntityColossoteus mob, int x, int y, int z) {
        int w = MathHelper.ceiling_float_int(mob.width / 2), h = MathHelper.ceiling_float_int(mob.height);
        for (int dx = -w; dx <= w; dx += w) for (int dz = -w; dz <= w; dz += w) for (int dy = 0; dy <= h; dy++) {
            if (!mob.worldObj.blockExists(x + dx, y + dy, z + dz) || mob.worldObj.getBlock(x + dx, y + dy, z + dz)
                .getMaterial() != Material.water) return false;
        }
        return true;
    }

    /**
     * Whether it can get at them: in the water, or on the shore about the water's height with a spot near them it can
     * lunge at them from. A shooter it can't get at it leaves.
     */
    public static boolean canReach(EntityColossoteus mob, EntityLivingBase target) {
        if (ColossoteusBoatCombat.aquatic(target)) return true;
        double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
        if (!Double.isFinite(surface) || Math.abs(target.posY - surface) > 3) return false;
        return holdStrike(mob, target, mob.posX, mob.posZ) != null || standoff(mob, target) != null;
    }

    /** Blocks inside its lunge's reach it holds to lunge from. */
    private static final double HOLD_MARGIN = 2;

    /**
     * Its lunge from a spot, with them well inside its reach: where it holds to lunge from. Its lunge, surging its full
     * reach, then isn't on the edge of it as its swim sways its head.
     */
    static Strike holdStrike(EntityColossoteus mob, EntityLivingBase target, double x, double z) {
        return lungeStrike(mob, x, z, target, ColossoteusCombatRules.MAX_SURGE - HOLD_MARGIN);
    }

    /**
     * Too near the surface to hide, as when beached on a shelf after a breach, it drops everything and swims to the
     * nearest water deep enough to cover it.
     */
    public static final class EscapeShallows extends Goal {

        public EscapeShallows(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.swimDepth() != ColossoteusMotor.Depth.BREACH && mob.isBeachedShallow();
        }

        private Vec3 deep;
        private int fails;

        @Override
        public void start() {
            pathTicks = fails = 0;
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            if (pathFailed()) {
                // Its own spot on a shelf may be no place a path starts from: it heads straight for deep water then,
                // and searches again later, later each time.
                pathTicks = backOff(++fails);
                if (deep != null) moveControl().setWantedPosition(deep.xCoord, deep.yCoord, deep.zCoord, 1);
                return;
            }
            if (navigation().getPath() != null) fails = 0;
            if (--pathTicks > 0 && (fails > 0 || !navigation().isDone())) return;
            pathTicks = 10;
            deep = deepColumn();
            if (deep == null) {
                mob.traceCombat("ESCAPE_SHALLOWS", "no water column within 28 blocks");
                return;
            }
            pathTo(deep.xCoord, deep.yCoord, deep.zCoord);
        }

        @Override
        public void stop() {
            hold();
        }

        private Vec3 deepColumn() {
            int span = MathHelper.ceiling_float_int(mob.height);
            Vec3 best = null;
            double bestDistance = Double.MAX_VALUE;
            for (int r = 4; r <= 28; r += 4) for (int a = 0; a < 12; a++) {
                double angle = a * Math.PI / 6;
                int bx = MathHelper.floor_double(mob.posX + Math.cos(angle) * r);
                int bz = MathHelper.floor_double(mob.posZ + Math.sin(angle) * r);
                double surface = ColossoteusMotor.surface(mob, bx + .5, bz + .5);
                if (!Double.isFinite(surface)) continue;
                int y = MathHelper.floor_double(surface) - span - 4;
                if (y < 2 || !mob.worldObj.blockExists(bx, y, bz)
                    || mob.worldObj.getBlock(bx, y, bz)
                        .getMaterial() != Material.water)
                    continue;
                double distance = mob.getDistanceSq(bx + .5, y, bz + .5);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = Vec3.createVectorHelper(bx + .5, y, bz + .5);
                }
            }
            return best;
        }
    }

    /**
     * Shot from where it can't get at the shooter, on a ledge or inland, it leaves at once: it dives and swims off,
     * away
     * from them, out of bow range, and lies low there for three minutes; shot again on its way, it goes further. A
     * shooter who comes into the water gets the fight at once. So archers can't wear it down from where it can't reach
     * them.
     */
    public static final class Retreat extends Goal {

        private int awayTicks, leavingTicks, skip;
        private double range;
        private boolean away;

        public Retreat(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.retreatRequested() && mob.threat() != null;
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void start() {
            hold();
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            range = ColossoteusCombatRules.retreatRange(distanceTo(mob.threat()), 0);
            awayTicks = ColossoteusCombatRules.STAY_AWAY;
            leavingTicks = pathTicks = skip = 0;
            away = false;
            mob.traceCombat("RETREAT_START", "range=" + range);
        }

        @Override
        public boolean canContinueToUse() {
            return mob.retreatRequested() && awayTicks > 0 && mob.threat() != null;
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            EntityLivingBase shooter = mob.shooter();
            if (shooter != null && ColossoteusBoatCombat.aquatic(shooter)
                && mob.getDistanceSqToEntity(shooter)
                    <= ColossoteusCombatRules.SWIMMER_FIGHT * ColossoteusCombatRules.SWIMMER_FIGHT) {
                awayTicks = 0;
                mob.setAttackTarget(shooter);
                return;
            }
            // Shot again on its way or where it lies: it goes further, and its time away starts over.
            if (mob.consumeRangedHitDuringRetreat()) {
                range = ColossoteusCombatRules.retreatRange(distanceTo(mob.threat()), range);
                awayTicks = ColossoteusCombatRules.STAY_AWAY;
                leavingTicks = 0;
                away = false;
                mob.traceCombat("RETREAT_FURTHER", "range=" + range);
            }
            Vec3 threat = mob.threat();
            // Its time away counts once it is far enough, or after half a minute of trying, in water too small to get
            // that far.
            if (distanceTo(threat) >= range) {
                if (!away) {
                    away = true;
                    hold();
                    mob.traceCombat("RETREAT_AWAY", "distance=" + distanceTo(threat));
                }
            } else away = false;
            if (away || ++leavingTicks > ColossoteusCombatRules.LEAVING) awayTicks--;
            if (away) return;
            // A spot it found no way to it passes over next time, and waits a little before searching again.
            if (pathFailed()) {
                skip++;
                pathTicks = 10;
                return;
            }
            if (!navigation().isDone()) {
                if (navigation().getPath() != null) skip = 0;
                pathTicks = 0;
                return;
            }
            if (--pathTicks > 0) return;
            pathTicks = 20;
            // Spots away from the threat, nearest the straight way first, past those it found no way to; one path
            // search at a time.
            double awayFrom = Math.atan2(mob.posZ - threat.zCoord, mob.posX - threat.xCoord);
            int passed = 0;
            for (int radius : new int[] { 28, 20, 12 }) for (int offset : new int[] { 0, -2, 2, -4, 4 }) {
                double angle = awayFrom + offset * Math.PI / 8;
                double x = mob.posX + Math.cos(angle) * radius, z = mob.posZ + Math.sin(angle) * radius;
                for (int down : new int[] { 4, 0, 8 }) {
                    double y = mob.posY - down;
                    if (!clearWater(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z))
                        || passed++ < skip) continue;
                    pathTo(x, y, z);
                    return;
                }
            }
            skip = 0;
        }

        @Override
        public void stop() {
            hold();
            mob.finishRetreat();
        }

        private double distanceTo(Vec3 point) {
            return Math.sqrt(mob.getDistanceSq(point.xCoord, point.yCoord, point.zCoord));
        }
    }

    /**
     * Back from a retreat with nothing to hunt, it swims back to where it was shot, deep, by a way off to one side of
     * the one it left by, so it comes from another direction where the water allows; once there, or after a minute,
     * it roams again.
     */
    public static final class ComeBack extends Goal {

        /** How far out to the side of where it was shot it comes round by, blocks. */
        private static final double ROUND = 24;
        private Vec3 via;
        private int fails;

        public ComeBack(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.comeBackTo() != null && mob.getAttackTarget() == null;
        }

        @Override
        public void start() {
            Vec3 spot = mob.comeBackTo();
            pathTicks = fails = 0;
            via = null;
            // The way it left by, from the spot to where it is now; it comes round by either side of that.
            double left = Math.atan2(mob.posZ - spot.zCoord, mob.posX - spot.xCoord);
            double best = Double.MAX_VALUE;
            for (int side = -1; side <= 1; side += 2) {
                double angle = left + side * Math.PI / 2;
                double x = spot.xCoord + Math.cos(angle) * ROUND, z = spot.zCoord + Math.sin(angle) * ROUND;
                double y = ColossoteusMotor.heldY(mob, x, spot.yCoord, z);
                if (!roomy(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), 5))
                    continue;
                double distance = mob.getDistanceSq(x, y, z);
                if (distance < best) {
                    best = distance;
                    via = Vec3.createVectorHelper(x, y, z);
                }
            }
            mob.traceCombat("COME_BACK", "via=" + via);
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            Vec3 spot = mob.comeBackTo();
            if (spot == null) return;
            if (via != null && mob.getDistanceSq(via.xCoord, via.yCoord, via.zCoord) < 64) {
                via = null;
                pathTicks = 0;
            }
            if (via == null && mob.getDistanceSq(spot.xCoord, mob.posY, spot.zCoord) < 64) {
                mob.cameBack();
                return;
            }
            // No way round, it comes straight back; no way at all, it gives coming back up.
            if (pathFailed()) {
                if (via != null) via = null;
                else if (++fails >= 3) {
                    mob.cameBack();
                    return;
                }
                pathTicks = backOff(fails);
            }
            if (--pathTicks > 0 && !navigation().isDone()) return;
            if (pathTicks > 0 && fails > 0) return;
            pathTicks = 40;
            Vec3 to = via != null ? via : spot;
            pathTo(to.xCoord, to.yCoord, to.zCoord);
        }

        @Override
        public void stop() {
            hold();
        }
    }

    /**
     * The deepest water well within leaping range of shore prey that can see them and lunge at them from, nearest
     * first among equals, as x, y, z, its score and the yaw facing them there; its path there is planned to arrive
     * so.
     */
    static double[] standoff(EntityColossoteus mob, EntityLivingBase target) {
        return standoff(mob, target, java.util.Collections.emptyList());
    }

    /** {@link #standoff(EntityColossoteus, EntityLivingBase)}, passing over spots within 2 blocks of those given. */
    static double[] standoff(EntityColossoteus mob, EntityLivingBase target, List<double[]> passOver) {
        List<double[]> spots = new ArrayList<>();
        // Why spots were passed over, for its trace: no water, no room, out of sight, its body in the bank, no strike.
        int[] passed = new int[5];
        int span = MathHelper.ceiling_float_int(mob.height);
        // Within 8 blocks of them, from where a breach reaches without a long surge; out to 12 where nothing nearer
        // will do, as up a shelving beach, where its body fits under the surface only that far out and its lunge slides
        // it up the rest.
        for (int r = 5; r <= 12; r++) for (int a = 0; a < 12; a++) {
            double angle = a * Math.PI / 6;
            int bx = MathHelper.floor_double(target.posX + Math.cos(angle) * r);
            int bz = MathHelper.floor_double(target.posZ + Math.sin(angle) * r);
            double surface = ColossoteusMotor.surface(mob, bx + .5, bz + .5);
            if (!Double.isFinite(surface)) {
                passed[0]++;
                continue;
            }
            double y = Double.NaN;
            // As deep as its depth holds it there, as high as it holds itself, not a block lower: a spot higher up,
            // where its head clears the bank, is one it never rises to.
            for (int off : new int[] { 2, 3, 4, 1, 0 }) {
                double held = ColossoteusMotor
                    .heldY(mob, bx + .5, MathHelper.floor_double(surface) - span - off, bz + .5);
                int cy = MathHelper.floor_double(held);
                if (cy >= 2 && clearWater(mob, bx, cy, bz)) {
                    y = held;
                    break;
                }
            }
            if (Double.isNaN(y)) {
                passed[1]++;
                continue;
            }
            double tx = target.posX - (bx + .5), tz = target.posZ - (bz + .5);
            float yaw = (float) Math.toDegrees(Math.atan2(tz, tx)) - 90;
            // A spot it would come to facing the prey wants no turn there, where its long body may have no room.
            double ax = bx + .5 - mob.posX, az = bz + .5 - mob.posZ;
            float arrival = (float) Math.toDegrees(Math.atan2(az, ax)) - 90;
            double score = (surface - (y + mob.height)) * 4 - Math.sqrt(mob.getDistanceSq(bx + .5, y, bz + .5))
                - Math.abs(MathHelper.wrapAngleTo180_float(yaw - arrival)) / 5
                - (r > 8 ? 1000 : 0);
            spots.add(new double[] { bx + .5, y, bz + .5, score, yaw, surface });
        }
        spots.sort((p, q) -> Double.compare(q[3], p[3]));
        // The best it could lunge from at all; none, and it closes in. Sight and room are costly to check, so only
        // until one passes.
        for (double[] spot : spots) {
            boolean over = false;
            for (double[] bad : passOver)
                if ((spot[0] - bad[0]) * (spot[0] - bad[0]) + (spot[2] - bad[2]) * (spot[2] - bad[2]) < 4) over = true;
            if (over) continue;
            // In sight from the water above the spot, as its lunge takes them: from deep under, a shelving bed
            // between hides them.
            if (mob.worldObj.rayTraceBlocks(
                Vec3.createVectorHelper(spot[0], spot[5] + .5, spot[2]),
                Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ),
                false) != null) {
                passed[2]++;
                continue;
            }
            // Its whole body has to fit there facing them, with a block to spare ahead for its jaws' swing: its
            // head reaches well past its root, and a spot by the bank that fits its root alone leaves its head in
            // the bank.
            double tx = target.posX - spot[0], tz = target.posZ - spot[2];
            double tl = Math.max(.001, Math.sqrt(tx * tx + tz * tz));
            // Its tail trails its path, wherever it is now, so only its head, jaw, body and fins are checked there.
            if ((mob.partsInBlocksAt(spot[0] + tx / tl, spot[1], spot[2] + tz / tl, (float) spot[4], 0, 0) & RIGID)
                != 0) {
                passed[3]++;
                continue;
            }
            if (holdStrike(mob, target, spot[0], spot[2]) != null) return spot;
            passed[4]++;
        }
        if (mob.diagnostics.enabled()) mob.traceCombat(
            "NO_STANDOFF",
            "dry=" + passed[0]
                + " cramped="
                + passed[1]
                + " unseen="
                + passed[2]
                + " inBank="
                + passed[3]
                + " noStrike="
                + passed[4]);
        return null;
    }

    /**
     * Where a lunge from a spot, at prey on the shore, would take its root: as deep as puts its gape, pitched nose up,
     * level with them, and on toward them until its gape is on them, as far as its box gets through the water before
     * the bank stops it, which it never climbs. Null if its jaws wouldn't reach them from there: only where deep water
     * comes up to them, and it comes at them square enough to the bank.
     */
    static Strike lungeStrike(EntityColossoteus mob, double fromX, double fromZ, EntityLivingBase target) {
        return lungeStrike(mob, fromX, fromZ, target, ColossoteusCombatRules.MAX_SURGE);
    }

    /**
     * Where its lunge carries it to strike them from a spot, as {@link #lungeStrike(EntityColossoteus, double, double,
     * EntityLivingBase)}, surging {@code surge} blocks at most: its hunt holds only where they are well inside its
     * reach, so its lunge, surging its full reach, isn't on the edge of it as its swim sways its head.
     */
    static Strike lungeStrike(EntityColossoteus mob, double fromX, double fromZ, EntityLivingBase target,
        double surge) {
        double surface = ColossoteusMotor.surface(mob, fromX, fromZ);
        double dx = target.posX - fromX, dz = target.posZ - fromZ;
        double length = Math.max(.001, Math.sqrt(dx * dx + dz * dz));
        double top = Double.isFinite(surface) ? surface - ColossoteusCombatRules.BREACH_DEPTH : mob.posY + 4;
        for (float pitch : ColossoteusCombatRules.LUNGE_PITCHES) {
            // Its gape pitched nose up to lunge: how far up from its root and ahead of it.
            double[] at = mob.gapeAt(pitch);
            double gape = at == null ? 6.8 + ColossoteusRig.LIFT : at[1] - mob.posY, ahead = at == null ? 2.4
                : Math.sqrt((at[0] - mob.posX) * (at[0] - mob.posX) + (at[2] - mob.posZ) * (at[2] - mob.posZ));
            // Its root as deep as puts its gape level with their middle: its head and jaws out, its body under. Up a
            // beach too shallow for that it rides higher, its jaws coming down on them, but no higher than keeps them
            // within its bite of their top.
            double lowest = Math.min(top, target.posY + target.height / 2 - gape);
            double highest = Math
                .max(lowest, Math.min(top, target.boundingBox.maxY + ColossoteusCombatRules.JAW_REACH - gape));
            for (double y = lowest;; y = Math.min(highest, y + .5)) {
                Vec3 at2 = strikeAt(
                    mob,
                    fromX,
                    fromZ,
                    target,
                    dx / length,
                    dz / length,
                    length,
                    ahead,
                    gape,
                    y,
                    highest,
                    surge,
                    pitch);
                if (at2 != null) return new Strike(at2, pitch);
                if (y >= highest) break;
            }
        }
        return null;
    }

    /** Where its lunge carries its root, and how far nose up it lunges there. */
    static final class Strike {

        final Vec3 at;
        final float pitch;

        Strike(Vec3 at, float pitch) {
            this.at = at;
            this.pitch = pitch;
        }

        @Override
        public String toString() {
            return at + " pitch " + pitch;
        }
    }

    /**
     * Where its root surges to from height {@code y} for its jaws to close on them, null if they can't: up a shelving
     * bed it slides on, a block up a block, as an orca does up a beach, its belly on the bed, no higher than {@code
     * highest}, which keeps its jaws on them.
     */
    private static Vec3 strikeAt(EntityColossoteus mob, double fromX, double fromZ, EntityLivingBase target, double ux,
        double uz, double length, double ahead, double gape, double y, double highest, double surge, float pitch) {
        double want = Math.min(surge, Math.max(.5, length - ahead)), got = -1, at = y;
        // A block at a time, and the last bit.
        for (double d = 0;; d = Math.min(want, d + 1)) {
            double ox = fromX - mob.posX + ux * d, oz = fromZ - mob.posZ + uz * d;
            if (blocked(mob, ox, at, oz)) {
                if (d == 0 || at + 1 > highest || blocked(mob, ox, at + 1, oz)) {
                    // Up against the bank: as near it as it goes, to a sixteenth of a block, as its bite has no more
                    // than that to spare from a slanting approach.
                    if (got >= 0) {
                        double clear = got, hit = d;
                        for (int i = 0; i < 4; i++) {
                            double mid = (clear + hit) / 2;
                            if (blocked(mob, fromX - mob.posX + ux * mid, at, fromZ - mob.posZ + uz * mid)) hit = mid;
                            else clear = mid;
                        }
                        got = clear;
                    }
                    break;
                }
                at += 1;
            }
            got = d;
            y = at;
            if (d >= want) break;
        }
        if (got < 0) return noStrike(mob, () -> "box in blocks", fromX, y, fromZ, pitch, 0);
        // Its head may meet the bank before its box does, and no part goes into it: back half a block at a time till
        // its head, jaw, body and fins are clear there, then on again as near as they go, to a sixteenth.
        float yaw = (float) Math.toDegrees(Math.atan2(uz, ux)) - 90;
        if (partsBlocked(mob, fromX + ux * got, y, fromZ + uz * got, yaw, pitch)) {
            double hit = got, clear = -1;
            while (hit > 0) {
                double back = Math.max(0, hit - .5);
                if (!partsBlocked(mob, fromX + ux * back, y, fromZ + uz * back, yaw, pitch)) {
                    clear = back;
                    break;
                }
                hit = back;
            }
            double height = y;
            if (clear < 0) return noStrike(
                mob,
                () -> "parts in blocks " + (mob.partsInBlocksAt(fromX, height, fromZ, yaw, pitch, 0) & RIGID),
                fromX,
                y,
                fromZ,
                pitch,
                got);
            for (int i = 0; i < 3; i++) {
                double mid = (clear + hit) / 2;
                if (partsBlocked(mob, fromX + ux * mid, y, fromZ + uz * mid, yaw, pitch)) hit = mid;
                else clear = mid;
            }
            got = clear;
        }
        // Its gape from there, as far ahead of its root and up from it as now; its jaws on them as jawsOn has it,
        // give or take the block its head dips as it lunges.
        double r = ColossoteusCombatRules.JAW_REACH, gx = fromX + ux * (got + ahead), gy = y + gape,
            gz = fromZ + uz * (got + ahead);
        if (gx < target.boundingBox.minX - r || gx > target.boundingBox.maxX + r
            || gy < target.boundingBox.minY - r - 1
            || gy > target.boundingBox.maxY + r + 1
            || gz < target.boundingBox.minZ - r
            || gz > target.boundingBox.maxZ + r) {
            // What stops it half a block on, for its trace: its box, or which of its parts.
            double reached = got, from = y;
            return noStrike(
                mob,
                () -> String.format(
                    java.util.Locale.ROOT,
                    "gape at %.2f %.2f %.2f short of them at %.2f %.2f %.2f, wanted %.2f, stopped by box %s parts %d",
                    gx,
                    gy,
                    gz,
                    target.posX,
                    target.posY,
                    target.posZ,
                    want,
                    blocked(mob, fromX - mob.posX + ux * (reached + .5), from, fromZ - mob.posZ + uz * (reached + .5)),
                    mob.partsInBlocksAt(fromX + ux * (reached + .5), from, fromZ + uz * (reached + .5), yaw, pitch, 0)
                        & RIGID),
                fromX,
                y,
                fromZ,
                pitch,
                got);
        }
        return Vec3.createVectorHelper(fromX + ux * got, y, fromZ + uz * got);
    }

    /** For its trace: why a lunge from a spot wouldn't do, for two seconds' worth of tries at a time. */
    private static Vec3 noStrike(EntityColossoteus mob, java.util.function.Supplier<String> why, double x, double y,
        double z, float pitch, double surged) {
        if (mob.diagnostics.enabled() && mob.ticksExisted % 40 < 2) mob.traceCombat(
            "NO_STRIKE",
            String.format(
                java.util.Locale.ROOT,
                "from=%.2f,%.2f,%.2f pitch=%.0f surged=%.2f why=%s",
                x,
                y,
                z,
                pitch,
                surged,
                why.get()));
        return null;
    }

    /** Its head, jaw, body and fins among its parts: its tail trails, and hangs in the water behind. */
    private static final long RIGID = 1 | 1 << 1 | 1 << 2 | 1 << 9 | 1 << 10;

    /** Whether its box, moved so far across and to height {@code y}, would be in blocks. */
    private static boolean blocked(EntityColossoteus mob, double ox, double y, double oz) {
        return !mob.worldObj.func_147461_a(mob.boundingBox.getOffsetBoundingBox(ox, y - mob.posY, oz))
            .isEmpty();
    }

    /**
     * Whether its head, jaw, body or fins would be in blocks with its root at a point, facing a way and pitched so, as
     * it holds them lunging: all its swim's beat, its jaw as it is drawn then, not its whole bite at once.
     */
    private static boolean partsBlocked(EntityColossoteus mob, double x, double y, double z, float yaw, float pitch) {
        return (mob.partsInBlocksAt(x, y, z, yaw, pitch, 0) & RIGID) != 0;
    }

    /**
     * Its lunge at prey on the shore or in the shallows, where deep water comes up to them: lurking within reach of
     * them and facing them, it waits a second to three, then surges at them nose up, its head and jaws out of the water
     * at their height and its body under, bites if its jaws close on them, and slides back to where it started. It
     * lunges at most every five to ten seconds.
     */
    public static final class Leap extends Goal {

        private Vec3 anchor;
        private Strike strike;
        private boolean bit, withdraw;
        private int phaseTicks, stalled, seenSince = -1, lurk = -1, missed;
        /** The nearest its gape has come to the prey this lunge, blocks. */
        private double nearest;

        private static final int SWAY_TICKS = 40;
        private int preyId, lastStrikeTick;
        private double preyX, preyY, preyZ;

        /** Checks, every other tick, it may lose alignment or sight before its lurk starts over. */
        private static final int MISSES = 5;

        public Leap(String path, NavProfile nav) {
            super(path, nav);
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            EntityLivingBase target = mob.getAttackTarget();
            if (target == null || target.getEntityId() != preyId
                || mob.ticksExisted - lastStrikeTick > SWAY_TICKS
                || target.getDistanceSq(preyX, preyY, preyZ) > 1) seenSince = -1;
            if (!linedUp(target)) {
                if (++missed > MISSES) seenSince = -1;
                return false;
            }
            missed = 0;
            // At a slant to the bank its head can swing out of reach for most of each stroke. Count the time
            // it stays lined up, but never launch on an earlier stroke's prediction.
            strike = lungeStrike(mob, mob.posX, mob.posZ, target);
            if (strike == null) return false;
            lastStrikeTick = mob.ticksExisted;
            preyId = target.getEntityId();
            preyX = target.posX;
            preyY = target.posY;
            preyZ = target.posZ;
            if (seenSince < 0) seenSince = mob.ticksExisted;
            if (lurk < 0) lurk = 20 + random().nextInt(41);
            return mob.ticksExisted - seenSince >= lurk && mob.leapCooldown() == 0;
        }

        private boolean linedUp(EntityLivingBase target) {
            if (target == null || ColossoteusBoatCombat.aquatic(target) || !mob.isInWater() || mob.biteCooldown() > 0)
                return false;
            double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
            if (!Double.isFinite(surface) || surface - mob.posY > 20 + ColossoteusRig.LIFT) return false;
            // About facing them, so it surges straight at them.
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            float want = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
            if (Math.abs(MathHelper.wrapAngleTo180_float(want - mob.rotationYaw)) > 30) return false;
            // Its surge carries its gape up to its reach, at about the water's level, with a clear way to them, and
            // only at prey it can get its jaws on.
            double gx = target.posX - mob.mouthX(), gz = target.posZ - mob.mouthZ();
            return Math.sqrt(gx * gx + gz * gz) <= ColossoteusCombatRules.LUNGE_REACH && target.posY >= surface - 3
                && target.posY <= surface + 3
                && mob.worldObj.rayTraceBlocks(
                    Vec3.createVectorHelper(mob.mouthX(), surface + .5, mob.mouthZ()),
                    Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ),
                    false) == null;
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void start() {
            EntityLivingBase target = mob.getAttackTarget();
            navigation().stop();
            bit = withdraw = false;
            phaseTicks = stalled = 0;
            nearest = Double.MAX_VALUE;
            mob.setSwimDepth(ColossoteusMotor.Depth.BREACH);
            anchor = Vec3.createVectorHelper(mob.posX, mob.posY, mob.posZ);
            double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            double length = Math.max(.001, Math.sqrt(dx * dx + dz * dz));
            mob.playAction(EntityColossoteus.BITE, ColossoteusCombatRules.LUNGE);
            moveControl()
                .launch(mob.motionX + dx / length * .5, Math.max(mob.motionY, .2), mob.motionZ + dz / length * .5);
            mob.traceCombat("LUNGE_START", "surface=" + surface + " strike=" + strike);
        }

        @Override
        public boolean canContinueToUse() {
            return !(withdraw
                && (phaseTicks >= 25 || mob.getDistanceSq(anchor.xCoord, anchor.yCoord, anchor.zCoord) < 4));
        }

        @Override
        public void tick() {
            phaseTicks++;
            EntityLivingBase target = mob.getAttackTarget();
            if (!withdraw) {
                mob.setSwimDepth(ColossoteusMotor.Depth.BREACH);
                moveControl().setWantedPosition(strike.at.xCoord, strike.at.yCoord, strike.at.zCoord, 1);
                if (target != null) {
                    // Nose up, its head and jaws out of the water, its body under.
                    mob.aim(strike.pitch);
                    // It bites only when its jaws are on them, not its chin or its side.
                    if (!bit && phaseTicks >= 3 && mob.jawsOn(target) && mob.bite(target, 1024)) bit = true;
                    double gx = target.posX - mob.mouthX(), gz = target.posZ - mob.mouthZ(),
                        gap = Math.sqrt(gx * gx + gz * gz);
                    if (gap < nearest - .1) {
                        nearest = gap;
                        stalled = 0;
                    } else stalled++;
                }
                // Bitten, held up by the bank, or out of time, it slides back.
                if (bit || stalled > 6 || phaseTicks >= 2 * ColossoteusCombatRules.LUNGE) {
                    withdraw = true;
                    phaseTicks = 0;
                    mob.aim(null);
                    mob.traceCombat("LUNGE_WITHDRAW", "bit=" + bit);
                }
                return;
            }
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            moveControl().setWantedPosition(anchor.xCoord, anchor.yCoord, anchor.zCoord, 1);
        }

        @Override
        public void stop() {
            hold();
            mob.aim(null);
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            mob.setBiteCooldown(40);
            mob.setLeapCooldown(100 + random().nextInt(101));
            seenSince = -1;
            lurk = 20 + random().nextInt(41);
        }
    }

    /**
     * Its sonar: at prey in the water 5 to 40 blocks off that it can see and pitch to, off its cooldown, it charges a
     * second while it chases, rising toward it and nose raised to aim, and fires the pulse along its facing once lined
     * up; it gives up after twelve seconds of trying to line up.
     */
    public static final class Sonar extends Goal {

        private int windup, aimTicks;

        public Sonar(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.sonarCooldown() == 0 && canSonar(mob, mob.getAttackTarget());
        }

        @Override
        public boolean canContinueToUse() {
            return canSonar(mob, mob.getAttackTarget()) && aimTicks <= ColossoteusCombatRules.SONAR_AIM_TIMEOUT
                && windup > 0;
        }

        @Override
        public void start() {
            windup = ColossoteusCombatRules.SONAR_CHARGE;
            aimTicks = 0;
            // It steers straight at the prey itself while it charges.
            navigation().stop();
            mob.setSwimDepth(ColossoteusMotor.Depth.ENGAGE);
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.ENGAGE);
            aimTicks++;
            EntityLivingBase target = mob.getAttackTarget();
            if (target == null) return;
            // It keeps chasing a boat while it charges, as a stationary windup lets a boat pull away every few seconds;
            // opening on prey in the water, it holds off once near and lines up. It rises as far as its engaging
            // depth, so the shot at prey near the surface stays shallow enough to aim.
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (ColossoteusBoatCombat.boat(target) != null || !mob.opensWithSonar())
                moveControl().setWantedPosition(target.posX, ColossoteusBoatCombat.aimY(target), target.posZ, 1);
            else if (horizontal > Hunt.HOLD_OFF + 1) moveControl().setWantedPosition(
                target.posX - dx * Hunt.HOLD_OFF / horizontal,
                ColossoteusBoatCombat.aimY(target),
                target.posZ - dz * Hunt.HOLD_OFF / horizontal,
                horizontal > Hunt.HOLD_OFF + 8 ? 1 : .4);
            else lineUp(target, horizontal);
            mob.aim(
                ColossoteusCombatRules.bodyPitch(
                    ColossoteusBoatCombat.aimY(target) - mob.posY - ColossoteusCombatRules.SONAR_HEIGHT,
                    Math.sqrt(dx * dx + dz * dz),
                    false));
            if (!ColossoteusCombatRules.sonarAligned(
                dx,
                ColossoteusBoatCombat.aimY(target) - mob.posY - ColossoteusCombatRules.SONAR_HEIGHT,
                dz,
                mob.rotationYaw,
                mob.rotationPitch)) {
                windup = ColossoteusCombatRules.SONAR_CHARGE;
                return;
            }
            if (--windup > 0) return;
            EntityColossoteusSonar beam = new EntityColossoteusSonar(mob.worldObj, mob);
            if (mob.worldObj.spawnEntityInWorld(beam)) {
                mob.playSound("thalassophobia:entity.colossoteus.shoot", 3, 1);
                mob.playAction(EntityColossoteus.SONAR, 16);
                mob.traceCombat("SONAR_FIRE", "yaw=" + mob.rotationYaw + " pitch=" + mob.rotationPitch);
            }
            mob.setSonarCooldown(ColossoteusCombatRules.SONAR_COOLDOWN);
            // Opening with it, it holds off till its pulse is there, as it swims faster than its pulse travels; then
            // it charges in.
            if (mob.opensWithSonar())
                mob.openWithSonar((int) (mob.getDistanceToEntity(target) / EntityColossoteusSonar.SPEED) + 5);
        }

        @Override
        public void stop() {
            if (windup > 0 && aimTicks > 0) mob.cancelSonar();
            mob.aim(null);
            moveControl().stop();
        }

        static boolean canSonar(EntityColossoteus mob, EntityLivingBase target) {
            if (target == null || !mob.isInWater() || !ColossoteusBoatCombat.aquatic(target)) return false;
            double distance = mob.getDistanceSqToEntity(target);
            if (distance <= ColossoteusCombatRules.SONAR_MIN * ColossoteusCombatRules.SONAR_MIN
                || distance >= ColossoteusCombatRules.SONAR_RANGE * ColossoteusCombatRules.SONAR_RANGE) return false;
            double dy = ColossoteusBoatCombat.aimY(target) - mob.posY - ColossoteusCombatRules.SONAR_HEIGHT,
                horizontal = horizontalTo(mob, target);
            // Not before: near the surface it can't tip its nose down far enough to line up on prey well below.
            double down = -Math.toDegrees(Math.atan2(dy, horizontal));
            double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
            if (down - 15 > ColossoteusMotor.submergedPitch(25, surface - mob.posY)) return false;
            return ColossoteusCombatRules.sonarPitchReachable(dy, horizontal) && mob.canEntityBeSeen(target);
        }
    }

    /**
     * Its hunt. Prey in the water it chases, rising to bite when close, and bites when its jaws reach. Prey on the
     * shore it closes on through deep water, to the most hidden spot within leaping range that can see them, and
     * waits there facing them. Prey it can't get near, or waits on twenty seconds without breaching, it sonars at once
     * and gives up, and passes over for twenty seconds more, so prey within reach gets its turn.
     */
    public static final class Hunt extends Goal {

        /** How long it waits in its spot for a breach that doesn't come before it gives the prey up. */
        private static final int WAIT_LIMIT = 400;

        private int pathFails, waited;
        /** Whether it sonared at the prey it waits on. */
        private boolean sonared;
        /** Its searches in a row that found no way at all. */
        private int searchFails;
        /** How far off its standoff it was at its last look, blocks. */
        private double lastOff = Double.MAX_VALUE;
        /** Closing in on prey with no standoff, as near as it gets: its nose met the bank, where it now holds. */
        private boolean closing, closedIn;
        private double closedX, closedZ;

        public Hunt(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.getAttackTarget() != null;
        }

        /** How far off water prey it holds while it opens on them with its sonar, blocks. */
        private static final double HOLD_OFF = 14;

        @Override
        public void start() {
            pathTicks = pathFails = waited = searchFails = 0;
            sonared = false;
            unreached.clear();
            asked = null;
            // Three times in four it opens on prey in the water with its sonar, from where it holds off, before it
            // charges in; otherwise its sonar fires only as the chase lines it up.
            EntityLivingBase target = mob.getAttackTarget();
            if (target != null && ColossoteusBoatCombat.aquatic(target)
                && mob.sonarCooldown() == 0
                && random().nextFloat() < .75F) mob.openWithSonar(200);
            lastOff = Double.MAX_VALUE;
            closing = closedIn = false;
        }

        @Override
        public void tick() {
            EntityLivingBase target = mob.getAttackTarget();
            // Given up last tick: the selector stops it on its next check.
            if (target == null) return;
            if (mob.ticksExisted % 20 == 0 && random().nextFloat() < .05F) mob.breakFragileBlocks();
            double horizontal = horizontalTo(mob, target);
            // A search that found no way: it searches again later, later each time, and a shorter way.
            if (pathFailed()) searchAfter = mob.ticksExisted + backOff(++searchFails);
            else if (navigation().getPath() != null) searchFails = 0;
            if (ColossoteusBoatCombat.aquatic(target)) {
                mob.setSwimDepth(horizontal < 12 ? ColossoteusMotor.Depth.ENGAGE : ColossoteusMotor.Depth.DEEP);
                // Close on them, it swims its jaws onto them, straight, and bites only with its gape on them from in
                // front, as in a lunge: nothing near its head is hurt that its jaws haven't closed on.
                // Not while it opens on them with its sonar, which it holds off for.
                if ((!mob.opensWithSonar() || ColossoteusBoatCombat.boat(target) != null)
                    && mob.mouthDistanceSq(target) <= CLOSE * CLOSE
                    && mob.canEntityBeSeen(target)) {
                    navigation().stop();
                    // Straight at them, to where its gape, as far ahead of its root and up from it as now, is on
                    // their middle: as high as that takes it, its head out of the water for prey afloat.
                    double ahead = Math.hypot(mob.mouthX() - mob.posX, mob.mouthZ() - mob.posZ);
                    double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
                    double off = Math.max(.001, Math.sqrt(dx * dx + dz * dz));
                    double y = target.posY + target.height / 2 - (mob.mouthY() - mob.posY);
                    mob.strikeY = y;
                    moveControl()
                        .setWantedPosition(target.posX - dx / off * ahead, y, target.posZ - dz / off * ahead, 1);
                    if (mob.biteCooldown() == 0 && mob.jawsOn(target) && mob.bite(target, CLOSE * CLOSE))
                        mob.setBiteCooldown(20);
                    return;
                }
                // Opening with its sonar, it holds off out of its bite's way, risen to its engaging depth and facing
                // them, until its sonar takes over, or for ten seconds at most.
                if (mob.opensWithSonar() && ColossoteusBoatCombat.boat(target) == null) {
                    // A move to a point already within arrival tolerance supplies no vertical thrust.
                    if (horizontal <= HOLD_OFF + 1) {
                        navigation().stop();
                        mob.setSwimDepth(ColossoteusMotor.Depth.ENGAGE);
                        lineUp(target, horizontal);
                        return;
                    }
                    // Nearing where it holds off, it slows, so it doesn't glide on into its bite's way.
                    if (horizontal < HOLD_OFF + 8) {
                        navigation().stop();
                        double back = HOLD_OFF / horizontal;
                        moveControl().setWantedPosition(
                            target.posX - (target.posX - mob.posX) * back,
                            mob.posY,
                            target.posZ - (target.posZ - mob.posZ) * back,
                            .4);
                        return;
                    }
                }
                // The last few blocks it swims straight at them, as high as its depth lets it, until its jaws are on
                // them: a path ends under them, short of its bite.
                if (horizontal < 8) {
                    navigation().stop();
                    moveControl().setWantedPosition(target.posX, target.boundingBox.minY, target.posZ, 1);
                    searchFails = 0;
                    return;
                }
                // Prey further off than a search reaches, as a boat rowed away while it turned, or that a search found
                // no way to: it swims straight at them at its depth while the water ahead is open, as a chase across
                // open water needs no path. Turned from them, it turns first.
                if ((horizontal > FAR || searchFails > 0) && (!facing(target, 30) || !mob.wayBlocked(8))) {
                    navigation().stop();
                    double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
                    double y = target.boundingBox.minY;
                    if (Double.isFinite(surface)) y = Math.min(y, surface - mob.height - .5);
                    moveControl().setWantedPosition(target.posX, y, target.posZ, 1);
                    return;
                }
                // Prey wedged where the giant can't go is given up after a few seconds.
                if (searchFails >= 3) {
                    giveUp();
                    return;
                }
                // A path it is done with it renews at once, as they swim on.
                if (pathTicks-- > 0 && !navigation().isDone() || !maySearch()) return;
                pathTicks = 10;
                swimToward(target.posX, target.boundingBox.minY, target.posZ, searchFails > 0);
                return;
            }
            // It never rises toward prey on the shore: it comes up only to breach. Waiting, it faces them, lined up
            // for the next breach.
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            // Closing in, its way three blocks on meets the bank: as near as it gets, it holds there from now on rather
            // than nosing in and backing off again and again, unless the prey goes well off along the shore.
            if (closing && !closedIn && (mob.noseBlocked() || mob.wayBlocked(3))) {
                closedIn = true;
                closedX = target.posX;
                closedZ = target.posZ;
                navigation().stop();
            }
            if (closedIn && Math.abs(target.posX - closedX) + Math.abs(target.posZ - closedZ) > 8) closedIn = false;
            if (closedIn) hold(target);
            // On its way, it stops as soon as it could lunge at them from where it is, facing them: a few blocks on,
            // its
            // head would meet the bank.
            if (!navigation().isDone() && facing(target, 30) && holdStrike(target, mob.posX, mob.posZ) != null) {
                navigation().stop();
                face(target);
            }
            if (--pathTicks > 0) {
                if (navigation().isDone() && !closedIn) face(target);
                return;
            }
            pathTicks = 10;
            // Already where it can lunge at them from, facing them or with room to turn to, it stays there for its
            // moment rather than seeking a better spot: its turn swings it round its middle, off the spot it came to,
            // and a path back to arrive facing them again would take it round a loop. By a bank it can't turn at, or
            // where its turn gets no nearer them for two seconds, it seeks a spot it can line up at.
            float turnOff = Math.abs(
                MathHelper.wrapAngleTo180_float(
                    (float) Math.toDegrees(Math.atan2(target.posZ - mob.posZ, target.posX - mob.posX)) - 90
                        - mob.rotationYaw));
            boolean turning = turnOff > 30;
            if (!turning || turnOff < lastTurnOff - 3) turnStalled = 0;
            lastTurnOff = turnOff;
            if (holdStrike(target, mob.posX, mob.posZ) != null
                && (!turning || turnStalled < TURN_STALL && canTurnTo(target))) {
                if (turning) turnStalled += 10;
                navigation().stop();
                face(target);
                pathFails = 0;
                closing = closedIn = false;
                waitOut(target, 10);
                return;
            }
            double[] standoff = standoff(target);
            closing = standoff == null;
            if (standoff != null) {
                closedIn = false;
                // As near as the bank lets its nose come, from where it can lunge: it holds there; its depth is its
                // motor's to keep.
                double dx = standoff[0] - mob.posX, dz = standoff[2] - mob.posZ;
                if (mob.wayBlocked(2) && holdStrike(target, mob.posX, mob.posZ) != null) {
                    navigation().stop();
                    face(target);
                    pathFails = 0;
                    // Its breach never coming from here, as when the prey is just out of its reach, it gives it up.
                    waitOut(target, 10);
                    return;
                }
                // Within three blocks across, as near as its path brings it: it swims the last of the way straight to
                // the spot, square to them, rather than by a path it is already at the end of.
                if (dx * dx + dz * dz < 9) {
                    navigation().stop();
                    moveControl().setWantedPosition(standoff[0], standoff[1], standoff[2], .5);
                    pathFails = 0;
                    waitOut(target, 10);
                    return;
                }
                // Getting no nearer, straight or by a path it sticks on, it counts the time as waiting, so a spot it
                // can't reach is given up too.
                double off = Math.sqrt(dx * dx + dz * dz);
                boolean nearer = off <= lastOff - .5;
                lastOff = off;
                // By a path it can swim, on turns it has room for, arriving facing them; after a search there found no
                // way, it closes in on them instead.
                if (searchFails == 0) {
                    if (asked == null || asked[0] != standoff[0] || asked[2] != standoff[2]) asked = standoff;
                    pathTo(standoff[0], standoff[1], standoff[2], (float) standoff[4]);
                    pathFails = 0;
                    if (!nearer) waitOut(target, 10);
                    return;
                }
            }
            // No spot within a leap of them: it closes in as far as it can, where it may yet get a breach in, but
            // gives them up if none comes, as a path that ends short of them still counts as one; up against the bank
            // with no lunge at them from there, soon, rather than lying there staring at them.
            if (waitOut(target, closedIn && holdStrike(target, mob.posX, mob.posZ) == null ? 40 : 10)) return;
            if (!closedIn && searchFails < 3) {
                if (maySearch()) swimToward(target.posX, target.posY, target.posZ, searchFails > 0);
                else face(target);
                pathFails = 0;
                return;
            }
            if (closedIn) return;
            // It can get no closer: it waits facing them, lined up for a breach.
            navigation().stop();
            face(target);
            if (++pathFails >= 6) giveUp();
        }

        /**
         * Held at the bank: facing them, it edges in slowly while three blocks on are clear, so it comes to rest as
         * near as it gets without nosing in, where its breach has the least way to go.
         */
        private void hold(EntityLivingBase target) {
            navigation().stop();
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            float want = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
            // Straight on along its heading, no turn to be held up making, and no further than three blocks short of
            // the bank, as it glides on a little after.
            if (Math.abs(MathHelper.wrapAngleTo180_float(want - mob.rotationYaw)) < 10 && !mob.wayBlocked(3)) {
                double yaw = Math.toRadians(mob.rotationYaw);
                moveControl()
                    .setWantedPosition(mob.posX - Math.sin(yaw) * 1.5, mob.posY, mob.posZ + Math.cos(yaw) * 1.5, .3);
            } else face(target);
        }

        private Strike holdStrike(EntityLivingBase target, double x, double z) {
            return ColossoteusGoals.holdStrike(mob, target, x, z);
        }

        /** How far off prey in the water has to be for it to swim straight at them, short of how far it searches. */
        private static final double FAR = 32;

        /** How near its mouth swimming prey has to be for it to leave its path and swim its jaws onto them, blocks. */
        private static final double CLOSE = 8;

        /** How long it turns to face them where it can lunge without getting nearer facing them, ticks. */
        private static final int TURN_STALL = 40;
        private int turnStalled;
        private float lastTurnOff = 180;

        /** Whether it has room to turn to face them where it is. */
        private boolean canTurnTo(EntityLivingBase target) {
            BodyClearance<EntityColossoteus> clearance = EntityColossoteus.BEHAVIOR.clearance();
            float want = (float) Math.toDegrees(Math.atan2(target.posZ - mob.posZ, target.posX - mob.posX)) - 90;
            return clearance.turnClear(mob, clearance.pose(mob), want, mob.rotationPitch, 10);
        }

        /** Whether it faces them within so many degrees. */
        private boolean facing(EntityLivingBase target, float within) {
            float want = (float) Math.toDegrees(Math.atan2(target.posZ - mob.posZ, target.posX - mob.posX)) - 90;
            return Math.abs(MathHelper.wrapAngleTo180_float(want - mob.rotationYaw)) <= within;
        }

        /**
         * Counts the time it waits on prey on the shore; past its limit it sonars at them once, if lined up, and gives
         * them up two seconds after.
         *
         * @return whether it gave them up
         */
        private boolean waitOut(EntityLivingBase target, int ticks) {
            if ((waited += ticks) <= WAIT_LIMIT) return false;
            if (!sonared && facing(target, 12) && mob.sonarCooldown() == 0) {
                sonared = true;
                waited = WAIT_LIMIT - 40;
                EntityColossoteusSonar beam = new EntityColossoteusSonar(mob.worldObj, mob);
                if (mob.worldObj.spawnEntityInWorld(beam)) {
                    mob.playSound("thalassophobia:entity.colossoteus.shoot", 3, 1);
                    mob.playAction(EntityColossoteus.SONAR, 16);
                    mob.traceCombat("SONAR_AT_SHORE", "target=" + target.getEntityId());
                }
                mob.setSonarCooldown(ColossoteusCombatRules.SONAR_COOLDOWN);
                return false;
            }
            giveUp();
            return true;
        }

        private void giveUp() {
            pathFails = waited = 0;
            mob.giveUp(mob.getAttackTarget());
        }

        @Override
        public void stop() {
            hold();
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
        }

        /**
         * Spots it set out for and didn't get to this hunt, as one by a bank it can't turn to face them at: it passes
         * them over rather than set out for them again and again, rocking back and forth by the bank.
         */
        private final List<double[]> unreached = new ArrayList<>();
        /** The spot it last set out for, or null. */
        private double[] asked;

        private double[] standoff(EntityLivingBase target) {
            if (asked != null && navigation().isDone()) {
                double dx = asked[0] - mob.posX, dz = asked[2] - mob.posZ;
                if (dx * dx + dz * dz >= 9) unreached.add(asked);
                asked = null;
            }
            return ColossoteusGoals.standoff(mob, target, unreached);
        }
    }

    /**
     * With nothing to hunt it roams deep, to a spot 12 to 24 blocks off, then the next, and roars now and then. It
     * picks
     * spots ahead first, within 60 degrees of its heading, so it roams on rather than back and forth, and swims there
     * by a path on turns it makes; only where nothing ahead will do, as at the end of a river, does it pick one
     * anywhere, which may take it round or astern. It picks the next spot once there, or after twenty seconds: picking
     * every two seconds kept a body that turns this slowly turning in place.
     */
    public static final class Wander extends Goal {

        /** Spots it tries ahead before trying anywhere, and anywhere after. */
        private static final int CHECKS = 4;
        /** How far either side of its heading a spot ahead may be, radians. */
        private static final double AHEAD = Math.toRadians(60);
        /** Open water a spot wants out to either side, blocks: its fins fold where it is narrower. */
        private static final int ROOM = 5;
        private int wanderTicks, retry;

        public Wander(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.getAttackTarget() == null;
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            if (mob.getActionAnimation() == 0 && random().nextFloat() < .001F) mob.roar(random().nextBoolean());
            // No way to the spot it picked: it picks another in a second.
            if (pathFailed()) {
                wanderTicks = 0;
                retry = 20;
            }
            if (retry > 0) {
                retry--;
                return;
            }
            if (--wanderTicks > 0 && !(wanderTicks < 360 && navigation().isDone())) return;
            for (int attempt = 0; attempt < CHECKS * 2; attempt++) {
                double spread = attempt < CHECKS ? AHEAD : Math.PI;
                double angle = Math.toRadians(mob.rotationYaw + 90) + (random().nextDouble() * 2 - 1) * spread;
                double r = 12 + random().nextInt(13);
                double x = mob.posX + Math.cos(angle) * r, z = mob.posZ + Math.sin(angle) * r;
                double y = mob.posY + random().nextInt(13) - 6;
                if (!roomy(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), ROOM))
                    continue;
                pathTo(x, y, z);
                wanderTicks = 400;
                return;
            }
            // Nowhere it could go: it looks again in a second.
            retry = 20;
        }

        @Override
        public void stop() {
            hold();
        }
    }

    private ColossoteusGoals() {}
}
