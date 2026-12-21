package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityOrthoceras extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityOrthoceras> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityOrthoceras>targets(true, 3)
            .add(4, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
            .add(5, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(6, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(7, "crab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCrab.class, false))
            .add(8, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityYetiCrab.class, false))
            .add(9, "bathotrap", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBathotrap.class, false))
            .add(10, "megastar", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegastar.class, false))
            .add(11, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(
                12,
                "anomalocaris",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(13, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false))
            .add(14, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(15, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false)),
        EntityOceanPredator.<EntityOrthoceras>attacks(20.0)
            .add(16, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityOrthoceras(World world) {
        super(
            world,
            "orthoceras",
            "thalassophobia:entity.ammonite.hurt",
            "thalassophobia:entity.ammonite.death",
            1.0f,
            0.7f,
            20,
            10);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 1, 20, 0.5, 7);
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":" + FishSounds.SQUID_AMBIENT;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 4);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.SQUID_DEATH, .8F, 0);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.ORTHOCERAS_CONE, 1);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.NAUTILUS_SHELL_FRAGMENT, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .3F) dropItem(SeaMonstersItems.SHELL, 1);
        if (rand.nextFloat() < .3F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
    }
}
