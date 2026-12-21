package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityMakaMakaSwim extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityMakaMakaSwim> BEHAVIOR = hunter(
        ModernGoals.<EntityMakaMakaSwim>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(6, "crab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCrab.class, false))
            .add(7, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityYetiCrab.class, false))
            .add(8, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(9, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(10, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(
                11,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(12, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(13, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(14, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(15, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(16, "megastar", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegastar.class, false))
            .add(17, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false))
            .add(18, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false)),
        EntityOceanPredator.<EntityMakaMakaSwim>attacks(5.0)
            .add(19, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityMakaMakaSwim(World world) {
        super(
            world,
            "maka_maka_swim",
            FishSounds.DOMAIN + ":entity.guardian.hurt_land",
            FishSounds.DOMAIN + ":entity.guardian.death_land",
            1.8f,
            0.8f,
            5,
            3,
            "maka_maka");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40, 2.5, 60, 0.3, 7);
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":entity.guardian.ambient_land";
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 5.0f);
        playSound(FishSounds.DOMAIN + ":entity.slime.attack", .8F, 1);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.TOOTH, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 2);
        if (rand.nextFloat() < .5F) {
            dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
            entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        }
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) dropItem(Items.slime_ball, 1);
    }
}
