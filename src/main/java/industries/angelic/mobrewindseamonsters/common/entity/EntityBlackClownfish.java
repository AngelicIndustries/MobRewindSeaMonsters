package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBlackClownfish extends EntityTimidFish {

    public static final Behavior<EntityBlackClownfish> BEHAVIOR = timidSwimmer();

    public EntityBlackClownfish(World world) {
        super(
            world,
            "black_clownfish",
            FishSounds.TROPICAL_FISH,
            0.5F,
            0.3F,
            SeaMonstersItems.BLACK_CLOWNFISH_BUCKET,
            SeaMonstersItems.RAW_BLACK_CLOWNFISH);
    }
}
