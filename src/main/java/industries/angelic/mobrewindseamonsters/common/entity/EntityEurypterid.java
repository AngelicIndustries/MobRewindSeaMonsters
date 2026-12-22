package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityEurypterid extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityEurypterid> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityEurypterid>targets(false, 5)
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(7, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(8, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(9, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(10, "crab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCrab.class, false))
            .add(11, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityYetiCrab.class, false))
            .add(12, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(13, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(
                14,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(15, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false))
            .add(16, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(17, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false))
            .add(18, "leech", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLeech.class, false)),
        EntityOceanPredator.<EntityEurypterid>attacks(12.0)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityEurypterid(World world) {
        super(
            world,
            "eurypterid",
            "thalassophobia:entity.eurypterid.hurt",
            "thalassophobia:entity.eurypterid.death",
            1.0f,
            0.3f,
            3,
            5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 1.5, 30, 0.2, 5);
    }

    // These two only dismount on land. They have no delayed wither procedure.
    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 4);
        player.addPotionEffect(new PotionEffect(Potion.poison.id, 40, 0));
        playSound(FishSounds.DOMAIN + ":" + FishSounds.THORNS, 1, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.EURYPTERID_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 2 : 1);
        dropShellAndPearls();
    }
}
