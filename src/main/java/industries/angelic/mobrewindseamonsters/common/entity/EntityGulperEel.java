package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityGulperEel extends EntityOceanPredator {

    public static final Behavior<EntityGulperEel> BEHAVIOR = hunter(
        ModernGoals.<EntityGulperEel>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
            .add(3, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(4, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(5, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false)),
        EntityOceanPredator.<EntityGulperEel>attacks(5)
            .add(6, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityGulperEel(World world) {
        super(
            world,
            "gulper_eel",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.death,
            1.3F,
            .2F,
            1,
            3);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2.5, 40, .2, 3);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player || super.blocksContact(player);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.GULPER_EEL_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
