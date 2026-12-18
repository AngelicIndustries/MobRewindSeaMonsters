package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySunfish extends EntityOceanFish {

    public static final Behavior<EntitySunfish> BEHAVIOR = swimming(1, 1.2);

    public EntitySunfish(World world) {
        super(world, "sunfish", FishSounds.PUFFER_FISH, 1.2F, 1.8F, 2, 5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(30, .8, 16, .3);
    }

    @Override
    protected void dropCatch() {
        int meat = 1;
        for (int i = 0; i < 4; i++) if (rand.nextFloat() < .6F) meat++;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
        if (rand.nextFloat() < .8F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (rand.nextFloat() < .8F) dropItem(Items.bone, 1);
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .8F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
    }
}
