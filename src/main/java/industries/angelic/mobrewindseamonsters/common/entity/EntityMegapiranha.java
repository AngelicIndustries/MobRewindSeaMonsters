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
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityMegapiranha extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityMegapiranha> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityMegapiranha>targets(true, 3)
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(6, "seaHorse", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaHorse.class, false))
            .add(7, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(
                8,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(9, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(10, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(11, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(
                12,
                "anomalocaris",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(
                13,
                "frilledShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false))
            .add(14, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(
                15,
                "alligatorGar",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAlligatorGar.class, false))
            .add(16, "catfish", EntityOceanPredator::smallCatfish),
        EntityOceanPredator.<EntityMegapiranha>attacks(8.0)
            .add(18, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityMegapiranha(World world) {
        super(
            world,
            "megapiranha",
            "thalassophobia:entity.vertebrat.hurt",
            "thalassophobia:entity.vertebrat.death",
            0.8f,
            0.7f,
            2,
            5,
            "megapiranha1",
            "megapiranha2",
            "megapiranha3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 2.5, 25, 0.25, 4);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.4F) skin = 1;
        if (rand.nextFloat() < 0.2F) skin = 2;
        return skin;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2);
        playSound("thalassophobia:entity.megapiranha.attack", .8F, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.MEGAPIRANHA_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .6F ? 2 : 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.TOOTH, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        int meat = 1;
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) meat++;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
    }
}
