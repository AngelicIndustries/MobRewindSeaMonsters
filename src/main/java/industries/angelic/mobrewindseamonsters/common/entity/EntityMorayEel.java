package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

/** Keep the buried and swimming forms under one registry name for spawners and saves. */
public final class EntityMorayEel extends EntityFishHunter implements IMob {

    private static final String SOUND = "thalassophobia:entity.electrophorus.";
    private static final int BURIED = 21;
    private static final RawAnimation GROUND = RawAnimation.begin()
        .thenLoop("ground");
    public static final Behavior<EntityMorayEel> BEHAVIOR = hunter(
        prey(
            EntityFishHunter.<EntityMorayEel>targets(false, 3),
            4,
            EntityGlowFish.class,
            EntityGoldfish.class,
            EntityBlackClownfish.class,
            EntityClownfish.class,
            EntityBlueTang.class,
            EntityOctus.class,
            EntityCoelacanth.class).add(11, "blobfish", p -> RewindPrey.BLOBFISH.goal(p, WATER)),
        EntityFishHunter.<EntityMorayEel>attacks(5)
            .add(12, "swim", p -> new RandomSwimmingGoal<EntityMorayEel>(p, WATER, .5, 40).onlyWhile(e -> !e.buried())))
                .walk(WalkProfile.NATURAL.sinking())
                .motor(SwitchMotor.steering(e -> !e.buried(), (e, b) -> new OceanFishMotor(e)))
                .build();

    private boolean egg;

    public EntityMorayEel(World world) {
        super(world, "moray_eel", SOUND + "hurt", SOUND + "death", 1.4F, .5F, 2, 8);
    }

    public static EntityMorayEel fromEgg(World world) {
        EntityMorayEel eel = new EntityMorayEel(world);
        eel.egg = true;
        return eel;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 3;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(BURIED, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2.5, 30, .2, 5);
    }

    public boolean buried() {
        return dataWatcher.getWatchableObjectByte(BURIED) != 0;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (!egg) burrow();
        return super.onSpawnWithEgg(data);
    }

    private void burrow() {
        dataWatcher.updateObject(BURIED, (byte) 1);
        resize();
        attributes(20, 0, 12, 1);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8);
        experienceValue = 5;
    }

    private void resize() {
        setSize(.8F, .3F);
        setPosition(posX, posY, posZ);
    }

    @Override
    public void func_145781_i(int id) {
        super.func_145781_i(id);
        if (id == BURIED && worldObj.isRemote && buried()) resize();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Buried", buried());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.getBoolean("Buried")) burrow();
    }

    @Override
    public int getTotalArmorValue() {
        return buried() ? 5 : 2;
    }

    @Override
    protected void collideWithEntity(Entity other) {
        if (!buried()) super.collideWithEntity(other);
    }

    @Override
    public boolean canBePushed() {
        return !buried();
    }

    @Override
    protected String getHurtSound() {
        return buried() ? null : super.getHurtSound();
    }

    @Override
    protected boolean takesStrandingDamage() {
        return !buried();
    }

    @Override
    protected RawAnimation movementClip() {
        return buried() ? GROUND : super.movementClip();
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return buried() || super.blocksContact(player);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return buried() ? target.attackEntityFrom(DamageSource.causeMobDamage(this), 8)
            : super.attackEntityAsMob(target);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!buried()) return super.attackEntityFrom(source, amount);
        if (worldObj.isRemote || !isEntityAlive()
            || isEntityInvulnerable()
            || amount <= 0
            || source == DamageSource.drown) return false;
        EntityMorayEel swimmer = new EntityMorayEel(worldObj);
        swimmer.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
        if (hasCustomNameTag()) swimmer.setCustomNameTag(getCustomNameTag());
        if (isNoDespawnRequired()) swimmer.func_110163_bv();
        if (!worldObj.spawnEntityInWorld(swimmer)) return false;
        setDead();
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY - .1),
            z = MathHelper.floor_double(posZ);
        worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(worldObj.getBlock(x, y, z)));
        return true;
    }

    @Override
    protected void dropCatch() {
        if (!buried()) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1 + rolls(2, .6F));
    }
}
