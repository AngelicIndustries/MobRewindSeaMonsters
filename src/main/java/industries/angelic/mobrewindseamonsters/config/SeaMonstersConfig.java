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

    private SeaMonstersConfig() {}
}
