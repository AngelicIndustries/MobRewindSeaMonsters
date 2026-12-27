package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityArapaima extends EntityFishHunter {

    public static final Behavior<EntityArapaima> BEHAVIOR = hunter(
        prey(
            EntityFishHunter.<EntityArapaima>revenge(false),
            5,
            EntityMegapiranha.class,
            EntityVertebrat.class,
            EntityGoldfish.class,
            EntityGlowFish.class,
            EntityClownfish.class,
            EntityBlackClownfish.class,
            EntityBlueTang.class),
        hunt(5, 4)).build();

    public EntityArapaima(World world) {
        super(
            world,
            "arapaima",
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.SALMON.death,
            1.2F * 1.6F,
            .4F * 1.6F,
            0,
            4);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 5;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 2, 40, .3, 6);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(TROPICAL + "hurt", 1, .5F);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 2 + rolls(3, .5F));
        boneMeal(.1F);
        boneMeal(.1F);
    }
}
