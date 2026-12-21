package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityGlowFish extends EntityOceanFish {

    // Unlike the larger passive fish, panic interrupts a random swim.
    public static final Behavior<EntityGlowFish> BEHAVIOR = Behavior
        .builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<EntityGlowFish>goalSelector()
                    .add(2, "panic", p -> new PanicGoal<>(p, WATER, 1.2))
                    .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
                    .build(),
                ModernGoals.controls()))
        .motor((body, behavior) -> new OceanFishMotor(body))
        .headAlongBody()
        .build();

    public EntityGlowFish(World world) {
        super(world, "glow_fish", FishSounds.TROPICAL_FISH, .5F, .3F, 0, 2);
    }

    @Override
    public boolean getCanSpawnHere() {
        return worldObj.provider.dimensionId == 0 && !worldObj.isDaytime() && super.getCanSpawnHere();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(3, .8, 16, 0);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.GLOW_FISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_GLOW_FISH, 1);
        if (rand.nextFloat() < .1F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
