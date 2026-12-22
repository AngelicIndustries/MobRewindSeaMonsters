package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewind.common.entity.EntityCatfish;

public final class EntityXiphactinus extends EntityOceanPredator implements IMob {

    private static final String SOUND = "thalassophobia:entity.xiphactinus.";
    public static final Behavior<EntityXiphactinus> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityXiphactinus>targets(true, 3)
            .add(4, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(6, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(7, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(8, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(9, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(
                10,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(11, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(12, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(13, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(14, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false))
            .add(15, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(16, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
            .add(17, "puffer", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPuffer.class, false))
            .add(18, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false))
            .add(
                19,
                "alligatorGar",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAlligatorGar.class, false))
            .add(20, "catfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCatfish.class, false)),
        EntityOceanPredator.<EntityXiphactinus>attacks(6)
            .add(22, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
            .add(23, "boat", EntityOceanPredator::followBoat)).build();

    public EntityXiphactinus(World world) {
        super(
            world,
            "xiphactinus",
            SOUND + "hurt",
            SOUND + "death",
            1.2F,
            1F,
            3,
            5,
            "xiphactinus1",
            "xiphactinus2",
            "xiphactinus3",
            "xiphactinus4");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(25, 2, 40, 1, 8);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.3F) skin = 1;
        if (rand.nextFloat() < 0.4F) skin = 2;
        if (rand.nextFloat() < 0.3F) skin = 3;
        return skin;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 5);
        playSound(SOUND + "attack", .8F, 1);
    }
}
