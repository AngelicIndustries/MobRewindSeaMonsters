package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.mobrewindseamonsters.common.entity.ai.LongBodyMotor;

/** Steer from the middle of the trunk, with the navigation box at the front. */
public abstract class EntityOceanGiant extends EntityOceanPredator implements IEntityMultiPart {

    private final GiantPart[] parts;

    private int clearLength = -1;

    protected EntityOceanGiant(World world, String id, String sounds, float width, float height, int armor, int xp,
        String... skins) {
        this(
            world,
            id,
            "alpha_reaverfish".equals(sounds) ? FishSounds.DOMAIN + ":entity.elder_guardian.hurt"
                : "thalassophobia:entity." + sounds + ".hurt",
            "alpha_reaverfish".equals(sounds) ? FishSounds.DOMAIN + ":entity.elder_guardian.death"
                : "thalassophobia:entity." + sounds + ".death",
            width,
            height,
            armor,
            xp,
            true,
            skins);
    }

    protected EntityOceanGiant(World world, String id, String hurt, String death, float width, float height, int armor,
        int xp, boolean attacks, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, attacks, skins);
        // RenderGlobal tests just the front box, even when the tail fills the screen.
        ignoreFrustumCheck = true;
        parts = GiantPart.create(this, id);
        positionParts();
    }

    @Override
    public Entity[] getParts() {
        return parts;
    }

    @Override
    public World func_82194_d() {
        return worldObj;
    }

    @Override
    public boolean attackEntityFromPart(EntityDragonPart part, DamageSource source, float amount) {
        return part.entityDragonObj == this && part.canBeCollidedWith() && attackEntityFrom(source, amount);
    }

    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        if (parts != null) positionParts();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        positionParts();
    }

    private void positionParts() {
        double yaw = Math.toRadians(rotationYaw), pitch = Math.toRadians(rotationPitch);
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        for (GiantPart part : parts) part.place(sy, cy, sp, cp);
    }

    // Short rigid bodies can use the hit sections themselves for clearance.
    final void sections(BodyPose pose, BodyShape.Parts out) {
        double yaw = Math.toRadians(pose.yaw), pitch = Math.toRadians(pose.pitch);
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        for (GiantPart part : parts) part.project(sy, cy, sp, cp, out);
    }

    protected static <E extends EntityOceanGiant> Behavior<E> longBody(Behavior.Builder<E> brain, double pivot,
        int length, double radius) {
        return brain.motor((fish, behavior) -> new LongBodyMotor(fish, pivot))
            .body(new Trunk(pivot, length, radius), BodyClearance.Guard.MOVES, BodyClearance.Guard.TURNS)
            .build();
    }

    private static final class Trunk implements BodyShape<EntityOceanGiant> {

        private final double center, radius;
        private final int length;

        Trunk(double center, int length, double radius) {
            this.center = center;
            this.length = length;
            this.radius = radius;
        }

        @Override
        public double pivot(EntityOceanGiant fish) {
            return center;
        }

        @Override
        public void parts(EntityOceanGiant fish, BodyPose pose, Parts out) {
            double yaw = Math.toRadians(pose.yaw), pitch = Math.toRadians(pose.pitch);
            double dx = Math.sin(yaw) * Math.cos(pitch), dz = -Math.cos(yaw) * Math.cos(pitch), dy = Math.sin(pitch);
            // Sample the solid trunk, tapering toward the flexible tail. Fins and tentacles can bend.
            for (int i = 1; i <= length; i++) {
                if (i > fish.clearLength && fish.clearLength >= 0) {
                    out.none();
                    continue;
                }
                double r = radius * Math.min(1, 1.5 - i / (double) length);
                double x = i * dx, z = i * dz, y = fish.height * .5 + i * dy;
                out.add(x - r, y - r, z - r, x + r, y + r, z + r);
            }
        }
    }

    // The original uses modern armor with zero toughness. Legacy armor 25 would make
    // Dunkleosteus completely immune to weapons.
    @Override
    protected float applyArmorCalculations(DamageSource source, float damage) {
        return modernArmor(source, damage);
    }

    // Only the long trunk guard needs to restore its length after an obstructed spawn.
    protected long blockedParts() {
        return 0;
    }

    protected abstract boolean blockedVertically(double dy);

    @Override
    public void moveEntity(double dx, double dy, double dz) {
        if (dy != 0 && !worldObj.isRemote && isInWater() && blockedVertically(dy)) dy = motionY = 0;
        super.moveEntity(dx, dy, dz);
    }

    @Override
    public void onLivingUpdate() {
        // An egg, reload or teleport can leave the tail through a wall. Guard the clear
        // section first. Restore the rest as it comes free so the wall cannot pin the fish.
        if (!worldObj.isRemote && (clearLength < 0 || clearLength < 64 && ticksExisted % 5 == 0)) {
            clearLength = 64;
            clearLength = Long.numberOfTrailingZeros(blockedParts());
        }
        super.onLivingUpdate();
    }

    @Override
    protected int surfaceOffset() {
        return 3;
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 16;
    }

    @Override
    public int getTalkInterval() {
        return 80;
    }
}
