package industries.angelic.mobrewindseamonsters.common.entity.ai;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.mobrewindseamonsters.common.entity.ColossoteusRig;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusPart;

/**
 * The Colossoteus' motor, the one writer of its orientation and swim intent: it turns toward where it goes at a fixed
 * slow rate, thrusts along its body axis once on course, and holds a depth that keeps the whole animal under water
 * unless its goals ask it up to bite ({@link Depth#ENGAGE}) or to breach ({@link Depth#BREACH}). The body's travel
 * turns its thrust into motion.
 */
public final class ColossoteusMotor implements Motor {

    /** How deep the root sits below the surface in each mode. DEEP keeps the entire body hidden. */
    public enum Depth {
        DEEP,
        ENGAGE,
        BREACH
    }

    /** Its head and jaw, one bit each, as {@link EntityColossoteus#partsInBlocks}. */
    private static final int FRONT = 1 | 1 << 1;

    private final EntityColossoteus mob;
    private int stuckTicks;
    /** Turning the long way round, -1 or 1, as the short way swings its tail into something; 0 the short way. */
    private int longWay;
    /** Ticks it goes on backing up to make room, boxed in where it can turn neither way onto its course. */
    private int asternTicks;
    /** The way back from the turn it was held up making, -1 or 1, to where it can back up; 0 none. */
    private int unwind;
    private double lastX, lastY, lastZ;
    /**
     * Where it was swimming to when its nose met something, and the ticks it still holds off it: it doesn't swim at
     * it again, which would rock it back and forth against the bank, but holds still for its goals to send it
     * elsewhere.
     */
    private double blockedX, blockedZ;
    private int blockedTicks;
    /**
     * Which way it last turned, -1 or 1, and when: it turns back the other way no sooner than {@link #REVERSAL} ticks
     * after, so its heading never twitches back and forth.
     */
    private int lastTurn, lastTurnTick;
    private static final int REVERSAL = 10;
    /** The height it came to rest at, which it rises and falls about, or NaN on its way. */
    private double restY = Double.NaN;
    /** The height it makes for this tick: its move's, or as high as it lies where it goes if that is higher. */
    private double targetY = Double.NaN;

    public ColossoteusMotor(EntityColossoteus mob) {
        this.mob = mob;
    }

    @Override
    public void commit(Move move) {
        rest();
        if (mob.isNoAI()) return;
        double surface = surface(mob, mob.posX, mob.posZ);
        mob.waterCeiling = ceiling(mob, surface);
        // Closing its jaws on prey in the water it rises as high as puts its gape on them, its head out for prey
        // afloat, but no higher than it breaches.
        if (!Double.isNaN(mob.strikeY)) {
            double top = Double.isFinite(surface) ? surface - ColossoteusCombatRules.BREACH_DEPTH : mob.strikeY;
            mob.waterCeiling = Math.max(mob.waterCeiling, Math.min(mob.strikeY, top));
            mob.strikeY = Double.NaN;
        }
        mob.waterFloor = floor();
        // Where the bed is shallower than its depth it lies on it; and on its way into shallower water, as up the step
        // into a river, it rises as high as it will lie there rather than nosing into the step at its depth.
        if (mob.waterFloor > mob.waterCeiling) mob.waterCeiling = mob.waterFloor;
        targetY = move == null ? Double.NaN : move.y();
        if (move != null && move.isTowardPoint() && mob.swimDepth() != Depth.BREACH) {
            double there = heldY(mob, move.x(), move.y(), move.z());
            // A point of its path is one its planner found it fits at: up the face of a step in the bed its path rises
            // above its depth, and it follows.
            if (move.isPlanned()) there = Math.max(there, move.y());
            if (there > mob.waterCeiling) {
                mob.waterCeiling = there;
                targetY = Math.max(targetY, there);
            }
        }
        double moved = Math.abs(mob.posX - lastX) + Math.abs(mob.posY - lastY) + Math.abs(mob.posZ - lastZ);
        lastX = mob.posX;
        lastY = mob.posY;
        lastZ = mob.posZ;

        if (move != null && move.isLaunch()) {
            mob.motionX = move.launchX();
            mob.motionY = move.launchY();
            mob.motionZ = move.launchZ();
            return;
        }
        float base = (float) mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getAttributeValue();
        // Its head in blocks, as after a breach at a bank or its jaws opening by a wall: it backs off half a second,
        // whatever its goals want, as nothing it does turns its head out, and far enough that its jaws' swing stays
        // clear. Boxed in where it can turn neither way onto its course, it backs off a second to make room. Its tail
        // swaying into a wall is left be: that is its swim, not where it goes.
        // Its nose against something matters only when it swims on: held still, facing prey from by a bank, it stays.
        boolean astern = move != null && move.isTowardPoint()
            && move.hasFacing()
            && move.speed() > 0f
            && !move.isArriving();
        boolean ahead = move != null && move.isTowardPoint() && move.speed() > 0f && !astern;
        if (blockedTicks > 0
            && (--blockedTicks == 0 || ahead && Math.abs(move.x() - blockedX) + Math.abs(move.z() - blockedZ) > 2))
            blockedTicks = 0;
        if (mob.swimDepth() != Depth.BREACH) {
            boolean headIn = (mob.partsInBlocks(mob.rotationYaw) & FRONT) != 0;
            // Only its fins in the way, not yet folded, as setting off into a river's mouth from beside it: it folds
            // them and waits the moment that takes, rather than backing off from a way it fits.
            if (!headIn && asternTicks == 0 && ahead && mob.foldsToPass()) {
                pitch(0, 2);
                stuckTicks = 0;
                bob(base);
                submerge();
                return;
            }
            boolean nose = !headIn && ahead && mob.noseBlocked();
            // Its nose at a step in the bed its way goes up, as into a river from the lake's depth: it rises where it
            // is to the height its way has there, for three seconds at most, rather than backing off from the step.
            double rise = Math.max(mob.waterFloor, Math.min(targetY, mob.waterCeiling)) - mob.posY;
            if (nose && asternTicks == 0 && rise > .25 && risen < 60) {
                risen++;
                pitch(0, 2);
                stuckTicks = 0;
                mob.setAIMoveSpeed(base);
                mob.setMoveForward(0);
                mob.swimVertical = (float) Math.min(base, rise);
                mob.swimThrust = Math.max(mob.swimThrust, .15F);
                return;
            }
            if (!nose) risen = 0;
            // At a river mouth the nose may point into one bank while the next node lies up the channel.
            // Try the small turn onto the route before backing out and blocking the route for five seconds.
            if (nose && asternTicks == 0 && move.isPlanned()) {
                float yaw = move.yawFrom(mob.posX, mob.posZ);
                float off = Math.abs(MathHelper.wrapAngleTo180_float(yaw - mob.rotationYaw));
                if (off > ColossoteusCombatRules.YAW_SPEED && off < 90) {
                    float before = mob.rotationYaw;
                    turn(yaw, true);
                    if (before != mob.rotationYaw) {
                        pitch(0, 2);
                        stuckTicks = 0;
                        submerge();
                        keepDepth(base);
                        return;
                    }
                }
            }
            if (headIn || nose) {
                if (asternTicks == 0 && mob.diagnostics.enabled()) mob.traceCombat(
                    "NOSE_BLOCKED",
                    "in=" + mob.partsInBlocks(mob.rotationYaw) + " ahead=" + mob.partsBlockedAhead());
                if (asternTicks == 0) unwind = 0;
                asternTicks = Math.max(asternTicks, 10);
                if (ahead) {
                    blockedX = move.x();
                    blockedZ = move.z();
                    blockedTicks = 100;
                }
            }
            if (asternTicks > 0) {
                asternTicks--;
                if (backOff(base)) {
                    stuckTicks = 0;
                    return;
                }
                asternTicks = 0;
            }
        } else asternTicks = 0;
        if (astern) {
            // Backing along its path, as where a bend is too tight to turn in: it keeps facing the way the path does
            // and backs toward the point, level and slowly.
            stuckTicks = 0;
            turn(move.facingYaw());
            double dy = Math.max(mob.waterFloor, Math.min(targetY, mob.waterCeiling)) - mob.posY;
            mob.swimVertical = (float) Math.max(-base, Math.min(base, dy));
            astern(base);
            return;
        }
        boolean moving = move != null && move.isTowardPoint() && move.speed() > 0f && !move.isArriving();
        boolean facing = move != null && !move.isTowardPoint();
        if (!moving && !facing || moving && blockedTicks > 0) {
            pitch(0, 2);
            stuckTicks = 0;
            bob(base);
            submerge();
            return;
        }
        restY = Double.NaN;

        if (facing) {
            stuckTicks = 0;
            // Too near a bank to turn either way to face what it faces, it stays as it is rather than backing and
            // filling: its goals find it a spot with room. A heading its path starts on it has to take, though: it
            // turns the long way round to it, and boxed in, backs off a second to make room, as on its way.
            if (!turn(move.yawFrom(mob.posX, mob.posZ), !move.isPlanned()) && move.isPlanned()) {
                asternTicks = 20;
                if (backOff(base)) return;
                asternTicks = 0;
            }
            // It may rear up steeply, a fish poised nose-out of the water, but only once deep enough.
            float pitch = Math.max(-70, Math.min(25, move.pitchFrom(mob.posX, mob.posY, mob.posZ)));
            pitch(submergedPitch(pitch, surface - mob.posY), 2);
            submerge();
            keepDepth(base);
            if (move.isInputs() && move.forwardInput() < 0
                && Math.abs(MathHelper.wrapAngleTo180_float(move.facingYaw() - mob.rotationYaw)) < 20
                && !mob.wayBlocked(-1)) astern(base);
            return;
        }

        double dx = move.x() - mob.posX, dz = move.z() - mob.posZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double dy = Math.max(mob.waterFloor, Math.min(targetY, mob.waterCeiling)) - mob.posY;
        if (horizontal < .6 && Math.abs(dy) < .6) {
            submerge();
            return;
        }

        // A point all but straight above or below it it rises or sinks to as it faces: the way across to it swings
        // from tick to tick, and turning to it would twitch its heading back and forth.
        float desiredYaw = horizontal < 1.5 ? mob.rotationYaw : (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
        boolean breach = mob.swimDepth() == Depth.BREACH;
        boolean turned = turn(desiredYaw);
        // Boxed in so it can turn neither way onto its course: it backs off, as above, then tries again; where it can't
        // back up even turned back, it swims on ahead.
        if (!turned && !breach) {
            asternTicks = 20;
            if (backOff(base)) {
                stuckTicks = 0;
                return;
            }
            asternTicks = 0;
        }
        float alignment = turnThrust(MathHelper.wrapAngleTo180_float(desiredYaw - mob.rotationYaw));
        // A breach erupts at full power whatever its heading: the leap must not wait to be on course.
        mob.swimThrust = breach ? 1 : turned ? arrivalThrust(horizontal, dy) * alignment : .35F;
        // A slow turn commands no thrust on purpose; only a collision while trying to move is a stall.
        stuckTicks = breach ? 0
            : nextStuckTicks(stuckTicks, mob.isCollidedHorizontally || mob.isCollidedVertically, mob.swimThrust, moved);
        if (stuckTicks > 20) {
            mob.waterCeiling = Double.isFinite(surface) ? Math.max(mob.waterCeiling, surface - mob.height - .5)
                : mob.posY + 8;
            pitch(-20, 3);
            mob.swimThrust = 1;
            mob.setAIMoveSpeed(base);
            mob.setMoveForward(base * .3F);
            mob.swimVertical = base;
            return;
        }

        if (breach) {
            // Lunging, it keeps low, nose a little up toward its prey as its goal aims it, as far as keeps its parts
            // out of the bank, as its box is off.
            Float aim = mob.aimPitch();
            pitch(aim != null ? aim : -8, 6);
        } else {
            Float aim = mob.aimPitch();
            float pitch = aim != null ? aim : ColossoteusCombatRules.bodyPitch(dy, horizontal, false);
            pitch(submergedPitch(pitch, surface - mob.posY), 2);
        }
        // An overhead or underfoot point still needs thrust, but no forward drive once there is no way left across.
        double length = Math.max(1, Math.sqrt(horizontal * horizontal + dy * dy));
        double speed = move.speed();
        mob.setAIMoveSpeed(base);
        mob.setMoveForward((float) (Math.cos(Math.toRadians(mob.rotationPitch)) * speed * base * horizontal / length));
        mob.swimVertical = (float) (speed * base * dy / length);
        submerge();
    }

    /** Ticks it has risen in place at a step in the bed, nose against it. */
    private int risen;

    /**
     * At rest it rises and falls 0.3 blocks about where it came to rest, over 8 seconds, as a big fish holding its
     * place
     * does, so it looks alive; its depth still holds it under its ceiling.
     */
    private void bob(float base) {
        if (Double.isNaN(restY)) restY = mob.posY;
        double wanted = restY + .3 * Math.sin(mob.ticksExisted * Math.PI * 2 / 160);
        mob.setAIMoveSpeed(base);
        mob.setMoveForward(0);
        mob.swimVertical = (float) MathHelper.clamp_double((wanted - mob.posY) * 4, -1, 1);
        mob.swimThrust = Math.max(mob.swimThrust, .15F);
    }

    /** Tilts toward a pitch, unless the step swings a part of it into blocks that isn't already. */
    private void pitch(float target, float step) {
        float next = approachAngle(mob.rotationPitch, target, step);
        if (next == mob.rotationPitch) return;
        BodyClearance<EntityColossoteus> clearance = EntityColossoteus.BEHAVIOR.clearance();
        BodyPose pose = clearance.pose(mob);
        if (clearance.fits(mob, clearance.turned(mob, pose, mob.rotationYaw, next), clearance.measure(mob, pose)))
            mob.rotationPitch = next;
    }

    /**
     * Turns toward a heading, as far as its tail stays out of blocks: no step that puts a part in blocks that isn't
     * already, a half step if the whole one does, the long way round if neither does. Returns false when it can't
     * turn at all.
     */
    private boolean turn(float yaw) {
        return turn(yaw, false);
    }

    /**
     * Turns a step toward a heading. Holding still to face something, a small turn its body can't make it doesn't
     * make: round the long way for that would sway it back and forth by the bank.
     *
     * @return false if boxed in, so it can turn neither way onto its course
     */
    private boolean turn(float yaw, boolean holding) {
        float speed = ColossoteusCombatRules.YAW_SPEED, delta = MathHelper.wrapAngleTo180_float(yaw - mob.rotationYaw);
        if (Math.abs(delta) <= speed) longWay = 0;
        float next = longWay != 0 ? mob.rotationYaw + longWay * speed : approachAngle(mob.rotationYaw, yaw, speed);
        if (next != mob.rotationYaw) {
            BodyClearance<EntityColossoteus> clearance = EntityColossoteus.BEHAVIOR.clearance();
            BodyPose pose = clearance.pose(mob);
            BodyClearance.Fit now = clearance.measure(mob, pose);
            if (!clearance.fits(mob, clearance.turned(mob, pose, next, mob.rotationPitch), now)) {
                float half = longWay != 0 ? mob.rotationYaw + longWay * speed / 2
                    : approachAngle(mob.rotationYaw, yaw, speed / 2);
                if (clearance.fits(mob, clearance.turned(mob, pose, half, mob.rotationPitch), now)) next = half;
                else {
                    // The short way swings its tail into a wall: it goes round the other way, and keeps to it until
                    // on course, as its tail swinging clear would otherwise send it back the short way.
                    float other = mob.rotationYaw - Math.signum(delta) * speed;
                    if (holding && Math.abs(delta) < 90) return true;
                    if (longWay != 0 || delta == 0
                        || !clearance.fits(mob, clearance.turned(mob, pose, other, mob.rotationPitch), now)) {
                        unwind = (int) -Math.signum(MathHelper.wrapAngleTo180_float(next - mob.rotationYaw));
                        longWay = 0;
                        mob.squeezeFor(clearance.turned(mob, pose, next, mob.rotationPitch));
                        return false;
                    }
                    longWay = delta > 0 ? -1 : 1;
                    next = other;
                }
            }
        }
        // Held from turning back the other way so soon, it waits, as on its way: it isn't boxed in.
        turnTo(next);
        return true;
    }

    /** Takes a heading, unless that turns it back the other way too soon after its last turn. */
    private boolean turnTo(float next) {
        int way = (int) Math.signum(MathHelper.wrapAngleTo180_float(next - mob.rotationYaw));
        if (way != 0 && way == -lastTurn && mob.ticksExisted - lastTurnTick < REVERSAL) return false;
        if (way != 0) {
            lastTurn = way;
            lastTurnTick = mob.ticksExisted;
        }
        mob.rotationYaw = next;
        mob.renderYawOffset = mob.rotationYawHead = mob.rotationYaw;
        return true;
    }

    /**
     * Backs up; where it can't as it lies, as when its beat would sweep into the wall beside it, it first turns back
     * the
     * way it came, a step a tick, to where it can.
     */
    private boolean backOff(float base) {
        if (!mob.wayBlocked(-1)) {
            astern(base);
            return true;
        }
        if (unwind == 0) return false;
        float next = mob.rotationYaw + unwind * ColossoteusCombatRules.YAW_SPEED;
        BodyClearance<EntityColossoteus> clearance = EntityColossoteus.BEHAVIOR.clearance();
        BodyPose pose = clearance.pose(mob);
        if (!clearance.fits(mob, clearance.turned(mob, pose, next, mob.rotationPitch), clearance.measure(mob, pose)))
            return false;
        turnTo(next);
        pitch(0, 2);
        mob.swimThrust = 0;
        submerge();
        return true;
    }

    /** Backs straight up its own wake, level and slowly. */
    private void astern(float base) {
        pitch(0, 2);
        mob.swimThrust = ColossoteusCombatRules.REVERSE_THRUST;
        mob.setAIMoveSpeed(base);
        mob.setMoveForward(-base);
        submerge();
    }

    @Override
    public void rest() {
        mob.swimVertical = mob.swimThrust = 0;
        mob.setMoveForward(0);
        mob.setAIMoveSpeed(0);
        mob.moveStrafing = 0;
    }

    /**
     * Held facing something, it keeps to its depth, as deep as its ceiling, rather than settling ever deeper: neutral
     * as
     * it swims, it sinks a little each tick it doesn't.
     */
    private void keepDepth(float base) {
        double below = mob.waterCeiling - .5 - mob.posY;
        if (!Double.isFinite(below) || below <= .5) return;
        // Straight up only: its thrust drives whatever forward input it last had too.
        mob.setAIMoveSpeed(base);
        mob.setMoveForward(0);
        mob.swimVertical = (float) Math.min(base, below);
        mob.swimThrust = Math.max(mob.swimThrust, .15F);
    }

    /** Sinks gently back under its ceiling. */
    private void submerge() {
        double excess = mob.posY - mob.waterCeiling;
        if (excess <= 0) return;
        mob.swimVertical = Math.min(mob.swimVertical, (float) -Math.min(7, excess * 3.5));
        mob.swimThrust = Math.max(mob.swimThrust, (float) Math.min(.6, excess / 2));
    }

    /** Keeps the whole visible body under water, coming up only to engage or breach. */
    private static double ceiling(EntityColossoteus mob, double surface) {
        if (!Double.isFinite(surface)) return Double.POSITIVE_INFINITY;
        if (mob.swimDepth() == Depth.BREACH) return surface - ColossoteusCombatRules.BREACH_DEPTH;
        if (mob.swimDepth() == Depth.ENGAGE) return surface - ColossoteusCombatRules.ENGAGE_DEPTH;
        double top = 0;
        for (EntityColossoteusPart part : mob.getBodyParts())
            if (part.canBeCollidedWith()) top = Math.max(top, part.boundingBox.maxY - mob.posY);
        return surface - Math.max(ColossoteusCombatRules.DEEP_DEPTH, top + ColossoteusCombatRules.SUBMERGE_MARGIN);
    }

    /**
     * The height it holds at a point it heads for: no higher than its depth lets it swim there, and clear of the bed.
     * A path to anywhere higher is one it never finishes, as it is never sent above its ceiling.
     */
    public static double heldY(EntityColossoteus mob, double x, double y, double z) {
        double surface = surface(mob, x, z);
        if (!Double.isFinite(surface)) return y;
        double held = Math.min(y, ceiling(mob, surface));
        // Where it is shallower, on the bed: on the highest of it under its box, its corners and middle, as its box
        // rests there on a sloping bed.
        double half = mob.width / 2 - .01;
        int lowest = Math.max(1, MathHelper.floor_double(held) - 1);
        for (double[] c : new double[][] { { 0, 0 }, { -half, -half }, { half, -half }, { -half, half },
            { half, half } }) {
            int bx = MathHelper.floor_double(x + c[0]), bz = MathHelper.floor_double(z + c[1]);
            // The bed is what has no water under it: a raft or a bridge over the water is a roof, not somewhere to
            // lie, and it stays at its depth under one.
            int bed = Integer.MIN_VALUE;
            for (int by = lowest; by < surface; by++) {
                Material material = mob.worldObj.getBlock(bx, by, bz)
                    .getMaterial();
                if (material == Material.water) break;
                if (material.blocksMovement()) bed = by;
            }
            if (bed != Integer.MIN_VALUE) held = Math.max(held, bed + 1 + .1);
        }
        return held;
    }

    /** It is never sent into the seabed; collisions still stop it there. */
    private double floor() {
        int x = MathHelper.floor_double(mob.posX), z = MathHelper.floor_double(mob.posZ);
        int top = MathHelper.floor_double(mob.posY);
        if (!mob.worldObj.blockExists(x, top, z)) return Double.NEGATIVE_INFINITY;
        for (int y = top; y >= Math.max(1, top - 16); y--) if (mob.worldObj.getBlock(x, y, z)
            .getMaterial()
            .blocksMovement()) return y + 1 + .1;
        return Double.NEGATIVE_INFINITY;
    }

    /** The water surface over a column near the mob's height, or +infinity when it isn't under open water. */
    public static double surface(EntityColossoteus mob, double px, double pz) {
        int bx = MathHelper.floor_double(px), bz = MathHelper.floor_double(pz), y = MathHelper.floor_double(mob.posY);
        if (!mob.worldObj.blockExists(bx, y, bz)) return Double.POSITIVE_INFINITY;
        // Under the bed there, as at a shelf above its depth: up out of it first.
        for (int top = Math.min(254, y + 32); y < top; y++) {
            Material material = mob.worldObj.getBlock(bx, y, bz)
                .getMaterial();
            if (material == Material.air || material == Material.water) break;
        }
        int floor = Math.max(1, y - 16);
        while (y > floor && mob.worldObj.getBlock(bx, y, bz)
            .getMaterial() == Material.air) y--;
        if (mob.worldObj.getBlock(bx, y, bz)
            .getMaterial() != Material.water) return Double.POSITIVE_INFINITY;
        int limit = Math.min(254, y + 32);
        while (y < limit && mob.worldObj.getBlock(bx, y, bz)
            .getMaterial() == Material.water) y++;
        return y < limit ? y : Double.POSITIVE_INFINITY;
    }

    public static float approachAngle(float current, float target, float limit) {
        float delta = (target - current) % 360;
        if (delta >= 180) delta -= 360;
        if (delta < -180) delta += 360;
        return current + Math.max(-limit, Math.min(limit, delta));
    }

    /** Forward power falls off with heading error, so the animal turns onto course before charging. */
    public static float turnThrust(float yawError) {
        return Math.max(0, 1 - Math.abs(yawError) / 30);
    }

    public static float arrivalThrust(double horizontal, double vertical) {
        return (float) Math.min(1, Math.sqrt(horizontal * horizontal + vertical * vertical) / 4);
    }

    public static int nextStuckTicks(int previous, boolean colliding, float commandedThrust, double moved) {
        return colliding && commandedThrust > .05F && moved < .02 ? previous + 1 : 0;
    }

    /** Nose-down rotation lifts the trailing tail; only allow it once the body is deep enough. */
    public static float submergedPitch(float requested, double depth) {
        return Math.min(requested, (float) MathHelper.clamp_double((depth - 12 - ColossoteusRig.LIFT) * 2, 0, 25));
    }
}
