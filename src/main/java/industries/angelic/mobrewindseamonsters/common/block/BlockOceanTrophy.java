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

/** Metadata runs north, east, south, west, then up and down for the skull. */
public final class BlockOceanTrophy extends Block {

    public int renderId = -1;
    private static final int[][] JAW = { { -13, 0, 12, -3, 24, 16 }, { 18, 0, 12, 29, 24, 16 }, { -6, 0, 2, 22, 6, 7 },
        { -6, 26, 2, 22, 32, 7 } };

    private static final int[][] SKULL = { { 1, 0, 2, 15, 17, 16 }, { 0, 0, 1, 14, 17, 15 }, { 1, 0, 0, 15, 17, 14 },
        { 2, 0, 1, 16, 17, 15 }, { 1, 0, 0, 15, 14, 17 }, { 1, 2, -1, 15, 16, 16 } };

    private final String name;
    private final boolean skull;

    public BlockOceanTrophy(String name, boolean skull) {
        super(Material.rock);
        this.name = name;
        this.skull = skull;
        setBlockName(name);
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(skull ? 5 : 2);
        if (skull) setHarvestLevel("pickaxe", 0);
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
        blockIcon = icons.registerIcon(ThirdPartyAssets.has("thalassophobia") ? "thalassophobia:" + name : "stone");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return skull ? null : ThirdPartyAssets.has("thalassophobia") ? "thalassophobia:megalodon_jaw_item" : "bone";
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("rawtypes")
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        if (ThirdPartyAssets.has("thalassophobia")) super.getSubBlocks(item, tab, list);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw / 90.0 + .5) & 3;
        if (skull) {
            net.minecraft.util.Vec3 look = placer.getLookVec();
            if (Math.abs(look.yCoord) > Math.max(Math.abs(look.xCoord), Math.abs(look.zCoord)))
                facing = look.yCoord < 0 ? 4 : 5;
        }
        world.setBlockMetadataWithNotify(x, y, z, facing, 2);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB area, List boxes,
        Entity entity) {
        int facing = world.getBlockMetadata(x, y, z) & 3;
        if (skull) {
            int[] b = SKULL[world.getBlockMetadata(x, y, z) % 6];
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                x + b[0] / 16.,
                y + b[1] / 16.,
                z + b[2] / 16.,
                x + b[3] / 16.,
                y + b[4] / 16.,
                z + b[5] / 16.);
            if (box.intersectsWith(area)) boxes.add(box);
            return;
        }
        for (int[] b : JAW) {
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
