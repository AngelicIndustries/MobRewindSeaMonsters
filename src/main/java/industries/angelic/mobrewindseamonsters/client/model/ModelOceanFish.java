package industries.angelic.mobrewindseamonsters.client.model;

import java.io.Reader;

import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.model.GeoModel;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** One lazy bake per species. Dep Ensurer's jar is outside Salamander's resource pack scan. */
public final class ModelOceanFish extends GeoModel<EntityOceanFish> {

    private static final ResourceLocation MANTA_ALT = new ResourceLocation(
        "thalassophobia",
        "textures/entities/manta1.png");
    private final ResourceLocation geometry, clips, texture;
    private BakedGeoModel model;
    private BakedAnimations animations = BakedAnimations.empty();
    private boolean loaded;

    public ModelOceanFish(String id) {
        geometry = new ResourceLocation("thalassophobia", "geo/" + id + ".geo.json");
        clips = new ResourceLocation("thalassophobia", "animations/" + id + ".animation.json");
        texture = new ResourceLocation("thalassophobia", "textures/entities/" + id + ".png");
    }

    private void load() {
        if (loaded) return;
        loaded = true;
        try (Reader geo = ThirdPartyAssets.open("thalassophobia", geometry.getResourcePath());
            Reader anim = ThirdPartyAssets.open("thalassophobia", clips.getResourcePath())) {
            if (geo == null || anim == null) return;
            GeckoLibGsonLoader loader = new GeckoLibGsonLoader();
            animations = loader.loadAnimations(anim);
            model = loader.loadModel(geometry, geo);
        } catch (Exception failure) {
            MobRewindSeaMonsters.LOG.error("Cannot load " + geometry, failure);
        }
    }

    @Override
    public ResourceLocation getModelResource(EntityOceanFish fish) {
        return geometry;
    }

    @Override
    public ResourceLocation getTextureResource(EntityOceanFish fish) {
        return fish instanceof EntityManta && ((EntityManta) fish).alternateTexture() ? MANTA_ALT : texture;
    }

    @Override
    public ResourceLocation getAnimationResource(EntityOceanFish fish) {
        return clips;
    }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation location) {
        load();
        return model;
    }

    @Override
    public BakedAnimations getBakedAnimations(EntityOceanFish fish) {
        load();
        return animations;
    }

    @Override
    public Animation getBakedAnimation(EntityOceanFish fish, String name) {
        return getBakedAnimations(fish).getAnimation(name);
    }

    @Override
    public void setCustomAnimations(EntityOceanFish fish, long instanceId, ModelPose pose, float partialTicks) {
        float pitch = fish.prevRotationPitch + (fish.rotationPitch - fish.prevRotationPitch) * partialTicks;
        float head = fish.prevRotationYawHead
            + net.minecraft.util.MathHelper.wrapAngleTo180_float(fish.rotationYawHead - fish.prevRotationYawHead)
                * partialTicks;
        float body = fish.prevRenderYawOffset
            + net.minecraft.util.MathHelper.wrapAngleTo180_float(fish.renderYawOffset - fish.prevRenderYawOffset)
                * partialTicks;
        // The model faces -Z. A positive Minecraft pitch lowers the nose and a positive yaw turns it toward -X.
        pose.get("all")
            .ifPresent(
                root -> root.setRotation(
                    (float) Math.toRadians(-pitch),
                    (float) Math.toRadians(net.minecraft.util.MathHelper.wrapAngleTo180_float(body - head)),
                    root.getRotZ()));
    }
}
