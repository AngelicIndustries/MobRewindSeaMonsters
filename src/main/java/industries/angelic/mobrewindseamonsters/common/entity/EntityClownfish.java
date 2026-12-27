package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityClownfish extends EntityTimidFish {

    public static final Behavior<EntityClownfish> BEHAVIOR = timidSwimmer();

    public EntityClownfish(World world) {
        super(
            world,
            "clownfish",
            FishSounds.TROPICAL_FISH,
            0.5F,
            0.3F,
            SeaMonstersItems.CLOWNFISH_BUCKET,
            SeaMonstersItems.RAW_CLOWNFISH);
    }
}
