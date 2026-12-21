package industries.angelic.mobrewindseamonsters.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class ElectricSpark extends EntityFX {

    private static final Frame[] FRAMES = new Frame[11];

    // Stitch the original particle directory into the item atlas. Each spark advances independently.
    public static final class Frames {

        @SubscribeEvent
        public void stitch(TextureStitchEvent.Pre event) {
            if (event.map.getTextureType() != 1 || !ThirdPartyAssets.has("thalassophobia")) return;
            for (int i = 0; i < FRAMES.length; i++) {
                Frame frame = new Frame("electricity_" + (i + 1));
                event.map.setTextureEntry(frame.getIconName(), frame);
                FRAMES[i] = frame;
            }
        }
    }

    private static final class Frame extends TextureAtlasSprite {

        private final ResourceLocation path;

        Frame(String name) {
            super("mobrewindseamonsters:" + name);
            path = new ResourceLocation("thalassophobia", "textures/particle/" + name + ".png");
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        @Override
        public boolean load(IResourceManager manager, ResourceLocation location) {
            try (InputStream stream = manager.getResource(path)
                .getInputStream()) {
                loadSprite(new BufferedImage[] { ImageIO.read(stream) }, null, false);
                return false;
            } catch (IOException failure) {
                MobRewindSeaMonsters.LOG.warn("Missing electricity frame " + path, failure);
                return true;
            }
        }
    }

    public static void spawn(EntityLivingBase target, double x, double y, double z, double horizontal,
        double vertical) {
        Minecraft mc = Minecraft.getMinecraft();
        if (FRAMES[0] == null || mc.renderViewEntity == null
            || mc.renderViewEntity.getDistanceSqToEntity(target) > 1024
            || mc.gameSettings.particleSetting == 2) return;
        java.util.Random random = target.getRNG();
        if (mc.gameSettings.particleSetting == 1 && random.nextInt(3) == 0) return;
        mc.effectRenderer.addEffect(
            new ElectricSpark(
                target.worldObj,
                target.posX + x + horizontal * random.nextGaussian(),
                target.boundingBox.minY + y + vertical * random.nextGaussian(),
                target.posZ + z + horizontal * random.nextGaussian()));
    }

    private ElectricSpark(World world, double x, double y, double z) {
        super(world, x, y, z);
        particleMaxAge = FRAMES.length;
        particleScale *= 2;
        noClip = true;
        motionX = rand.nextGaussian() * .1;
        motionY = rand.nextGaussian() * .1;
        motionZ = rand.nextGaussian() * .1;
        setParticleIcon(FRAMES[0]);
    }

    @Override
    public int getFXLayer() {
        return 2;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (particleAge >= FRAMES.length) setDead();
        else setParticleIcon(FRAMES[particleAge]);
    }
}
