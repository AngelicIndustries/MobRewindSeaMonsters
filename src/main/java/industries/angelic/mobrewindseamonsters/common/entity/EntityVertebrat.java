package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityVertebrat extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityVertebrat> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityVertebrat>targets(true, 5)
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(7, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(8, "seaHorse", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaHorse.class, false))
            .add(10, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(11, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(12, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
            .add(
                13,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(
                14,
                "frilledShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false))
            .add(15, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(
                16,
                "alligatorGar",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAlligatorGar.class, false))
            .add(17, "catfish", EntityOceanPredator::smallCatfish),
        EntityOceanPredator.<EntityVertebrat>attacks(8.0)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityVertebrat(World world) {
        super(
            world,
            "vertebrat",
            "thalassophobia:entity.vertebrat.hurt",
            "thalassophobia:entity.vertebrat.death",
            0.8f,
            0.6f,
            0,
            3,
            "vertebrat_brown",
            "vertebrat_blue",
            "vertebrat_orange");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(12, 2.5, 40, 0.2, 3);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.3F) skin = 1;
        if (rand.nextFloat() < 0.3F) skin = 2;
        return skin;
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.vertebrat.ambient";
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.VERTEBRAT_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropVertebratCatch();
    }
}
