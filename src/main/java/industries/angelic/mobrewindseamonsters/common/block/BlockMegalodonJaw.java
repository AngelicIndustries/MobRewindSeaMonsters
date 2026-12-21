package industries.angelic.mobrewindseamonsters.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** One anchor block, four colliders around the open mouth. Metadata runs north, east, south, west. */
public final class BlockMegalodonJaw extends Block {

    public static int renderId = -1;
    private static final int[][] BOUNDS = { { -13, 0, 12, -3, 24, 16 }, { 18, 0, 12, 29, 24, 16 },
        { -6, 0, 2, 22, 6, 7 }, { -6, 26, 2, 22, 32, 7 } };

    public BlockMegalodonJaw() {
        super(Material.rock);
        setBlockName("megalodon_jaw");
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(2);
        setLightOpacity(0);
        setStepSound(soundTypeStone);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        blockIcon = icons
            .registerIcon(ThirdPartyAssets.has("thalassophobia") ? "thalassophobia:megalodon_jaw" : "stone");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return ThirdPartyAssets.has("thalassophobia") ? "thalassophobia:megalodon_jaw_item" : "bone";
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("rawtypes")
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        if (ThirdPartyAssets.has("thalassophobia")) super.getSubBlocks(item, tab, list);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, MathHelper.floor_double(placer.rotationYaw / 90.0 + .5) & 3, 2);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB area, List boxes,
        Entity entity) {
        int facing = world.getBlockMetadata(x, y, z) & 3;
        for (int[] b : BOUNDS) {
            int left = b[0], right = b[3], near = b[2], far = b[5];
            for (int i = 0; i < facing; i++) {
                int oldLeft = left, oldRight = right;
                left = 16 - far;
                right = 16 - near;
                near = oldLeft;
                far = oldRight;
            }
            AxisAlignedBB part = AxisAlignedBB.getBoundingBox(
                x + left / 16.,
                y + b[1] / 16.,
                z + near / 16.,
                x + right / 16.,
                y + b[4] / 16.,
                z + far / 16.);
            if (part.intersectsWith(area)) boxes.add(part);
        }
    }
}
