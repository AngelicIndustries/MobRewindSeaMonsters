package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

abstract class EntityIchthyosaur extends EntityOceanPredator {

    private static final String SOUND = "thalassophobia:entity.ichthyosaurus.";

    EntityIchthyosaur(World world, String skin) {
        super(world, "ichthyosaurus", SOUND + "hurt", SOUND + "death", 1.2F, .9F, 8, 6, skin);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(50, 2, 40, 1.5, 0);
    }

    @Override
    protected String getLivingSound() {
        return SOUND + "ambient";
    }

    protected void consume(EntityPlayer player) {
        if (!player.capabilities.isCreativeMode && --player.getHeldItem().stackSize == 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        player.swingItem();
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != SeaMonstersItems.RAW_GLOW_FISH || !isEntityAlive())
            return super.interact(player);
        if (!worldObj.isRemote) {
            consume(player);
            playSound(FishSounds.DOMAIN + ":entity.dolphin.eat", 1, 1);
            addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 1));
            if (this instanceof EntityIchthyosaurusTamed) heal(8);
        }
        return true;
    }
}
