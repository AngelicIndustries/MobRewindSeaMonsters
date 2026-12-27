package industries.angelic.mobrewindseamonsters;

import java.util.Collections;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.MissingModsException;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.versioning.VersionParser;

@Mod(
    modid = MobRewindSeaMonsters.MODID,
    version = Tags.VERSION,
    name = MobRewindSeaMonsters.MODNAME,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:mobrewind;required-after:angellib;required-after:behavioral;required-after:salamander;"
        + "required-after:depensurer@[0.0.1,);required-after:gtnhlib@[0.11.30,);after:etfuturum",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPL-3.0-only"),
        @Mod.CustomProperty(
            k = "issueTrackerUrl",
            v = "https://github.com/AngelicIndustries/MobRewindSeaMonsters/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/mobrewindseamonsters/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/mobrewindseamonsters/background.png") })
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

    public MobRewindSeaMonsters() {
        // FML cannot order hash snapshots by release date. Check for the shared mob APIs.
        try {
            ClassLoader loader = MobRewindSeaMonsters.class.getClassLoader();
            Class.forName("industries.angelic.behavioral.entity.PotionSlots", false, loader)
                .getMethod("forRegistry", String.class, int.class);
            for (String api : new String[] { "entity.body.PosableBones", "entity.body.PartSlabs",
                "entity.tune.Selectors", "core.nav.Footprint", "core.nav.Level" }) {
                Class.forName("industries.angelic.behavioral." + api, false, loader);
            }
        } catch (ReflectiveOperationException e) {
            LOG.error(
                "Sea Monsters needs Behavioral 53108de-snapshot or a compatible later build. Found {}.",
                Loader.instance()
                    .getIndexedModList()
                    .get("behavioral")
                    .getVersion());
            throw new MissingModsException(
                Collections.singleton(VersionParser.parseVersionReference("behavioral@[53108de-snapshot]")));
        }
    }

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
