package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBaskingShark extends EntityOceanFish {

    public static final Behavior<EntityBaskingShark> BEHAVIOR = swimming(.3, 30);

    public EntityBaskingShark(World world) {
        super(world, "basking_shark", FishSounds.GUARDIAN, 2, 2.2F, 5, 10);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(60, 3, 40, 1);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 6 : 3);
        dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 5 : 2);
    }
}
