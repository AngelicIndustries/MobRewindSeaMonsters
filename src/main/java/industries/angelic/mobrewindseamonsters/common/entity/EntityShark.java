package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.host.Hosts;

public final class EntityShark extends EntityOceanPredator {

    public static final Behavior<EntityShark> BEHAVIOR = hunter(
        ModernGoals.<EntityShark>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
            .add(3, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
            .add(5, "hesperornis", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHesperornis.class, false))
            .add(6, "manta", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityManta.class, false))
            .add(7, "anglerfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
            .add(8, "anomalocaris", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnomalocaris.class, false))
            .add(9, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
            .add(10, "largeCatfish", p -> RewindPrey.LARGE_CATFISH.goal(p, WATER))
            .add(11, "tuna", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTuna.class, false)),
        EntityOceanPredator.<EntityShark>attacks(30)
            .add(12, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 0.6, 40))
            .add(13, "boat", EntityOceanPredator::followBoat)).build();

    public EntityShark(World world) {
        super(
            world,
            "shark",
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.GUARDIAN.death,
            1F,
            1.8F,
            5,
            6,
            "shark",
            "shark2",
            "shark3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40, 3, 40, 1, 8);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.3F) skin = 1;
        if (rand.nextFloat() < 0.3F) skin = 2;
        return skin;
    }

    // The original tick procedure picks the nearest player first, even if a healthier
    // bystander is closer than the wounded diver. It does not cancel a hunt on healing.
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive() || Hosts.isNoAI(this)) return;
        if (getAttackTarget() instanceof EntityPlayer) {
            EntityPlayer target = (EntityPlayer) getAttackTarget();
            if (!target.isEntityAlive() || target.capabilities.disableDamage || getDistanceSqToEntity(target) > 40 * 40)
                setAttackTarget(null);
        }
        EntityPlayer nearest = worldObj.getClosestPlayerToEntity(this, -1);
        if (nearest == null || nearest == getAttackTarget()
            || !nearest.isEntityAlive()
            || nearest.capabilities.disableDamage
            || nearest.getHealth() > 15
            || !nearest.isInWater()) return;
        if (nearest.boundingBox.intersectsWith(
            AxisAlignedBB.getBoundingBox(posX - 20, posY - 20, posZ - 20, posX + 20, posY + 20, posZ + 20)))
            setAttackTarget(nearest);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player || super.blocksContact(player);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 6);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, .8F);
    }
}
