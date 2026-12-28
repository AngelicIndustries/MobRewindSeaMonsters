package industries.angelic.mobrewindseamonsters.common.entity.ai;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

import industries.angelic.behavioral.core.motion.Angles;
import industries.angelic.behavioral.core.motion.Move;
import industries.angelic.behavioral.entity.Motor;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;

/** Thalassophobia's move control and the three-axis input normalization of modern water travel. */
public final class OceanFishMotor implements Motor {

    private final EntityOceanFish fish;

    public OceanFishMotor(EntityOceanFish fish) {
        this.fish = fish;
    }

    boolean prepare(Move move) {
        rest();
        if (!fish.isInWater()) return false;
        fish.motionY += .005;
        // Coast for a few ticks after a knockback, so it shows.
        if (fish.reeling()) return false;
        return move != null && move.isTowardPoint() && !move.isArriving() && move.speed() > 0;
    }

    @Override
    public void commit(Move move) {
        if (!prepare(move)) return;
        double dx = move.x() - fish.posX, dz = move.z() - fish.posZ, dy = move.y() - fish.posY;
        double horizontal = Math.hypot(dx, dz);
        if (horizontal < 1e-6 && Math.abs(dy) < 1e-6) return;
        if (horizontal > 1e-6) fish.rotationYaw = Angles.approach(fish.rotationYaw, Angles.yawToward(dx, dz), 10);
        fish.renderYawOffset = fish.rotationYawHead = fish.rotationYaw;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        fish.rotationPitch = Angles.approach(fish.rotationPitch, MathHelper.clamp_float(pitch, -85, 85), 5);
        propel(move, dy, 1);
    }

    void propel(Move move, double dy, double forwardThrust) {
        double speed = fish.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getAttributeValue();
        double input = move.speed() * speed;
        double forward = Math.cos(Math.toRadians(fish.rotationPitch)) * input * forwardThrust;
        double up = dy * input;
        // In the original these species have swim speed equal to their base movement speed.
        // Even the shark's 30x panic request is a unit input once normalized.
        double push = .02 * fish.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getBaseValue() / Math.max(1, Math.hypot(forward, up));
        double yaw = Math.toRadians(fish.rotationYaw);
        fish.motionX -= Math.sin(yaw) * forward * push;
        fish.motionZ += Math.cos(yaw) * forward * push;
        fish.motionY += up * push;
    }

    @Override
    public void rest() {
        fish.setAIMoveSpeed(0);
        fish.moveForward = fish.moveStrafing = 0;
        fish.setJumping(false);
    }
}
