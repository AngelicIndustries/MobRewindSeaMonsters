package industries.angelic.mobrewindseamonsters.common.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import industries.angelic.mobrewindseamonsters.common.entity.EntityDisplayFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthocerasCone;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class ItemDisplayFossil extends ItemThirdPartyAsset {

    private final java.util.function.Function<World, EntityDisplayFossil> factory;

    public ItemDisplayFossil(String name, java.util.function.Function<World, EntityDisplayFossil> factory) {
        super(name);
        this.factory = factory;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx,
        float hy, float hz) {
        if (!ThirdPartyAssets.has("thalassophobia") || !world.canMineBlock(player, x, y, z)
            || !player.canPlayerEdit(x, y, z, side, stack)) return false;
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        int sx = x + direction.offsetX, sy = y + direction.offsetY, sz = z + direction.offsetZ;
        if (!player.canPlayerEdit(sx, sy, sz, side, stack)) return false;
        EntityDisplayFossil fossil = factory.apply(world);
        boolean cone = fossil instanceof EntityOrthocerasCone;
        if (cone && !world.isAirBlock(sx, sy, sz)
            && world.getBlock(sx, sy, sz)
                .getMaterial() != net.minecraft.block.material.Material.water)
            return false;
        fossil.setLocationAndAngles(sx + .5, sy, sz + .5, cone ? 0 : Math.round(player.rotationYaw / 90) * 90, 0);
        if (!world.getCollidingBoundingBoxes(fossil, fossil.boundingBox)
            .isEmpty()) return false;
        fossil.renderYawOffset = fossil.rotationYawHead = fossil.rotationYaw;
        if (!world.isRemote) {
            if (!world.spawnEntityInWorld(fossil)) return false;
            fossil.onPlaced();
            if (!player.capabilities.isCreativeMode) stack.stackSize--;
        }
        return true;
    }
}
