package industries.angelic.mobrewindseamonsters.compat;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.dynamiclights.config.EntityLightConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;

/** Angelica tracks the moving source. Supernova uses its 4-bit RGB channels when rendering terrain. */
@SideOnly(Side.CLIENT)
public final class GlowFishLight {

    // Supernova can also be installed without Angelica's dynamic lights API.
    private static final boolean AVAILABLE = GlowFishLight.class
        .getResource("/com/gtnewhorizons/angelica/dynamiclights/config/EntityLightConfig.class") != null;

    private GlowFishLight() {}

    public static int level(EntityOceanFish fish) {
        if (!AVAILABLE || !fish.isEntityAlive() || !EntityLightConfig.isEntityTypeEnabled(fish.getClass())) return 0;
        return fish.isBurning() ? 15 : 10;
    }

    public static int color(EntityOceanFish fish) {
        int light = level(fish);
        if (light == 0) return 0;
        if (light == 15) return BlockLightProvider.packRGB(15, 15, 15);
        // Match the pale lure and the yellow spots in the two emissive masks.
        return fish instanceof EntityAnglerfish ? BlockLightProvider.packRGB(7, 9, 10)
            : BlockLightProvider.packRGB(10, 9, 2);
    }
}
