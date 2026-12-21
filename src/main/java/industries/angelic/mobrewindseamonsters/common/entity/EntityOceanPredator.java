package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FollowBoatGoal;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.api.boat.BoatRegistry;
import industries.angelic.mobrewind.common.entity.EntityCatfish;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

/** Water-category hunters share a melee goal and a separate contact roll. */
public abstract class EntityOceanPredator extends EntityOceanFish {

    private static final int VARIANT = 20;
    private final String[] skins;
    private final RawAnimation attack;

    protected EntityOceanPredator(World world, String id, String hurt, String death, float width, float height,
        int armor, int xp, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp);
        this.skins = skins.length == 0 ? new String[] { id } : skins;
        attack = RawAnimation.begin()
            .thenPlay("animation." + id + ".attack");
    }

    protected static <E extends EntityOceanPredator> ModernGoals.Builder<E> targets(boolean alert, int playerPriority) {
        return ModernGoals.<E>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, alert))
            .add(
                playerPriority,
                "player",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false));
    }

    protected static <E extends EntityOceanPredator> ModernGoals.Builder<E> attacks(double speed) {
        return ModernGoals.<E>goalSelector()
            .add(1, "melee", p -> new MeleeAttackGoal<E>(p, WATER, speed, false) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return mob.biteReachSquared(target);
                }
            });
    }

    protected static <E extends EntityOceanPredator> Behavior.Builder<E> hunter(ModernGoals.Builder<E> targets,
        ModernGoals.Builder<E> goals) {
        return Behavior.builder(Nodes.parallel("ai", targets.build(), goals.build(), ModernGoals.controls()))
            .motor((body, behavior) -> new OceanFishMotor(body))
            .headAlongBody();
    }

    protected static <E extends EntityOceanPredator> FollowBoatGoal<E> followBoat(String path) {
        return new FollowBoatGoal<E>(path, WATER) {

            @Override
            protected EntityPlayer rowerNearby() {
                return BoatRegistry
                    .getPlayerDriver(BoatRegistry.findMovingBoat(mob.worldObj, mob.boundingBox.expand(5, 5, 5)));
            }

            @Override
            protected Entity boatOf(EntityPlayer player) {
                return BoatRegistry.getPassengerBoat(player);
            }
        };
    }

    protected static <E extends EntityOceanPredator> TargetGoals.NearestAttackable<E, EntityCatfish> largeCatfish(
        String path) {
        return new TargetGoals.NearestAttackable<>(
            path,
            WATER,
            EntityCatfish.class,
            10,
            false,
            fish -> fish.getCatfishSize() == 2);
    }

    protected double biteReachSquared(EntityLivingBase target) {
        return width * width + target.width;
    }

    protected void predatorAttributes(double health, double speed, double range, double resistance, double damage) {
        attributes(health, speed, range, resistance);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(damage);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(VARIANT, (byte) 0);
    }

    protected int rollSkin() {
        return 0;
    }

    public boolean alternateTexture() {
        return dataWatcher.getWatchableObjectByte(VARIANT) != 0;
    }

    public String textureName() {
        return skins[dataWatcher.getWatchableObjectByte(VARIANT)];
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        dataWatcher.updateObject(VARIANT, (byte) rollSkin());
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Texture", textureName());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        String saved = tag.getString("Texture");
        int variant = 0;
        for (int i = 1; i < skins.length; i++) if (skins[i].equals(saved)) variant = i;
        dataWatcher.updateObject(VARIANT, (byte) variant);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    private boolean peacefulMonster() {
        return this instanceof IMob && worldObj.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    @Override
    public boolean getCanSpawnHere() {
        return !peacefulMonster() && super.getCanSpawnHere();
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && peacefulMonster()) {
            setDead();
            return;
        }
        super.onUpdate();
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        triggerAnim("attacking", "attack");
        return target.attackEntityFrom(
            DamageSource.causeMobDamage(this),
            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
    }

    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking();
    }

    protected abstract void contact(EntityPlayer player);

    @Override
    public final void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || !isEntityAlive()
            || player.capabilities.isCreativeMode
            || blocksContact(player)
            || worldObj
                .isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
            || rand.nextFloat() >= .05F) return;
        contact(player);
        triggerAnim("attacking", "attack");
    }

    // Vanilla already grants this for IMob kills. The original also grants it for the neutral sharks.
    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!(this instanceof IMob) && !(this instanceof EntityGulperEel)
            && !worldObj.isRemote
            && source.getEntity() instanceof EntityPlayer)
            ((EntityPlayer) source.getEntity()).triggerAchievement(AchievementList.killEnemy);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
        int teeth = 1;
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) teeth += 2;
        dropItem(SeaMonstersItems.TOOTH, teeth);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 6 : 3);
        dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 5 : 2);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(
            new AnimationController<EntityOceanPredator>("attacking", 4, test -> PlayState.STOP)
                .triggerableAnim("attack", attack));
    }
}
