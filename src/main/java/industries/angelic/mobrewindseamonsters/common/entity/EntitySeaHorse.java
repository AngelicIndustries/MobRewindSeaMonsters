package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySeaHorse extends EntityVariantFish {

    public static final Behavior<EntitySeaHorse> BEHAVIOR = swimming(1, 1);

    public EntitySeaHorse(World world) {
        super(
            world,
            "sea_horse",
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.death,
            0.4f,
            0.6f,
            0,
            2,
            "sea_horse1",
            "sea_horse5",
            "sea_horse4",
            "sea_horse3",
            "sea_horse2");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(5, 0.4, 16, 0);
    }

    @Override
    protected int rollSkin() {
        if (rand.nextFloat() < 0.05F) return 1;
        if (rand.nextFloat() < 0.1F) return 2;
        if (rand.nextFloat() < 0.18F) return 3;
        if (rand.nextFloat() < 0.25F) return 4;
        return 0;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.SEA_HORSE_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        // No player-kill loot.
    }
}
