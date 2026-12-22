package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySeaSnake extends EntityOceanPredator implements IMob {

    public static final Behavior<EntitySeaSnake> BEHAVIOR = hunter(
        EntityOceanPredator.<EntitySeaSnake>targets(true, 3)
            .add(4, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(5, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(6, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(7, "leech", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLeech.class, false))
            .add(8, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(9, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false)),
        EntityOceanPredator.<EntitySeaSnake>attacks(5.0)
            .add(10, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntitySeaSnake(World world) {
        super(
            world,
            "sea_snake",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.death,
            1.3f,
            0.2f,
            2,
            8);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2.5, 25, 0.2, 5);
    }

    // These two only dismount on land. They have no delayed wither procedure.
    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        player.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 0));
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.SEA_SNAKE_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .7F) dropItem(Items.fish, rand.nextFloat() < .7F ? 2 : 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.TOOTH, 1);
    }
}
