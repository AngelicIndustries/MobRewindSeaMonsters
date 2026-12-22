package industries.angelic.mobrewindseamonsters.client.render;

import java.io.Reader;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDisplayFossil;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class RenderDisplayFossil extends GeoEntityRenderer<EntityDisplayFossil> {

    private final FossilModel display;
    private final RenderLiving placeholder = new RenderLiving(new ModelBiped(), 2) {

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return new ResourceLocation("textures/entity/skeleton/skeleton.png");
        }

        @Override
        protected void preRenderCallback(EntityLivingBase entity, float partial) {
            org.lwjgl.opengl.GL11.glScalef(3, 3, 3);
        }
    };

    public RenderDisplayFossil(String name, float shadow) {
        this(name, name, 1, shadow);
    }

    public RenderDisplayFossil(String name, String skin, float scale, float shadow) {
        this(new FossilModel(name, skin), shadow);
        withScale(scale);
    }

    private RenderDisplayFossil(FossilModel display, float shadow) {
        super(display, shadow);
        this.display = display;
    }

    private static final class FossilModel extends GeoModel<EntityDisplayFossil> {

        private final String name;
        private final ResourceLocation key, texture;
        private boolean loaded;
        private BakedGeoModel model;
        private BakedAnimations animations = BakedAnimations.empty();

        private FossilModel(String name, String skin) {
            this.name = name;
            key = new ResourceLocation("thalassophobia", name);
            texture = new ResourceLocation("thalassophobia", "textures/entities/" + skin + ".png");
        }

        @Override
        public ResourceLocation getModelResource(EntityDisplayFossil mob) {
            return key;
        }

        @Override
        public ResourceLocation getAnimationResource(EntityDisplayFossil mob) {
            return key;
        }

        @Override
        public ResourceLocation getTextureResource(EntityDisplayFossil mob) {
            return texture;
        }

        @Override
        public BakedGeoModel getBakedModel(ResourceLocation location) {
            load();
            return model;
        }

        @Override
        public BakedAnimations getBakedAnimations(EntityDisplayFossil mob) {
            load();
            return animations;
        }

        @Override
        public Animation getBakedAnimation(EntityDisplayFossil mob, String name) {
            return getBakedAnimations(mob).getAnimation(name);
        }

        private void load() {
            if (loaded) return;
            loaded = true;
            try (Reader geometry = ThirdPartyAssets.open("thalassophobia", "geo/" + name + ".geo.json");
                Reader animation = ThirdPartyAssets.open("thalassophobia", "animations/" + name + ".animation.json")) {
                if (geometry == null || animation == null) return;
                GeckoLibGsonLoader loader = new GeckoLibGsonLoader();
                model = loader.loadModel(new ResourceLocation("thalassophobia", "geo/" + name + ".geo.json"), geometry);
                animations = loader.loadAnimations(animation);
            } catch (Exception failure) {
                model = null;
                MobRewindSeaMonsters.LOG.error("Cannot load " + name, failure);
            }
        }

    }

    @Override
    public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
        // Keep the saved entity recoverable even when its optional original jar has been removed.
        display.load();
        if (display.model != null) {
            super.doRender(entity, x, y, z, yaw, partialTicks);
            MultipartDebug.draw(entity, x, y, z, partialTicks);
        } else {
            placeholder.setRenderManager(RenderManager.instance);
            placeholder.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }
}
