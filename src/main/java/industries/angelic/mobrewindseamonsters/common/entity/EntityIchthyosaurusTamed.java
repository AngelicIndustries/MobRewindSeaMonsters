package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityIchthyosaurusTamed extends EntityIchthyosaur {

    public static final Behavior<EntityIchthyosaurusTamed> BEHAVIOR = hunter(
        ModernGoals.<EntityIchthyosaurusTamed>targetSelector(),
        ModernGoals.<EntityIchthyosaurusTamed>goalSelector()
            .add(
                1,
                "tempt",
                p -> new TemptGoal<>(
                    p,
                    WATER,
                    1,
                    stack -> stack != null && stack.getItem() == SeaMonstersItems.RAW_GLOW_FISH,
                    false))
            .add(2, "panic", p -> new PanicGoal<>(p, WATER, 20))
            .add(5, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))
            .add(6, "boat", EntityOceanPredator::followBoat)).build();

    public EntityIchthyosaurusTamed(World world) {
        super(world, "ichthyosaurus_saddle");
    }

    @Override
    protected void dropCatch() {
        super.dropCatch();
        dropItem(Items.saddle, 1);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return super.getMountedYOffset() - .1;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (super.interact(player)) return true;
        if (!isEntityAlive() || riddenByEntity != null
            || player.isSneaking()
            || player.getHeldItem() != null && player.getHeldItem()
                .getItem() == Items.name_tag)
            return false;
        if (!worldObj.isRemote) player.mountEntity(this);
        return true;
    }

    @Override
    protected void travelUnderwater(float strafe, float forward) {
        if (!(riddenByEntity instanceof EntityPlayer)) {
            super.travelUnderwater(strafe, forward);
            return;
        }
        // C0CPacketInput supplies forward input. Pitch steers depth without a custom packet.
        EntityPlayer rider = (EntityPlayer) riddenByEntity;
        rotationYaw = rotationYawHead = renderYawOffset = rider.rotationYaw;
        rotationPitch = rider.rotationPitch * .5F;
        double yaw = Math.toRadians(rotationYaw), pitch = Math.toRadians(rider.rotationPitch);
        double drive = MathHelper.clamp_float(rider.moveForward, -1, 1);
        double horizontal = drive * Math.cos(pitch) * .36;
        motionX = -Math.sin(yaw) * horizontal;
        motionZ = Math.cos(yaw) * horizontal;
        motionY = -Math.sin(pitch) * drive * .3;
        moveEntity(motionX, motionY, motionZ);
        motionX = motionY = motionZ = 0;
    }
}
