package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityTuna extends EntityOceanFish {

    public static final Behavior<EntityTuna> BEHAVIOR = swimming(.8, 0);

    public EntityTuna(World world) {
        super(world, "tuna", FishSounds.SALMON, 1.2F, .8F, 3, 4);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(20, 3, 40, .6);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        // The original explicitly grants adventure/kill_a_mob for a player kill, even with loot off.
        if (!worldObj.isRemote && source.getEntity() instanceof EntityPlayer)
            ((EntityPlayer) source.getEntity()).triggerAchievement(AchievementList.killEnemy);
    }

    @Override
    protected void dropCatch() {
        // Each second piece is conditional on the first one in that pair.
        int meat = 0;
        for (int i = 0; i < 4; i++) {
            if (rand.nextFloat() < .7F) meat += rand.nextFloat() < .7F ? 2 : 1;
        }
        if (meat > 0) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
    }
}
