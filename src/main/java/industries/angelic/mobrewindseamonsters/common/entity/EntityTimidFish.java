package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.ItemOceanBucket;

abstract class EntityTimidFish extends EntityOceanFish {

    private final ItemOceanBucket bucket;
    private final Item raw;

    EntityTimidFish(World world, String id, FishSounds sounds, float width, float height, ItemOceanBucket bucket,
        Item raw) {
        super(world, id, sounds, width, height, 0, 2);
        this.bucket = bucket;
        this.raw = raw;
    }

    protected int health() {
        return 3;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(health(), .8, 16, 0);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return bucket.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(raw, 1);
        if (rand.nextFloat() < .1F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 5;
    }
}
