package industries.angelic.mobrewindseamonsters.common.entity;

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

public final class EntityMosasaur extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityMosasaur> BEHAVIOR = longBody(
        hunter(
            ModernGoals.<EntityMosasaur>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .add(
                    5,
                    "hesperornis",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
                .add(6, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
                .add(7, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
                .add(8, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
                .add(
                    9,
                    "babyColossoteus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBabyColossoteus.class, false))
                .add(10, "shark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityShark.class, false))
                .add(
                    11,
                    "helicoprion",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHelicoprion.class, false))
                .add(
                    12,
                    "hammerheadShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHammerheadShark.class, false))
                .add(13, "bullShark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBullShark.class, false))
                .add(
                    14,
                    "baskingShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBaskingShark.class, false))
                .add(
                    15,
                    "xiphactinus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
                .add(
                    16,
                    "reaverfish",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityReaverfish.class, false))
                .add(17, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
                .add(
                    18,
                    "orthoceras",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOrthoceras.class, false))
                .add(
                    19,
                    "basilosaurus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBasilosaurus.class, false))
                .add(
                    20,
                    "plesiosaur",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlesiosaur.class, false))
                .add(
                    21,
                    "liopleurodon",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLiopleurodon.class, false))
                .add(22, "whale", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityWhale.class, false))
                .add(
                    23,
                    "ichthyosaurus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
                .add(
                    24,
                    "ichthyosaurusTamed",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false)),
            EntityOceanPredator.<EntityMosasaur>attacks(10, 1)
                .add(25, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))
                .add(26, "boat", EntityOceanPredator::followBoat)),
        7.83,
        16,
        1.3);

    public EntityMosasaur(World world) {
        super(world, "mosasaur", "megalodon", 3.6F, 2.7F, 20, 30, "mosa4", "mosa1", "mosa2", "mosa3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(250.0, 3.0, 40.0, 3.0, 17.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.megalodon.ambient";
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 4; i++) if (rand.nextFloat() < 0.3F) result = i;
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
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 14);
        playSound("thalassophobia:entity.megalodon.attack", .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .9F) dropItem(SeaMonstersItems.MOSASAURUS_FOSSIL, 1);
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 7 + bonus(5));
        dropItem(SeaMonstersItems.FISH_SCALE, 8);
        dropItem(SeaMonstersItems.TOOTH, 4 + bonus(6));
    }
}
