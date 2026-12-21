package industries.angelic.mobrewindseamonsters.client.render;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;

final class MultipartDebug {

    private MultipartDebug() {}

    static void draw(Entity entity, double x, double y, double z, float partialTicks) {
        if (RenderManager.debugBoundingBox && !entity.isInvisible() && entity.getParts() != null) {
            com.geckolib.renderer.base.GlStateSnapshot state = com.geckolib.renderer.base.GlStateSnapshot.capture();
            try {
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LIGHTING);
                double px = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
                double py = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
                double pz = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
                for (Entity part : entity.getParts()) if (part.canBeCollidedWith()) RenderGlobal
                    .drawOutlinedBoundingBox(part.boundingBox.getOffsetBoundingBox(x - px, y - py, z - pz), 0x66FFFF);
            } finally {
                state.restore();
            }
        }
    }
}
