package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.mobrewindseamonsters.common.entity.ai.LongBodyMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityMegalodon extends EntityOceanPredator implements IMob {

    // At 3x scale the resting model spans -1.10 to +11.46 blocks from the bite box.
    public static final double PIVOT = 5.18;
    private static final String SOUND = "thalassophobia:entity.megalodon.";
    public static final Behavior<EntityMegalodon> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityMegalodon>targets(false, 5)
            .add(
                3,
                "ichthyosaurusTamed",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false))
            .add(
                4,
                "ichthyosaurus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
            .add(6, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
            .add(7, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(8, "xiphactinus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
            .add(9, "reaverfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityReaverfish.class, false))
            .add(10, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
            .add(11, "orthoceras", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOrthoceras.class, false))
            .add(
                12,
                "basilosaurus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBasilosaurus.class, false))
            .add(13, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(15, "whale", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityWhale.class, false))
            .add(16, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
            .add(17, "largeCatfish", p -> RewindPrey.LARGE_CATFISH.goal(p, WATER))
            .add(18, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false))
            .add(19, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false)),
        EntityOceanPredator.<EntityMegalodon>attacks(10)
            .add(20, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
            .add(21, "boat", EntityOceanPredator::followBoat))
                .motor((shark, behavior) -> new LongBodyMotor(shark, PIVOT))
                .body(new SharkShape(), BodyClearance.Guard.MOVES, BodyClearance.Guard.TURNS)
                .build();

    private static final class SharkShape implements BodyShape<EntityMegalodon> {

        @Override
        public double pivot(EntityMegalodon shark) {
            return PIVOT;
        }

        @Override
        public void parts(EntityMegalodon fish, BodyPose pose, Parts out) {
            double yaw = Math.toRadians(pose.yaw), pitch = Math.toRadians(pose.pitch);
            double dx = Math.sin(yaw), dz = -Math.cos(yaw), sin = Math.sin(pitch), cos = Math.cos(pitch);
            for (int i = 1; i <= 11; i++) {
                double offset = i - 11. / 16;
                double reach = 11. / 16 + offset * cos;
                double x = dx * reach, z = dz * reach, y = 18.5 / 16 + offset * sin;
                double halfWidth = i <= 4 ? 2.5 : 1.25;
                double rx = .85 * Math.abs(dx) + halfWidth * Math.abs(dz),
                    rz = .85 * Math.abs(dz) + halfWidth * Math.abs(dx);
                out.add(x - rx, y - .95, z - rz, x + rx, y + 1.2, z + rz);
            }
        }

    }

    public EntityMegalodon(World world) {
        super(world, "megalodon", SOUND + "hurt", SOUND + "death", 3, 2.5F, 10, 20);
        ignoreFrustumCheck = true;
    }

    @Override
    protected int surfaceOffset() {
        return 3;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(150, 3, 40, 1, 14);
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 6.25;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return false;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 8);
        playSound(SOUND + "attack", 1, 1);
    }

    @Override
    protected String getLivingSound() {
        return SOUND + "ambient";
    }

    @Override
    public int getTalkInterval() {
        return 80;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public void moveEntity(double dx, double dy, double dz) {
        // The shared movement guard handles horizontal steps. A diving shark also needs to
        // keep its long tail above the bank until the turn has cleared it.
        if (dy < 0 && !worldObj.isRemote
            && isInWater()
            && BEHAVIOR.clearance()
                .wayBlocked(this, 0, dy, 0)) {
            dy = motionY = 0;
        }
        super.moveEntity(dx, dy, dz);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .8F) dropItem(Item.getItemFromBlock(SeaMonstersItems.MEGALODON_JAW), 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 9);
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .7F) {
            dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 2);
            dropItem(SeaMonstersItems.FISH_SCALE, 5);
            dropItem(SeaMonstersItems.TOOTH, 4);
        }
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.TOOTH, i == 2 ? 3 : 4);
    }
}
