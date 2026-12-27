package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;

abstract class EntityFishHunter extends EntityOceanPredator {

    static final String TROPICAL = FishSounds.DOMAIN + ":entity.tropical_fish.";

    EntityFishHunter(World world, String id, String hurt, String death, float width, float height, int armor, int xp,
        String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, skins);
    }

    static <E extends EntityFishHunter> ModernGoals.Builder<E> revenge(boolean alert) {
        return ModernGoals.<E>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, alert));
    }

    static <E extends EntityFishHunter> ModernGoals.Builder<E> hunt(double speed, int swimPriority) {
        return EntityOceanPredator.<E>attacks(speed)
            .add(swimPriority, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40));
    }

    @SafeVarargs
    static <E extends EntityFishHunter> ModernGoals.Builder<E> prey(ModernGoals.Builder<E> targets, int priority,
        Class<? extends EntityLivingBase>... types) {
        for (Class<? extends EntityLivingBase> type : types) {
            targets
                .add(priority, type.getSimpleName(), p -> new TargetGoals.NearestAttackable<>(p, WATER, type, false));
            priority++;
        }
        return targets;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound("thalassophobia:entity.xiphactinus.attack", .8F, 1);
    }

    final int rolls(int count, float chance) {
        int amount = 0;
        for (int i = 0; i < count; i++) if (rand.nextFloat() < chance) amount++;
        return amount;
    }

    final void boneMeal(float chance) {
        if (rand.nextFloat() < chance) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
