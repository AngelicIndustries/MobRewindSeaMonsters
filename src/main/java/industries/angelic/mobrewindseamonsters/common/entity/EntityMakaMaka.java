package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;

public final class EntityMakaMaka extends EntitySeafloor implements IMob {

    public static final Behavior<EntityMakaMaka> BEHAVIOR = bottom(
        ModernGoals.<EntityMakaMaka>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityPlayer.class, false))
            .add(4, "crab", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityCrab.class, false))
            .add(5, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaSludge.class, false))
            .add(6, "megastar", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityMegastar.class, false))
            .add(7, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaPickle.class, false))
            .add(8, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityBlobfish.class, false)),
        EntitySeafloor.<EntityMakaMaka>strikes(0.0));

    public EntityMakaMaka(World world) {
        super(
            world,
            "maka_maka",
            FishSounds.DOMAIN + ":entity.guardian.hurt_land",
            FishSounds.DOMAIN + ":entity.guardian.death_land",
            0.8f,
            2.1f,
            5,
            5,
            false,
            true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 0, 10, 1, 7);
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":entity.guardian.ambient_land";
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking();
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 5.0f);
        playSound(FishSounds.DOMAIN + ":entity.slime.attack", .8F, 1);
    }

    private int debrisTicks;

    static void debris(EntitySeafloor form) {
        int x = MathHelper.floor_double(form.posX), y = MathHelper.floor_double(form.posY),
            z = MathHelper.floor_double(form.posZ);
        World world = form.worldObj;
        Block floor = world.getBlock(x, y - 1, z);
        if (!floor.getMaterial()
            .isSolid()) return;
        int block = Block.getIdFromBlock(floor) | world.getBlockMetadata(x, y - 1, z) << 12;
        for (int dy = -1; dy <= 1; dy++) world.playAuxSFX(2001, x, y + dy, z, block);
    }

    private int emergeTicks;

    // Each form starts with its own full health. Keep the player's name tag and the no-despawn flag.
    static boolean replace(EntityOceanFish from, EntityOceanFish next, double height) {
        if (from.isDead || from.worldObj.isRemote) return false;
        next.setLocationAndAngles(from.posX, from.posY + height, from.posZ, from.rotationYaw, 0);
        if (from.hasCustomNameTag()) next.setCustomNameTag(from.getCustomNameTag());
        if (from.isNoDespawnRequired()) next.func_110163_bv();
        if (!from.worldObj.spawnEntityInWorld(next)) return false;
        from.setDead();
        return true;
    }

    void emerge() {
        emergeTicks = 1;
        debris(this);
        debrisTicks = 20;
        playSound(FishSounds.DOMAIN + ":entity.elder_guardian.ambient_land", 1, .6F);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (debrisTicks > 0 && --debrisTicks % 5 == 0) debris(this);
        if (emergeTicks > 0 && --emergeTicks == 0) triggerAnim("emerging", "spawn");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(
            new AnimationController<EntityMakaMaka>("emerging", 0, test -> PlayState.STOP).triggerableAnim(
                "spawn",
                RawAnimation.begin()
                    .thenPlay("animation.maka_maka.spawn")));
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 6.25;
    }

    @Override
    public void onKillEntity(EntityLivingBase victim) {
        super.onKillEntity(victim);
        if (worldObj.isRemote || !isEntityAlive()) return;
        EntityMakaMakaInGround hidden = new EntityMakaMakaInGround(worldObj);
        if (replace(this, hidden, 0)) hidden.bury();
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!worldObj.isRemote && replace(this, new EntityMakaMakaSwim(worldObj), 1.5)) {
            for (int i = 0; i < 3; i++) playSound(FishSounds.DOMAIN + ":block.gravel.hit", .8F, .5F);
        }
    }
}
