package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;

public final class EntityAnomalocaris extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityAnomalocaris> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityAnomalocaris>targets(true, 4)
            .add(5, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(6, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(7, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(8, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(9, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(10, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
            .add(11, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(
                12,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(13, "crab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCrab.class, false))
            .add(14, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityYetiCrab.class, false))
            .add(15, "megastar", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegastar.class, false))
            .add(16, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(17, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false))
            .add(18, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false)),
        EntityOceanPredator.<EntityAnomalocaris>attacks(4.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityAnomalocaris(World world) {
        super(
            world,
            "anomalocaris",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.hurt,
            2.2f,
            0.3f,
            2,
            5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2, 30, 0.3, 6);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
    }

    @Override
    protected void dropCatch() {
        dropVertebratCatch();
    }
}
