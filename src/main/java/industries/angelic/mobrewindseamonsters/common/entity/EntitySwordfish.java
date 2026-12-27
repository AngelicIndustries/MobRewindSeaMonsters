package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySwordfish extends EntityFishHunter {

    public static final Behavior<EntitySwordfish> BEHAVIOR = hunter(
        prey(
            ModernGoals.<EntitySwordfish>targetSelector()
                .add(3, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false)),
            4,
            EntityClownfish.class,
            EntityBlackClownfish.class,
            EntityBlueTang.class,
            EntityGoldfish.class,
            EntityGlowFish.class),
        EntityOceanPredator.<EntitySwordfish>attacks(30)
            .add(2, "swim", p -> new RandomSwimmingGoal<>(p, WATER, .8, 40))).build();

    public EntitySwordfish(World world) {
        super(
            world,
            "swordfish",
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.death,
            1.2F,
            1,
            3,
            6);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 8;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2.7, 40, .6, 6);
    }

    @Override
    protected double waterDrag() {
        // Dolphin's Grace.
        return .96;
    }

    @Override
    protected float applyArmorCalculations(DamageSource source, float damage) {
        return modernArmor(source, damage);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(TROPICAL + "death", .8F, .5F);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1 + rolls(2, .5F));
        if (rand.nextBoolean()) dropItem(SeaMonstersItems.FISH_SCALE, 2);
        int fins = rolls(2, .5F);
        if (fins > 0) dropItem(SeaMonstersItems.FIN, fins);
    }
}
