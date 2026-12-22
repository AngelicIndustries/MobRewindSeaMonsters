package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityPlesiosaur extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityPlesiosaur> BEHAVIOR = longBody(
        hunter(
            ModernGoals.<EntityPlesiosaur>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .add(
                    4,
                    "megapiranha",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
                .add(5, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
                .add(6, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
                .add(7, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
                .add(8, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
                .add(9, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
                .add(
                    10,
                    "frilledShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false))
                .add(
                    11,
                    "cookieCutterShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false)),
            EntityOceanPredator.<EntityPlesiosaur>attacks(10, 1)
                .add(12, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))
                .add(13, "boat", EntityOceanPredator::followBoat)),
        1.3,
        5,
        0.66);

    public EntityPlesiosaur(World world) {
        super(world, "plesiosaur", "plesiosaur", 3.5F, 2.0F, 15, 25, "plesiosaur2", "plesiosaur3", "plesiosaur1");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(120.0, 3.0, 40.0, 3.0, 12.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.plesiosaur.ambient";
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 3; i++) if (rand.nextFloat() < 0.4F) result = i;
        return result;
    }

    @Override
    protected long blockedParts() {
        return BEHAVIOR.clearance()
            .blocked(
                this,
                BEHAVIOR.clearance()
                    .pose(this));
    }

    @Override
    protected boolean blockedBelow(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected int surfaceOffset() {
        return 2;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 8);
        playSound("thalassophobia:entity.plesiosaur.attack", .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.PLESIOSAUR_FOSSIL, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.SHELL, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.PEARL, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 5 + bonus(3));
        dropItem(SeaMonstersItems.FISH_SCALE, 8);
        dropItem(SeaMonstersItems.TOOTH, 2 + bonus(3));
    }
}
