package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityLiopleurodonFossil extends EntityDisplayFossil {

    public EntityLiopleurodonFossil(World world) {
        super(world, "liopleurodon_fossil", 2.25F, 1.95F);
    }

    @Override
    protected Item fossilItem() {
        return SeaMonstersItems.LIOPLEURODON_FOSSIL;
    }
}
