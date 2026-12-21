package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBathotrap extends EntitySeafloor implements IMob {

    public static final Behavior<EntityBathotrap> BEHAVIOR = bottom(
        ModernGoals.<EntityBathotrap>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityPlayer.class, false))
            .add(4, "crab", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityCrab.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGoldfish.class, false))
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGlowFish.class, false))
            .add(7, "panderodus", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityPanderodus.class, false))
            .add(8, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityEurypterid.class, false))
            .add(
                9,
                "cookieCutterShark",
                p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityCookieCutterShark.class, false))
            .add(10, "octus", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityOctus.class, false)),
        EntitySeafloor.<EntityBathotrap>strikes(0.0));

    public EntityBathotrap(World world) {
        super(
            world,
            "bathotrap",
            FishSounds.DOMAIN + ":entity.guardian.hurt",
            FishSounds.DOMAIN + ":entity.guardian.death",
            0.8f,
            1.3f,
            5,
            5,
            false,
            true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 0, 4, 1, 5);
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":entity.guardian.ambient";
    }

    @Override
    protected boolean takesStrandingDamage() {
        return true;
    }

    private final RawAnimation dying = RawAnimation.begin()
        .thenPlay("animation.bathotrap.death");

    @Override
    protected RawAnimation movementClip() {
        return isEntityAlive() ? super.movementClip() : dying;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!isEntityAlive() || !isInWater()) return;
        if (worldObj.isRemote) {
            for (int i = 0; i < 10; i++) worldObj.spawnParticle(
                "bubble",
                posX + rand.nextGaussian() * 4,
                posY + .3 + rand.nextGaussian() * 4,
                posZ + rand.nextGaussian() * 4,
                0,
                .01,
                0);
            return;
        }
        AxisAlignedBB catchArea = AxisAlignedBB
            .getBoundingBox(posX - 5, posY - 5, posZ - 5, posX + 5, posY + 5, posZ + 5);
        for (Object o : worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(12, 12, 12))) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase victim = (EntityLivingBase) o;
            if (!victim.isEntityAlive() || !victim.isInWater()) continue;
            double dx = posX - victim.posX, dy = posY - victim.posY, dz = posZ - victim.posZ;
            if (victim instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) victim;
                if (player.theItemInWorldManager.getGameType() != WorldSettings.GameType.SURVIVAL
                    || player.capabilities.disableDamage
                    || player.ridingEntity != null) continue;
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance > 12 || distance < .001) continue;
                // Move each diver independently. Velocity keeps solid block collision and camera control.
                pull(player, dx, dy, dz, .1 / Math.max(.1, distance));
                player.velocityChanged = true;
            } else if (victim.boundingBox.intersectsWith(catchArea)
                && (victim instanceof EntityOctus || victim instanceof EntityGlowFish
                    || victim instanceof EntityCrab
                    || victim instanceof EntityPanderodus
                    || victim instanceof EntityEurypterid
                    || victim instanceof EntityGoldfish
                    || victim instanceof EntityCookieCutterShark)) {
                        pull(victim, dx, dy, dz, 1.0 / 23);
                    }
        }
    }

    private static void pull(Entity victim, double x, double y, double z, double scale) {
        victim.motionX = x * scale;
        victim.motionY = y * scale;
        victim.motionZ = z * scale;
    }

    private int pair() {
        return rand.nextFloat() < .7F ? 2 : 1;
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .2F) entityDropItem(new ItemStack(Items.fish, 1, 3), 0);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .2F) entityDropItem(new ItemStack(Items.fish, pair(), 2), 0);
        if (rand.nextFloat() < .2F) entityDropItem(new ItemStack(Items.fish, 1, 1), 0);
        if (rand.nextFloat() < .2F) entityDropItem(new ItemStack(Items.fish, pair(), 1), 0);
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .6F) {
            dropItem(SeaMonstersItems.FISH_SCALE, pair());
            if (i == 2 && rand.nextFloat() < .7F) dropItem(SeaMonstersItems.FISH_SCALE, pair());
        }
        if (rand.nextFloat() < .3F) dropItem(SeaMonstersItems.RAW_GLOW_FISH, pair());
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .3F) dropItem(Items.fish, pair());
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.TOOTH, 2);
        if (rand.nextFloat() < .5F) dropItem(SeaMonstersItems.TOOTH, 2);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.TOOTH, 2);
        if (rand.nextFloat() < .01F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
        if (rand.nextFloat() < .08F) dropItem(SeaMonstersItems.SHELL, 1);
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .08F) dropItem(SeaMonstersItems.PEARL, 1);
    }
}
