package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.compat.GlowFishLight;

public final class EntityGlowFish extends EntityOceanFish {

    public static final Behavior<EntityGlowFish> BEHAVIOR = timidSwimmer();

    // Angelica adds these virtual methods to Entity. Leave its defaults alone without Supernova.
    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return GlowFishLight.level(this);
    }

    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return GlowFishLight.color(this);
    }

    public EntityGlowFish(World world) {
        super(world, "glow_fish", FishSounds.TROPICAL_FISH, .5F, .3F, 0, 2);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return worldObj.provider.dimensionId == 0 && !worldObj.isDaytime() && super.getCanSpawnHere();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(3, .8, 16, 0);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.GLOW_FISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_GLOW_FISH, 1);
        if (rand.nextFloat() < .1F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
