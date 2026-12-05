package industries.angelic.mobrewindseamonsters;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindseamonsters.common.entity.SeaMonstersEntities;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(SeaMonstersConfig.class);
        } catch (ConfigException exception) {
            throw new IllegalStateException("Unable to register the Sea Monsters configuration", exception);
        }
        SeaMonstersItems.register();
        SeaMonstersEntities.register();
        MobRewindSeaMonsters.LOG.info("I am {} at version {}", MobRewindSeaMonsters.MODNAME, Tags.VERSION);
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {
        SeaMonstersEntities.registerSpawns();
    }
}
