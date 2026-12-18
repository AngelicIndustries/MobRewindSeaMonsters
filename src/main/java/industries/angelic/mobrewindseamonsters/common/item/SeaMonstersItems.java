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
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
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
    public static final Item FIN = new ItemThirdPartyAsset("fin");
    public static final Item FISH_SCALE = new ItemThirdPartyAsset("fish_scale");
    public static final Item COLOSSOTEUS_SONAR_ORGAN = new ItemThirdPartyAsset("sonar_organ");
    public static final Item COLOSSOTEUS_FOSSIL = new ItemColossoteusFossil();
    public static final Item THALASSOPHOBIA_RAW_FISH = new ItemFood(2, .1F, true) {

        @Override
        @SideOnly(Side.CLIENT)
        public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
            itemIcon = ThirdPartyAssets.has("thalassophobia") ? icons.registerIcon("thalassophobia:raw_fish_meat")
                : Items.fish.getIconFromDamage(0);
        }

        @Override
        @SideOnly(Side.CLIENT)
        @SuppressWarnings({ "rawtypes", "unchecked" })
        public void getSubItems(Item item, CreativeTabs tab, java.util.List items) {
            if (ThirdPartyAssets.has("thalassophobia")) super.getSubItems(item, tab, items);
        }
    }.setUnlocalizedName("thalassophobia_raw_fish_meat");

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
        GameRegistry.registerItem(FIN, "thalassophobia_fin");
        GameRegistry.registerItem(FISH_SCALE, "thalassophobia_fish_scale");
        GameRegistry.registerItem(COLOSSOTEUS_SONAR_ORGAN, "colossoteus_sonar_organ");
        GameRegistry.registerItem(COLOSSOTEUS_FOSSIL, "colossoteus_fossil");
        GameRegistry.registerItem(THALASSOPHOBIA_RAW_FISH, "thalassophobia_raw_fish_meat");
    }
}
