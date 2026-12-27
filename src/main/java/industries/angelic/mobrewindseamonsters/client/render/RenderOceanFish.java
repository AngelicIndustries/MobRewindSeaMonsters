package industries.angelic.mobrewindseamonsters.client.render;

import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantSiphonophore;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;

public final class RenderOceanFish extends GeoEntityRenderer<EntityOceanFish> {

    private final ModelOceanFish fishModel;
    private final RenderLiving placeholder = new RenderLiving(new ModelSquid(), .5F) {

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return new ResourceLocation("textures/entity/squid.png");
        }
    };

    public RenderOceanFish(String id, float scale) {
        this(id, scale, .9F);
    }

    public RenderOceanFish(String id, float scale, float shadow) {
        this(new ModelOceanFish(id), scale, shadow);
        String mask = glowMask(id);
        if (mask == null) return;
        ResourceLocation glow = new ResourceLocation("thalassophobia", "textures/entities/" + mask + "_e.png");
        addRenderLayer(new AutoGlowingGeoLayer<EntityOceanFish>(this) {

            @Override
            protected ResourceLocation getTextureResource(EntityOceanFish fish) {
                return glow;
            }
        });
    }

    private static String glowMask(String id) {
        switch (id) {
            case "maka_maka":
            case "maka_maka_swim":
            case "maka_maka_digin":
                return "maka_maka";
            case "reaverfish_alpha":
            case "sea_sludge":
            case "helicoprion":
            case "glow_fish":
            case "anglerfish":
            case "zapfin":
            case "electrophorus":
            case "gulper_eel":
            case "viperfish":
            case "giant_siphonophore":
            case "octus":
                return id;
            case "megapiranha":
                return "megapiranh"; // Spelling in the original jar.
            default:
                return null;
        }
    }

    private RenderOceanFish(ModelOceanFish model, float scale, float shadow) {
        super(model, shadow);
        fishModel = model;
        withScale(scale);
    }

    @Override
    public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
        if (fishModel.getBakedModel((EntityOceanFish) entity) != null) {
            double lift = entity instanceof EntityGiantSiphonophore ? EntityGiantSiphonophore.LIFT : 0;
            super.doRender(entity, x, y + lift, z, yaw, partialTicks);
            MultipartDebug.draw(entity, x, y, z, partialTicks);
        } else {
            placeholder.setRenderManager(RenderManager.instance);
            placeholder.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }
}
