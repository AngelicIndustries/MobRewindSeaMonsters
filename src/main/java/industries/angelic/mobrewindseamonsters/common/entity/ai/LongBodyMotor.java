package industries.angelic.mobrewindseamonsters.common.entity.ai;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

import industries.angelic.behavioral.core.motion.Angles;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;

/** A route can fit the combat box without leaving room to swing the fish around. */
public final class LongBodyMotor implements Motor {

    // Give the normal turn guard time to try turning the other way first.
    private static final int STALL_TICKS = 12;
    private static final int MAX_BACKUP_TICKS = 50;
    // Limit how far the jaws swing so the fish can still swim forward during a turn.
    private static final double MAX_ARC = .22;
    private static final double MAX_SPEED = .30;
    private final EntityOceanFish fish;
    private final double pivot;
    private final OceanFishMotor swim;
    private int stalled, backing;
    private double lastX, lastZ;
    private float lastYaw;
    private boolean turning;
    private float idlePitch = Float.NaN;
    private int idleBackups;

    public LongBodyMotor(EntityOceanFish fish, double pivot) {
        this.pivot = pivot;
        this.fish = fish;
        swim = new OceanFishMotor(fish);
    }

    @Override
    public void commit(Move move) {
        if (!swim.prepare(move)) {
            reset();
            if (fish.isInWater() && fish.rotationPitch != 0) levelOut();
            else clearIdle();
            return;
        }

        clearIdle();
        // ClearanceMotor applies its turn guard after commit. Compare the resulting heading and
        // displacement on the next tick, so a normal turn in place or a slide won't trigger a retreat.
        double dx = fish.posX - lastX, dz = fish.posZ - lastZ;
        boolean pinned = turning && Math.abs(Angles.difference(lastYaw, fish.rotationYaw)) < .1
            && dx * dx + dz * dz < .02 * .02;
        stalled = pinned ? stalled + 1 : 0;
        if (stalled >= STALL_TICKS) {
            backing = MAX_BACKUP_TICKS;
            stalled = 0;
        }
        lastX = fish.posX;
        lastZ = fish.posZ;
        lastYaw = fish.rotationYaw;
        dx = move.x() - fish.posX;
        dz = move.z() - fish.posZ;
        double dy = move.y() - fish.posY;
        double distance = Math.hypot(dx, dz);
        if (distance < .5 || Math.abs(Angles.difference(lastYaw, Angles.yawToward(dx, dz))) <= 15) backing = 0;

        // Steer yaw from the pivot so passing a close waypoint with the jaws doesn't reverse the turn.
        double reach = pivot * Math.cos(Math.toRadians(fish.rotationPitch));
        double x = dx - reach * Math.sin(Math.toRadians(lastYaw));
        double z = dz + reach * Math.cos(Math.toRadians(lastYaw));
        double fromCenter = Math.hypot(x, z);
        float yaw = fromCenter < .001 ? lastYaw : Angles.yawToward(x, z);

        // Pitching around the pivot also moves the jaws vertically. Aim from the
        // pivot through the requested depth, looking one run beyond the jaws.
        // Aiming from the jaws alone reverses the correction on the next tick.
        double run = Math.max(pivot, distance);
        double rise = dy - pivot * Math.sin(Math.toRadians(fish.rotationPitch));
        float pitch = backing > 0 ? 0 : MathHelper.clamp_float(Angles.pitchToward(run + reach, rise, 0), -85, 85);
        double arc = turn(yaw, pitch);
        if (backing > 0) {
            // Push toward the next water node at the same depth until the nose clears the bank.
            backing--;
            turning = false;
            double push = .02 * fish.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getBaseValue();
            fish.motionX += dx / distance * push;
            fish.motionZ += dz / distance * push;
        } else {
            turning = Math.abs(Angles.difference(lastYaw, fish.rotationYaw)) > .1;
            // Once lined up, ease back for a waypoint between the pivot and the jaws.
            // Full forward thrust here sends the fish into a circle around the waypoint.
            boolean linedUp = Math.abs(Angles.difference(lastYaw, yaw)) <= 60;
            swim.propel(move, dy, linedUp ? MathHelper.clamp_double(fromCenter - reach, -1, 1) : 1);
        }
        // Brake within the last block, even when a chase asks for full thrust.
        limitSpeed(Math.min(MAX_SPEED - arc, MAX_SPEED * Math.hypot(distance, dy)));
    }

    // A short route can finish before a steep dive has unwound. If the guard rejected
    // the last pitch change, make a little room for the jaws to swing away from the bank.
    private void levelOut() {
        lastYaw = fish.rotationYaw;
        if (idlePitch == fish.rotationPitch && idleBackups < MAX_BACKUP_TICKS) {
            idleBackups++;
            double yaw = Math.toRadians(lastYaw);
            fish.motionX += .03 * Math.sin(yaw);
            fish.motionZ -= .03 * Math.cos(yaw);
        }
        idlePitch = fish.rotationPitch;
        limitSpeed(MAX_SPEED - turn(lastYaw, 0));
    }

    private void clearIdle() {
        idlePitch = Float.NaN;
        idleBackups = 0;
    }

    private double turn(float targetYaw, float targetPitch) {
        float pitch = fish.rotationPitch;
        double yawStep = Angles.approach(lastYaw, targetYaw, 10) - lastYaw;
        double pitchStep = Angles.approach(pitch, targetPitch, 5) - pitch;
        double arc = pivot * Math.toRadians(Math.hypot(yawStep, pitchStep));
        double portion = arc <= MAX_ARC ? 1 : MAX_ARC / arc;
        fish.rotationYaw = fish.rotationYawHead = fish.renderYawOffset = lastYaw + (float) (portion * yawStep);
        fish.rotationPitch = pitch + (float) (portion * pitchStep);
        return Math.min(arc, MAX_ARC);
    }

    // ClearanceMotor moves the bite box through the arc before ordinary travel.
    private void limitSpeed(double remaining) {
        double speed = Math
            .sqrt(fish.motionX * fish.motionX + fish.motionY * fish.motionY + fish.motionZ * fish.motionZ);
        if (speed > remaining) {
            fish.motionX *= remaining / speed;
            fish.motionY *= remaining / speed;
            fish.motionZ *= remaining / speed;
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
