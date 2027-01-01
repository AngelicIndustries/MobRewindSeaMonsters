package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public final class EntityViperfish extends EntityFishHunter implements IMob {

    public static final Behavior<EntityViperfish> BEHAVIOR = hunter(
        prey(
            EntityFishHunter.<EntityViperfish>targets(true, 5),
            6,
            EntityClownfish.class,
            EntityBlackClownfish.class,
            EntityBlueTang.class,
            EntityGlowFish.class,
            EntityGoldfish.class,
            EntitySeaHorse.class),
        hunt(6, 4)).build();

    public EntityViperfish(World world) {
        super(
            world,
            "viperfish",
            TROPICAL + "hurt",
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.death,
            1.2F,
            .3F,
            0,
            3);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 8;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 2, 40, .2, 3);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return super.getCanSpawnHere() && Habitat.darkWater(this, SeaMonstersConfig.viperfishMinimumDepth);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.VIPERFISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2);
        playSound(TROPICAL + "death", 1, .5F);
    }

    @Override
    protected void dropCatch() {
        int teeth = rolls(2, .5F);
        if (teeth > 0) dropItem(SeaMonstersItems.TOOTH, teeth);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        boneMeal(.5F);
    }
}
