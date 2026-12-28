package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import industries.angelic.mobrewindseamonsters.SpawnRules;

public enum Habitat {

    REEF,
    OPEN,
    FROZEN,
    DEEP,
    FRESH;

    void spawn(Class<? extends EntityOceanFish> type, int weight, int min, int max) {
        if (weight <= 0) return;
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome != null && includes(biome))
                SpawnRules.addSpawn(type, weight, min, max, EnumCreatureType.waterCreature, biome);
        }
    }

    public boolean includes(BiomeGenBase biome) {
        boolean cold = BiomeDictionary.isBiomeOfType(biome, Type.COLD)
            || BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
        if (this == FRESH) return !cold
            && (BiomeDictionary.isBiomeOfType(biome, Type.RIVER) || BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE)
                || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP));
        if (!BiomeDictionary.isBiomeOfType(biome, Type.OCEAN)) return false;
        if (this == FROZEN)
            return biome == BiomeGenBase.frozenOcean || BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
        // Forge has no deep or lukewarm ocean tag. Use an ocean's relief and the water column.
        if (this == DEEP) return biome != BiomeGenBase.ocean && biome != BiomeGenBase.frozenOcean;
        return !cold && (this == OPEN || biome.rootHeight > BiomeGenBase.deepOcean.rootHeight);
    }

    public static boolean darkWater(EntityLiving fish, int depth) {
        World world = fish.worldObj;
        int x = MathHelper.floor_double(fish.posX), y = MathHelper.floor_double(fish.posY),
            z = MathHelper.floor_double(fish.posZ);
        if (world.getBlockLightValue(x, y, z) > 7) return false;
        for (int i = 2; i < depth; i++) {
            if (world.getBlock(x, y + i, z)
                .getMaterial() == Material.water) continue;
            // A deep cave pool can have an air gap between the water and its roof.
            if (world.getHeightValue(x, z) - y < depth) return false;
            int stone = 0;
            for (int j = i; j <= depth * 2; j++) {
                if (world.getBlock(x, y + j, z)
                    .getMaterial()
                    .isSolid() && ++stone >= depth) return true;
            }
            return false;
        }
        return true;
    }
}
