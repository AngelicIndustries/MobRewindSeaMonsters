package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Either;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.AquaticMotor;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.SwitchMotor;
import industries.angelic.behavioral.entity.nav.NavProfile;

/** Follow prey across the waterline without treating a walk on the bank as stranding. */
abstract class EntityShoreHunter extends EntityOceanPredator {

    protected static final NavProfile SHORE = NavProfile.of(Either.of(Ground.walker(), Free.swimmer()));
    private final RawAnimation walk;

    EntityShoreHunter(World world, String id, String hurt, String death, float width, float height, int armor, int xp,
        boolean attack, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, attack, skins);
        walk = RawAnimation.begin()
            .thenLoop("animation." + id + ".walk");
    }

    protected static <E extends EntityShoreHunter> Behavior<E> amphibious(ModernGoals.Builder<E> targets,
        ModernGoals.Builder<E> goals) {
        return Behavior.builder(Nodes.parallel("ai", targets.build(), goals.build(), ModernGoals.controls()))
            .walk(WalkProfile.NATURAL)
            // The bird's .25 land speed gives OceanFishMotor a .00125 push, below
            // the legacy .005 motion cutoff. Use the amphibious swim controller.
            .motor(SwitchMotor.amphibious(AquaticMotor.of(1, 10)))
            .headAlongBody()
            .build();
    }

    protected static <E extends EntityShoreHunter> ModernGoals.Builder<E> strikes(double speed) {
        return ModernGoals.<E>goalSelector()
            .add(1, "melee", p -> new MeleeAttackGoal<E>(p, SHORE, speed, false) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return mob.biteReachSquared(target);
                }
            });
    }

    @Override
    protected void travelUnderwater(float strafe, float forward) {
        if (onGround && forward != 0) moveFlying(strafe, forward, .02F);
        super.travelUnderwater(strafe, forward);
        if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, .6, motionZ)) motionY = .3;
    }

    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    protected RawAnimation movementClip() {
        return !isInWater() && Math.hypot(posX - prevPosX, posZ - prevPosZ) > .001 ? walk : super.movementClip();
    }
}
