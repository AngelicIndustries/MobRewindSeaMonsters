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
            float pitch = ColossoteusBoatCombat.aquatic(target)
                ? ColossoteusCombatRules
                    .bodyPitch(ColossoteusBoatCombat.aimY(target) - mob.posY - 2.5, Math.sqrt(dx * dx + dz * dz), false)
                : 0;
            moveControl().face(yaw, pitch);
        }

        /**
         * Toward a point, or as far as 24 blocks toward it where the path search doesn't reach. A point near the
         * surface is taken down to where its whole body fits under it, as prey at the surface is no place it fits,
         * and a search for such a place spends its whole budget.
         */
        boolean swimToward(double x, double y, double z) {
            double surface = ColossoteusMotor.surface(mob, x, z);
            if (Double.isFinite(surface)) y = Math.min(y, surface - mob.height - .5);
            if (pathTo(x, y, z)) return true;
            double dx = x - mob.posX, dy = y - mob.posY, dz = z - mob.posZ;
            double scale = Math.min(1, 24 / Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)));
            return scale < 1 && pathTo(mob.posX + dx * scale, mob.posY + dy * scale, mob.posZ + dz * scale);
        }

        /** Water that fits its body at a point, with open water 8 blocks out all round, room for its long body. */
        boolean roomy(int x, int y, int z) {
            if (!clearWater(x, y, z)) return false;
            for (int[] d : new int[][] { { 8, 0 }, { -8, 0 }, { 0, 8 }, { 0, -8 }, { 6, 6 }, { 6, -6 }, { -6, 6 },
                { -6, -6 } })
                if (mob.worldObj.getBlock(x + d[0], y + 2, z + d[1])
                    .getMaterial() != Material.water) return false;
            return true;
        }

        /** Water that fits its body at a point. */
        boolean clearWater(int x, int y, int z) {
            int w = MathHelper.ceiling_float_int(mob.width / 2), h = MathHelper.ceiling_float_int(mob.height);
            for (int dx = -w; dx <= w; dx += w) for (int dz = -w; dz <= w; dz += w) for (int dy = 0; dy <= h; dy++) {
                if (!mob.worldObj.blockExists(x + dx, y + dy, z + dz) || mob.worldObj.getBlock(x + dx, y + dy, z + dz)
                    .getMaterial() != Material.water) return false;
            }
            return true;
        }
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

        @Override
        public void start() {
            pathTicks = 0;
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            if (!navigation().isDone() && --pathTicks > 0) return;
            pathTicks = 10;
            Vec3 deep = deepColumn();
            if (deep == null) {
                mob.traceCombat("ESCAPE_SHALLOWS", "no water column within 28 blocks");
                return;
            }
            // Its own spot on a shelf may be no place a path starts from: it heads straight for deep water then.
            if (!pathTo(deep.xCoord, deep.yCoord, deep.zCoord))
                moveControl().setWantedPosition(deep.xCoord, deep.yCoord, deep.zCoord, 1);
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
     * Shot three times in eight seconds, it gives up the fight and swims away deep, out of bow range, for up to twelve
     * seconds, and comes back for the shooter after; a shooter who comes into the water gets the fight at once. So
     * archers on the shore can't wear it down from where it can't reach them.
     */
    public static final class Retreat extends Goal {

        private int retreatTicks;
        private double range;

        public Retreat(String path, NavProfile nav) {
            super(path, nav);
        }

        @Override
        public boolean canUse() {
            return mob.retreatRequested();
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public void start() {
            hold();
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            retreatTicks = ColossoteusCombatRules.RETREAT_TIME;
            Vec3 threat = mob.threat();
            range = threat == null ? ColossoteusCombatRules.SAFE_RANGE
                : Math.max(ColossoteusCombatRules.SAFE_RANGE, distanceTo(threat) + 24);
            pathTicks = 0;
            mob.traceCombat("RETREAT_START", "range=" + range);
        }

        @Override
        public boolean canContinueToUse() {
            return mob.retreatRequested() && retreatTicks > 0 && mob.threat() != null;
        }

        @Override
        public void tick() {
            mob.setSwimDepth(ColossoteusMotor.Depth.DEEP);
            retreatTicks--;
            EntityLivingBase shooter = mob.shooter();
            if (shooter != null && ColossoteusBoatCombat.aquatic(shooter)
                && mob.getDistanceSqToEntity(shooter)
                    <= ColossoteusCombatRules.REENGAGE_REACH * ColossoteusCombatRules.REENGAGE_REACH) {
                retreatTicks = 0;
                return;
            }
            // Fired on again while it flees: it goes further.
            if (mob.consumeRangedHitDuringRetreat()) {
                range = Math.min(128, Math.max(range + 16, distanceTo(mob.threat()) + 24));
                retreatTicks = ColossoteusCombatRules.RETREAT_TIME;
            }
            Vec3 threat = mob.threat();
            if (mob.getDistanceSq(threat.xCoord, threat.yCoord, threat.zCoord) >= range * range
                && mob.quietTicks() >= 40) {
                hold();
                return;
            }
            if (!navigation().isDone()) {
                pathTicks = 0;
                return;
            }
            if (--pathTicks > 0) return;
            pathTicks = 20;
            // Spots away from the threat, nearest the straight way first; one path search a tick.
            double away = Math.atan2(mob.posZ - threat.zCoord, mob.posX - threat.xCoord);
            for (int radius : new int[] { 28, 20, 12 }) for (int offset : new int[] { 0, -2, 2, -4, 4 }) {
                double angle = away + offset * Math.PI / 8;
                double x = mob.posX + Math.cos(angle) * radius, z = mob.posZ + Math.sin(angle) * radius;
                for (int down : new int[] { 4, 0, 8 }) {
                    double y = mob.posY - down;
                    if (!clearWater(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z)))
                        continue;
                    if (!pathTo(x, y, z)) pathTicks = 1;
                    return;
                }
            }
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
     * Where a lunge from a spot, at prey on the shore, would take its root: as deep as puts its gape, pitched nose up,
     * level with them, and on toward them until its gape is on them, as far as its box gets through the water before
     * the bank stops it, which it never climbs. Null if its jaws wouldn't reach them from there: only where deep water
     * comes up to them, and it comes at them square enough to the bank.
     */
    static Vec3 lungeStrike(EntityColossoteus mob, double fromX, double fromZ, EntityLivingBase target) {
        double surface = ColossoteusMotor.surface(mob, fromX, fromZ);
        double dx = target.posX - fromX, dz = target.posZ - fromZ;
        double length = Math.max(.001, Math.sqrt(dx * dx + dz * dz));
        // Its gape pitched nose up to lunge: how far up from its root and ahead of it.
        ColossoteusRig rig = ColossoteusRig.get();
        double[] at = rig == null ? null : rig.mouthAt(mob, ColossoteusCombatRules.LUNGE_PITCH);
        double gape = at == null ? 6.8 : at[1] - mob.posY, ahead = at == null ? 2.4
            : Math.sqrt((at[0] - mob.posX) * (at[0] - mob.posX) + (at[2] - mob.posZ) * (at[2] - mob.posZ));
        // Its root as deep as puts its gape level with their middle: its head and jaws out, its body under.
        double top = Double.isFinite(surface) ? surface - ColossoteusCombatRules.BREACH_DEPTH : mob.posY + 4;
        double y = Math.min(top, target.posY + target.height / 2 - gape);
        double want = Math.min(ColossoteusCombatRules.MAX_SURGE, Math.max(.5, length - ahead)), got = -1;
        // A block at a time, and the last bit.
        for (double d = 0;; d = Math.min(want, d + 1)) {
            if (!mob.worldObj
                .func_147461_a(
                    mob.boundingBox.getOffsetBoundingBox(
                        fromX - mob.posX + dx / length * d,
                        y - mob.posY,
                        fromZ - mob.posZ + dz / length * d))
                .isEmpty()) break;
            got = d;
            if (d >= want) break;
        }
        if (got < 0) return null;
        // Its gape from there, as far ahead of its root and up from it as now; its jaws on them as jawsOn has it,
        // give or take the block its head dips as it lunges.
        double r = ColossoteusCombatRules.JAW_REACH, gx = fromX + dx / length * (got + ahead), gy = y + gape,
            gz = fromZ + dz / length * (got + ahead);
        if (gx < target.boundingBox.minX - r || gx > target.boundingBox.maxX + r
            || gy < target.boundingBox.minY - r - 1
            || gy > target.boundingBox.maxY + r + 1
            || gz < target.boundingBox.minZ - r
            || gz > target.boundingBox.maxZ + r) return null;
        return Vec3.createVectorHelper(fromX + dx / length * got, y, fromZ + dz / length * got);
    }

    /**
     * Its lunge at prey on the shore or in the shallows, where deep water comes up to them: lurking within reach of
     * them and facing them, it waits a second to three, then surges at them nose up, its head and jaws out of the water
     * at their height and its body under, bites if its jaws close on them, and slides back to where it started. It
     * lunges at most every five to ten seconds.
     */
    public static final class Leap extends Goal {

        private Vec3 strike, anchor;
        private boolean bit, withdraw;
        private int phaseTicks, stalled, seenSince = -1, lurk = -1;
        /** The nearest its gape has come to the prey this lunge, blocks. */
        private double nearest;

        public Leap(String path, NavProfile nav) {
            super(path, nav);
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            EntityLivingBase target = mob.getAttackTarget();
            if (!ready(target)) {
                seenSince = -1;
                return false;
            }
            if (seenSince < 0) seenSince = mob.ticksExisted;
            if (lurk < 0) lurk = 20 + random().nextInt(41);
            return mob.ticksExisted - seenSince >= lurk && mob.leapCooldown() == 0;
        }

        private boolean ready(EntityLivingBase target) {
            if (target == null || ColossoteusBoatCombat.aquatic(target) || !mob.isInWater() || mob.biteCooldown() > 0)
                return false;
            double surface = ColossoteusMotor.surface(mob, mob.posX, mob.posZ);
            if (!Double.isFinite(surface) || surface - mob.posY > 20) return false;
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
                    false) == null
                && strike(target, surface) != null;
        }

        private Vec3 strike(EntityLivingBase target, double surface) {
            return lungeStrike(mob, mob.posX, mob.posZ, target);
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
            strike = strike(target, surface);
            if (strike == null) strike = Vec3.createVectorHelper(mob.posX, mob.posY, mob.posZ);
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
                moveControl().setWantedPosition(strike.xCoord, strike.yCoord, strike.zCoord, 1);
                if (target != null) {
                    // Nose up, its head and jaws out of the water, its body under.
                    mob.aim(ColossoteusCombatRules.LUNGE_PITCH);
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
            // It keeps chasing while it charges, as a stationary windup lets a boat pull away every few seconds, and
            // rises as far as its engaging depth, so the shot at prey near the surface stays shallow enough to aim.
            double dx = target.posX - mob.posX, dz = target.posZ - mob.posZ;
            moveControl().setWantedPosition(target.posX, ColossoteusBoatCombat.aimY(target), target.posZ, 1);
            mob.aim(
                ColossoteusCombatRules.bodyPitch(
                    ColossoteusBoatCombat.aimY(target) - mob.posY - 2.5,
                    Math.sqrt(dx * dx + dz * dz),
                    false));
            if (!ColossoteusCombatRules.sonarAligned(
                dx,
                ColossoteusBoatCombat.aimY(target) - mob.posY - 2.5,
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
            double dy = ColossoteusBoatCombat.aimY(target) - mob.posY - 2.5, horizontal = horizontalTo(mob, target);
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
     * waits there facing them. Prey it can't get near, or waits on twenty seconds without breaching, it gives up, and
     * passes over for twenty seconds more, so prey within reach gets its turn.
     */
    public static final class Hunt extends Goal {

        /** How long it waits in its spot for a breach that doesn't come before it gives the prey up. */
        private static final int WAIT_LIMIT = 400;

        private int pathFails, waited;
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

        @Override
        public void start() {
            pathTicks = pathFails = waited = 0;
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
            if (ColossoteusBoatCombat.aquatic(target)) {
                mob.setSwimDepth(horizontal < 12 ? ColossoteusMotor.Depth.ENGAGE : ColossoteusMotor.Depth.DEEP);
                if (mob.mouthDistanceSq(target) <= 25 && mob.canEntityBeSeen(target)) {
                    navigation().stop();
                    face(target);
                    if (mob.biteCooldown() == 0 && mob.bite(target, 25)) mob.setBiteCooldown(20);
                    return;
                }
                if (!navigation().isDone() && pathTicks-- > 0) return;
                pathTicks = 10;
                if (swimToward(target.posX, target.boundingBox.minY, target.posZ)) pathFails = 0;
                // Prey wedged where the giant can't go is given up after a couple of seconds.
                else if (++pathFails >= 4) giveUp();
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
            if (!navigation().isDone() && facing(target, 30) && lungeStrike(mob, mob.posX, mob.posZ, target) != null) {
                navigation().stop();
                face(target);
            }
            if (--pathTicks > 0) {
                if (navigation().isDone() && !closedIn) face(target);
                return;
            }
            pathTicks = 10;
            // Already where it can lunge at them from, facing them or with room to turn to, it stays there for its
            // moment
            // rather than seeking a better spot: its turn swings it round its middle, off the spot it came to, and a
            // path back to arrive facing them again would take it round a loop. By a bank it can't turn at, it seeks a
            // spot it can line up at.
            if (lungeStrike(mob, mob.posX, mob.posZ, target) != null && (facing(target, 30) || canTurnTo(target))) {
                navigation().stop();
                face(target);
                pathFails = 0;
                closing = closedIn = false;
                if ((waited += 10) > WAIT_LIMIT) giveUp();
                return;
            }
            double[] standoff = standoff(target);
            closing = standoff == null;
            if (standoff != null) {
                closedIn = false;
                // Within two blocks across, which keeps it in leaping range, or as near as the bank lets its nose
                // come, from where it can lunge as well: its depth is its motor's to keep.
                double dx = standoff[0] - mob.posX, dz = standoff[2] - mob.posZ;
                if (dx * dx + dz * dz < 4
                    || mob.wayBlocked(2) && lungeStrike(mob, mob.posX, mob.posZ, target) != null) {
                    navigation().stop();
                    face(target);
                    pathFails = 0;
                    // Its breach never coming from here, as when the prey is just out of its reach, it gives it up.
                    if ((waited += 10) > WAIT_LIMIT) giveUp();
                    return;
                }
                // Getting no nearer, straight or by a path it sticks on, it counts the time as waiting, so a spot it
                // can't reach is given up too.
                double off = Math.sqrt(dx * dx + dz * dz);
                boolean nearer = off <= lastOff - .5;
                lastOff = off;
                // By a path it can swim, on turns it has room for, arriving facing them.
                if (pathTo(standoff[0], standoff[1], standoff[2], (float) standoff[4])) {
                    pathFails = 0;
                    if (!nearer && (waited += 10) > WAIT_LIMIT) giveUp();
                    return;
                }
            }
            // No spot within a leap of them: it closes in as far as it can, where it may yet get a breach in, but
            // gives them up if none comes, as a path that ends short of them still counts as one.
            if ((waited += 10) > WAIT_LIMIT) {
                giveUp();
                return;
            }
            if (!closedIn && swimToward(target.posX, target.posY, target.posZ)) {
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
         * The deepest water well within leaping range of shore prey that can see them and lunge at them from, nearest
         * first among equals, as x, y, z, its score and the yaw facing them there; its path there is planned to arrive
         * so.
         */
        private double[] standoff(EntityLivingBase target) {
            List<double[]> spots = new ArrayList<>();
            int span = MathHelper.ceiling_float_int(mob.height);
            // Within 8 blocks of them, from where a breach reaches without a long surge.
            for (int r = 5; r <= 8; r++) for (int a = 0; a < 12; a++) {
                double angle = a * Math.PI / 6;
                int bx = MathHelper.floor_double(target.posX + Math.cos(angle) * r);
                int bz = MathHelper.floor_double(target.posZ + Math.sin(angle) * r);
                double surface = ColossoteusMotor.surface(mob, bx + .5, bz + .5);
                if (!Double.isFinite(surface)) continue;
                int y = Integer.MIN_VALUE;
                // As deep as its depth holds it there: a spot higher up, where its head clears the bank, is one it
                // never
                // rises to.
                for (int off : new int[] { 2, 3, 4, 1, 0 }) {
                    int cy = MathHelper.floor_double(
                        ColossoteusMotor.heldY(mob, bx + .5, MathHelper.floor_double(surface) - span - off, bz + .5));
                    if (cy >= 2 && clearWater(bx, cy, bz)) {
                        y = cy;
                        break;
                    }
                }
                if (y == Integer.MIN_VALUE) continue;
                if (mob.worldObj.rayTraceBlocks(
                    Vec3.createVectorHelper(bx + .5, y + mob.getEyeHeight(), bz + .5),
                    Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ),
                    false) != null) continue;
                // Its whole body has to fit there facing them, with a block to spare ahead for its jaws' swing: its
                // head reaches well past its root, and a spot by the bank that fits its root alone leaves its head in
                // the bank.
                double tx = target.posX - (bx + .5), tz = target.posZ - (bz + .5);
                double tl = Math.max(.001, Math.sqrt(tx * tx + tz * tz));
                float yaw = (float) Math.toDegrees(Math.atan2(tz, tx)) - 90;
                if (mob.partsInBlocksAt(bx + .5 + tx / tl, y, bz + .5 + tz / tl, yaw, 0) != 0) continue;
                // A spot it would come to facing the prey wants no turn there, where its long body may have no room.
                double ax = bx + .5 - mob.posX, az = bz + .5 - mob.posZ;
                float arrival = (float) Math.toDegrees(Math.atan2(az, ax)) - 90;
                double score = (surface - (y + mob.height)) * 4 - Math.sqrt(mob.getDistanceSq(bx + .5, y, bz + .5))
                    - Math.abs(MathHelper.wrapAngleTo180_float(yaw - arrival)) / 5;
                spots.add(new double[] { bx + .5, y, bz + .5, score, yaw });
            }
            spots.sort((p, q) -> Double.compare(q[3], p[3]));
            // The best it could lunge from at all; none, and it closes in.
            for (double[] spot : spots) if (lungeStrike(mob, spot[0], spot[2], target) != null) return spot;
            return null;
        }
    }

    /**
     * With nothing to hunt it roams deep, to a spot up to 24 blocks off, then the next, and roars now and then. It
     * picks the next spot once there, or after twenty seconds: picking every two seconds, as before, kept a body that
     * turns this slowly turning in place.
     */
    public static final class Wander extends Goal {

        /** Spots it checks a tick at most: each asks whether its whole body can get there. */
        private static final int CHECKS = 4;
        private int wanderTicks;
        /** The spot it swims straight to, or null while it follows a path or looks for a spot. */
        private double[] spot;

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
            if (spot != null) {
                double dx = spot[0] - mob.posX, dy = spot[1] - mob.posY, dz = spot[2] - mob.posZ;
                if (--wanderTicks > 0 && dx * dx + dy * dy + dz * dz > 9) {
                    moveControl().setWantedPosition(spot[0], spot[1], spot[2], 1);
                    return;
                }
                spot = null;
                wanderTicks = 0;
            }
            if (--wanderTicks > 0 && !(wanderTicks < 360 && navigation().isDone())) return;
            // A spot its whole body can turn to face and swim straight to, so its tail never drags it into a bank on
            // the way; failing those, one its path search can reach, as before.
            double[] fallback = null;
            for (int attempt = 0; attempt < CHECKS; attempt++) {
                double x = mob.posX + random().nextInt(49) - 24, z = mob.posZ + random().nextInt(49) - 24;
                double y = mob.posY + random().nextInt(13) - 6;
                if (!roomy(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z)))
                    continue;
                double horizontal = Math.sqrt((x - mob.posX) * (x - mob.posX) + (z - mob.posZ) * (z - mob.posZ));
                float pitch = ColossoteusCombatRules.bodyPitch(y - mob.posY, horizontal, false);
                if (EntityColossoteus.BEHAVIOR.clearance()
                    .straightClear(mob, x, y, z, pitch, 2, 10)) {
                    spot = new double[] { x, y, z };
                    wanderTicks = 400;
                    moveControl().setWantedPosition(x, y, z, 1);
                    return;
                }
                if (fallback == null) fallback = new double[] { x, y, z };
            }
            if (fallback != null) {
                wanderTicks = 400;
                if (!pathTo(fallback[0], fallback[1], fallback[2])) wanderTicks = 1;
            } else wanderTicks = 1;
        }

        @Override
        public void stop() {
            spot = null;
            hold();
        }
    }

    /**
     * After a flight it comes back for the shooter, from as far as 256 blocks, for thirty seconds; then it lets them
     * go, as a target goal does, and its other target goals take over.
     */
    public static final class Reengage extends ModernGoal<EntityColossoteus> {

        private EntityLivingBase shooter;

        public Reengage(String path, NavProfile nav) {
            super(path, nav);
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return mob.reengageTarget() != null;
        }

        @Override
        public void start() {
            shooter = mob.reengageTarget();
            mob.setAttackTarget(shooter);
        }

        @Override
        public void tick() {
            EntityLivingBase now = mob.reengageTarget();
            if (now != null) shooter = now;
            if (shooter != null && mob.getAttackTarget() != shooter) mob.setAttackTarget(shooter);
        }

        @Override
        public void stop() {
            if (mob.getAttackTarget() == shooter) mob.setAttackTarget(null);
            shooter = null;
        }
    }

    private ColossoteusGoals() {}
}
