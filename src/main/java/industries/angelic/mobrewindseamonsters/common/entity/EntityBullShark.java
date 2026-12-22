package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityCatfish;

/** The original is a PathfinderMob, so it survives Peaceful unlike the Manta and Megalodon. */
public final class EntityBullShark extends EntityOceanPredator {

    public static final Behavior<EntityBullShark> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityBullShark>targets(true, 3)
            .add(4, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(6, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(7, "manta", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityManta.class, false))
            .add(8, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(9, "anomalocaris", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(10, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(11, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(12, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(13, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(14, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(15, "catfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCatfish.class, false))
            .add(
                17,
                "alligatorGar",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAlligatorGar.class, false)),
        EntityOceanPredator.<EntityBullShark>attacks(30)
            .add(18, "swim", p -> new RandomSwimmingGoal<>(p, WATER, .6, 40))).build();

    public EntityBullShark(World world) {
        super(
            world,
            "bullshark",
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.death,
            1,
            1,
            5,
            6,
            "bullshark",
            "bullshark2");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 3, 30, 1, 8);
    }

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < .45F ? 1 : 0;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, 1);
    }

}
