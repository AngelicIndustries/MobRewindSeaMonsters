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
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewind.common.entity.EntityHammerheadShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBasilosaurus extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityBasilosaurus> BEHAVIOR = longBody(
        hunter(
            ModernGoals.<EntityBasilosaurus>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .add(
                    4,
                    "hesperornis",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
                .add(5, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
                .add(
                    6,
                    "xiphactinus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
                .add(7, "bullShark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBullShark.class, false))
                .add(
                    9,
                    "cookieCutterShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
                .add(10, "shark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityShark.class, false))
                .add(
                    11,
                    "hammerheadShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHammerheadShark.class, false))
                .add(
                    12,
                    "helicoprion",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHelicoprion.class, false))
                .add(
                    13,
                    "reaverfish",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityReaverfish.class, false))
                .add(
                    14,
                    "ichthyosaurusTamed",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false))
                .add(
                    15,
                    "ichthyosaurus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
                .add(
                    16,
                    "anomalocaris",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
                .add(17, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
                .add(
                    18,
                    "frilledShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false)),
            EntityOceanPredator.<EntityBasilosaurus>attacks(10, 1)
                .add(19, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))),
        3.72,
        8,
        0.67);

    public EntityBasilosaurus(World world) {
        super(
            world,
            "basilosaurus",
            "basilosaurus",
            2.5F,
            1.7F,
            8,
            20,
            "basilosaurus",
            "basilosaurus2",
            "basilosaurus3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(150.0, 3.0, 40.0, 2.0, 12.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.basilosaurus.ambient";
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 3; i++) if (rand.nextFloat() < 0.3F) result = i;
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
    protected double biteReachSquared(EntityLivingBase target) {
        return 6.25;
    }

    @Override
    protected int surfaceOffset() {
        return 2;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.TOOTH, 2 + bonus(1) + bonus(1));
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 3 + bonus(3) + bonus(3));
        dropItem(SeaMonstersItems.FISH_SCALE, 2 + bonus(3));
    }
}
