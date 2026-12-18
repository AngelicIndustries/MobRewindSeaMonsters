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

    private SeaMonstersConfig() {}
}
