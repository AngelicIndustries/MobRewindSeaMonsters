package industries.angelic.mobrewindseamonsters;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindseamonsters.client.ColossoteusCameraShake;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteus;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteusFossil;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteusSonar;
import industries.angelic.mobrewindseamonsters.client.render.RenderOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusSonar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBaskingShark.class, new RenderOceanFish("basking_shark", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntitySunfish.class, new RenderOceanFish("sunfish", 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityTuna.class, new RenderOceanFish("tuna", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityOarfish.class, new RenderOceanFish("oarfish", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityManta.class, new RenderOceanFish("manta", 1.3F, 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteus.class, new RenderColossoteus());
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteusSonar.class, new RenderColossoteusSonar());
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteusFossil.class, new RenderColossoteusFossil());
        ColossoteusCameraShake.register();
    }
}
