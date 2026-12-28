package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityOctus extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityOctus> BEHAVIOR = hunter(
        ModernGoals.<EntityOctus>targetSelector()
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false)),
        EntityOceanPredator.<EntityOctus>attacks(20.0, 2)
            .add(1, "panic", p -> new PanicGoal<>(p, WATER, 20))
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityOctus(World world) {
        super(
            world,
            "octus",
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.death,
            0.5f,
            1.0f,
            0,
            4);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(8, 0.8, 16, 0, 2);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return worldObj.provider.dimensionId == 0 && !worldObj.isDaytime() && super.getCanSpawnHere();
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return true;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.OCTUS_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropPrismarine();
    }
}
