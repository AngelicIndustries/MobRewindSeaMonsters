package industries.angelic.mobrewindseamonsters.client.render;

import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.geckolib.renderer.GeoEntityRenderer;

import industries.angelic.mobrewindseamonsters.client.model.ModelOceanFish;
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
        this(new ModelOceanFish(id), scale);
    }

    private RenderOceanFish(ModelOceanFish model, float scale) {
        super(model, .9F);
        fishModel = model;
        withScale(scale);
    }

    @Override
    public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
        if (fishModel.getBakedModel((EntityOceanFish) entity) != null)
            super.doRender(entity, x, y, z, yaw, partialTicks);
        else {
            placeholder.setRenderManager(RenderManager.instance);
            placeholder.doRender(entity, x, y, z, yaw, partialTicks);
        }
    }
}
