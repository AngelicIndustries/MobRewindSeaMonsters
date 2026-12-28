package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;

public final class EntitySeaPhantom extends EntityElectricFish implements IMob {

    public static final Behavior<EntitySeaPhantom> BEHAVIOR = hunter(
        EntityOceanPredator.<EntitySeaPhantom>targets(false, 4)
            .add(5, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(6, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(7, "zapfin", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityZapfin.class, false))
            .add(8, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(9, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(10, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false)),
        EntityOceanPredator.<EntitySeaPhantom>attacks(30.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntitySeaPhantom(World world) {
        super(
            world,
            "sea_phantom",
            "thalassophobia:entity.sea_phantom.hurt",
            "thalassophobia:entity.sea_phantom.death",
            1.35f,
            1.8f,
            0,
            5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 0.8, 16, 0.2, 5);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.sea_phantom.ambient";
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return worldObj.provider.dimensionId == 0 && !worldObj.isDaytime() && super.getCanSpawnHere();
    }

    @Override
    protected void contact(EntityPlayer player) {
        shock(player, 1);

    }

}
