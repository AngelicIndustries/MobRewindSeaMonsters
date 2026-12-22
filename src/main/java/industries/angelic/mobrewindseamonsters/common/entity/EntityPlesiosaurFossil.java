package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityPlesiosaurFossil extends EntityDisplayFossil {

    public EntityPlesiosaurFossil(World world) {
        super(world, "plesiosaur_fossil", 1.5F, 2F);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.PLESIOSAUR_FOSSIL;
    }
}
