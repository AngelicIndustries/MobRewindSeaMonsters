package industries.angelic.mobrewindseamonsters.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.mobrewindseamonsters.client.model.TrophyGeometry;
import industries.angelic.mobrewindseamonsters.common.block.BlockOceanTrophy;

public final class TrophyRenderer implements ISimpleBlockRenderingHandler {

    private final TrophyGeometry.Vertex[][] mesh;
    private final int renderId;

    public TrophyRenderer(BlockOceanTrophy block, String name, int facings) {
        block.renderId = renderId = RenderingRegistry.getNextAvailableRenderId();
        mesh = TrophyGeometry.load(name, facings);
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int id) {
        // Only the jaw has a dedicated inventory sprite.
        return mesh.length == 6;
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int id, RenderBlocks renderer) {
        TrophyGeometry.Vertex[] vertices = mesh[0];
        if (vertices.length == 0) return;
        Tessellator tess = Tessellator.instance;
        org.lwjgl.opengl.GL11.glPushMatrix();
        try {
            org.lwjgl.opengl.GL11.glTranslatef(-.5F, -.5F, -.5F);
            tess.startDrawingQuads();
            tess.setNormal(0, 1, 0);
            draw(vertices, block.getIcon(0, 0), 0, 0, 0);
            tess.draw();
        } finally {
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int id,
        RenderBlocks renderer) {
        TrophyGeometry.Vertex[] vertices = mesh[world.getBlockMetadata(x, y, z) % mesh.length];
        if (vertices.length == 0) return renderer.renderStandardBlock(block, x, y, z);
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
        Tessellator tess = Tessellator.instance;
        tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        draw(vertices, icon, x, y, z);
        return true;
    }

    private static void draw(TrophyGeometry.Vertex[] vertices, IIcon icon, int x, int y, int z) {
        Tessellator tess = Tessellator.instance;
        for (TrophyGeometry.Vertex v : vertices) {
            tess.setColorOpaque_F(v.shade, v.shade, v.shade);
            tess.addVertexWithUV(x + v.x, y + v.y, z + v.z, icon.getInterpolatedU(v.u), icon.getInterpolatedV(v.v));
        }
    }
}
