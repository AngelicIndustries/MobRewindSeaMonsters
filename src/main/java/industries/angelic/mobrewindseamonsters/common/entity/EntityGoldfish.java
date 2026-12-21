package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityGoldfish extends EntityOceanFish {

    public static final Behavior<EntityGoldfish> BEHAVIOR = timidSwimmer();

    public EntityGoldfish(World world) {
        super(world, "goldfish", FishSounds.TROPICAL_FISH, 0.5f, 0.3f, 0, 2);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(3, 0.8, 16, 0);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.GOLDFISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_GOLDFISH, 1);
        if (rand.nextFloat() < .1F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
