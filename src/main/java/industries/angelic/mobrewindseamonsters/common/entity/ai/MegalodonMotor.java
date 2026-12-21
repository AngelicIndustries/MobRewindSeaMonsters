package industries.angelic.mobrewindseamonsters.common.entity.ai;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

import industries.angelic.behavioral.core.motion.Angles;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;

/** A route can fit the combat box without leaving room to swing the shark around. */
public final class MegalodonMotor implements Motor {

    // Give the normal turn guard time to try turning the other way first.
    private static final int STALL_TICKS = 12;
    private static final int MAX_BACKUP_TICKS = 50;
    // Limit how far the jaws swing so the shark can still swim forward during a turn.
    private static final double MAX_ARC = .22;
    private static final double MAX_SPEED = .30;
    private final EntityMegalodon shark;
    private final OceanFishMotor swim;
    private int stalled, backing;
    private double lastX, lastZ;
    private float lastYaw;
    private boolean turning;
    private float idlePitch = Float.NaN;
    private int idleBackups;

    public MegalodonMotor(EntityMegalodon shark) {
        this.shark = shark;
        swim = new OceanFishMotor(shark);
    }

    @Override
    public void commit(Move move) {
        if (!swim.prepare(move)) {
            reset();
            if (shark.isInWater() && shark.rotationPitch != 0) levelOut();
            else clearIdle();
            return;
        }

        clearIdle();
        // ClearanceMotor applies its turn guard after commit. Compare the resulting heading and
        // displacement on the next tick, so a normal turn in place or a slide won't trigger a retreat.
        double dx = shark.posX - lastX, dz = shark.posZ - lastZ;
        boolean pinned = turning && Math.abs(Angles.difference(lastYaw, shark.rotationYaw)) < .1
            && dx * dx + dz * dz < .02 * .02;
        stalled = pinned ? stalled + 1 : 0;
        if (stalled >= STALL_TICKS) {
            backing = MAX_BACKUP_TICKS;
            stalled = 0;
        }
        lastX = shark.posX;
        lastZ = shark.posZ;
        lastYaw = shark.rotationYaw;
        dx = move.x() - shark.posX;
        dz = move.z() - shark.posZ;
        double dy = move.y() - shark.posY;
        double distance = Math.hypot(dx, dz);
        if (distance < .5 || Math.abs(Angles.difference(lastYaw, Angles.yawToward(dx, dz))) <= 15) backing = 0;

        // Steer yaw from the pivot so passing a close waypoint with the jaws doesn't reverse the turn.
        double reach = EntityMegalodon.PIVOT * Math.cos(Math.toRadians(shark.rotationPitch));
        double x = dx - reach * Math.sin(Math.toRadians(lastYaw));
        double z = dz + reach * Math.cos(Math.toRadians(lastYaw));
        double fromCenter = Math.hypot(x, z);
        float yaw = fromCenter < .001 ? lastYaw : Angles.yawToward(x, z);

        // Measure depth from the jaws. Looking down from the pivot at a nearby level
        // waypoint sustains the dive even after the jaws reach the right depth.
        double run = Math.max(EntityMegalodon.PIVOT, distance);
        float pitch = backing > 0 ? 0 : MathHelper.clamp_float(Angles.pitchToward(run, dy, 0), -85, 85);
        double arc = turn(yaw, pitch);
        if (backing > 0) {
            // Push toward the next water node at the same depth until the nose clears the bank.
            backing--;
            turning = false;
            double push = .02 * shark.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getBaseValue();
            shark.motionX += dx / distance * push;
            shark.motionZ += dz / distance * push;
        } else {
            turning = Math.abs(Angles.difference(lastYaw, shark.rotationYaw)) > .1;
            // Once lined up, ease back for a waypoint between the pivot and the jaws.
            // Full forward thrust here sends the shark into a circle around the waypoint.
            boolean linedUp = Math.abs(Angles.difference(lastYaw, yaw)) <= 60;
            swim.propel(move, dy, linedUp ? MathHelper.clamp_double(fromCenter - reach, -1, 1) : 1);
        }
        limitSpeed(MAX_SPEED - arc);
    }

    // A short route can finish before a steep dive has unwound. If the guard rejected
    // the last pitch change, make a little room for the jaws to swing away from the bank.
    private void levelOut() {
        lastYaw = shark.rotationYaw;
        if (idlePitch == shark.rotationPitch && idleBackups < MAX_BACKUP_TICKS) {
            idleBackups++;
            double yaw = Math.toRadians(lastYaw);
            shark.motionX += .03 * Math.sin(yaw);
            shark.motionZ -= .03 * Math.cos(yaw);
        }
        idlePitch = shark.rotationPitch;
        limitSpeed(MAX_SPEED - turn(lastYaw, 0));
    }

    private void clearIdle() {
        idlePitch = Float.NaN;
        idleBackups = 0;
    }

    private double turn(float targetYaw, float targetPitch) {
        float pitch = shark.rotationPitch;
        double yawStep = Angles.approach(lastYaw, targetYaw, 10) - lastYaw;
        double pitchStep = Angles.approach(pitch, targetPitch, 5) - pitch;
        double arc = EntityMegalodon.PIVOT * Math.toRadians(Math.hypot(yawStep, pitchStep));
        double portion = arc <= MAX_ARC ? 1 : MAX_ARC / arc;
        shark.rotationYaw = shark.rotationYawHead = shark.renderYawOffset = lastYaw + (float) (portion * yawStep);
        shark.rotationPitch = pitch + (float) (portion * pitchStep);
        return Math.min(arc, MAX_ARC);
    }

    // ClearanceMotor moves the bite box through the arc before ordinary travel.
    private void limitSpeed(double remaining) {
        double speed = Math
            .sqrt(shark.motionX * shark.motionX + shark.motionY * shark.motionY + shark.motionZ * shark.motionZ);
        if (speed > remaining) {
            shark.motionX *= remaining / speed;
            shark.motionY *= remaining / speed;
            shark.motionZ *= remaining / speed;
        }
    }

    private void reset() {
        stalled = backing = 0;
        turning = false;
    }

    @Override
    public void rest() {
        reset();
        clearIdle();
        swim.rest();
    }
}
