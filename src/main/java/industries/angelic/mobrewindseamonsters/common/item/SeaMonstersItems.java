package industries.angelic.mobrewindseamonsters.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.block.BlockOceanTrophy;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlligatorGar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfishSkull;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAmmonita;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnomalocaris;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArapaima;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBabyColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBarracuda;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBasilosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBathotrap;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlackClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlueTang;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBullShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCnidaria;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCoelacanth;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCookieCutterShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDunkleosteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityElectrophorus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityEurypterid;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantClam;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantSiphonophore;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGoldfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHesperornis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJapaneseSpiderCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJellyfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeech;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeedsichthys;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLionfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodonFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaInGround;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegapiranha;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegastar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMorayEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaurusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityNarwhal;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOctus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthoceras;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthocerasCone;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPanderodus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaurFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPuffer;
import industries.angelic.mobrewindseamonsters.common.entity.EntityReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityRiffhead;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaHorse;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPhantom;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPickle;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSludge;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSnake;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaUrchin;
import industries.angelic.mobrewindseamonsters.common.entity.EntityShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySwordfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTusoteuthis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVertebrat;
import industries.angelic.mobrewindseamonsters.common.entity.EntityViperfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhale;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhaleShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityXiphactinus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityYetiCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityZapfin;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class SeaMonstersItems {

    public static final Item COLOSSOTEUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "colossoteus",
        0x43525A,
        0xADB8AB,
        EntityColossoteus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BASKING_SHARK_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "basking_shark",
        0x3A2D24,
        0x4F3D34,
        EntityBaskingShark::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg SUNFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sunfish",
        0x677E83,
        0xB5C1CB,
        EntitySunfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg TUNA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "tuna",
        0x1E2D51,
        0xE5CD3C,
        EntityTuna::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg OARFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "oarfish",
        0xC4D5D9,
        0xD9325C,
        EntityOarfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg MANTA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "manta",
        0x2B3844,
        0x3F4B59,
        EntityManta::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BULL_SHARK_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "bull_shark",
        0x5B4C47,
        0xA19582,
        EntityBullShark::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg MEGALODON_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "megalodon",
        0x3A2D28,
        0x7C7167,
        EntityMegalodon::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final BlockOceanTrophy MEGALODON_JAW = new BlockOceanTrophy("megalodon_jaw", false);
    public static final BlockOceanTrophy DUNKLEOSTEUS_SKULL = new BlockOceanTrophy("dunkleosteus_skull", true);
    public static final Item TOOTH = new ItemThirdPartyAsset("tooth");
    public static final Item PEARL = new ItemThirdPartyAsset("pearl");
    public static final Item FIN = new ItemThirdPartyAsset("fin");
    public static final Item FISH_SCALE = new ItemThirdPartyAsset("fish_scale");
    public static final Item COLOSSOTEUS_SONAR_ORGAN = new ItemThirdPartyAsset("sonar_organ");
    public static final Item COLOSSOTEUS_FOSSIL = new ItemDisplayFossil(
        "colossoteus_fossil",
        EntityColossoteusFossil::new);
    public static final ItemMobSpawnEgg SHARK_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "shark",
        0x6D717B,
        0xC0CCD9,
        EntityShark::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg HELICOPRION_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "helicoprion",
        0x5A7E93,
        0xC0C2C2,
        EntityHelicoprion::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg XIPHACTINUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "xiphactinus",
        0x41609B,
        0x6CA6EF,
        EntityXiphactinus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg GLOW_FISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "glow_fish",
        0x1C2041,
        0xFFFC00,
        EntityGlowFish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket GLOW_FISH_BUCKET = new ItemOceanBucket("glow_fish_bucket", EntityGlowFish::new);
    public static final ItemMobSpawnEgg ANGLERFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "anglerfish",
        0x543D33,
        0x989BB7,
        EntityAnglerfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket ANGLERFISH_BUCKET = new ItemOceanBucket("angler_bucket", EntityAnglerfish::new);
    public static final ItemMobSpawnEgg GULPER_EEL_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "gulper_eel",
        0x343447,
        0x75618D,
        EntityGulperEel::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket GULPER_EEL_BUCKET = new ItemOceanBucket(
        "gulper_eel_bucket",
        EntityGulperEel::new);
    public static final Item SHELL = new ItemThirdPartyAsset("shell");
    public static final Item BLACK_PEARL = new ItemThirdPartyAsset("black_pearl");
    public static final Item RAW_GLOW_FISH = fishFood("raw_glow_fish", 2, .3F, false);
    public static final Item COOKED_GLOW_FISH = fishFood("cooked_glow_fish", 4, .3F, false);
    public static final ItemMobSpawnEgg GOLDFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "goldfish",
        0xECB918,
        0xFF7E00,
        EntityGoldfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket GOLDFISH_BUCKET = new ItemOceanBucket("goldfish_bucket", EntityGoldfish::new);
    public static final ItemMobSpawnEgg OCTUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "octus",
        0x3143D4,
        0xFF7500,
        EntityOctus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket OCTUS_BUCKET = new ItemOceanBucket("octus_bucket", EntityOctus::new);
    public static final ItemMobSpawnEgg ANOMALOCARIS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "anomalocaris",
        0x4E4335,
        0x834747,
        EntityAnomalocaris::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg PANDERODUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "panderodus",
        0x745022,
        0xC27A1E,
        EntityPanderodus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket PANDERODUS_BUCKET = new ItemOceanBucket(
        "panderodus_bucket",
        EntityPanderodus::new);
    public static final ItemMobSpawnEgg VERTEBRAT_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "vertebrat",
        0x4E4335,
        0x834747,
        EntityVertebrat::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket VERTEBRAT_BUCKET = new ItemOceanBucket(
        "vertebrat_bucket",
        EntityVertebrat::new);
    public static final ItemMobSpawnEgg COOKIE_CUTTER_SHARK_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "cookie_cutter_shark",
        0x70452C,
        0xB1926B,
        EntityCookieCutterShark::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket COOKIE_CUTTER_SHARK_BUCKET = new ItemOceanBucket(
        "cookie_cutter_shark_bucket",
        EntityCookieCutterShark::new);
    public static final ItemMobSpawnEgg MEGAPIRANHA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "megapiranha",
        0x47494F,
        0x834747,
        EntityMegapiranha::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket MEGAPIRANHA_BUCKET = new ItemOceanBucket(
        "megapiranha_bucket",
        EntityMegapiranha::new);
    public static final ItemMobSpawnEgg PUFFER_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "puffer",
        0x689F56,
        0xC4E5BE,
        EntityPuffer::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final Item RAW_GOLDFISH = fishFood("raw_goldfish", 2, .3F, false);
    public static final Item COOKED_GOLDFISH = fishFood("cooked_goldfish", 4, .3F, false);
    public static final Item PANDERODUS_EYE = fishFood("panderodus_eye", 4, .3F, false);
    public static final ItemMobSpawnEgg SEA_HORSE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_horse",
        0xDAA632,
        0x000000,
        EntitySeaHorse::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket SEA_HORSE_BUCKET = new ItemOceanBucket("seahorsebucket", EntitySeaHorse::new);
    public static final ItemMobSpawnEgg ALLIGATOR_GAR_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "alligator_gar",
        0x767E4E,
        0xBAA891,
        EntityAlligatorGar::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket ALLIGATOR_GAR_BUCKET = new ItemOceanBucket(
        "gar_bucket",
        EntityAlligatorGar::new);
    public static final ItemMobSpawnEgg JELLYFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "jellyfish",
        0xCAD4BB,
        0xADA580,
        EntityJellyfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket JELLYFISH_BUCKET = new ItemOceanBucket(
        "jellyfish_bucket",
        EntityJellyfish::new);
    public static final ItemMobSpawnEgg SEA_SNAKE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_snake",
        0xCCCCCC,
        0x333333,
        EntitySeaSnake::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket SEA_SNAKE_BUCKET = new ItemOceanBucket("sea_snake_bucket", EntitySeaSnake::new);
    public static final ItemMobSpawnEgg EURYPTERID_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "eurypterid",
        0x424A52,
        0x515364,
        EntityEurypterid::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket EURYPTERID_BUCKET = new ItemOceanBucket(
        "eurypterid_bucket",
        EntityEurypterid::new);
    public static final ItemMobSpawnEgg AMMONITA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "ammonita",
        0x958879,
        0xCF5F16,
        EntityAmmonita::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg ORTHOCERAS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "orthoceras",
        0x958879,
        0xDDCCC1,
        EntityOrthoceras::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg REAVERFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "reaverfish",
        0x56537E,
        0x78788C,
        EntityReaverfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final Item JELLYFISH_JELLY = fishFood("jellyfish_jelly", 1, .3F, false);
    public static final Item JELLYFISH_JELLY_BREAD = fishFood("jellyfish_jelly_bread", 7, .6F, false);
    public static final Item NAUTILUS_SHELL_FRAGMENT = new ItemThirdPartyAsset("nautilus_shell_fragment");
    public static final Item ORTHOCERAS_CONE = new ItemDisplayFossil("orthoceras_cone", EntityOrthocerasCone::new)
        .setMaxStackSize(16);
    public static final ItemMobSpawnEgg ZAPFIN_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "zapfin",
        0x47494F,
        0xFFFF33,
        EntityZapfin::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket ZAPFIN_BUCKET = new ItemOceanBucket("zapfin_bucket", EntityZapfin::new);
    public static final ItemMobSpawnEgg CNIDARIA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "cnidaria",
        0xB6BEAB,
        0x98A670,
        EntityCnidaria::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg SEA_PHANTOM_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_phantom",
        0x3F4831,
        0x2C311E,
        EntitySeaPhantom::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg ELECTROPHORUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "electrophorus",
        0x77BB68,
        0x49DBFF,
        EntityElectrophorus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final Item IONIC_SCALE = new ItemThirdPartyAsset("ionic_scale");
    public static final Item NATURAL_TOXIN = new ItemNaturalToxin();
    public static final ItemMobSpawnEgg CRAB_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "crab",
        0x5C483D,
        0x9E8E78,
        EntityCrab::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket CRAB_BUCKET = new ItemOceanBucket("crab_bucket", EntityCrab::new);
    public static final ItemMobSpawnEgg YETI_CRAB_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "yeti_crab",
        0xCFBDA0,
        0xBD955F,
        EntityYetiCrab::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket YETI_CRAB_BUCKET = new ItemOceanBucket("yeti_crab_bucket", EntityYetiCrab::new);
    public static final ItemMobSpawnEgg SEA_PICKLE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_pickle",
        0x82372B,
        0x6E2C1F,
        EntitySeaPickle::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket SEA_PICKLE_BUCKET = new ItemOceanBucket(
        "sea_pickle_bucket",
        EntitySeaPickle::new);
    public static final ItemMobSpawnEgg SEA_SLUDGE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_sludge",
        0x3F4264,
        0x757E8A,
        EntitySeaSludge::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket SEA_SLUDGE_BUCKET = new ItemOceanBucket(
        "sea_sludge_bucket",
        EntitySeaSludge::new);
    public static final ItemMobSpawnEgg SEA_URCHIN_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "sea_urchin",
        0x0F0E0E,
        0x131312,
        EntitySeaUrchin::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket SEA_URCHIN_BUCKET = new ItemOceanBucket(
        "sea_urchin_bucket",
        EntitySeaUrchin::new);
    public static final ItemMobSpawnEgg GIANT_CLAM_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "giant_clam",
        0x4F1A87,
        0x3412CB,
        EntityGiantClam::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg MEGASTAR_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "megastar",
        0xFF6666,
        0x990066,
        EntityMegastar::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BATHOTRAP_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "bathotrap",
        0x2C1E48,
        0x4F1313,
        EntityBathotrap::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg MAKA_MAKA_IN_GROUND_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "maka_maka_in_ground",
        0xF5E9C5,
        0xEB22E2,
        EntityMakaMakaInGround::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final Item RAW_CRAB = fishFood("raw_crab", 2, .3F, false);
    public static final Item COOKED_CRAB = fishFood("cooked_crab", 4, .3F, false);
    public static final ItemMobSpawnEgg WHALE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "whale",
        0x273441,
        0xBBCED7,
        EntityWhale::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg LEEDSICHTHYS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "leedsichthys",
        0x38596B,
        0x6099B6,
        EntityLeedsichthys::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg RIFFHEAD_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "riffhead",
        0x7B756D,
        0x116E00,
        EntityRiffhead::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg TUSOTEUTHIS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "tusoteuthis",
        0x8C1717,
        0x24163A,
        EntityTusoteuthis::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg DUNKLEOSTEUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "dunkleosteus",
        0x4E2E2C,
        0x747474,
        EntityDunkleosteus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg ALPHA_REAVERFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "alpha_reaverfish",
        0x5B2424,
        0x854444,
        EntityAlphaReaverfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg ARCHELON_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "archelon",
        0x4E702E,
        0xC19A7D,
        EntityArchelon::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BABY_COLOSSOTEUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "baby_colossoteus",
        0x6862C5,
        0x59596B,
        EntityBabyColossoteus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BASILOSAURUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "basilosaurus",
        0x3E68A5,
        0xCCCCCC,
        EntityBasilosaurus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg HESPERORNIS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "hesperornis",
        0x48362A,
        0xBAAEA1,
        EntityHesperornis::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg ICHTHYOSAURUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "ichthyosaurus",
        0x2A3D6A,
        0xC0CCD9,
        EntityIchthyosaurus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg LEECH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "leech",
        0x321C1B,
        0x384733,
        EntityLeech::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg LIOPLEURODON_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "liopleurodon",
        0x000000,
        0xCCCCCC,
        EntityLiopleurodon::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg MOSASAUR_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "mosasaur",
        0x173458,
        0x9EBFE8,
        EntityMosasaur::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg PLESIOSAUR_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "plesiosaur",
        0x2E2725,
        0x544A41,
        EntityPlesiosaur::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final Item LIOPLEURODON_FOSSIL = new ItemDisplayFossil(
        "liopleurodon_fossil",
        EntityLiopleurodonFossil::new);
    public static final Item PLESIOSAUR_FOSSIL = new ItemDisplayFossil(
        "plesiosaur_fossil",
        EntityPlesiosaurFossil::new);
    public static final Item MOSASAURUS_FOSSIL = new ItemDisplayFossil("mosasaur_fossil", EntityMosasaurusFossil::new);
    public static final Item ALPHA_SKULL = new ItemDisplayFossil(
        "alpha_reaverfish_skull",
        EntityAlphaReaverfishSkull::new);
    public static final Item ALPHA_FANG = new ItemThirdPartyAsset("alpha_fang");
    public static final Item RAW_HESPERORNIS = fishFood("raw_hesperornis", 2, .3F, false);
    public static final Item COOKED_HESPERORNIS = fishFood("cooked_hesperornis", 7, 1F, false);
    public static final Item HESPERORNIS_EGG = ((ItemFood) fishFood("hesperornis_egg", 4, .3F, false))
        .setPotionEffect(net.minecraft.potion.Potion.field_76443_y.id, 60, 0, 1F)
        .setMaxStackSize(16);
    public static final ItemOceanBucket LEECH_BUCKET = new ItemOceanBucket("leech_bucket", EntityLeech::new);
    public static final Item THALASSOPHOBIA_RAW_FISH = fishFood("raw_fish_meat", 2, .3F, true);
    public static final Item THALASSOPHOBIA_COOKED_FISH = fishFood("cooked_fish_meat", 6, 1F, false);

    public static final ItemMobSpawnEgg CLOWNFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "clownfish",
        0xFF6600,
        0xFFE4E4,
        EntityClownfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket CLOWNFISH_BUCKET = new ItemOceanBucket(
        "clownfish_bucket",
        EntityClownfish::new);
    public static final Item RAW_CLOWNFISH = fishFood("raw_clownfish", 2, .3F, false);
    public static final Item COOKED_CLOWNFISH = fishFood("cooked_clownfish", 4, 3F, false);
    public static final ItemMobSpawnEgg BLACK_CLOWNFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "black_clownfish",
        0x191111,
        0xFFE4E4,
        EntityBlackClownfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket BLACK_CLOWNFISH_BUCKET = new ItemOceanBucket(
        "black_clownfish_bucket",
        EntityBlackClownfish::new);
    public static final Item RAW_BLACK_CLOWNFISH = fishFood("raw_black_clownfish", 2, .3F, false);
    public static final Item COOKED_BLACK_CLOWNFISH = fishFood("cooked_black_clownfish", 4, 3F, false);
    public static final ItemMobSpawnEgg BLUE_TANG_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "blue_tang",
        0x000099,
        0x000033,
        EntityBlueTang::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket BLUE_TANG_BUCKET = new ItemOceanBucket("blue_tang_bucket", EntityBlueTang::new);
    public static final Item RAW_BLUE_TANG = fishFood("raw_blue_tang", 2, .3F, false);
    public static final Item COOKED_BLUE_TANG = fishFood("cooked_blue_tang", 4, 3F, false);
    public static final ItemMobSpawnEgg LIONFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "lionfish",
        0xF06A3A,
        0xD9A788,
        EntityLionfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket LIONFISH_BUCKET = new ItemOceanBucket("lionfish_bucket", EntityLionfish::new);
    public static final ItemMobSpawnEgg MORAY_EEL_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "moray_eel",
        0x88A647,
        0x4968C8,
        EntityMorayEel::fromEgg,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg BARRACUDA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "barracuda",
        0x6F7D98,
        0x89A8CF,
        EntityBarracuda::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemMobSpawnEgg COELACANTH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "coelacanth",
        0x3A3B6A,
        0xD1D0E8,
        EntityCoelacanth::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket COELACANTH_BUCKET = new ItemOceanBucket(
        "coelacanth_bucket",
        EntityCoelacanth::new);
    public static final ItemMobSpawnEgg VIPERFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "viperfish",
        0x464039,
        0xC2941E,
        EntityViperfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
    public static final ItemOceanBucket VIPERFISH_BUCKET = new ItemOceanBucket(
        "viperfish_bucket",
        EntityViperfish::new);
    public static final ItemMobSpawnEgg ARAPAIMA_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "arapaima",
        0x574B6D,
        0x7B1E36,
        EntityArapaima::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    public static final ItemMobSpawnEgg SWORDFISH_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "swordfish",
        0x1A377E,
        0xCCCDDA,
        EntitySwordfish::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    public static final ItemMobSpawnEgg NARWHAL_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "narwhal",
        0x9C8E7C,
        0x2A2624,
        EntityNarwhal::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    public static final ItemMobSpawnEgg WHALE_SHARK_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "whale_shark",
        0xA7CCD9,
        0xE6E7EF,
        EntityWhaleShark::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    public static final ItemMobSpawnEgg GIANT_SIPHONOPHORE_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "giant_siphonophore",
        0xE2D037,
        0x626AB0,
        EntityGiantSiphonophore::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    public static final ItemMobSpawnEgg JAPANESE_SPIDER_CRAB_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "japanese_spider_crab",
        0xB33224,
        0xE7987C,
        EntityJapaneseSpiderCrab::new,
        () -> ThirdPartyAssets.has("thalassophobia"));

    private static Item fishFood(String name, int nutrition, float saturation, boolean wolfFood) {
        return new ItemFood(nutrition, saturation, wolfFood) {

            @Override
            @SideOnly(Side.CLIENT)
            public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
                itemIcon = ThirdPartyAssets.has("thalassophobia") ? icons.registerIcon("thalassophobia:" + name)
                    : Items.fish.getIconFromDamage(0);
            }

            @Override
            @SideOnly(Side.CLIENT)
            @SuppressWarnings({ "rawtypes", "unchecked" })
            public void getSubItems(Item item, CreativeTabs tab, java.util.List items) {
                if (ThirdPartyAssets.has("thalassophobia")) super.getSubItems(item, tab, items);
            }
        }.setUnlocalizedName("thalassophobia_" + name);
    }

    private SeaMonstersItems() {}

    public static void register() {
        GameRegistry.registerItem(COLOSSOTEUS_SPAWN_EGG, "spawn_egg_colossoteus");
        ((ItemMobSpawnEgg) COLOSSOTEUS_SPAWN_EGG).registerDispenserBehavior();
        GameRegistry.registerItem(BASKING_SHARK_SPAWN_EGG, "spawn_egg_basking_shark");
        BASKING_SHARK_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SUNFISH_SPAWN_EGG, "spawn_egg_sunfish");
        SUNFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(TUNA_SPAWN_EGG, "spawn_egg_tuna");
        TUNA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(OARFISH_SPAWN_EGG, "spawn_egg_oarfish");
        OARFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MANTA_SPAWN_EGG, "spawn_egg_manta");
        MANTA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BULL_SHARK_SPAWN_EGG, "spawn_egg_bull_shark");
        BULL_SHARK_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MEGALODON_SPAWN_EGG, "spawn_egg_megalodon");
        MEGALODON_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(TOOTH, "thalassophobia_tooth");
        GameRegistry.registerItem(PEARL, "thalassophobia_pearl");
        GameRegistry.registerBlock(MEGALODON_JAW, "megalodon_jaw");
        GameRegistry.registerBlock(DUNKLEOSTEUS_SKULL, "dunkleosteus_skull");
        GameRegistry.registerItem(FIN, "thalassophobia_fin");
        GameRegistry.registerItem(FISH_SCALE, "thalassophobia_fish_scale");
        GameRegistry.registerItem(COLOSSOTEUS_SONAR_ORGAN, "colossoteus_sonar_organ");
        GameRegistry.registerItem(COLOSSOTEUS_FOSSIL, "colossoteus_fossil");
        GameRegistry.registerItem(SHARK_SPAWN_EGG, "spawn_egg_shark");
        SHARK_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(HELICOPRION_SPAWN_EGG, "spawn_egg_helicoprion");
        HELICOPRION_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(XIPHACTINUS_SPAWN_EGG, "spawn_egg_xiphactinus");
        XIPHACTINUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(GLOW_FISH_SPAWN_EGG, "spawn_egg_glow_fish");
        GLOW_FISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(GLOW_FISH_BUCKET, "glow_fish_bucket");
        GameRegistry.registerItem(ANGLERFISH_SPAWN_EGG, "spawn_egg_anglerfish");
        ANGLERFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ANGLERFISH_BUCKET, "anglerfish_bucket");
        GameRegistry.registerItem(GULPER_EEL_SPAWN_EGG, "spawn_egg_gulper_eel");
        GULPER_EEL_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(GULPER_EEL_BUCKET, "gulper_eel_bucket");
        GameRegistry.registerItem(SHELL, "thalassophobia_shell");
        GameRegistry.registerItem(BLACK_PEARL, "thalassophobia_black_pearl");
        GameRegistry.registerItem(RAW_GLOW_FISH, "thalassophobia_raw_glow_fish");
        GameRegistry.registerItem(COOKED_GLOW_FISH, "thalassophobia_cooked_glow_fish");
        GameRegistry.addSmelting(RAW_GLOW_FISH, new net.minecraft.item.ItemStack(COOKED_GLOW_FISH), 1F);
        GameRegistry.registerItem(GOLDFISH_SPAWN_EGG, "spawn_egg_goldfish");
        GOLDFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(GOLDFISH_BUCKET, "goldfish_bucket");
        GameRegistry.registerItem(OCTUS_SPAWN_EGG, "spawn_egg_octus");
        OCTUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(OCTUS_BUCKET, "octus_bucket");
        GameRegistry.registerItem(ANOMALOCARIS_SPAWN_EGG, "spawn_egg_anomalocaris");
        ANOMALOCARIS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(PANDERODUS_SPAWN_EGG, "spawn_egg_panderodus");
        PANDERODUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(PANDERODUS_BUCKET, "panderodus_bucket");
        GameRegistry.registerItem(VERTEBRAT_SPAWN_EGG, "spawn_egg_vertebrat");
        VERTEBRAT_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(VERTEBRAT_BUCKET, "vertebrat_bucket");
        GameRegistry.registerItem(COOKIE_CUTTER_SHARK_SPAWN_EGG, "spawn_egg_cookie_cutter_shark");
        COOKIE_CUTTER_SHARK_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(COOKIE_CUTTER_SHARK_BUCKET, "cookie_cutter_shark_bucket");
        GameRegistry.registerItem(MEGAPIRANHA_SPAWN_EGG, "spawn_egg_megapiranha");
        MEGAPIRANHA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MEGAPIRANHA_BUCKET, "megapiranha_bucket");
        GameRegistry.registerItem(PUFFER_SPAWN_EGG, "spawn_egg_puffer");
        PUFFER_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(RAW_GOLDFISH, "thalassophobia_raw_goldfish");
        GameRegistry.registerItem(COOKED_GOLDFISH, "thalassophobia_cooked_goldfish");
        GameRegistry.registerItem(PANDERODUS_EYE, "thalassophobia_panderodus_eye");
        GameRegistry.addSmelting(RAW_GOLDFISH, new net.minecraft.item.ItemStack(COOKED_GOLDFISH), 1F);
        GameRegistry.registerItem(SEA_HORSE_SPAWN_EGG, "spawn_egg_sea_horse");
        SEA_HORSE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_HORSE_BUCKET, "sea_horse_bucket");
        GameRegistry.registerItem(ALLIGATOR_GAR_SPAWN_EGG, "spawn_egg_alligator_gar");
        ALLIGATOR_GAR_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ALLIGATOR_GAR_BUCKET, "alligator_gar_bucket");
        GameRegistry.registerItem(JELLYFISH_SPAWN_EGG, "spawn_egg_jellyfish");
        JELLYFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(JELLYFISH_BUCKET, "jellyfish_bucket");
        GameRegistry.registerItem(SEA_SNAKE_SPAWN_EGG, "spawn_egg_sea_snake");
        SEA_SNAKE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_SNAKE_BUCKET, "sea_snake_bucket");
        GameRegistry.registerItem(EURYPTERID_SPAWN_EGG, "spawn_egg_eurypterid");
        EURYPTERID_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(EURYPTERID_BUCKET, "eurypterid_bucket");
        GameRegistry.registerItem(AMMONITA_SPAWN_EGG, "spawn_egg_ammonita");
        AMMONITA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ORTHOCERAS_SPAWN_EGG, "spawn_egg_orthoceras");
        ORTHOCERAS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(REAVERFISH_SPAWN_EGG, "spawn_egg_reaverfish");
        REAVERFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(JELLYFISH_JELLY, "thalassophobia_jellyfish_jelly");
        GameRegistry.registerItem(JELLYFISH_JELLY_BREAD, "thalassophobia_jellyfish_jelly_bread");
        GameRegistry.registerItem(NAUTILUS_SHELL_FRAGMENT, "thalassophobia_nautilus_shell_fragment");
        GameRegistry.registerItem(ORTHOCERAS_CONE, "thalassophobia_orthoceras_cone");
        GameRegistry
            .addShapelessRecipe(new net.minecraft.item.ItemStack(JELLYFISH_JELLY_BREAD), JELLYFISH_JELLY, Items.bread);
        GameRegistry.registerItem(ZAPFIN_SPAWN_EGG, "spawn_egg_zapfin");
        ZAPFIN_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ZAPFIN_BUCKET, "zapfin_bucket");
        GameRegistry.registerItem(CNIDARIA_SPAWN_EGG, "spawn_egg_cnidaria");
        CNIDARIA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_PHANTOM_SPAWN_EGG, "spawn_egg_sea_phantom");
        SEA_PHANTOM_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ELECTROPHORUS_SPAWN_EGG, "spawn_egg_electrophorus");
        ELECTROPHORUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(IONIC_SCALE, "thalassophobia_ionic_scale");
        GameRegistry.registerItem(NATURAL_TOXIN, "thalassophobia_natural_toxin");
        GameRegistry.registerItem(CRAB_SPAWN_EGG, "spawn_egg_crab");
        CRAB_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(CRAB_BUCKET, "crab_bucket");
        GameRegistry.registerItem(YETI_CRAB_SPAWN_EGG, "spawn_egg_yeti_crab");
        YETI_CRAB_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(YETI_CRAB_BUCKET, "yeti_crab_bucket");
        GameRegistry.registerItem(SEA_PICKLE_SPAWN_EGG, "spawn_egg_sea_pickle");
        SEA_PICKLE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_PICKLE_BUCKET, "sea_pickle_bucket");
        GameRegistry.registerItem(SEA_SLUDGE_SPAWN_EGG, "spawn_egg_sea_sludge");
        SEA_SLUDGE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_SLUDGE_BUCKET, "sea_sludge_bucket");
        GameRegistry.registerItem(SEA_URCHIN_SPAWN_EGG, "spawn_egg_sea_urchin");
        SEA_URCHIN_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(SEA_URCHIN_BUCKET, "sea_urchin_bucket");
        GameRegistry.registerItem(GIANT_CLAM_SPAWN_EGG, "spawn_egg_giant_clam");
        GIANT_CLAM_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MEGASTAR_SPAWN_EGG, "spawn_egg_megastar");
        MEGASTAR_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BATHOTRAP_SPAWN_EGG, "spawn_egg_bathotrap");
        BATHOTRAP_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MAKA_MAKA_IN_GROUND_SPAWN_EGG, "spawn_egg_maka_maka_in_ground");
        MAKA_MAKA_IN_GROUND_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(RAW_CRAB, "thalassophobia_raw_crab");
        GameRegistry.registerItem(COOKED_CRAB, "thalassophobia_cooked_crab");
        GameRegistry.addSmelting(RAW_HESPERORNIS, new net.minecraft.item.ItemStack(COOKED_HESPERORNIS), 1F);
        GameRegistry.addSmelting(RAW_CRAB, new net.minecraft.item.ItemStack(COOKED_CRAB), 1F);
        GameRegistry.registerItem(WHALE_SPAWN_EGG, "spawn_egg_whale");
        WHALE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(LEEDSICHTHYS_SPAWN_EGG, "spawn_egg_leedsichthys");
        LEEDSICHTHYS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(RIFFHEAD_SPAWN_EGG, "spawn_egg_riffhead");
        RIFFHEAD_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(TUSOTEUTHIS_SPAWN_EGG, "spawn_egg_tusoteuthis");
        TUSOTEUTHIS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(DUNKLEOSTEUS_SPAWN_EGG, "spawn_egg_dunkleosteus");
        DUNKLEOSTEUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ALPHA_REAVERFISH_SPAWN_EGG, "spawn_egg_alpha_reaverfish");
        ALPHA_REAVERFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ARCHELON_SPAWN_EGG, "spawn_egg_archelon");
        ARCHELON_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BABY_COLOSSOTEUS_SPAWN_EGG, "spawn_egg_baby_colossoteus");
        BABY_COLOSSOTEUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BASILOSAURUS_SPAWN_EGG, "spawn_egg_basilosaurus");
        BASILOSAURUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(HESPERORNIS_SPAWN_EGG, "spawn_egg_hesperornis");
        HESPERORNIS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ICHTHYOSAURUS_SPAWN_EGG, "spawn_egg_ichthyosaurus");
        ICHTHYOSAURUS_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(LEECH_SPAWN_EGG, "spawn_egg_leech");
        LEECH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(LIOPLEURODON_SPAWN_EGG, "spawn_egg_liopleurodon");
        LIOPLEURODON_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(MOSASAUR_SPAWN_EGG, "spawn_egg_mosasaur");
        MOSASAUR_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(PLESIOSAUR_SPAWN_EGG, "spawn_egg_plesiosaur");
        PLESIOSAUR_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(LIOPLEURODON_FOSSIL, "liopleurodon_fossil");
        GameRegistry.registerItem(PLESIOSAUR_FOSSIL, "plesiosaur_fossil");
        GameRegistry.registerItem(MOSASAURUS_FOSSIL, "mosasaurus_fossil");
        GameRegistry.registerItem(ALPHA_SKULL, "alpha_skull");
        GameRegistry.registerItem(ALPHA_FANG, "alpha_fang");
        GameRegistry.registerItem(RAW_HESPERORNIS, "raw_hesperornis");
        GameRegistry.registerItem(COOKED_HESPERORNIS, "cooked_hesperornis");
        GameRegistry.registerItem(HESPERORNIS_EGG, "hesperornis_egg");
        GameRegistry.registerItem(LEECH_BUCKET, "leech_bucket");
        GameRegistry.registerItem(CLOWNFISH_SPAWN_EGG, "spawn_egg_clownfish");
        CLOWNFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(CLOWNFISH_BUCKET, "clownfish_bucket");
        GameRegistry.registerItem(RAW_CLOWNFISH, "thalassophobia_raw_clownfish");
        GameRegistry.registerItem(COOKED_CLOWNFISH, "thalassophobia_cooked_clownfish");
        GameRegistry.addSmelting(RAW_CLOWNFISH, new net.minecraft.item.ItemStack(COOKED_CLOWNFISH), 1F);
        GameRegistry.registerItem(BLACK_CLOWNFISH_SPAWN_EGG, "spawn_egg_black_clownfish");
        BLACK_CLOWNFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BLACK_CLOWNFISH_BUCKET, "black_clownfish_bucket");
        GameRegistry.registerItem(RAW_BLACK_CLOWNFISH, "thalassophobia_raw_black_clownfish");
        GameRegistry.registerItem(COOKED_BLACK_CLOWNFISH, "thalassophobia_cooked_black_clownfish");
        GameRegistry.addSmelting(RAW_BLACK_CLOWNFISH, new net.minecraft.item.ItemStack(COOKED_BLACK_CLOWNFISH), 1F);
        GameRegistry.registerItem(BLUE_TANG_SPAWN_EGG, "spawn_egg_blue_tang");
        BLUE_TANG_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BLUE_TANG_BUCKET, "blue_tang_bucket");
        GameRegistry.registerItem(RAW_BLUE_TANG, "thalassophobia_raw_blue_tang");
        GameRegistry.registerItem(COOKED_BLUE_TANG, "thalassophobia_cooked_blue_tang");
        GameRegistry.addSmelting(RAW_BLUE_TANG, new net.minecraft.item.ItemStack(COOKED_BLUE_TANG), 1F);
        GameRegistry.registerItem(LIONFISH_SPAWN_EGG, "spawn_egg_lionfish");
        LIONFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(LIONFISH_BUCKET, "lionfish_bucket");
        GameRegistry.registerItem(MORAY_EEL_SPAWN_EGG, "spawn_egg_moray_eel");
        MORAY_EEL_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(BARRACUDA_SPAWN_EGG, "spawn_egg_barracuda");
        BARRACUDA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(COELACANTH_SPAWN_EGG, "spawn_egg_coelacanth");
        COELACANTH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(COELACANTH_BUCKET, "coelacanth_bucket");
        GameRegistry.registerItem(VIPERFISH_SPAWN_EGG, "spawn_egg_viperfish");
        VIPERFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(VIPERFISH_BUCKET, "viperfish_bucket");
        GameRegistry.registerItem(SWORDFISH_SPAWN_EGG, "spawn_egg_swordfish");
        SWORDFISH_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(NARWHAL_SPAWN_EGG, "spawn_egg_narwhal");
        NARWHAL_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(WHALE_SHARK_SPAWN_EGG, "spawn_egg_whale_shark");
        WHALE_SHARK_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(GIANT_SIPHONOPHORE_SPAWN_EGG, "spawn_egg_giant_siphonophore");
        GIANT_SIPHONOPHORE_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(JAPANESE_SPIDER_CRAB_SPAWN_EGG, "spawn_egg_japanese_spider_crab");
        JAPANESE_SPIDER_CRAB_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(ARAPAIMA_SPAWN_EGG, "spawn_egg_arapaima");
        ARAPAIMA_SPAWN_EGG.registerDispenserBehavior();
        GameRegistry.registerItem(THALASSOPHOBIA_RAW_FISH, "thalassophobia_raw_fish_meat");
        GameRegistry.registerItem(THALASSOPHOBIA_COOKED_FISH, "thalassophobia_cooked_fish_meat");
        GameRegistry
            .addSmelting(THALASSOPHOBIA_RAW_FISH, new net.minecraft.item.ItemStack(THALASSOPHOBIA_COOKED_FISH), 1F);
    }
}
