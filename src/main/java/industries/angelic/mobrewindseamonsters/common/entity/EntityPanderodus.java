package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityPanderodus extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityPanderodus> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityPanderodus>targets(true, 5)
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(7, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(8, "seaHorse", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaHorse.class, false))
            .add(9, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(10, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(11, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(
                12,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(13, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(14, "leech", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLeech.class, false))
            .add(15, "jellyfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityJellyfish.class, false))
            .add(16, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false))
            .add(17, "catfish", p -> RewindPrey.SMALL_CATFISH.goal(p, WATER))
            .add(
                18,
                "alligatorGar",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAlligatorGar.class, false)),
        EntityOceanPredator.<EntityPanderodus>attacks(5.0)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityPanderodus(World world) {
        super(
            world,
            "panderodus",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.death,
            1.2f,
            0.3f,
            0,
            3,
            "panderodus1",
            "panderodus2",
            "panderodus3",
            "panderodus4");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 2.5, 40, 0.2, 3);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.6F) skin = 1;
        if (rand.nextFloat() < 0.4F) skin = 2;
        if (rand.nextFloat() < 0.3F) skin = 3;
        return skin;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.PANDERODUS_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.TOOTH, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.PANDERODUS_EYE, 1);
        if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.PANDERODUS_EYE, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
