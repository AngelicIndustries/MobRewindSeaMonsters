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
        EntityRegistry.registerModEntity(
            EntityBaskingShark.class,
            "basking_shark",
            3,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".basking_shark", EntityBaskingShark.class, EntityBaskingShark.BEHAVIOR);
        EntityRegistry.registerModEntity(EntitySunfish.class, "sunfish", 4, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sunfish", EntitySunfish.class, EntitySunfish.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityTuna.class, "tuna", 5, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".tuna", EntityTuna.class, EntityTuna.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityOarfish.class, "oarfish", 6, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".oarfish", EntityOarfish.class, EntityOarfish.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityManta.class, "manta", 7, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".manta", EntityManta.class, EntityManta.BEHAVIOR);
        // The Colossoteus' rear hitboxes reach far past its own box; Mob Rewind offers them to projectiles and the
        // crosshair.
        MultipartRegistry.register(
            EntityColossoteus.class,
            ColossoteusRig.MAX_REACH,
            colossoteus -> java.util.Arrays.asList(colossoteus.getBodyParts()));
    }

    public static void registerSpawns() {
        if (SeaMonstersConfig.baskingSharkSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityBaskingShark.class,
            SeaMonstersConfig.baskingSharkSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.sunfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySunfish.class,
            SeaMonstersConfig.sunfishSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.tunaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityTuna.class,
            SeaMonstersConfig.tunaSpawnWeight,
            3,
            12,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean,
            BiomeGenBase.frozenOcean);
        if (SeaMonstersConfig.oarfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityOarfish.class,
            SeaMonstersConfig.oarfishSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.mantaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityManta.class,
            SeaMonstersConfig.mantaSpawnWeight,
            6,
            12,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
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
