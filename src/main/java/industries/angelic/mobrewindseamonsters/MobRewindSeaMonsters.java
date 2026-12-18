package industries.angelic.mobrewindseamonsters;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = MobRewindSeaMonsters.MODID,
    version = Tags.VERSION,
    name = MobRewindSeaMonsters.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:mobrewind;required-after:behavioral@[0.3.3,);required-after:salamander;"
        + "required-after:depensurer@[0.0.1,);required-after:gtnhlib@[0.11.30,);after:etfuturum",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPL-3.0-only"),
        @Mod.CustomProperty(
            k = "issueTrackerUrl",
            v = "https://github.com/AngelicIndustries/MobRewindSeaMonsters/issues") })
public class MobRewindSeaMonsters {

    public static final String MODID = "mobrewindseamonsters";
    public static final String MODNAME = "Mob Rewind: Sea Monsters";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static MobRewindSeaMonsters instance;

    @SidedProxy(
        clientSide = MODGROUP + "." + MODID + ".ClientProxy",
        serverSide = MODGROUP + "." + MODID + ".CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        if (event.getSide()
            .isClient()) industries.angelic.mobrewindseamonsters.client.OceanSounds.request();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
