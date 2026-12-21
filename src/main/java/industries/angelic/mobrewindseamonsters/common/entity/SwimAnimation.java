package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;

final class SwimAnimation {

    private SwimAnimation() {}

    // The client interpolates positions and clears velocity. Count dives as well as horizontal
    // travel, ignoring buoyancy drift and the Colossoteus's slow vertical bob at rest.
    static double speed(EntityLivingBase fish) {
        if (!fish.isInWater() || fish.isRiding()) return 0;
        double distanceSq = fish.getDistanceSq(fish.prevPosX, fish.prevPosY, fish.prevPosZ);
        return distanceSq > .02 * .02 ? Math.sqrt(distanceSq) : 0;
    }
}
