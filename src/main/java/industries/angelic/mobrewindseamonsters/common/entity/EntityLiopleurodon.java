package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityHammerheadShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityLiopleurodon extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityLiopleurodon> BEHAVIOR = longBody(
        hunter(
            ModernGoals.<EntityLiopleurodon>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .add(4, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
                .add(5, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
                .add(
                    6,
                    "xiphactinus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
                .add(
                    8,
                    "hesperornis",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
                .add(9, "reaverfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityReaverfish.class, false))
                .add(10, "bullShark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBullShark.class, false))
                .add(
                    11,
                    "baskingShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBaskingShark.class, false))
                .add(
                    12,
                    "hammerheadShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHammerheadShark.class, false))
                .add(13, "shark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityShark.class, false))
                .add(
                    14,
                    "ichthyosaurus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
                .add(
                    15,
                    "ichthyosaurusTamed",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false))
                .add(16, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false)),
            EntityOceanPredator.<EntityLiopleurodon>attacks(10, 1)
                .add(17, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))),
        3.38,
        8,
        0.75);

    public EntityLiopleurodon(World world) {
        super(world, "liopleurodon", "liopleurodon", 3.0F, 2.25F, 10, 20, "liopleurodon");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(150.0, 3.0, 40.0, 2.0, 16.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.liopleurodon.ambient";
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
    protected double biteReachSquared(EntityLivingBase target) {
        return 6.25;
    }

    @Override
    protected int surfaceOffset() {
        return 2;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 10);
        playSound("thalassophobia:entity.liopleurodon.attack", .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.LIOPLEURODON_FOSSIL, 1);
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.PEARL, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 9 + bonus(2));
        dropItem(SeaMonstersItems.FISH_SCALE, 5);
        dropItem(SeaMonstersItems.TOOTH, 4 + bonus(4));
    }
}
