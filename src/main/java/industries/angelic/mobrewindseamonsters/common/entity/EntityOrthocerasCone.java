package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityOrthocerasCone extends EntityDisplayFossil {

    public EntityOrthocerasCone(World world) {
        super(world, "orthoceras_cone", 1, 1);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.ORTHOCERAS_CONE;
    }

    @Override
    public void onPlaced() {
        playSound(FishSounds.DOMAIN + ":" + FishSounds.BONE_PLACE, 1, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (!player.isSneaking()) return super.interact(player);
        if (!player.canPlayerEdit(
            MathHelper.floor_double(posX),
            MathHelper.floor_double(posY),
            MathHelper.floor_double(posZ),
            1,
            player.getHeldItem())) return false;
        if (!worldObj.isRemote) {
            setRotation(rotationYaw + 45, 0);
            rotationYawHead = renderYawOffset = rotationYaw;
            positionParts();
            onPlaced();
        }
        return true;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        motionX = motionY = motionZ = 0;
    }
}
