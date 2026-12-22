package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewindseamonsters.common.OceanEffects;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBabyColossoteus extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityBabyColossoteus> BEHAVIOR = hunter(
        ModernGoals.<EntityBabyColossoteus>targetSelector()
            .add(3, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(8, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(9, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPanderodus.class, false))
            .add(10, "vertebrat", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityVertebrat.class, false))
            .add(11, "megapiranha", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegapiranha.class, false))
            .add(12, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false))
            .add(
                13,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCookieCutterShark.class, false))
            .add(14, "gulperEel", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGulperEel.class, false))
            .add(
                15,
                "anomalocaris",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(16, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
            .add(17, "seaSnake", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaSnake.class, false))
            .add(
                18,
                "frilledShark",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityFrilledShark.class, false)),
        EntityOceanPredator.<EntityBabyColossoteus>attacks(4, 2)
            .add(1, "panic", p -> new PanicGoal<>(p, WATER, 10))
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))
            .add(5, "boat", EntityOceanPredator::followBoat)).build();

    public EntityBabyColossoteus(World world) {
        super(
            world,
            "colossoteus_baby",
            "thalassophobia:entity.colossoteus.hurt",
            "thalassophobia:entity.colossoteus.dies",
            1.0F,
            1.0F,
            2,
            8,
            "baby_colossoteus");
        ignoreFrustumCheck = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(60.0, 1.6, 32.0, 1.0, 5.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.colossoteus.ambient";
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player || super.blocksContact(player);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .08F) dropItem(SeaMonstersItems.PEARL, 1);
        dropItem(SeaMonstersItems.TOOTH, 2 + bonus(3));
        dropItem(SeaMonstersItems.FISH_SCALE, 3 + bonus(3));
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 7 + bonus(3));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote && source.getEntity() instanceof EntityLivingBase)
            ((EntityLivingBase) source.getEntity())
                .addPotionEffect(new PotionEffect(OceanEffects.mothersCall.id, 200, 0, true));
        return hurt;
    }
}
