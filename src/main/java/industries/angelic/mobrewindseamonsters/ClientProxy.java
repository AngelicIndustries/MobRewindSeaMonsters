package industries.angelic.mobrewindseamonsters;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindseamonsters.client.ColossoteusCameraShake;
import industries.angelic.mobrewindseamonsters.client.render.MegalodonJawRenderer;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteus;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteusFossil;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteusSonar;
import industries.angelic.mobrewindseamonsters.client.render.RenderOceanFish;
import industries.angelic.mobrewindseamonsters.common.block.BlockMegalodonJaw;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBullShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusSonar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.entity.EntityXiphactinus;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BlockMegalodonJaw.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new MegalodonJawRenderer());
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBaskingShark.class, new RenderOceanFish("basking_shark", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntitySunfish.class, new RenderOceanFish("sunfish", 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityTuna.class, new RenderOceanFish("tuna", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityOarfish.class, new RenderOceanFish("oarfish", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityBullShark.class, new RenderOceanFish("bullshark", 1));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMegalodon.class, new RenderOceanFish("megalodon", 1, 2.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityManta.class, new RenderOceanFish("manta", 1.3F, 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(EntityShark.class, new RenderOceanFish("shark", 1.2F, 0.9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityHelicoprion.class, new RenderOceanFish("helicoprion", 1.3F, 0.9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityXiphactinus.class, new RenderOceanFish("xiphactinus", 1F, 0.8F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGlowFish.class, new RenderOceanFish("glow_fish", 1, 0.2F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityAnglerfish.class, new RenderOceanFish("anglerfish", 1, 0.7F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGulperEel.class, new RenderOceanFish("gulper_eel", 1, 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteus.class, new RenderColossoteus());
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteusSonar.class, new RenderColossoteusSonar());
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteusFossil.class, new RenderColossoteusFossil());
        ColossoteusCameraShake.register();
    }
}
