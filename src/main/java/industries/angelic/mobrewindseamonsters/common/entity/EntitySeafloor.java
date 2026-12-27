package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.nav.Ground;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

/** Sink through the water column and path over solid ground, including submerged steps. */
public abstract class EntitySeafloor extends EntityOceanPredator {

    protected static final NavProfile FLOOR = NavProfile.of(
        Ground.walker()
            .sinking(true));
    private static final int HUNTING = 21;
    private final RawAnimation idle, walk, aggressive;
    private final boolean grace;
    private int walkingTicks;

    protected EntitySeafloor(World world, String id, String hurt, String death, float width, float height, int armor,
        int xp, boolean walks, boolean attacks, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, attacks, skins);
        idle = RawAnimation.begin()
            .thenLoop("animation." + id + ".idle");
        walk = walks ? RawAnimation.begin()
            .thenLoop("animation." + id + ".walk") : null;
        boolean crab = "crab".equals(id) || "yeti_crab".equals(id) || "japanese_spider_crab".equals(id);
        aggressive = crab ? RawAnimation.begin()
            .thenLoop("animation." + id + ".aggressive") : null;
        grace = crab || "sea_sludge".equals(id);
    }

    protected static <E extends EntitySeafloor> Behavior<E> bottom(ModernGoals.Builder<E> targets,
        ModernGoals.Builder<E> goals) {
        return Behavior.builder(Nodes.parallel("ai", targets.build(), goals.build(), ModernGoals.controls()))
            .walk(WalkProfile.NATURAL.sinking())
            .build();
    }

    protected static <E extends EntitySeafloor> ModernGoals.Builder<E> strikes(double speed) {
        return ModernGoals.<E>goalSelector()
            .add(1, "melee", p -> new MeleeAttackGoal<E>(p, FLOOR, speed, false) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return mob.biteReachSquared(target);
                }
            });
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(HUNTING, (byte) 0);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(target);
        if (aggressive != null) dataWatcher.updateObject(HUNTING, (byte) (target == null ? 0 : 1));
    }

    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return walk != null;
    }

    // Legacy travel clears each axis below .005 before applying input. A crab's first full
    // stride is only .0047, so without this it can never build up speed, even in a straight line.
    private double slowX, slowZ;

    @Override
    public void onLivingUpdate() {
        slowX = Math.abs(motionX) < .005 ? motionX : 0;
        slowZ = Math.abs(motionZ) < .005 ? motionZ : 0;
        super.onLivingUpdate();
    }

    @Override
    protected void travelUnderwater(float strafe, float forward) {
        if (walk != null) {
            if (forward != 0 || strafe != 0) {
                if (motionX == 0) motionX = slowX;
                if (motionZ == 0) motionZ = slowZ;
            }
            moveFlying(strafe, forward, .02F);
            // Check support before moving. Even vanilla's small water hop clears onGround.
            if (isJumping && onGround && isCollidedHorizontally) motionY = .29;
        } else motionX = motionZ = 0;
        moveEntity(motionX, motionY, motionZ);
        // The crabs and Sea Sludge continuously renew Dolphin's Grace in water.
        double drag = grace ? .96 : .8;
        motionX *= drag;
        motionZ *= drag;
        motionY = motionY * .8 - .005;
        if (walk != null && isCollidedHorizontally && isOffsetPositionInLiquid(motionX, .6, motionZ)) motionY = .3;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        super.moveEntityWithHeading(strafe, forward);
        if (walk == null) return;
        double dx = posX - prevPosX, dz = posZ - prevPosZ;
        walkingTicks = dx * dx + dz * dz > .0001 ? 3 : Math.max(0, walkingTicks - 1);
    }

    @Override
    protected RawAnimation movementClip() {
        if (walkingTicks == 0) return idle;
        return aggressive != null && dataWatcher.getWatchableObjectByte(HUNTING) != 0 ? aggressive : walk;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return true;
    }

    @Override
    protected void dropCatch() {}
}
