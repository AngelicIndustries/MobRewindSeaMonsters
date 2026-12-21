package industries.angelic.mobrewindseamonsters.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.mobrewindseamonsters.client.model.JawGeometry;
import industries.angelic.mobrewindseamonsters.common.block.BlockMegalodonJaw;

public final class MegalodonJawRenderer implements ISimpleBlockRenderingHandler {

    private final JawGeometry.Vertex[][] mesh = JawGeometry.load();

    @Override
    public int getRenderId() {
        return BlockMegalodonJaw.renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int id) {
        return false;
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int id, RenderBlocks renderer) {
        // The inventory item uses its own sprite.
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int id,
        RenderBlocks renderer) {
        JawGeometry.Vertex[] vertices = mesh[world.getBlockMetadata(x, y, z) & 3];
        if (vertices.length == 0) return renderer.renderStandardBlock(block, x, y, z);
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
        Tessellator tess = Tessellator.instance;
        tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        for (JawGeometry.Vertex v : vertices) {
            tess.setColorOpaque_F(v.shade, v.shade, v.shade);
            tess.addVertexWithUV(x + v.x, y + v.y, z + v.z, icon.getInterpolatedU(v.u), icon.getInterpolatedV(v.v));
        }
        return true;
    }
}
