package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityHammerheadShark;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityTusoteuthis extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityTusoteuthis> BEHAVIOR = longBody(
        hunter(
            EntityOceanPredator.<EntityTusoteuthis>targets(false, 3)
                .add(
                    4,
                    "colossoteus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityColossoteus.class, false))
                .add(
                    5,
                    "babyColossoteus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBabyColossoteus.class, false))
                .add(6, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
                .add(7, "shark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityShark.class, false))
                .add(8, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false))
                .add(
                    9,
                    "baskingShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBaskingShark.class, false))
                .add(10, "bullShark", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBullShark.class, false))
                .add(
                    11,
                    "hammerheadShark",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHammerheadShark.class, false))
                .add(
                    12,
                    "helicoprion",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityHelicoprion.class, false))
                .add(
                    13,
                    "xiphactinus",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityXiphactinus.class, false))
                .add(14, "archelon", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityArchelon.class, false))
                .add(15, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
                .add(
                    16,
                    "orthoceras",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOrthoceras.class, false))
                .add(
                    17,
                    "anglerfish",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAnglerfish.class, false))
                .add(18, "whale", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityWhale.class, false)),
            EntityOceanPredator.<EntityTusoteuthis>attacks(10)
                .add(19, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))
                .add(20, "boat", EntityOceanPredator::followBoat)),
        9.81,
        21,
        1.1);

    public EntityTusoteuthis(World world) {
        super(
            world,
            "tusoteuthis",
            "tusoteuthis",
            2.0f * 2.5f,
            1.0f * 2.5f,
            5,
            30,
            "tusoteuthis",
            "tusoteuthis2",
            "tusoteuthis3");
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
    protected boolean blockedBelow(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(250, 3, 40, 1, 15);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.tusoteuthis.ambient";
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 10);
        playSound("thalassophobia:entity.tusoteuthis.attack", .8F, 1);
    }

    @Override
    protected int rollSkin() {
        int skin = rand.nextFloat() < .4F ? 1 : 0;
        return rand.nextFloat() < .3F ? 2 : skin;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj instanceof WorldServer && isEntityAlive()
            && source.getEntity() != null
            && !(source.getEntity() instanceof EntityPlayer
                && ((EntityPlayer) source.getEntity()).capabilities.isCreativeMode)
            && rand.nextFloat() < .2F) ink((WorldServer) worldObj);
        return super.attackEntityFrom(source, amount);
    }

    private void ink(WorldServer world) {
        playSound(FishSounds.DOMAIN + ":" + FishSounds.SQUIRT, 1, 1);
        // 1.7 has no squid ink particle. Use small clouds of suspended motes.
        double yaw = Math.toRadians(rotationYaw), pitch = Math.toRadians(rotationPitch);
        for (int i = 0; i < 3; i++) {
            double distance = 8.8 + 2 * i, reach = distance * Math.cos(pitch);
            world.func_147487_a(
                "depthsuspend",
                posX + Math.sin(yaw) * reach,
                posY + .7 + distance * Math.sin(pitch),
                posZ - Math.cos(yaw) * reach,
                i == 0 ? 50 : 100,
                1,
                1,
                1,
                .1);
        }
        AxisAlignedBB near = AxisAlignedBB.getBoundingBox(posX - 8, posY - 8, posZ - 8, posX + 8, posY + 8, posZ + 8);
        if (world.getEntitiesWithinAABB(EntityPlayer.class, near)
            .isEmpty()) return;
        for (Object obj : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) obj;
            if (player.capabilities.isCreativeMode || !player.isEntityAlive() || getDistanceSqToEntity(player) > 100)
                continue;
            world.func_147487_a("depthsuspend", player.posX, player.posY + .7, player.posZ, 60, .5, .5, .5, .1);
            player.addPotionEffect(new PotionEffect(Potion.blindness.id, 300, 0));
        }
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 7 : 4);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
        int ink = (rand.nextFloat() < .7F ? 5 : 0) + (rand.nextFloat() < .7F ? 4 : 0);
        if (ink > 0) entityDropItem(new ItemStack(Items.dye, ink, 0), 0);
    }
}
