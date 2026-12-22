package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityAlphaReaverfishSkull extends EntityDisplayFossil {

    public EntityAlphaReaverfishSkull(World world) {
        super(world, "reaverfish_alpha_skull", 3F, 4.5F);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.ALPHA_SKULL;
    }
}
