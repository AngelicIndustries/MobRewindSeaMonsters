package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.host.Replacements;
import industries.angelic.mobrewind.api.multipart.MultipartRegistry;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public final class SeaMonstersEntities {

    private SeaMonstersEntities() {}

    public static void register() {
        String mod = MobRewindSeaMonsters.MODID;
        EntityRegistry
            .registerModEntity(EntityColossoteus.class, "colossoteus", 0, MobRewindSeaMonsters.instance, 320, 1, true);
        Replacements.own(mod + ".colossoteus", EntityColossoteus.class, EntityColossoteus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityColossoteusSonar.class,
            "colossoteus_sonar",
            1,
            MobRewindSeaMonsters.instance,
            160,
            1,
            true);
        EntityRegistry.registerModEntity(
            EntityColossoteusFossil.class,
            "colossoteus_fossil",
            2,
            MobRewindSeaMonsters.instance,
            224,
            1,
            true);
        // Its rear hitboxes reach far past its own box; Mob Rewind offers them to projectiles and the crosshair.
        MultipartRegistry.register(
            EntityColossoteus.class,
            ColossoteusRig.MAX_REACH,
            colossoteus -> java.util.Arrays.asList(colossoteus.getBodyParts()));
    }

    public static void registerSpawns() {
        if (SeaMonstersConfig.enableColossoteusSpawning && SeaMonstersConfig.colossoteusSpawnWeight > 0)
            EntityRegistry.addSpawn(
                EntityColossoteus.class,
                SeaMonstersConfig.colossoteusSpawnWeight,
                1,
                1,
                EnumCreatureType.waterCreature,
                BiomeGenBase.deepOcean);
    }
}
