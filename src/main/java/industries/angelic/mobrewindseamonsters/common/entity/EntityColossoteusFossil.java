package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityColossoteusFossil extends EntityDisplayFossil {

    public EntityColossoteusFossil(World world) {
        super(world, "colossoteus_fossil", 4, 9);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.COLOSSOTEUS_FOSSIL;
    }
}
