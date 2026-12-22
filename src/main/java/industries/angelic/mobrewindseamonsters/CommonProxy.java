package industries.angelic.mobrewindseamonsters;

import net.minecraft.entity.EntityLivingBase;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindseamonsters.common.OceanEffects;
import industries.angelic.mobrewindseamonsters.common.PotionElectricShock;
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
        PotionElectricShock.register(SeaMonstersConfig.electricShockPotionId);
        OceanEffects.register();
        SeaMonstersItems.register();
        SeaMonstersEntities.register();
        MobRewindSeaMonsters.LOG.info("I am {} at version {}", MobRewindSeaMonsters.MODNAME, Tags.VERSION);
    }

    public void spark(EntityLivingBase target, double x, double y, double z, double horizontal, double vertical) {}

    public void twitch(EntityLivingBase target, float yaw, float pitch) {}

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {
        SeaMonstersEntities.registerSpawns();
    }
}
