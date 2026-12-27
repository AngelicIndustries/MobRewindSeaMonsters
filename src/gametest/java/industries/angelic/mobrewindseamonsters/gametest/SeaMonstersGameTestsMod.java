package industries.angelic.mobrewindseamonsters.gametest;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import industries.angelic.behavioral.gametest.GameTests;

/**
 * Registers Sea Monsters' game tests with Behavioral's runner. It lives in the gametest source set, on the classpath
 * only for {@code ./gradlew runServer -PgameTests}, so it never ships.
 */
@Mod(
    modid = "mobrewindseamonstersgametests",
    name = "Mob Rewind: Sea Monsters game tests",
    version = "1",
    dependencies = "required-after:mobrewindseamonsters;required-after:behavioral",
    acceptableRemoteVersions = "*")
public class SeaMonstersGameTestsMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameTests.register(SeaMonstersColossoteusGameTests.class);
        GameTests.register(SeaMonstersOceanGameTests.class);
        GameTests.register(SeaMonstersFishGameTests.class);
        GameTests.register(SeaMonstersFishCrowdGameTests.class);
        GameTests.register(SeaMonstersShoalGameTests.class);
        GameTests.register(ColossoteusScenesGameTests.class);
    }
}
