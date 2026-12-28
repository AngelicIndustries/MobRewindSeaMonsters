package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityJellyfish extends EntityVariantFish implements IMob {

    public static final Behavior<EntityJellyfish> BEHAVIOR = swimming(1.5, 0);
    private static final int MIN_CAVE_DEPTH = 34;

    public EntityJellyfish(World world) {
        super(
            world,
            "jellyfish",
            "thalassophobia:entity.jellyfish.hurt",
            "thalassophobia:entity.jellyfish.death",
            0.8f,
            1.0f,
            0,
            2,
            "jellyfish6",
            "jellyfish1",
            "jellyfish4",
            "jellyfish5",
            "jellyfish2",
            "jellyfish3");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(10, 0.4, 16, 0.2);
    }

    @Override
    protected int rollSkin() {
        if (rand.nextFloat() < 0.15F) return 1;
        if (rand.nextFloat() < 0.3F) return 2;
        if (rand.nextFloat() < 0.45F) return 3;
        if (rand.nextFloat() < 0.6F) return 4;
        if (rand.nextFloat() < 0.75F) return 5;
        return 0;
    }

    @Override
    protected String getLivingSound() {
        return FishSounds.DOMAIN + ":" + FishSounds.GLOW_SQUID;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (worldObj.provider.dimensionId != 0 || !worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobSpawning") || !super.getCanSpawnHere()) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
        if (biome == BiomeGenBase.ocean || biome == BiomeGenBase.deepOcean || biome == BiomeGenBase.frozenOcean)
            return true;
        // Count the ground over cave pools too. The pool itself can be shallow.
        return worldObj.getHeightValue(x, z) - y >= MIN_CAVE_DEPTH && !worldObj.canBlockSeeTheSky(x, y, z)
            && worldObj.getBlockLightValue(x, y, z) == 0;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.JELLYFISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .7F) dropItem(Items.slime_ball, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.JELLYFISH_JELLY, rand.nextFloat() < .7F ? 2 : 1);
    }
}
