package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;

public final class EntityOarfish extends EntityOceanFish {

    public static final Behavior<EntityOarfish> BEHAVIOR = EntityOceanFish.<EntityOarfish>swimmer(1, 1.2)
        .body(EntityOarfish::parts, BodyClearance.Guard.MOVES, BodyClearance.Guard.TURNS)
        .build();

    // At 2x scale the root pitches about (0, 3.5, -15) in eighths of a block. The tail fans out
    // behind that pivot. Guard the sweep in short sections without enlarging the combat hitbox.
    private static void parts(EntityOarfish fish, BodyPose pose, BodyShape.Parts out) {
        double yaw = Math.toRadians(pose.yaw), pitch = Math.toRadians(pose.pitch);
        double dx = -Math.sin(yaw), dz = Math.cos(yaw);
        double cos = Math.cos(pitch), sin = Math.sin(pitch);
        for (int i = -7; i <= 3; i++) {
            double offset = i - 1.875;
            double reach = 1.875 + offset * cos;
            double x = dx * reach, z = dz * reach, y = .4375 - offset * sin;
            double halfWidth = Math.max(.5, -.35 * i);
            double rx = .75 * Math.abs(dx) + halfWidth * Math.abs(dz);
            double rz = .75 * Math.abs(dz) + halfWidth * Math.abs(dx);
            out.add(x - rx, y - .45, z - rz, x + rx, y + .65, z + rz);
        }
        // When diving, the tall red crest projects farther forward than the jaw.
        if (sin > 0) {
            double reach = 1.875 + .75 * cos + 2.8 * sin;
            double x = dx * reach, z = dz * reach, y = .4375 + 2.8 * cos - .75 * sin;
            out.add(x - .5, y - .5, z - .5, x + .5, y + .5, z + .5);
        } else out.none();
    }

    public EntityOarfish(World world) {
        super(world, "oarfish", FishSounds.PUFFER_FISH, 2.6F, 1.2F, 2, 5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(50, 1, 16, .3);
    }

    @Override
    public void moveEntity(double dx, double dy, double dz) {
        if (dy != 0 && !worldObj.isRemote
            && isInWater()
            && BEHAVIOR.clearance()
                .wayBlocked(this, 0, dy, 0))
            dy = motionY = 0;
        super.moveEntity(dx, dy, dz);
    }

    // RandomSwimmingGoal chooses the best of ten positions. Prefer enough open water to
    // turn the tail around, but allow smaller spaces when none of the candidates are clear.
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        for (int d = 1; d <= 8; d++) {
            if (!open(x + d, y, z) || !open(x - d, y, z) || !open(x, y, z + d) || !open(x, y, z - d)) return d;
        }
        return 9;
    }

    private boolean open(int x, int y, int z) {
        return worldObj.blockExists(x, y, z) && worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void dropCatch() {
        dropSunfishCatch();
    }
}
