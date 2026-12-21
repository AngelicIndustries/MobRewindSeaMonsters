package industries.angelic.mobrewindseamonsters.common.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

final class ItemNaturalToxin extends ItemFood {

    ItemNaturalToxin() {
        super(1, .3F, false);
        setAlwaysEdible();
        setUnlocalizedName("thalassophobia_natural_toxin");
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && !player.capabilities.isCreativeMode)
            player.attackEntityFrom(new DamageSource("thalassophobia.toxin").setDamageBypassesArmor(), 1000);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("item.thalassophobia_natural_toxin.warning"));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister icons) {
        itemIcon = ThirdPartyAssets.has("thalassophobia") ? icons.registerIcon("thalassophobia:natural_toxin")
            : Items.fish.getIconFromDamage(0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("rawtypes")
    public void getSubItems(Item item, CreativeTabs tab, List items) {
        if (ThirdPartyAssets.has("thalassophobia")) super.getSubItems(item, tab, items);
    }
}
