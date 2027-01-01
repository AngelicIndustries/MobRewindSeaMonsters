package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public final class EntityCoelacanth extends EntityTimidFish {

    public static final Behavior<EntityCoelacanth> BEHAVIOR = timidSwimmer();

    public EntityCoelacanth(World world) {
        super(
            world,
            "coelacanth",
            FishSounds.TROPICAL_FISH,
            0.8F,
            0.6F,
            SeaMonstersItems.COELACANTH_BUCKET,
            SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 4;
    }

    @Override
    protected int health() {
        return 8;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return super.getCanSpawnHere() && Habitat.darkWater(this, SeaMonstersConfig.coelacanthMinimumDepth);
    }
}
