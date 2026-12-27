package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityLionfish extends EntityTimidFish {

    public static final Behavior<EntityLionfish> BEHAVIOR = timidSwimmer();

    public EntityLionfish(World world) {
        super(
            world,
            "lionfish",
            FishSounds.PUFFER_FISH,
            0.8F,
            0.9F,
            SeaMonstersItems.LIONFISH_BUCKET,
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
    public void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || !isEntityAlive()
            || player.capabilities.isCreativeMode
            || player.isBlocking()
            || player.isPotionActive(Potion.poison)) return;
        if (!worldObj
            .isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 1));
        }
    }
}
