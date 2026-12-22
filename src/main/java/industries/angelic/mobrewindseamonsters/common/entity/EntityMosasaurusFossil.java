package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityMosasaurusFossil extends EntityDisplayFossil {

    public EntityMosasaurusFossil(World world) {
        super(world, "mosasaur_fossil", 3.6F, 2.7F);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.MOSASAURUS_FOSSIL;
    }
}
