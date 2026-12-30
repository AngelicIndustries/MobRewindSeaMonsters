package industries.angelic.mobrewindseamonsters.client.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/** The original additive layer ignores alpha. Angelica's spider-eye pass multiplies the bulb by 52/255. */
final class AnglerLure extends AbstractTexture {

    private static final ResourceLocation MASK = new ResourceLocation("mobrewindseamonsters", "dynamic/angler_lure");
    private final ResourceLocation source;

    private AnglerLure(ResourceLocation source) {
        this.source = source;
    }

    static ResourceLocation texture(ResourceLocation source) {
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        if (textures.getTexture(MASK) == null && !textures.loadTexture(MASK, new AnglerLure(source))) return source;
        return MASK;
    }

    @Override
    public void loadTexture(IResourceManager resources) throws IOException {
        BufferedImage image;
        try (InputStream input = resources.getResource(source)
            .getInputStream()) {
            image = ImageIO.read(input);
        }
        if (image == null) throw new IOException("Unreadable mask " + source);
        // Only correct the original bulb color. Leave transparent pixels and custom pack colors alone.
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            if (image.getRGB(x, y) == 0x349EC7D3) image.setRGB(x, y, 0xFF9EC7D3);
        }
        TextureUtil.uploadTextureImage(getGlTextureId(), image);
    }
}
