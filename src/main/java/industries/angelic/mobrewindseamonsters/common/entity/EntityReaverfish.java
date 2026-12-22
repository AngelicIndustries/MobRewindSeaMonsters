package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;

public final class EntityReaverfish extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityReaverfish> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityReaverfish>targets(false, 5)
            .add(6, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(7, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
            .add(9, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
            .add(10, "orthoceras", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOrthoceras.class, false))
            .add(11, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(12, "manta", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityManta.class, false))
            .add(
                13,
                "babyColossoteus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBabyColossoteus.class, false))
            .add(14, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(
                15,
                "anomalocaris",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(
                16,
                "ichthyosaurus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
            .add(
                17,
                "ichthyosaurusTamed",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false))
            .add(18, "bullShark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBullShark.class, false))
            .add(19, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
            .add(
                20,
                "frilledShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false))
            .add(21, "puffer", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPuffer.class, false))
            .add(22, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false))
            .add(23, "largeCatfish", EntityOceanPredator::largeCatfish),
        EntityOceanPredator.<EntityReaverfish>attacks(6.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
            .add(4, "boat", EntityOceanPredator::followBoat)).build();

    public EntityReaverfish(World world) {
        super(
            world,
            "reaverfish",
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.death,
            1.0f,
            1.8f,
            5,
            6,
            "reaverfish_blue",
            "reaverfish_purple");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40, 2, 40, 1.0, 6);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.4F) skin = 1;
        return skin;
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN_AMBIENT;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 5);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, .8F);
    }

}
