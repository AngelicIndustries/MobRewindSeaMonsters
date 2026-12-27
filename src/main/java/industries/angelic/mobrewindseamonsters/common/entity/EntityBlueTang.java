package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBlueTang extends EntityTimidFish {

    public static final Behavior<EntityBlueTang> BEHAVIOR = timidSwimmer();

    public EntityBlueTang(World world) {
        super(
            world,
            "blue_tang",
            FishSounds.TROPICAL_FISH,
            0.5F,
            0.3F,
            SeaMonstersItems.BLUE_TANG_BUCKET,
            SeaMonstersItems.RAW_BLUE_TANG);
    }
}
