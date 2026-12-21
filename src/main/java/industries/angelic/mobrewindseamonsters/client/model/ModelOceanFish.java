package industries.angelic.mobrewindseamonsters.client.model;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.model.GeoModel;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGoldfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthoceras;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPhantom;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVariantFish;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** One lazy bake per species. Dep Ensurer's jar is outside Salamander's resource pack scan. */
public final class ModelOceanFish extends GeoModel<EntityOceanFish> {

    private final Map<String, ResourceLocation> skins = new HashMap<>();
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
        if (!(fish instanceof EntityVariantFish)) return texture;
        return skins.computeIfAbsent(
            ((EntityVariantFish) fish).textureName(),
            name -> new ResourceLocation("thalassophobia", "textures/entities/" + name + ".png"));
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
        // Both original Megalodon clips carry a constant 3x scale. Keep it through controller transitions.
        if (fish instanceof EntityMegalodon) pose.get("all")
            .ifPresent(root -> root.setScale(3, 3, 3));
        // Preserve authored rotations when applying the turn, including the Anomalocaris lunge.
        boolean bodyRoot = fish instanceof EntityGlowFish || fish instanceof EntityGoldfish
            || fish instanceof EntitySeaPhantom;
        float yaw = (float) Math.toRadians(net.minecraft.util.MathHelper.wrapAngleTo180_float(body - head));
        if (fish instanceof EntityOrthoceras) {
            // Its root is rolled 180 degrees. Idle adds a half turn about Y, swimming about X and Z.
            // Keep the tentacles forward through the blend. The two clips still drive translation and limbs.
            pose.get("all")
                .ifPresent(root -> root.setRotation((float) Math.toRadians(-pitch), yaw, (float) Math.PI));
            return;
        }
        pose.get(bodyRoot ? "body" : "all")
            .ifPresent(
                root -> root.setRotation(
                    root.getRotX() + (float) Math.toRadians(-pitch),
                    root.getRotY() + yaw,
                    root.getRotZ()));
    }
}
