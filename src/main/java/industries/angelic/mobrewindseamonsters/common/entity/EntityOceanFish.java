package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.MobLocomotion;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** Swimmers sharing Thalassophobia's water controller and delayed stranding damage. */
public abstract class EntityOceanFish extends EntityWaterMob implements GeoEntity {

    protected static final NavProfile WATER = NavProfile.of(Free.swimmer());

    protected static <E extends EntityOceanFish> Behavior<E> swimming(double cruise, double panic) {
        return EntityOceanFish.<E>swimmer(cruise, panic)
            .build();
    }

    /** Panic is optional. A Tuna only has the random swim goal. */
    protected static <E extends EntityOceanFish> Behavior.Builder<E> swimmer(double cruise, double panic) {
        ModernGoals.Builder<E> goals = ModernGoals.<E>goalSelector()
            .add(1, "swim", path -> new RandomSwimmingGoal<>(path, WATER, cruise, 40));
        if (panic > 0) goals.add(2, "panic", path -> new PanicGoal<>(path, WATER, panic));
        return Behavior.builder(Nodes.parallel("ai", goals.build(), ModernGoals.controls()))
            .motor((body, behavior) -> new OceanFishMotor(body))
            .headAlongBody();
    }

    // Unlike the larger passive fish, panic interrupts a random swim.
    protected static <E extends EntityOceanFish> Behavior<E> timidSwimmer() {
        return Behavior.builder(
            Nodes.parallel(
                "ai",
                ModernGoals.<E>goalSelector()
                    .add(2, "panic", p -> new PanicGoal<>(p, WATER, 1.2))
                    .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
                    .build(),
                ModernGoals.controls()))
            .motor((body, behavior) -> new OceanFishMotor(body))
            .headAlongBody()
            .build();
    }

    private AnimatableInstanceCache cache;
    private final RawAnimation swim, idle;
    private final String hurtSound, deathSound;
    private final boolean swimsAtRest;
    private final int armor;
    private int dryTicks, swimTicks;
    private int reelingUntil;
    private boolean killedByPlayer;

    protected EntityOceanFish(World world, String id, FishSounds sounds, float width, float height, int armor, int xp) {
        this(
            world,
            id,
            FishSounds.DOMAIN + ":" + sounds.hurt,
            FishSounds.DOMAIN + ":" + sounds.death,
            width,
            height,
            armor,
            xp);
    }

    protected EntityOceanFish(World world, String id, String hurtSound, String deathSound, float width, float height,
        int armor, int xp) {
        super(world);
        setSize(width, height);
        this.hurtSound = hurtSound;
        this.deathSound = deathSound;
        this.armor = armor;
        experienceValue = xp;
        swimsAtRest = "swordfish".equals(id) || "narwhal".equals(id) || "whale_shark".equals(id);
        swim = RawAnimation.begin()
            .thenLoop("animation." + id + ".swim");
        idle = RawAnimation.begin()
            .thenLoop("animation." + id + ".idle");
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    protected void attributes(double health, double speed, double range, double resistance) {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(health);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(range);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(resistance);
    }

    // The tropical fish and salmon ambient events have no clips in 1.20.1.
    @Override
    protected String getHurtSound() {
        return hurtSound;
    }

    @Override
    protected String getDeathSound() {
        return deathSound;
    }

    @Override
    public int getTotalArmorValue() {
        return armor;
    }

    protected final float modernArmor(DamageSource source, float damage) {
        if (source.isUnblockable()) return damage;
        float armor = getTotalArmorValue();
        float effective = MathHelper.clamp_float(armor - damage * .5F, armor * .2F, 20);
        return damage * (1 - effective / 25);
    }

    @Override
    public boolean handleWaterMovement() {
        // Vanilla trims .4 off each end. On thin swimmers that inverts the water
        // probe and can report dry land even in the middle of a water column.
        if (height > .802F) return super.handleWaterMovement();
        inWater = worldObj.handleMaterialAcceleration(boundingBox.contract(.001, .001, .001), Material.water, this);
        if (inWater) {
            fallDistance = 0;
            extinguish();
        }
        return inWater;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        return ThirdPartyAssets.has("thalassophobia") && worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water
            && worldObj.getBlock(x, y + 1, z)
                .getMaterial() == Material.water
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (worldObj.isRemote) {
            // The tracker supplies positions. Never apply the last server velocity a second time.
            motionX = motionY = motionZ = 0;
        } else if (isInWater()) {
            travelUnderwater(strafe, forward);
        } else {
            swimTicks = 0;
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        MobLocomotion.updateHorizontalGait(this);
        // Bridge the two quiet ticks between tracker updates without restarting the blend.
        swimTicks = SwimAnimation.speed(this) > 0 ? 3 : Math.max(0, swimTicks - 1);
    }

    protected void travelUnderwater(float strafe, float forward) {
        // Apply through normal travel so the bed and the rear clearance guard can stop a dive.
        if (isEntityAlive() && shouldSubmerge()) motionY = Math.min(motionY, -.1);
        moveEntity(motionX, motionY, motionZ);
        double drag = waterDrag();
        motionX *= drag;
        motionY = motionY * .8 - .005;
        motionZ *= drag;
    }

    protected double waterDrag() {
        return .8;
    }

    protected RawAnimation movementClip() {
        return isInWater() && (swimsAtRest || swimTicks > 0) ? swim : idle;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return experienceValue;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source != DamageSource.drown && super.attackEntityFrom(source, amount);
    }

    /**
     * Knockback scaled down by the resistance, as in 1.20.1, where the resistances come from. 1.7.10 rolls it as a
     * chance to ignore the hit instead, so a barracuda ignored half of them. A hit stops the fish's own swimming, and
     * {@link OceanFishMotor} holds its strokes for a few ticks: halving the speed of a charge, as land mobs do, left
     * the knockback of a fast swimmer near zero. The roll's random draw stays, so seeded behavior doesn't change.
     */
    @Override
    public void knockBack(Entity attacker, float unused, double x, double z) {
        double strength = .4
            * (1 - getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue());
        double length = Math.sqrt(x * x + z * z);
        rand.nextDouble();
        if (strength <= 0 || length < 1e-4) return;
        isAirBorne = true;
        reelingUntil = ticksExisted + 5;
        motionX = -x / length * strength;
        if (onGround) motionY = Math.min(.4, motionY / 2 + strength);
        motionZ = -z / length * strength;
    }

    /** Whether it is still drifting from a knockback. */
    public boolean reeling() {
        return ticksExisted < reelingUntil;
    }

    protected boolean takesStrandingDamage() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (ridingEntity != null) mountEntity(null);
        if (!takesStrandingDamage()) return;
        if (isInWater()) {
            dryTicks = 0;
            if (isPotionActive(Potion.wither)) removePotionEffect(Potion.wither.id);
        } else if (worldObj
            .isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
                addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 3, 100, true));
                // One counter per animal instead of scheduling a callback on every dry tick.
                if (dryTicks < 200) dryTicks++;
                else addPotionEffect(new PotionEffect(Potion.wither.id, 20, 1, true));
            }
    }

    /** Species that also keep extra water overhead away from players. */
    protected int surfaceOffset() {
        return 0;
    }

    private boolean shouldSubmerge() {
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(boundingBox.minY),
            z = MathHelper.floor_double(posZ);
        // Neutral buoyancy can strand a swimmer above the highest valid water node.
        // Check both its actual top and the rounded height used by Free.swimmer().
        int top = Math.max(
            MathHelper.floor_double(boundingBox.maxY - .001),
            MathHelper.floor_double(boundingBox.minY + .5) + Ground.cells(height) - 1);
        int above = surfaceOffset();
        boolean exposed = worldObj.isAirBlock(x, top, z);
        if (!exposed && (above == 0 || !worldObj.isAirBlock(x, y + above, z))) return false;
        if (worldObj.getBlock(x, y - 1, z)
            .getMaterial() != Material.water) return false;
        return exposed || worldObj.getClosestPlayerToEntity(this, 30) == null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("DryTicks", dryTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dryTicks = MathHelper.clamp_int(tag.getInteger("DryTicks"), 0, 200);
    }

    @Override
    public void onDeath(DamageSource source) {
        killedByPlayer = source.getEntity() instanceof EntityPlayer;
        super.onDeath(source);
    }

    @Override
    protected final void dropFewItems(boolean recentlyHit, int looting) {
        if (killedByPlayer) dropCatch();
        dropTrophies();
    }

    protected void dropTrophies() {}

    protected final int bonus(int amount) {
        return rand.nextFloat() < .7F ? amount : 0;
    }

    protected abstract void dropCatch();

    /** Sunfish and Oarfish have the same drop rolls. */
    protected final void dropSunfishCatch() {
        int meat = 1;
        for (int i = 0; i < 4; i++) if (rand.nextFloat() < .6F) meat++;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
        if (rand.nextFloat() < .8F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (rand.nextFloat() < .8F) dropItem(Items.bone, 1);
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<EntityOceanFish>("movement", 4, test -> {
            RawAnimation clip = movementClip();
            return clip == null ? com.geckolib.animation.object.PlayState.STOP : test.setAndContinue(clip);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        // Salamander registers controllers immediately. Wait until the subclass has initialized its attack clip.
        if (cache == null) cache = GeckoLibUtil.createInstanceCache(this);
        return cache;
    }
}
