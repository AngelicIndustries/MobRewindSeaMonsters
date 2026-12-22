package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityAlligatorGar extends EntityOceanPredator {

    public static final Behavior<EntityAlligatorGar> BEHAVIOR = hunter(
        ModernGoals.<EntityAlligatorGar>targetSelector()
            .add(4, "leech", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLeech.class, false))
            .add(5, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(6, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(7, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(8, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(9, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false)),
        EntityOceanPredator.<EntityAlligatorGar>attacks(5.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityAlligatorGar(World world) {
        super(
            world,
            "gar",
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.death,
            1.2f,
            0.4f,
            0,
            2,
            "gar",
            "gar4",
            "gar2",
            "gar3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 2, 40, 0.2, 4);
    }

    @Override
    protected int rollSkin() {
        if (rand.nextFloat() < 0.25F) return 1;
        if (rand.nextFloat() < 0.5F) return 2;
        if (rand.nextFloat() < 0.75F) return 0;
        return 3;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return true;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.ALLIGATOR_GAR_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
    }
}
