package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityCookieCutterShark extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityCookieCutterShark> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityCookieCutterShark>targets(true, 4)
            .add(6, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(7, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(8, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(9, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSludge.class, false))
            .add(10, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(11, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(12, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(13, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(14, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(15, "reaverfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityReaverfish.class, false))
            .add(
                16,
                "basilosaurus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBasilosaurus.class, false))
            .add(
                17,
                "ichthyosaurus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurus.class, false))
            .add(
                18,
                "ichthyosaurusTamed",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityIchthyosaurusTamed.class, false))
            .add(
                19,
                "babyColossoteus",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBabyColossoteus.class, false))
            .add(20, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
            .add(21, "puffer", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPuffer.class, false))
            .add(22, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false)),
        EntityOceanPredator.<EntityCookieCutterShark>attacks(5.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityCookieCutterShark(World world) {
        super(
            world,
            "cookie_cutter_shark",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.death,
            1.2f,
            0.3f,
            0,
            6);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2, 30, 0.2, 8);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 4);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.COOKIE_CUTTER_SHARK_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        int teeth = 1;
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .7F) teeth += 2;
        dropItem(SeaMonstersItems.TOOTH, teeth);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 3);
        dropItem(SeaMonstersItems.FISH_SCALE, 2);
    }
}
