package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityAlphaReaverfish extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityAlphaReaverfish> BEHAVIOR = longBody(
        hunter(
            ModernGoals.<EntityAlphaReaverfish>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
                .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
                .add(
                    4,
                    "babyColossoteus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBabyColossoteus.class, false))
                .add(5, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
                .add(6, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
                .add(
                    7,
                    "leedsichthys",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityLeedsichthys.class, false))
                .add(
                    8,
                    "tusoteuthis",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityTusoteuthis.class, false))
                .add(9, "whale", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityWhale.class, false)),
            EntityOceanPredator.<EntityAlphaReaverfish>attacks(10, 1)
                .add(10, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))
                .add(11, "boat", EntityOceanPredator::followBoat)),
        14.79,
        30,
        2);

    public EntityAlphaReaverfish(World world) {
        super(world, "reaverfish_alpha", "alpha_reaverfish", 6.0F, 4.0F, 15, 100, "reaverfish_alpha");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(700.0, 7.0, 40.0, 3.0, 25.0);
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":entity.elder_guardian.ambient";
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
    protected boolean blockedVertically(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 25;
    }

    @Override
    protected int surfaceOffset() {
        return 4;
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.PEARL, 1);
        dropItem(SeaMonstersItems.FISH_SCALE, 11);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 13 + bonus(8));
        dropItem(SeaMonstersItems.TOOTH, 4 + bonus(6) + bonus(6));
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (worldObj.provider.dimensionId != 0 || !super.getCanSpawnHere()) return false;
        // Avoid searching unloaded chunks across the original 9999-block cube.
        for (Object other : worldObj.loadedEntityList)
            if (other instanceof EntityAlphaReaverfish && other != this && ((Entity) other).isEntityAlive())
                return false;
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(
            new AnimationController<EntityAlphaReaverfish>("voice", 4, test -> PlayState.STOP).triggerableAnim(
                "roar",
                RawAnimation.begin()
                    .thenPlay("animation.reaverfish_alpha.roar")));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (ticksExisted == 2 || rand.nextFloat() < .0005F) {
            playSound("thalassophobia:entity.alpha_reaverfish.roar", 3, 1);
            triggerAnim("voice", "roar");
        }
        if (ticksExisted % 10 != 0) return;
        for (Object obj : worldObj.getEntitiesWithinAABB(
            EntityReaverfish.class,
            AxisAlignedBB.getBoundingBox(posX - 30, posY - 30, posZ - 30, posX + 30, posY + 30, posZ + 30))) {
            EntityReaverfish fish = (EntityReaverfish) obj;
            if (fish.isPotionActive(Potion.regeneration)) continue;
            for (Potion effect : new Potion[] { Potion.regeneration, Potion.damageBoost, Potion.resistance })
                fish.addPotionEffect(new PotionEffect(effect.id, 200, 0, true));
        }
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return false;
    }

    @Override
    protected void contact(EntityPlayer player) {
        // The contact snap only damages nonliving targets such as boats.
        for (Object obj : worldObj
            .getEntitiesWithinAABB(net.minecraft.entity.item.EntityBoat.class, boundingBox.expand(3, 3, 3))) {
            ((Entity) obj).attackEntityFrom(DamageSource.generic, 20);
            playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, .8F);
        }
    }

    private boolean killedByEntity;

    @Override
    public void onDeath(DamageSource source) {
        killedByEntity = source.getEntity() != null;
        super.onDeath(source);
    }

    @Override
    protected void dropTrophies() {
        if (!killedByEntity) return;
        dropItem(SeaMonstersItems.ALPHA_FANG, 1);
        dropItem(SeaMonstersItems.ALPHA_SKULL, 1);
    }
}
