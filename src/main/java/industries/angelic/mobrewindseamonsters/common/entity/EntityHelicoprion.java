package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;

public final class EntityHelicoprion extends EntityOceanPredator {

    public static final Behavior<EntityHelicoprion> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityHelicoprion>targets(true, 3)
            .add(4, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(6, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(7, "manta", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityManta.class, false))
            .add(8, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(9, "anomalocaris", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(10, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(11, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
            .add(12, "xiphactinus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
            .add(13, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false))
            .add(14, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false))
            .add(15, "largeCatfish", EntityOceanPredator::largeCatfish),
        EntityOceanPredator.<EntityHelicoprion>attacks(30)
            .add(16, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 0.6, 40))
            .add(17, "boat", EntityOceanPredator::followBoat)).build();

    public EntityHelicoprion(World world) {
        super(
            world,
            "helicoprion",
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.death,
            1F,
            1F,
            8,
            10,
            "helicoprion",
            "helicoprion2");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40, 3, 30, 1, 11);
    }

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < 0.4F ? 1 : 0;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 6);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, 1);
    }
}
