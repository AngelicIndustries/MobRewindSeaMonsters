package industries.angelic.mobrewindseamonsters.config;

import com.gtnewhorizon.gtnhlib.config.Config;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;

@Config(modid = MobRewindSeaMonsters.MODID, category = "mobs", configSubDirectory = MobRewindSeaMonsters.MODID)
@Config.LangKeyPattern(pattern = "%mod.config.%cat.%field")
@Config.Sync
public final class SeaMonstersConfig {

    @Config.DefaultBoolean(true)
    public static boolean enableColossoteusSpawning = true;
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int colossoteusSpawnWeight = 10;
    @Config.DefaultBoolean(true)
    public static boolean colossoteusBlockBreaking = true;
    @Config.Comment("Colossoteus despawns only when the nearest player is farther than this many blocks (0 = never despawn). Vanilla mobs use ~32.")
    @Config.DefaultInt(128)
    @Config.RangeInt(min = 0, max = 256)
    public static int colossoteusDespawnRange = 128;

    @Config.Comment("Trace one existing Colossoteus by server UUID, without renaming it or changing saved AI state. Empty disables this selector.")
    @Config.DefaultString("")
    public static String colossoteusTraceUuid = "";

    @Config.Comment("Trace every Colossoteus without naming or UUID selection. For AI tuning; leave off in normal play.")
    @Config.DefaultBoolean(false)
    public static boolean colossoteusTraceAll = false;

    @Config.Comment("Set to zero to disable natural Basking Shark spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int baskingSharkSpawnWeight = 16;

    @Config.Comment("Set to zero to disable natural Sunfish spawns.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int sunfishSpawnWeight = 20;

    @Config.Comment("Set to zero to disable natural Tuna spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int tunaSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Oarfish spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int oarfishSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Manta spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int mantaSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Bull Shark spawns.")
    @Config.DefaultInt(13)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int bullSharkSpawnWeight = 13;

    @Config.Comment("Set to zero to disable natural Megalodon spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int megalodonSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Shark spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int sharkSpawnWeight = 16;

    @Config.Comment("Set to zero to disable natural Helicoprion spawns.")
    @Config.DefaultInt(12)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int helicoprionSpawnWeight = 12;

    @Config.Comment("Set to zero to disable natural Xiphactinus spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int xiphactinusSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Glow Fish spawns.")
    @Config.DefaultInt(120)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int glowFishSpawnWeight = 120;

    @Config.Comment("Set to zero to disable natural Anglerfish spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int anglerfishSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Gulper Eel spawns.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int gulperEelSpawnWeight = 20;

    @Config.Comment("Set to zero to disable natural Goldfish spawns.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int goldfishSpawnWeight = 5;

    @Config.Comment("Set to zero to disable natural Octus spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int octusSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Anomalocaris spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int anomalocarisSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Panderodus spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int panderodusSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Vertebrat spawns.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int vertebratSpawnWeight = 20;

    @Config.Comment("Set to zero to disable natural Cookie Cutter Shark spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int cookieCutterSharkSpawnWeight = 16;

    @Config.Comment("Set to zero to disable natural Megapiranha spawns.")
    @Config.DefaultInt(30)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int megapiranhaSpawnWeight = 30;

    @Config.Comment("Set to zero to disable natural Puffer spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int pufferSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Sea Horse spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaHorseSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Alligator Gar spawns.")
    @Config.DefaultInt(30)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int alligatorGarSpawnWeight = 30;

    @Config.Comment("Set to zero to disable natural Jellyfish spawns.")
    @Config.DefaultInt(40)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int jellyfishSpawnWeight = 40;

    @Config.Comment("Minimum cover above Jellyfish in dark pools outside vanilla oceans. Darkness and a roof are still required.")
    @Config.DefaultInt(34)
    @Config.RangeInt(min = 0, max = 4096)
    public static int jellyfishMinimumDepth = 34;

    @Config.Comment("Set to zero to disable natural Sea Snake spawns.")
    @Config.DefaultInt(12)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaSnakeSpawnWeight = 12;

    @Config.Comment("Set to zero to disable natural Eurypterid spawns.")
    @Config.DefaultInt(22)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int eurypteridSpawnWeight = 22;

    @Config.Comment("Set to zero to disable natural Ammonite spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int ammonitaSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Orthoceras spawns.")
    @Config.DefaultInt(14)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int orthocerasSpawnWeight = 14;

    @Config.Comment("Set to zero to disable natural Reaverfish spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int reaverfishSpawnWeight = 16;

    @Config.Comment("Set to zero to disable natural Zapfin spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int zapfinSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Cnidaria spawns.")
    @Config.DefaultInt(27)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int cnidariaSpawnWeight = 27;

    @Config.Comment("Set to zero to disable natural Sea Phantom spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaPhantomSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Electrophorus spawns.")
    @Config.DefaultInt(14)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int electrophorusSpawnWeight = 14;

    @Config.Comment("Electric Shock potion ID. Use the same free slot on server and client. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @Config.DefaultInt(43)
    @Config.RequiresMcRestart
    public static int electricShockPotionId = 43;

    @Config.Comment("Set to zero to disable natural Crab spawns.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int crabSpawnWeight = 20;

    @Config.Comment("Set to zero to disable natural Yeti Crab spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int yetiCrabSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Sea Pickle spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaPickleSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Sea Sludge spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaSludgeSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Sea Urchin spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int seaUrchinSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Giant Clam spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int giantClamSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Megastar spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int megastarSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Bathotrap spawns.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int bathotrapSpawnWeight = 20;

    @Config.Comment("Set to zero to disable natural Maka Maka spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int makaMakaSpawnWeight = 25;

    @Config.Comment("Set to zero to disable natural Free-swimming Maka Maka spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int makaMakaSwimSpawnWeight = 8;

    @Config.Comment("Set to zero to disable Crab spawns on dark beaches.")
    @Config.DefaultInt(50)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int shoreCrabSpawnWeight = 50;

    @Config.Comment("Set to zero to disable natural Whale spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int whaleSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Leedsichthys spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int leedsichthysSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Riffhead spawns.")
    @Config.DefaultInt(11)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int riffheadSpawnWeight = 11;

    @Config.Comment("Set to zero to disable natural Tusoteuthis spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int tusoteuthisSpawnWeight = 8;

    @Config.Comment("Set to zero to disable natural Dunkleosteus spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int dunkleosteusSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Alpha Reaverfish spawns.")
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int alphaReaverfishSpawnWeight = 3;

    @Config.Comment("Set to zero to disable natural Archelon spawns.")
    @Config.DefaultInt(17)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int archelonSpawnWeight = 17;

    @Config.Comment("Set to zero to disable natural Baby Colossoteus spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int babyColossoteusSpawnWeight = 15;

    @Config.Comment("Set to zero to disable natural Basilosaurus spawns.")
    @Config.DefaultInt(11)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int basilosaurusSpawnWeight = 11;

    @Config.Comment("Set to zero to disable natural Dead Archelon spawns.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int deadArchelonSpawnWeight = 5;

    @Config.Comment("Set to zero to disable natural Hesperornis spawns.")
    @Config.DefaultInt(50)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int hesperornisSpawnWeight = 50;

    @Config.Comment("Set to zero to disable natural Ichthyosaurus spawns.")
    @Config.DefaultInt(17)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int ichthyosaurusSpawnWeight = 17;

    @Config.Comment("Set to zero to disable natural Leech spawns.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int leechSpawnWeight = 5;

    @Config.Comment("Set to zero to disable natural Liopleurodon spawns.")
    @Config.DefaultInt(12)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int liopleurodonSpawnWeight = 12;

    @Config.Comment("Set to zero to disable natural Mosasaurus spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int mosasaurSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Plesiosaur spawns.")
    @Config.DefaultInt(14)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int plesiosaurSpawnWeight = 14;

    @Config.Comment("Use the same free potion slot on server and client. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @Config.DefaultInt(44)
    @Config.RequiresMcRestart
    public static int mothersCallPotionId = 44;

    @Config.Comment("Use the same free potion slot on server and client. Use 1 to 127, or higher with the EndlessIDs potion module.")
    @Config.DefaultInt(45)
    @Config.RequiresMcRestart
    public static int leechInfectionPotionId = 45;

    @Config.Comment("Set to zero to disable natural Clownfish spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int clownfishSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Black Clownfish spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int blackClownfishSpawnWeight = 8;

    @Config.Comment("Set to zero to disable natural Blue Tang spawns.")
    @Config.DefaultInt(10)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int blueTangSpawnWeight = 10;

    @Config.Comment("Set to zero to disable natural Lionfish spawns.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int lionfishSpawnWeight = 8;

    @Config.Comment("Set to zero to disable natural Moray Eel spawns.")
    @Config.DefaultInt(28)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int morayEelSpawnWeight = 28;

    @Config.Comment("Set to zero to disable natural Barracuda spawns.")
    @Config.DefaultInt(18)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int barracudaSpawnWeight = 18;

    @Config.Comment("Set to zero to disable natural Coelacanth spawns.")
    @Config.DefaultInt(15)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int coelacanthSpawnWeight = 15;

    @Config.Comment("Minimum Coelacanth depth in dark water, including the occupied block. Solid cover also counts in caves.")
    @Config.DefaultInt(23)
    @Config.RangeInt(min = 2, max = 4096)
    public static int coelacanthMinimumDepth = 23;

    @Config.Comment("Set to zero to disable natural Viperfish spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int viperfishSpawnWeight = 16;

    @Config.Comment("Minimum Viperfish depth in dark water, including the occupied block. Solid cover also counts in caves.")
    @Config.DefaultInt(27)
    @Config.RangeInt(min = 2, max = 4096)
    public static int viperfishMinimumDepth = 27;

    @Config.Comment("Set to zero to disable natural Arapaima spawns.")
    @Config.DefaultInt(24)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int arapaimaSpawnWeight = 24;

    @Config.Comment("Set to zero to disable natural Swordfish spawns.")
    @Config.DefaultInt(17)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int swordfishSpawnWeight = 17;

    @Config.Comment("Set to zero to disable natural Narwhal spawns.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int narwhalSpawnWeight = 16;

    @Config.Comment("Set to zero to disable natural Whale Shark spawns.")
    @Config.DefaultInt(14)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int whaleSharkSpawnWeight = 14;

    @Config.Comment("Set to zero to disable natural Japanese Spider Crab spawns.")
    @Config.DefaultInt(25)
    @Config.RangeInt(min = 0, max = 1000)
    @Config.RequiresMcRestart
    public static int japaneseSpiderCrabSpawnWeight = 25;

    private SeaMonstersConfig() {}
}
