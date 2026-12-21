package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityZapfin extends EntityElectricFish implements IMob {

    public static final Behavior<EntityZapfin> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityZapfin>targets(true, 5)
            .add(6, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(7, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(
                8,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(9, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(10, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(
                11,
                "anomalocaris",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(12, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(
                13,
                "frilledShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false)),
        EntityOceanPredator.<EntityZapfin>attacks(15.0)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityZapfin(World world) {
        super(
            world,
            "zapfin",
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.death,
            1.0f,
            0.9f,
            2,
            5,
            "zapfin1",
            "zapfin2",
            "zapfin3",
            "zapfin4");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 2, 16, 0.2, 3);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.25F) skin = 1;
        if (rand.nextFloat() < 0.25F) skin = 2;
        if (rand.nextFloat() < 0.1F) skin = 3;
        return skin;
    }

    @Override
    protected void contact(EntityPlayer player) {
        shock(player, 0);

    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.ZAPFIN_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.IONIC_SCALE, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (rand.nextFloat() < .5F) dropItem(Items.bone, 1);
    }
}
