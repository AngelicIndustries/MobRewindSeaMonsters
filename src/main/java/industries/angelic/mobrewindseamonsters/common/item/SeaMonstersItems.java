package industries.angelic.mobrewindseamonsters.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewind.common.item.ItemMobSpawnEgg;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.block.BlockMegalodonJaw;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBullShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.entity.EntityXiphactinus;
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
    public static final BlockMegalodonJaw MEGALODON_JAW = new BlockMegalodonJaw();
    public static final Item TOOTH = new ItemThirdPartyAsset("tooth");
    public static final Item PEARL = new ItemThirdPartyAsset("pearl");
    public static final Item FIN = new ItemThirdPartyAsset("fin");
    public static final Item FISH_SCALE = new ItemThirdPartyAsset("fish_scale");
    public static final Item COLOSSOTEUS_SONAR_ORGAN = new ItemThirdPartyAsset("sonar_organ");
    public static final Item COLOSSOTEUS_FOSSIL = new ItemColossoteusFossil();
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
    public static final Item THALASSOPHOBIA_RAW_FISH = fishFood("raw_fish_meat", 2, .1F, true);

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
        GameRegistry.registerItem(THALASSOPHOBIA_RAW_FISH, "thalassophobia_raw_fish_meat");
    }
}
