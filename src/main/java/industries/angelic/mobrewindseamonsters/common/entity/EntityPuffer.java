package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityPuffer extends EntityOceanPredator implements IMob {

    private int inflatedTicks;

    public static final Behavior<EntityPuffer> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityPuffer>targets(false, 4),
        EntityOceanPredator.<EntityPuffer>attacks(15.0)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityPuffer(World world) {
        super(
            world,
            "puffer",
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.PUFFER_FISH.death,
            1.0f,
            0.7f,
            2,
            5,
            "puffer_normal",
            "puffer_blown");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 2.5, 16, 0.2, 5);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.STING, .8F, 1);
        player.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 1));
        if (inflatedTicks == 0) {
            selectSkin(1);
            playSound(FishSounds.DOMAIN + ":" + FishSounds.INFLATE, 1, 1);
        }
        inflatedTicks = 100;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote && inflatedTicks > 0 && --inflatedTicks == 0) {
            selectSkin(0);
            playSound(FishSounds.DOMAIN + ":" + FishSounds.DEFLATE, 1, 1);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("InflatedTicks", inflatedTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        inflatedTicks = Math.max(0, Math.min(100, tag.getInteger("InflatedTicks")));
        selectSkin(inflatedTicks > 0 ? 1 : 0);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 2 : 1);
    }
}
