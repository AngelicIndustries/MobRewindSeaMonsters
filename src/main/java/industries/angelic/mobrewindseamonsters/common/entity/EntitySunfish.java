package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;

public final class EntitySunfish extends EntityOceanFish {

    public static final Behavior<EntitySunfish> BEHAVIOR = swimming(1, 1.2);

    public EntitySunfish(World world) {
        super(world, "sunfish", FishSounds.PUFFER_FISH, 1.2F, 1.8F, 2, 5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(30, .8, 16, .3);
    }

    @Override
    protected void dropCatch() {
        dropSunfishCatch();
    }
}
