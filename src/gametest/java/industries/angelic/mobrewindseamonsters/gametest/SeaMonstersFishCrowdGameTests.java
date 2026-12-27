package industries.angelic.mobrewindseamonsters.gametest;

import java.util.function.Function;

import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import industries.angelic.behavioral.gametest.CrowdCost;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArapaima;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBarracuda;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlackClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlueTang;
import industries.angelic.mobrewindseamonsters.common.entity.EntityClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCoelacanth;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJapaneseSpiderCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLionfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMorayEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityNarwhal;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySwordfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityViperfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhaleShark;

public final class SeaMonstersFishCrowdGameTests {

    private static void tank(TestContext t, Function<World, ? extends EntityLiving> fish) {
        tank(t, fish, 1.5);
    }

    private static void tank(TestContext t, Function<World, ? extends EntityLiving> fish, double limit) {
        // Keep the player and both crowds in the same water across all eight phases.
        t.fill(-23, 0, -23, 23, 6, -23, Blocks.glass);
        t.fill(-23, 0, 23, 23, 6, 23, Blocks.glass);
        t.fill(-23, 0, -22, -23, 6, 22, Blocks.glass);
        t.fill(23, 0, -22, 23, 6, 22, Blocks.glass);
        t.fill(-22, 6, -22, 22, 6, 22, Blocks.glass);
        t.fill(-22, 0, -22, 22, 5, 22, Blocks.water);
        CrowdCost.check(t, 100, limit, fish);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Clownfish in water")
    public static void clownfish(TestContext t) {
        tank(t, EntityClownfish::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Black clownfish in water")
    public static void blackClownfish(TestContext t) {
        tank(t, EntityBlackClownfish::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Blue tang in water")
    public static void blueTang(TestContext t) {
        tank(t, EntityBlueTang::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Lionfish in water")
    public static void lionfish(TestContext t) {
        tank(t, EntityLionfish::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Moray eel in water")
    public static void morayEel(TestContext t) {
        tank(t, EntityMorayEel::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Barracuda in water")
    public static void barracuda(TestContext t) {
        tank(t, EntityBarracuda::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Coelacanth in water")
    public static void coelacanth(TestContext t) {
        tank(t, EntityCoelacanth::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Viperfish in water")
    public static void viperfish(TestContext t) {
        tank(t, EntityViperfish::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Swordfish in water")
    public static void swordfish(TestContext t) {
        tank(t, EntitySwordfish::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Narwhal in water")
    public static void narwhal(TestContext t) {
        tank(t, EntityNarwhal::new, 3);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Whale Shark in water")
    public static void whaleShark(TestContext t) {
        tank(t, EntityWhaleShark::new, 3);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Japanese Spider Crab in water")
    public static void japaneseSpiderCrab(TestContext t) {
        tank(t, EntityJapaneseSpiderCrab::new);
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "A hundred Arapaima in water")
    public static void arapaima(TestContext t) {
        tank(t, EntityArapaima::new);
    }
}
