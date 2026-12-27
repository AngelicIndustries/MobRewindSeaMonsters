package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.behavioral.entity.body.MultipartRegistry;
import industries.angelic.behavioral.host.Replacements;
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
        EntityRegistry
            .registerModEntity(EntityGoldfish.class, "goldfish", 16, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".goldfish", EntityGoldfish.class, EntityGoldfish.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityOctus.class, "octus", 17, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".octus", EntityOctus.class, EntityOctus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityAnomalocaris.class,
            "anomalocaris",
            18,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".anomalocaris", EntityAnomalocaris.class, EntityAnomalocaris.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityPanderodus.class, "panderodus", 19, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".panderodus", EntityPanderodus.class, EntityPanderodus.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityVertebrat.class, "vertebrat", 20, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".vertebrat", EntityVertebrat.class, EntityVertebrat.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityCookieCutterShark.class,
            "cookie_cutter_shark",
            21,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".cookie_cutter_shark", EntityCookieCutterShark.class, EntityCookieCutterShark.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMegapiranha.class, "megapiranha", 22, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".megapiranha", EntityMegapiranha.class, EntityMegapiranha.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityPuffer.class, "puffer", 23, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".puffer", EntityPuffer.class, EntityPuffer.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaHorse.class, "sea_horse", 24, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_horse", EntitySeaHorse.class, EntitySeaHorse.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityAlligatorGar.class,
            "alligator_gar",
            25,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".alligator_gar", EntityAlligatorGar.class, EntityAlligatorGar.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityJellyfish.class, "jellyfish", 26, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".jellyfish", EntityJellyfish.class, EntityJellyfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaSnake.class, "sea_snake", 27, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_snake", EntitySeaSnake.class, EntitySeaSnake.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityEurypterid.class, "eurypterid", 28, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".eurypterid", EntityEurypterid.class, EntityEurypterid.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityAmmonita.class, "ammonita", 29, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".ammonita", EntityAmmonita.class, EntityAmmonita.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityOrthoceras.class, "orthoceras", 30, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".orthoceras", EntityOrthoceras.class, EntityOrthoceras.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityReaverfish.class, "reaverfish", 31, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".reaverfish", EntityReaverfish.class, EntityReaverfish.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityOrthocerasCone.class,
            "orthoceras_cone_entity",
            32,
            MobRewindSeaMonsters.instance,
            64,
            1,
            true);
        EntityRegistry.registerModEntity(EntityZapfin.class, "zapfin", 33, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".zapfin", EntityZapfin.class, EntityZapfin.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityCnidaria.class, "cnidaria", 34, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".cnidaria", EntityCnidaria.class, EntityCnidaria.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaPhantom.class, "sea_phantom", 35, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_phantom", EntitySeaPhantom.class, EntitySeaPhantom.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityElectrophorus.class,
            "electrophorus",
            36,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".electrophorus", EntityElectrophorus.class, EntityElectrophorus.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityCrab.class, "crab", 37, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".crab", EntityCrab.class, EntityCrab.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityYetiCrab.class, "yeti_crab", 38, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".yeti_crab", EntityYetiCrab.class, EntityYetiCrab.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaPickle.class, "sea_pickle", 39, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_pickle", EntitySeaPickle.class, EntitySeaPickle.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaSludge.class, "sea_sludge", 40, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_sludge", EntitySeaSludge.class, EntitySeaSludge.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySeaUrchin.class, "sea_urchin", 41, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".sea_urchin", EntitySeaUrchin.class, EntitySeaUrchin.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityGiantClam.class, "giant_clam", 42, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".giant_clam", EntityGiantClam.class, EntityGiantClam.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMegastar.class, "megastar", 43, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".megastar", EntityMegastar.class, EntityMegastar.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityBathotrap.class, "bathotrap", 44, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".bathotrap", EntityBathotrap.class, EntityBathotrap.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityMakaMakaInGround.class,
            "maka_maka_in_ground",
            45,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".maka_maka_in_ground", EntityMakaMakaInGround.class, EntityMakaMakaInGround.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMakaMaka.class, "maka_maka", 46, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".maka_maka", EntityMakaMaka.class, EntityMakaMaka.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityMakaMakaSwim.class,
            "maka_maka_swim",
            47,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".maka_maka_swim", EntityMakaMakaSwim.class, EntityMakaMakaSwim.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityWhale.class, "whale", 48, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".whale", EntityWhale.class, EntityWhale.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityLeedsichthys.class,
            "leedsichthys",
            49,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".leedsichthys", EntityLeedsichthys.class, EntityLeedsichthys.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityRiffhead.class, "riffhead", 50, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".riffhead", EntityRiffhead.class, EntityRiffhead.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityTusoteuthis.class, "tusoteuthis", 51, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".tusoteuthis", EntityTusoteuthis.class, EntityTusoteuthis.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityDunkleosteus.class,
            "dunkleosteus",
            52,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".dunkleosteus", EntityDunkleosteus.class, EntityDunkleosteus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityAlphaReaverfish.class,
            "alpha_reaverfish",
            53,
            MobRewindSeaMonsters.instance,
            96,
            3,
            true);
        Replacements.own(mod + ".alpha_reaverfish", EntityAlphaReaverfish.class, EntityAlphaReaverfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityArchelon.class, "archelon", 54, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".archelon", EntityArchelon.class, EntityArchelon.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityBabyColossoteus.class,
            "baby_colossoteus",
            55,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".baby_colossoteus", EntityBabyColossoteus.class, EntityBabyColossoteus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityBasilosaurus.class,
            "basilosaurus",
            56,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".basilosaurus", EntityBasilosaurus.class, EntityBasilosaurus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityDeadArchelon.class,
            "dead_archelon",
            57,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        EntityRegistry
            .registerModEntity(EntityHesperornis.class, "hesperornis", 58, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".hesperornis", EntityHesperornis.class, EntityHesperornis.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityIchthyosaurus.class,
            "ichthyosaurus",
            59,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".ichthyosaurus", EntityIchthyosaurus.class, EntityIchthyosaurus.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityIchthyosaurusTamed.class,
            "ichthyosaurus_tamed",
            60,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements
            .own(mod + ".ichthyosaurus_tamed", EntityIchthyosaurusTamed.class, EntityIchthyosaurusTamed.BEHAVIOR);
        EntityRegistry.registerModEntity(EntityLeech.class, "leech", 61, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".leech", EntityLeech.class, EntityLeech.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityLiopleurodon.class,
            "liopleurodon",
            62,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".liopleurodon", EntityLiopleurodon.class, EntityLiopleurodon.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMosasaur.class, "mosasaur", 63, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".mosasaur", EntityMosasaur.class, EntityMosasaur.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityPlesiosaur.class, "plesiosaur", 64, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".plesiosaur", EntityPlesiosaur.class, EntityPlesiosaur.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityLiopleurodonFossil.class,
            "liopleurodon_fossil",
            65,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        EntityRegistry.registerModEntity(
            EntityPlesiosaurFossil.class,
            "plesiosaur_fossil",
            66,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        EntityRegistry.registerModEntity(
            EntityMosasaurusFossil.class,
            "mosasaurus_fossil",
            67,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        EntityRegistry.registerModEntity(
            EntityAlphaReaverfishSkull.class,
            "alpha_skull",
            68,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        EntityRegistry
            .registerModEntity(EntityClownfish.class, "clownfish", 69, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".clownfish", EntityClownfish.class, EntityClownfish.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityBlackClownfish.class,
            "black_clownfish",
            70,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".black_clownfish", EntityBlackClownfish.class, EntityBlackClownfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityBlueTang.class, "blue_tang", 71, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".blue_tang", EntityBlueTang.class, EntityBlueTang.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityLionfish.class, "lionfish", 72, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".lionfish", EntityLionfish.class, EntityLionfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityMorayEel.class, "moray_eel", 73, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".moray_eel", EntityMorayEel.class, EntityMorayEel.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityBarracuda.class, "barracuda", 74, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".barracuda", EntityBarracuda.class, EntityBarracuda.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityCoelacanth.class, "coelacanth", 75, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".coelacanth", EntityCoelacanth.class, EntityCoelacanth.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityViperfish.class, "viperfish", 76, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".viperfish", EntityViperfish.class, EntityViperfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityArapaima.class, "arapaima", 77, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".arapaima", EntityArapaima.class, EntityArapaima.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntitySwordfish.class, "swordfish", 78, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".swordfish", EntitySwordfish.class, EntitySwordfish.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityNarwhal.class, "narwhal", 79, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".narwhal", EntityNarwhal.class, EntityNarwhal.BEHAVIOR);
        EntityRegistry
            .registerModEntity(EntityWhaleShark.class, "whale_shark", 80, MobRewindSeaMonsters.instance, 64, 3, true);
        Replacements.own(mod + ".whale_shark", EntityWhaleShark.class, EntityWhaleShark.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityGiantSiphonophore.class,
            "giant_siphonophore",
            81,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements.own(mod + ".giant_siphonophore", EntityGiantSiphonophore.class, EntityGiantSiphonophore.BEHAVIOR);
        EntityRegistry.registerModEntity(
            EntityJapaneseSpiderCrab.class,
            "japanese_spider_crab",
            82,
            MobRewindSeaMonsters.instance,
            64,
            3,
            true);
        Replacements
            .own(mod + ".japanese_spider_crab", EntityJapaneseSpiderCrab.class, EntityJapaneseSpiderCrab.BEHAVIOR);
        // Also offer parts to the crosshair and projectiles when the front box is out of reach.
        MultipartRegistry
            .register(EntityOceanGiant.class, GiantPart.MAX_REACH, fish -> java.util.Arrays.asList(fish.getParts()));
        MultipartRegistry.register(
            EntityDisplayFossil.class,
            FossilParts.MAX_REACH,
            fossil -> java.util.Arrays.asList(fossil.getParts()));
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
        if (SeaMonstersConfig.goldfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityGoldfish.class,
            SeaMonstersConfig.goldfishSpawnWeight,
            5,
            10,
            EnumCreatureType.waterCreature,
            BiomeGenBase.taiga,
            BiomeGenBase.taigaHills,
            BiomeGenBase.megaTaiga,
            BiomeGenBase.megaTaigaHills,
            BiomeGenBase.birchForest,
            BiomeGenBase.birchForestHills);
        if (SeaMonstersConfig.octusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityOctus.class,
            SeaMonstersConfig.octusSpawnWeight,
            3,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.anomalocarisSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityAnomalocaris.class,
            SeaMonstersConfig.anomalocarisSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.panderodusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityPanderodus.class,
            SeaMonstersConfig.panderodusSpawnWeight,
            5,
            12,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean,
            BiomeGenBase.ocean,
            BiomeGenBase.swampland);
        if (SeaMonstersConfig.vertebratSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityVertebrat.class,
            SeaMonstersConfig.vertebratSpawnWeight,
            5,
            12,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean,
            BiomeGenBase.frozenOcean);
        if (SeaMonstersConfig.cookieCutterSharkSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityCookieCutterShark.class,
            SeaMonstersConfig.cookieCutterSharkSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.megapiranhaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMegapiranha.class,
            SeaMonstersConfig.megapiranhaSpawnWeight,
            6,
            20,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.river,
            BiomeGenBase.swampland,
            BiomeGenBase.jungle,
            BiomeGenBase.jungleEdge,
            BiomeGenBase.jungleHills,
            BiomeGenBase.megaTaiga,
            BiomeGenBase.megaTaigaHills);
        if (SeaMonstersConfig.pufferSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityPuffer.class,
            SeaMonstersConfig.pufferSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.seaHorseSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaHorse.class,
            SeaMonstersConfig.seaHorseSpawnWeight,
            4,
            20,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.alligatorGarSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityAlligatorGar.class,
            SeaMonstersConfig.alligatorGarSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.river,
            BiomeGenBase.swampland,
            BiomeGenBase.megaTaiga,
            BiomeGenBase.megaTaigaHills,
            BiomeGenBase.taiga,
            BiomeGenBase.taigaHills);
        // Jellyfish also spawn in deep, dark cave pools in any biome.
        if (SeaMonstersConfig.jellyfishSpawnWeight > 0) {
            for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
                if (biome != null) EntityRegistry.addSpawn(
                    EntityJellyfish.class,
                    SeaMonstersConfig.jellyfishSpawnWeight,
                    13,
                    30,
                    EnumCreatureType.waterCreature,
                    biome);
            }
        }
        if (SeaMonstersConfig.seaSnakeSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaSnake.class,
            SeaMonstersConfig.seaSnakeSpawnWeight,
            2,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.beach,
            BiomeGenBase.river);
        if (SeaMonstersConfig.eurypteridSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityEurypterid.class,
            SeaMonstersConfig.eurypteridSpawnWeight,
            6,
            10,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean,
            BiomeGenBase.frozenOcean);
        if (SeaMonstersConfig.ammonitaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityAmmonita.class,
            SeaMonstersConfig.ammonitaSpawnWeight,
            2,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.orthocerasSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityOrthoceras.class,
            SeaMonstersConfig.orthocerasSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.reaverfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityReaverfish.class,
            SeaMonstersConfig.reaverfishSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.zapfinSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityZapfin.class,
            SeaMonstersConfig.zapfinSpawnWeight,
            2,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.cnidariaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityCnidaria.class,
            SeaMonstersConfig.cnidariaSpawnWeight,
            6,
            10,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.seaPhantomSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaPhantom.class,
            SeaMonstersConfig.seaPhantomSpawnWeight,
            2,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.electrophorusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityElectrophorus.class,
            SeaMonstersConfig.electrophorusSpawnWeight,
            4,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.crabSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityCrab.class,
            SeaMonstersConfig.crabSpawnWeight,
            3,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean,
            BiomeGenBase.river,
            BiomeGenBase.beach,
            BiomeGenBase.stoneBeach);
        if (SeaMonstersConfig.yetiCrabSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityYetiCrab.class,
            SeaMonstersConfig.yetiCrabSpawnWeight,
            3,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.seaPickleSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaPickle.class,
            SeaMonstersConfig.seaPickleSpawnWeight,
            3,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.seaSludgeSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaSludge.class,
            SeaMonstersConfig.seaSludgeSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.seaUrchinSpawnWeight > 0) EntityRegistry.addSpawn(
            EntitySeaUrchin.class,
            SeaMonstersConfig.seaUrchinSpawnWeight,
            1,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.giantClamSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityGiantClam.class,
            SeaMonstersConfig.giantClamSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.megastarSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMegastar.class,
            SeaMonstersConfig.megastarSpawnWeight,
            1,
            8,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.bathotrapSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityBathotrap.class,
            SeaMonstersConfig.bathotrapSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.makaMakaSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMakaMakaInGround.class,
            SeaMonstersConfig.makaMakaSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.makaMakaSwimSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMakaMakaSwim.class,
            SeaMonstersConfig.makaMakaSwimSpawnWeight,
            5,
            12,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.shoreCrabSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityCrab.class,
            SeaMonstersConfig.shoreCrabSpawnWeight,
            2,
            4,
            EnumCreatureType.monster,
            BiomeGenBase.beach,
            BiomeGenBase.stoneBeach);
        if (SeaMonstersConfig.whaleSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityWhale.class,
            SeaMonstersConfig.whaleSpawnWeight,
            1,
            2,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.leedsichthysSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityLeedsichthys.class,
            SeaMonstersConfig.leedsichthysSpawnWeight,
            1,
            3,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.riffheadSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityRiffhead.class,
            SeaMonstersConfig.riffheadSpawnWeight,
            2,
            5,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.tusoteuthisSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityTusoteuthis.class,
            SeaMonstersConfig.tusoteuthisSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.dunkleosteusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityDunkleosteus.class,
            SeaMonstersConfig.dunkleosteusSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.alphaReaverfishSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityAlphaReaverfish.class,
            SeaMonstersConfig.alphaReaverfishSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.archelonSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityArchelon.class,
            SeaMonstersConfig.archelonSpawnWeight,
            1,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.babyColossoteusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityBabyColossoteus.class,
            SeaMonstersConfig.babyColossoteusSpawnWeight,
            1,
            2,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean);
        if (SeaMonstersConfig.basilosaurusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityBasilosaurus.class,
            SeaMonstersConfig.basilosaurusSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.deadArchelonSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityDeadArchelon.class,
            SeaMonstersConfig.deadArchelonSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.hesperornisSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityHesperornis.class,
            SeaMonstersConfig.hesperornisSpawnWeight,
            2,
            7,
            EnumCreatureType.creature,
            BiomeGenBase.beach,
            BiomeGenBase.stoneBeach);
        if (SeaMonstersConfig.hesperornisSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityHesperornis.class,
            SeaMonstersConfig.hesperornisSpawnWeight,
            2,
            4,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.ichthyosaurusSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityIchthyosaurus.class,
            SeaMonstersConfig.ichthyosaurusSpawnWeight,
            1,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.ocean);
        if (SeaMonstersConfig.leechSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityLeech.class,
            SeaMonstersConfig.leechSpawnWeight,
            7,
            20,
            EnumCreatureType.waterCreature,
            BiomeGenBase.swampland,
            BiomeGenBase.river);
        if (SeaMonstersConfig.liopleurodonSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityLiopleurodon.class,
            SeaMonstersConfig.liopleurodonSpawnWeight,
            1,
            1,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.mosasaurSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityMosasaur.class,
            SeaMonstersConfig.mosasaurSpawnWeight,
            1,
            2,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        if (SeaMonstersConfig.plesiosaurSpawnWeight > 0) EntityRegistry.addSpawn(
            EntityPlesiosaur.class,
            SeaMonstersConfig.plesiosaurSpawnWeight,
            2,
            6,
            EnumCreatureType.waterCreature,
            BiomeGenBase.deepOcean);
        Habitat.REEF.spawn(EntityClownfish.class, SeaMonstersConfig.clownfishSpawnWeight, 2, 5);
        Habitat.REEF.spawn(EntityBlackClownfish.class, SeaMonstersConfig.blackClownfishSpawnWeight, 2, 5);
        Habitat.REEF.spawn(EntityBlueTang.class, SeaMonstersConfig.blueTangSpawnWeight, 2, 5);
        Habitat.REEF.spawn(EntityLionfish.class, SeaMonstersConfig.lionfishSpawnWeight, 1, 4);
        Habitat.REEF.spawn(EntityMorayEel.class, SeaMonstersConfig.morayEelSpawnWeight, 1, 3);
        Habitat.OPEN.spawn(EntityBarracuda.class, SeaMonstersConfig.barracudaSpawnWeight, 2, 8);
        Habitat.DEEP.spawn(EntityCoelacanth.class, SeaMonstersConfig.coelacanthSpawnWeight, 1, 4);
        Habitat.DEEP.spawn(EntityViperfish.class, SeaMonstersConfig.viperfishSpawnWeight, 3, 8);
        Habitat.OPEN.spawn(EntitySwordfish.class, SeaMonstersConfig.swordfishSpawnWeight, 3, 8);
        Habitat.FROZEN.spawn(EntityNarwhal.class, SeaMonstersConfig.narwhalSpawnWeight, 2, 7);
        Habitat.OPEN.spawn(EntityWhaleShark.class, SeaMonstersConfig.whaleSharkSpawnWeight, 1, 4);
        Habitat.DEEP.spawn(EntityGiantSiphonophore.class, SeaMonstersConfig.giantSiphonophoreSpawnWeight, 1, 1);
        Habitat.DEEP.spawn(EntityJapaneseSpiderCrab.class, SeaMonstersConfig.japaneseSpiderCrabSpawnWeight, 3, 5);
        Habitat.FRESH.spawn(EntityArapaima.class, SeaMonstersConfig.arapaimaSpawnWeight, 2, 5);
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
