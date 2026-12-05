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
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class SeaMonstersItems {

    public static final Item COLOSSOTEUS_SPAWN_EGG = new ItemMobSpawnEgg(
        MobRewindSeaMonsters.MODID,
        "colossoteus",
        0x43525A,
        0xADB8AB,
        EntityColossoteus::new,
        () -> ThirdPartyAssets.has("thalassophobia"));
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
        GameRegistry.registerItem(COLOSSOTEUS_SONAR_ORGAN, "colossoteus_sonar_organ");
        GameRegistry.registerItem(COLOSSOTEUS_FOSSIL, "colossoteus_fossil");
        GameRegistry.registerItem(THALASSOPHOBIA_RAW_FISH, "thalassophobia_raw_fish_meat");
    }
}
