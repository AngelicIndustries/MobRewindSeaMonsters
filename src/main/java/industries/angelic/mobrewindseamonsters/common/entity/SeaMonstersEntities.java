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
        EntityRegistry
            .registerModEntity(EntityBullShark.class, "bull_shark", 8, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".bull_shark", EntityBullShark.class, EntityBullShark.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMegalodon.class, "megalodon", 9, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".megalodon", EntityMegalodon.class, EntityMegalodon.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityShark.class, "shark", 10, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".shark", EntityShark.class, EntityShark.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityHelicoprion.class, "helicoprion", 11, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".helicoprion", EntityHelicoprion.class, EntityHelicoprion.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityXiphactinus.class, "xiphactinus", 12, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".xiphactinus", EntityXiphactinus.class, EntityXiphactinus.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityGlowFish.class, "glow_fish", 13, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".glow_fish", EntityGlowFish.class, EntityGlowFish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityAnglerfish.class, "anglerfish", 14, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".anglerfish", EntityAnglerfish.class, EntityAnglerfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityGulperEel.class, "gulper_eel", 15, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".gulper_eel", EntityGulperEel.class, EntityGulperEel.BEHAVIOR);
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
        if (SeaMonstersConfig.bullSharkSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityBullShark.class,
            SeaMonstersConfig.bullSharkSpawnWeight,
            3,
            10,
            EnumCreatureType.waterCreature,
            BiomeGenBase.river,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.megalodonSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMegalodon.class,
            SeaMonstersConfig.megalodonSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.sharkSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityShark.class,
            SeaMonstersConfig.sharkSpawnWeight,
            1,
            10,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean,
            BiomeGenBase.frozenOcean);
        if (SeaMonstersConfig.helicoprionSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityHelicoprion.class,
            SeaMonstersConfig.helicoprionSpawnWeight,
            1,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.xiphactinusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityXiphactinus.class,
            SeaMonstersConfig.xiphactinusSpawnWeight,
            2,
            8,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.glowFishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityGlowFish.class,
            SeaMonstersConfig.glowFishSpawnWeight,
            8,
            16,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.anglerfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityAnglerfish.class,
            SeaMonstersConfig.anglerfishSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.gulperEelSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityGulperEel.class,
            SeaMonstersConfig.gulperEelSpawnWeight,
            1,
            5,
            EnumCreatureType.waterCreature,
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
