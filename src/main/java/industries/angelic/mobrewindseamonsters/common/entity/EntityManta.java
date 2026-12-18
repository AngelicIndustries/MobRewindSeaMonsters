package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityManta extends EntityOceanFish implements IMob {

    private static final int VARIANT = 20;
    private static final String SOUND = "thalassophobia:entity.manta.";

    public static final Behavior<EntityManta> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityManta>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .build(),
            ModernGoals.<EntityManta>goalSelector()
                .add(1, "melee", p -> new MeleeAttackGoal<EntityManta>(p, WATER, 12, false) {

                    @Override
                    protected double getAttackReachSqr(EntityLivingBase target) {
                        return mob.width * mob.width + target.width;
                    }
                })
                .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
                .build(),
            ModernGoals.controls()))
        .motor((body, behavior) -> new OceanFishMotor(body))
        .headAlongBody()
        .build();

    public EntityManta(World world) {
        super(world, "manta", SOUND + "hurt", SOUND + "death", 1.69F, .39F, 3, 5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(25, 2.5, 16, .2);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(6);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(VARIANT, (byte) 0);
    }

    public boolean alternateTexture() {
        return dataWatcher.getWatchableObjectByte(VARIANT) != 0;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        dataWatcher.updateObject(VARIANT, (byte) (rand.nextFloat() < .4F ? 1 : 0));
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Texture", alternateTexture() ? "manta1" : "manta");
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataWatcher.updateObject(VARIANT, (byte) ("manta1".equals(tag.getString("Texture")) ? 1 : 0));
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        // A hostile mob registered as WATER_CREATURE in the original.
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    @Override
    public boolean getCanSpawnHere() {
        return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && super.getCanSpawnHere();
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            setDead();
            return;
        }
        super.onUpdate();
    }

    @Override
    public boolean handleWaterMovement() {
        // Vanilla trims .4 off each end of a box that is only .39 blocks tall.
        inWater = worldObj.handleMaterialAcceleration(boundingBox.contract(.001, .001, .001), Material.water, this);
        if (inWater) {
            fallDistance = 0;
            extinguish();
        }
        return inWater;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        triggerAnim("attacking", "attack");
        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        // Thalassophobia rolls contact separately from the melee cooldown, even during hurt immunity.
        if (worldObj.isRemote || !isEntityAlive()
            || player.capabilities.isCreativeMode
            || player.isBlocking()
            || worldObj
                .isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
            || rand.nextFloat() >= .05F) return;
        player.attackEntityFrom(DamageSource.generic, 3);
        player.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 0));
        triggerAnim("attacking", "attack");
        playSound(SOUND + "attack", .8F, 1);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(
            new AnimationController<EntityManta>("attacking", 4, test -> PlayState.STOP).triggerableAnim(
                "attack",
                RawAnimation.begin()
                    .thenPlay("animation.manta.attack")));
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
    }
}
